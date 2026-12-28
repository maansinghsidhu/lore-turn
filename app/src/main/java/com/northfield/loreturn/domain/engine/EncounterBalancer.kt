package com.northfield.loreturn.domain.engine

import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.MonsterTemplate
import com.northfield.loreturn.domain.model.RebalanceSuggestion
import com.northfield.loreturn.domain.model.WavePreset
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure-Kotlin 5e/SRD encounter XP multiplier, party threshold, and difficulty engine.
 */
object EncounterBalancer {

    private data class LevelThreshold(
        val easy: Int,
        val medium: Int,
        val hard: Int,
        val deadly: Int,
        val daily: Int,
    )

    private val levelThresholds = mapOf(
        1 to LevelThreshold(25, 50, 75, 100, 300),
        2 to LevelThreshold(50, 100, 150, 200, 600),
        3 to LevelThreshold(75, 150, 225, 400, 1200),
        4 to LevelThreshold(125, 250, 375, 500, 1700),
        5 to LevelThreshold(250, 500, 750, 1100, 3500),
        6 to LevelThreshold(300, 600, 900, 1400, 4000),
        7 to LevelThreshold(350, 750, 1100, 1700, 5000),
        8 to LevelThreshold(450, 900, 1400, 2100, 6000),
        9 to LevelThreshold(550, 1100, 1600, 2400, 7500),
        10 to LevelThreshold(600, 1200, 1900, 2800, 9000),
        11 to LevelThreshold(800, 1600, 2400, 3600, 10500),
        12 to LevelThreshold(1000, 2000, 3000, 4500, 11500),
        13 to LevelThreshold(1100, 2200, 3400, 5100, 13500),
        14 to LevelThreshold(1250, 2500, 3800, 5700, 15000),
        15 to LevelThreshold(1400, 2800, 4300, 6400, 18000),
        16 to LevelThreshold(1600, 3200, 4800, 7200, 20000),
        17 to LevelThreshold(2000, 3900, 5900, 8800, 25000),
        18 to LevelThreshold(2100, 4200, 6300, 9500, 27000),
        19 to LevelThreshold(2400, 4900, 7300, 10900, 30000),
        20 to LevelThreshold(2800, 5700, 8500, 12700, 40000),
    )

    val crXpTable: Map<String, Int> = linkedMapOf(
        "0" to 10,
        "1/8" to 25,
        "1/4" to 50,
        "1/2" to 100,
        "1" to 200,
        "2" to 450,
        "3" to 700,
        "4" to 1100,
        "5" to 1800,
        "6" to 2300,
        "7" to 2900,
        "8" to 3900,
        "9" to 5000,
        "10" to 5900,
        "11" to 7200,
        "12" to 8400,
        "13" to 10000,
        "14" to 11500,
        "15" to 13000,
        "16" to 15000,
        "17" to 18000,
        "18" to 20000,
        "19" to 22000,
        "20" to 25000,
        "21" to 33000,
        "22" to 41000,
        "23" to 50000,
        "24" to 62000,
        "30" to 155000,
    )

