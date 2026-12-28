package com.northfield.loreturn.domain.engine

import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.ConcentrationPrompt
import com.northfield.loreturn.domain.model.ConditionEffect
import kotlin.math.max
import kotlin.random.Random

/**
 * Pure-Kotlin modifier-aware initiative sorter, HP/temp-HP/death-save state machine,
 * concentration DC calculator, and condition round countdown engine.
 */
object InitiativeEngine {

    val commonConditions: List<String> = listOf(
        "Poisoned",
        "Restrained",
        "Frightened",
        "Prone",
        "Blinded",
        "Stunned",
        "Invisible",
        "Blessed",
    )

    fun rollInitiativeTotal(
        dexModifier: Int,
        bonus: Int = 0,
        random: Random = Random.Default,
    ): Int {
        val d20 = random.nextInt(1, 21)
        return d20 + dexModifier + bonus
    }

    /**
     * 5e tie-breaker ordering:
     * 1) Higher initiativeTotal
     * 2) Higher dexModifier
     * 3) Players/Allies before monsters on identical ties
     * 4) Alphabetical name, then id
     */
    fun sortTurnOrder(combatants: List<Combatant>): List<Combatant> =
        combatants.sortedWith(
            compareByDescending<Combatant> { it.initiativeTotal }
                .thenByDescending { it.dexModifier }
                .thenByDescending { it.isPlayer }
                .thenBy { it.name.lowercase() }
                .thenBy { it.id },
        )

    fun rollAllInitiatives(
        state: CombatState,
        random: Random = Random.Default,
    ): CombatState {
        val rerolled = state.combatants.map { combatant ->
            val rolled = rollInitiativeTotal(combatant.dexModifier, combatant.initiativeBonus, random)
            combatant.copy(initiativeTotal = rolled)
        }
        val sorted = sortTurnOrder(rerolled)
        return state.copy(
            round = 1,
            combatants = sorted,
            activeCombatantId = sorted.firstOrNull()?.id,
            pendingConcentrationPrompt = null,
            recentLog = (listOf("Rolled initiative for ${sorted.size} combatants (Round 1)") + state.recentLog)
                .take(30),
        )
    }

    fun applyHpDelta(
        state: CombatState,
        combatantId: String,
        delta: Int,
        isCriticalAtZeroHp: Boolean = false,
    ): CombatState {
        if (delta == 0) return state
        var prompt: ConcentrationPrompt? = state.pendingConcentrationPrompt
        var logEntry = ""

        val updated = state.combatants.map { target ->
            if (target.id != combatantId) {
                target
            } else if (delta < 0) {
                val damage = -delta
                val tempAbsorbed = minOf(target.tempHp, damage)
                val remainingTemp = target.tempHp - tempAbsorbed
                val hpDamage = damage - tempAbsorbed
                val wasAlreadyZero = target.currentHp <= 0
                val nextHp = (target.currentHp - hpDamage).coerceAtLeast(0)

                val nextFailures = if (wasAlreadyZero && target.isPlayer && hpDamage > 0) {
                    (target.deathSaveFailures + if (isCriticalAtZeroHp) 2 else 1).coerceAtMost(3)
                } else {
                    target.deathSaveFailures
                }

                if (target.isConcentrating && hpDamage > 0) {
                    val dc = max(10, hpDamage / 2)
                    prompt = if (nextHp == 0) {
                        ConcentrationPrompt(
                            combatantId = target.id,
                            combatantName = target.name,
                            spellName = target.concentrationSpell.ifBlank { "Spell" },
                            dc = dc,
                            damageTaken = hpDamage,
                        )
                    } else {
                        ConcentrationPrompt(
                            combatantId = target.id,
                            combatantName = target.name,
                            spellName = target.concentrationSpell.ifBlank { "Spell" },
                            dc = dc,
                            damageTaken = hpDamage,
                        )
                    }
                }

                val dropConcentration = nextHp == 0 && target.isConcentrating
                logEntry = "${target.name} took $damage dmg (HP $nextHp/${target.maxHp})"
                target.copy(
                    currentHp = nextHp,
                    tempHp = remainingTemp,
                    deathSaveFailures = nextFailures,
                    isConcentrating = if (dropConcentration) false else target.isConcentrating,
                    concentrationSpell = if (dropConcentration) "" else target.concentrationSpell,
                )
            } else {
                val nextHp = (target.currentHp + delta).coerceAtMost(target.maxHp)
                val resetDeathSaves = target.currentHp == 0 && nextHp > 0
                logEntry = "${target.name} healed +$delta (HP $nextHp/${target.maxHp})"
                target.copy(
                    currentHp = nextHp,
                    deathSaveSuccesses = if (resetDeathSaves) 0 else target.deathSaveSuccesses,
                    deathSaveFailures = if (resetDeathSaves) 0 else target.deathSaveFailures,
                )
            }
        }

        return state.copy(
            combatants = updated,
            pendingConcentrationPrompt = prompt,
            recentLog = if (logEntry.isNotEmpty()) {
                (listOf("R${state.round}: $logEntry") + state.recentLog).take(30)
            } else {
                state.recentLog
            },
        )
    }

    fun advanceTurn(state: CombatState): CombatState {
        if (state.combatants.isEmpty()) return state
        val sorted = sortTurnOrder(state.combatants)
        val currentIdx = sorted.indexOfFirst { it.id == state.activeCombatantId }
        val nextIdx = if (currentIdx < 0 || currentIdx + 1 >= sorted.size) 0 else currentIdx + 1
        val wrappedRound = currentIdx >= 0 && nextIdx == 0
        val nextRound = if (wrappedRound) state.round + 1 else state.round
        val nextActor = sorted[nextIdx]

        // Tick down active condition durations on the combatant whose turn just began
        val updated = sorted.map { combatant ->
            if (combatant.id != nextActor.id || combatant.conditions.isEmpty()) {
                combatant
            } else {
                val ticked = combatant.conditions.mapNotNull { cond ->
                    val nextRemaining = cond.remainingRounds - 1
                    if (nextRemaining <= 0) null else cond.copy(remainingRounds = nextRemaining)
                }
                combatant.copy(conditions = ticked)
            }
        }

        val logLine = if (wrappedRound) {
            "Round $nextRound begins — ${nextActor.name}'s turn"
        } else {
            "R$nextRound: ${nextActor.name}'s turn"
        }

        return state.copy(
            round = nextRound,
            combatants = updated,
            activeCombatantId = nextActor.id,
            recentLog = (listOf(logLine) + state.recentLog).take(30),
        )
    }

    fun addCondition(
        combatant: Combatant,
        conditionName: String,
        rounds: Int,
        isConcentration: Boolean = false,
    ): Combatant {
        val cleanName = conditionName.trim()
        if (cleanName.isEmpty()) return combatant
        val cleanRounds = rounds.coerceIn(1, 99)
        val nextList = combatant.conditions
            .filterNot { it.name.equals(cleanName, ignoreCase = true) } +
            ConditionEffect(
                id = "${combatant.id}_${cleanName.lowercase()}",
                name = cleanName,
                remainingRounds = cleanRounds,
                isConcentration = isConcentration,
            )
        return combatant.copy(
            conditions = nextList,
            isConcentrating = if (isConcentration) true else combatant.isConcentrating,
            concentrationSpell = if (isConcentration) cleanName else combatant.concentrationSpell,
        )
    }
}
