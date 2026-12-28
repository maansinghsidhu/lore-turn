package com.northfield.loreturn

import com.northfield.loreturn.domain.engine.CodexEngine
import com.northfield.loreturn.domain.engine.EncounterBalancer
import com.northfield.loreturn.domain.engine.InitiativeEngine
import com.northfield.loreturn.domain.engine.LoreExportEngine
import com.northfield.loreturn.domain.engine.QrMatrixEncoder
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.CombatLogEvent
import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.domain.model.ConditionEffect
import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.NpcEntry
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoreDomainEngineTest {

    @Test
    fun `initiative sorting respects total, dex modifier, and player tie-breaker`() {
        val monsterHighInit = Combatant("m1", "c", "Goblin", CombatantRole.MONSTER, 18, 2, 0, 7, 7, 0, 15)
        val playerTieDex = Combatant("p1", "c", "Lyra", CombatantRole.PLAYER, 15, 3, 0, 30, 30, 0, 16)
        val monsterTieDex = Combatant("m2", "c", "Bugbear", CombatantRole.MONSTER, 15, 3, 0, 27, 27, 0, 16)
        val playerLowDex = Combatant("p2", "c", "Torin", CombatantRole.PLAYER, 15, 1, 0, 35, 35, 0, 18)

        val sorted = InitiativeEngine.sortTurnOrder(
            listOf(playerLowDex, monsterTieDex, playerTieDex, monsterHighInit),
        )

        assertEquals(listOf("m1", "p1", "m2", "p2"), sorted.map { it.id })
    }

    @Test
    fun `damage absorbs temp hp first and triggers concentration dc`() {
        val caster = Combatant(
            id = "p_caster",
            campaignId = "c",
            name = "Seraphina",
            role = CombatantRole.PLAYER,
            initiativeTotal = 14,
            dexModifier = 2,
            maxHp = 32,
            currentHp = 30,
            tempHp = 5,
            armorClass = 15,
            isConcentrating = true,
            concentrationSpell = "Haste",
        )
        val state = CombatState("Vault", 1, "p_caster", listOf(caster))

        val afterHit = InitiativeEngine.applyHpDelta(state, "p_caster", -29)
        val updated = afterHit.combatants.first()

        assertEquals(0, updated.tempHp)
        assertEquals(6, updated.currentHp)
        assertNotNull(afterHit.pendingConcentrationPrompt)
        // 29 - 5 temp = 24 hp damage -> max(10, 24/2) = 12
        assertEquals(12, afterHit.pendingConcentrationPrompt?.dc)
    }

    @Test
    fun `advance turn wraps round and ticks down condition duration`() {
        val p1 = Combatant(
            id = "p1",
            campaignId = "c",
            name = "Hero",
            role = CombatantRole.PLAYER,
            initiativeTotal = 18,
            dexModifier = 3,
            maxHp = 30,
            currentHp = 30,
            armorClass = 16,
            conditions = listOf(ConditionEffect("cond1", "Poisoned", remainingRounds = 1)),
        )
        val m1 = Combatant("m1", "c", "Orc", CombatantRole.MONSTER, 12, 1, 0, 15, 15, 0, 13)
        val start = CombatState("Gate", 1, "p1", listOf(p1, m1))

        val turn2 = InitiativeEngine.advanceTurn(start)
        assertEquals("m1", turn2.activeCombatantId)
        assertEquals(1, turn2.round)

        val turn3 = InitiativeEngine.advanceTurn(turn2)
        assertEquals("p1", turn3.activeCombatantId)
        assertEquals(2, turn3.round)
        assertTrue(turn3.combatants.first { it.id == "p1" }.conditions.isEmpty())
    }

    @Test
    fun `encounter balancer computes 5e multiplier shifts for small and large parties`() {
        assertEquals(1.5, EncounterBalancer.monsterMultiplier(1, partySize = 2), 0.001)
        assertEquals(1.5, EncounterBalancer.monsterMultiplier(3, partySize = 6), 0.001)
        assertEquals(2.0, EncounterBalancer.monsterMultiplier(4, partySize = 4), 0.001)

        val slots = listOf(
            EncounterMonsterSlot("s1", "c", "Goblin", "1/4", 50, 4, 7, 15, 2),
        )
        val eval = EncounterBalancer.evaluateEncounter(partySize = 4, partyLevel = 1, slots = slots)
        // 4 goblins * 50 = 200 raw * 2.0 = 400 adj -> 4 * Lv1 deadly threshold is 400 -> DEADLY
        assertEquals(400, eval.adjustedXp)
        assertEquals(DifficultyTier.DEADLY, eval.difficulty)
    }

    @Test
    fun `offline rebalancer adjusts monster counts toward medium difficulty`() {
        val slots = listOf(
            EncounterMonsterSlot("s1", "c", "Goblin", "1/4", 50, 8, 7, 15, 2),
        )
        val suggestion = EncounterBalancer.rebalanceOffline(4, 3, slots, DifficultyTier.MEDIUM)
        assertFalse(suggestion.isLiveAi)
        assertTrue(suggestion.recommendedSlots.isNotEmpty())
        assertTrue(suggestion.recommendedSlots.first().count < 8)
    }

    @Test
    fun `csv export escapes formula injection prefixes`() {
        assertEquals("'=SUM(A1)", LoreExportEngine.escapeCsvCell("=SUM(A1)"))
        assertEquals("'+cmd", LoreExportEngine.escapeCsvCell("+cmd"))
        assertEquals("'-10", LoreExportEngine.escapeCsvCell("-10"))
        assertEquals("'@evil", LoreExportEngine.escapeCsvCell("@evil"))
        assertEquals("\"'=A1,B2\"", LoreExportEngine.escapeCsvCell("=A1,B2"))
    }

    @Test
    fun `json import enforces size and record bounds`() {
        val huge = ByteArray(LoreExportEngine.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        assertTrue(LoreExportEngine.decodeCampaignJsonBounded(huge).isFailure)

        val campaign = Campaign("c1", "Test", "5e", 4, 5)
        val encoded = LoreExportEngine.encodeCampaignJson(
            campaign = campaign,
            combatants = emptyList(),
            encounterSlots = emptyList(),
            codexEntries = listOf(
                NpcEntry("n1", "c1", "Vesper", CodexKind.NPC, "Keep", "Order", Disposition.ALLIED, "Hook", "", ""),
            ),
            combatLogs = listOf(CombatLogEvent("l1", "c1", 1, "DM", "Hit", -4, 1L)),
        )
        val decoded = LoreExportEngine.decodeCampaignJsonBounded(encoded.encodeToByteArray())
        assertTrue(decoded.isSuccess)
        assertEquals("Vesper", decoded.getOrThrow().codexEntries.first().name)
    }

    @Test
    fun `offline codex scribe extracts disposition and faction cleanly`() {
        val res = CodexEngine.scribeOfflineFromTranscript(
            "He is a trusted ally from the Silver Order. Warn the party about the crypt.",
            "Lord Aldric",
        )
        assertEquals("Lord Aldric", res.suggestedName)
        assertEquals(Disposition.ALLIED, res.disposition)
        assertEquals("Silver Order", res.faction)
    }

    @Test
    fun `qr matrix encoder generates valid 25x25 finder patterns`() {
        val grid = QrMatrixEncoder.encode("LT|R2|Lyra")
        assertEquals(25, grid.size)
        assertEquals(25, grid[0].size)
        assertTrue(grid[0][0])
        assertTrue(grid[3][3])
        assertFalse(grid[1][1])
    }

    @Test
    fun `deterministic roll initiative uses modifier and bonus`() {
        val roll = InitiativeEngine.rollInitiativeTotal(dexModifier = 4, bonus = 2, random = Random(42))
        assertTrue(roll in 7..26)
        assertNull(CombatState("E", 1, null, emptyList()).activeCombatantId)
    }
}