    private val multiplierSteps = listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0)

    val srdBestiary: List<MonsterTemplate> = listOf(
        MonsterTemplate("goblin", "Goblin Skirmisher", "1/4", 50, 7, 15, 2, "Ambush Striker"),
        MonsterTemplate("kobold", "Kobold Slinger", "1/8", 25, 5, 12, 2, "Pack Skirmisher"),
        MonsterTemplate("skeleton", "Crypt Skeleton", "1/4", 50, 13, 13, 2, "Undead Guard"),
        MonsterTemplate("cultist", "Obsidian Cultist", "1/8", 25, 9, 12, 1, "Zealot Caster"),
        MonsterTemplate("wolf", "Dire Wolf", "1", 200, 37, 14, 2, "Pack Hunter"),
        MonsterTemplate("orc", "Orc Marauder", "1/2", 100, 15, 13, 1, "Frontline Bruiser"),
        MonsterTemplate("bugbear", "Bugbear Stalker", "1", 200, 27, 16, 2, "Heavy Ambusher"),
        MonsterTemplate("ghoul", "Ravenous Ghoul", "1", 200, 22, 12, 2, "Paralyzer"),
        MonsterTemplate("ogre", "Crag Ogre", "2", 450, 59, 11, -1, "Heavy Brute"),
        MonsterTemplate("manticore", "Manticore", "3", 700, 68, 14, 3, "Aerial Artillery"),
        MonsterTemplate("owlbear", "Owlbear", "3", 700, 59, 13, 1, "Apex Beast"),
        MonsterTemplate("ettin", "Twin-Headed Ettin", "4", 1100, 85, 12, -1, "Gatekeeper"),
        MonsterTemplate("wraith", "Shadow Wraith", "5", 1800, 67, 13, 3, "Life Drainer"),
        MonsterTemplate("troll", "Cavern Troll", "5", 1800, 84, 15, 1, "Regenerator"),
        MonsterTemplate("mind_warden", "Cloaker Stalker", "8", 3900, 78, 14, 2, "Ambush Controller"),
        MonsterTemplate("young_dragon", "Young Red Dragon", "10", 5900, 178, 18, 0, "Boss Wyrm"),
    )

    fun wavePresets(campaignId: String): List<WavePreset> = listOf(
        WavePreset(
            id = "preset_goblin_ambush",
            title = "Roadside Goblin Ambush",
            environment = "Forest Trail",
            slots = listOf(
                EncounterMonsterSlot("slot_gob", campaignId, "Goblin Skirmisher", "1/4", 50, 4, 7, 15, 2),
                EncounterMonsterSlot("slot_bug", campaignId, "Bugbear Stalker", "1", 200, 1, 27, 16, 2),
            ),
        ),
        WavePreset(
            id = "preset_crypt_watch",
            title = "Sunken Crypt Patrol",
            environment = "Catacombs",
            slots = listOf(
                EncounterMonsterSlot("slot_skel", campaignId, "Crypt Skeleton", "1/4", 50, 4, 13, 13, 2),
                EncounterMonsterSlot("slot_ghoul", campaignId, "Ravenous Ghoul", "1", 200, 2, 22, 12, 2),
            ),
        ),
        WavePreset(
            id = "preset_cult_sanctum",
            title = "Obsidian Altar Rite",
            environment = "Ritual Chamber",
            slots = listOf(
                EncounterMonsterSlot("slot_cult", campaignId, "Obsidian Cultist", "1/8", 25, 4, 9, 12, 1),
                EncounterMonsterSlot("slot_wraith", campaignId, "Shadow Wraith", "5", 1800, 1, 67, 13, 3),
            ),
        ),
        WavePreset(
            id = "preset_wyrm_lair",
            title = "Cinder Vault Boss",
            environment = "Volcanic Keep",
            slots = listOf(
                EncounterMonsterSlot("slot_kob", campaignId, "Kobold Slinger", "1/8", 25, 4, 5, 12, 2),
                EncounterMonsterSlot("slot_dragon", campaignId, "Young Red Dragon", "10", 5900, 1, 178, 18, 0),
            ),
        ),
    )

    fun monsterMultiplier(monsterCount: Int, partySize: Int): Double {
        if (monsterCount <= 0) return 1.0
        val baseIndex = when {
            monsterCount == 1 -> 1 // 1.0
            monsterCount == 2 -> 2 // 1.5
            monsterCount in 3..6 -> 3 // 2.0
            monsterCount in 7..10 -> 4 // 2.5
            monsterCount in 11..14 -> 5 // 3.0
            else -> 6 // 4.0
        }
        val adjustedIndex = when {
            partySize < 3 -> (baseIndex + 1).coerceAtMost(multiplierSteps.lastIndex)
            partySize >= 6 -> (baseIndex - 1).coerceAtLeast(0)
            else -> baseIndex
        }
        return multiplierSteps[adjustedIndex]
    }

    fun evaluateEncounter(
        partySize: Int,
        partyLevel: Int,
        slots: List<EncounterMonsterSlot>,
    ): EncounterDifficultyResult {
        val safeSize = partySize.coerceIn(1, 12)
        val safeLevel = partyLevel.coerceIn(1, 20)
        val threshold = levelThresholds.getValue(safeLevel)

        val easy = threshold.easy * safeSize
        val medium = threshold.medium * safeSize
        val hard = threshold.hard * safeSize
        val deadly = threshold.deadly * safeSize
        val daily = threshold.daily * safeSize

        val activeSlots = slots.filter { it.count > 0 }
        val totalMonsters = activeSlots.sumOf { it.count }
        val rawXp = activeSlots.sumOf { it.xpPerMonster * it.count }
        val mult = monsterMultiplier(totalMonsters, safeSize)
        val adjustedXp = (rawXp * mult).roundToInt()

        val difficulty = when {
            totalMonsters == 0 || adjustedXp < easy -> DifficultyTier.TRIVIAL
            adjustedXp < medium -> DifficultyTier.EASY
            adjustedXp < hard -> DifficultyTier.MEDIUM
            adjustedXp < deadly -> DifficultyTier.HARD
            else -> DifficultyTier.DEADLY
        }

        val dailyPct = if (daily > 0) ((adjustedXp * 100.0) / daily).roundToInt().coerceAtLeast(0) else 0
        val gaugeMax = max(1, (deadly * 1.25f).roundToInt())
        val progress = (adjustedXp.toFloat() / gaugeMax.toFloat()).coerceIn(0f, 1f)

        return EncounterDifficultyResult(
            partySize = safeSize,
            partyLevel = safeLevel,
            easyThreshold = easy,
            mediumThreshold = medium,
            hardThreshold = hard,
            deadlyThreshold = deadly,
            dailyBudgetXp = daily,
            totalMonsterCount = totalMonsters,
            rawXp = rawXp,
            multiplier = mult,
            adjustedXp = adjustedXp,
            difficulty = difficulty,
            dailyBudgetPercent = dailyPct,
            gaugeProgress = progress,
        )
    }

    fun rebalanceOffline(
        partySize: Int,
        partyLevel: Int,
        slots: List<EncounterMonsterSlot>,
        targetDifficulty: DifficultyTier,
    ): RebalanceSuggestion {
        val current = evaluateEncounter(partySize, partyLevel, slots)
        if (slots.isEmpty()) {
            return RebalanceSuggestion(
                targetDifficulty = targetDifficulty,
                adjustedSummary = "No monsters queued; load a wave preset or add from the SRD bestiary first.",
                recommendedSlots = emptyList(),
                tacticalNote = "Start with 1 scout + 2 frontline strikers for dynamic positioning.",
                isLiveAi = false,
            )
        }

        val targetXp = when (targetDifficulty) {
            DifficultyTier.TRIVIAL -> (current.easyThreshold * 0.6).roundToInt()
            DifficultyTier.EASY -> current.easyThreshold
            DifficultyTier.MEDIUM -> current.mediumThreshold
            DifficultyTier.HARD -> current.hardThreshold
            DifficultyTier.DEADLY -> (current.deadlyThreshold * 1.1).roundToInt()
        }.coerceAtLeast(25)

        val currentAdjusted = current.adjustedXp.coerceAtLeast(1)
        val ratio = targetXp.toDouble() / currentAdjusted.toDouble()
        val tuned = slots.mapIndexed { index, slot ->
            val scaled = (slot.count * ratio).roundToInt().coerceIn(
                if (index == 0) 1 else 0,
                12,
            )
            slot.copy(count = scaled)
        }.filter { it.count > 0 }.ifEmpty {
            listOf(slots.first().copy(count = 1))
        }

        val after = evaluateEncounter(partySize, partyLevel, tuned)
        val summary = tuned.joinToString(", ") { "${it.count}x ${it.monsterName}" }
        return RebalanceSuggestion(
            targetDifficulty = targetDifficulty,
            adjustedSummary = "$summary (${after.adjustedXp} adj XP · ${after.difficulty.name})",
            recommendedSlots = tuned,
            tacticalNote = "Offline Scribe tuned counts for $partySize Lv$partyLevel heroes " +
                "(${after.multiplier}x wave multiplier).",
            isLiveAi = false,
        )
    }
}
