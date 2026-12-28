package com.northfield.loreturn.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppTier {
    FREE,
    PRO,
}

@Serializable
enum class DifficultyTier {
    TRIVIAL,
    EASY,
    MEDIUM,
    HARD,
    DEADLY,
}

@Serializable
enum class Disposition {
    ALLIED,
    NEUTRAL,
    HOSTILE,
    UNKNOWN,
}

@Serializable
enum class CodexKind {
    NPC,
    LOCATION,
}

@Serializable
enum class CombatantRole {
    PLAYER,
    ALLY,
    MONSTER,
    BOSS,
}

@Serializable
data class ConditionEffect(
    val id: String,
    val name: String,
    val remainingRounds: Int,
    val isConcentration: Boolean = false,
)

@Serializable
data class Combatant(
    val id: String,
    val campaignId: String,
    val name: String,
    val role: CombatantRole,
    val initiativeTotal: Int,
    val dexModifier: Int,
    val initiativeBonus: Int = 0,
    val maxHp: Int,
    val currentHp: Int,
    val tempHp: Int = 0,
    val armorClass: Int,
    val isConcentrating: Boolean = false,
    val concentrationSpell: String = "",
    val deathSaveSuccesses: Int = 0,
    val deathSaveFailures: Int = 0,
    val conditions: List<ConditionEffect> = emptyList(),
    val notes: String = "",
) {
    val isPlayer: Boolean
        get() = role == CombatantRole.PLAYER || role == CombatantRole.ALLY

    val isDown: Boolean
        get() = currentHp <= 0
}

@Serializable
data class CombatState(
    val encounterTitle: String,
    val round: Int,
    val activeCombatantId: String?,
    val combatants: List<Combatant>,
    val pendingConcentrationPrompt: ConcentrationPrompt? = null,
    val recentLog: List<String> = emptyList(),
)

@Serializable
data class ConcentrationPrompt(
    val combatantId: String,
    val combatantName: String,
    val spellName: String,
    val dc: Int,
    val damageTaken: Int,
)

@Serializable
data class MonsterTemplate(
    val id: String,
    val name: String,
    val challengeRating: String,
    val xpValue: Int,
    val defaultMaxHp: Int,
    val armorClass: Int,
    val dexModifier: Int,
    val roleHint: String,
)

@Serializable
data class EncounterMonsterSlot(
    val id: String,
    val campaignId: String,
    val monsterName: String,
    val challengeRating: String,
    val xpPerMonster: Int,
    val count: Int,
    val maxHp: Int,
    val armorClass: Int,
    val dexModifier: Int,
)

@Serializable
data class WavePreset(
    val id: String,
    val title: String,
    val environment: String,
    val slots: List<EncounterMonsterSlot>,
)

@Serializable
data class EncounterDifficultyResult(
    val partySize: Int,
    val partyLevel: Int,
    val easyThreshold: Int,
    val mediumThreshold: Int,
    val hardThreshold: Int,
    val deadlyThreshold: Int,
    val dailyBudgetXp: Int,
    val totalMonsterCount: Int,
    val rawXp: Int,
    val multiplier: Double,
    val adjustedXp: Int,
    val difficulty: DifficultyTier,
    val dailyBudgetPercent: Int,
    val gaugeProgress: Float,
)

@Serializable
data class RebalanceSuggestion(
    val targetDifficulty: DifficultyTier,
    val adjustedSummary: String,
    val recommendedSlots: List<EncounterMonsterSlot>,
    val tacticalNote: String,
    val isLiveAi: Boolean,
)

@Serializable
data class NpcEntry(
    val id: String,
    val campaignId: String,
    val name: String,
    val kind: CodexKind,
    val titleOrRegion: String,
    val faction: String,
    val disposition: Disposition,
    val questHook: String,
    val secretDmNote: String,
    val voiceTranscript: String,
    val audioFilePath: String? = null,
    val audioDurationSec: Int = 0,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class ScribeResult(
    val suggestedName: String,
    val faction: String,
    val disposition: Disposition,
    val questHook: String,
    val secretNote: String,
    val cleanedSummary: String,
    val isLiveAi: Boolean,
)

@Serializable
data class Campaign(
    val id: String,
    val name: String,
    val settingTag: String,
    val partySize: Int,
    val partyLevel: Int,
    val encountersCompleted: Int = 0,
    val totalDamageDealt: Int = 0,
    val totalHealingDone: Int = 0,
    val playerDowns: Int = 0,
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class CombatLogEvent(
    val id: String,
    val campaignId: String,
    val roundNumber: Int,
    val actorName: String,
    val summary: String,
    val damageDelta: Int = 0,
    val createdAtEpochMs: Long = 0L,
)

@Serializable
data class CampaignExportBundle(
    val schemaVersion: Int = 1,
    val campaign: Campaign,
    val combatants: List<Combatant>,
    val encounterSlots: List<EncounterMonsterSlot>,
    val codexEntries: List<NpcEntry>,
    val combatLogs: List<CombatLogEvent>,
)
