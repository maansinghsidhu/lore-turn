package com.northfield.loreturn.domain.engine

import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.NpcEntry
import com.northfield.loreturn.domain.model.ScribeResult

/**
 * Pure-Kotlin NPC & Location Codex filter and offline Voice-Note-to-Lore parser.
 */
object CodexEngine {

    fun filterEntries(
        entries: List<NpcEntry>,
        query: String,
        kindFilter: CodexKind? = null,
        dispositionFilter: Disposition? = null,
    ): List<NpcEntry> {
        val needle = query.trim().lowercase()
        return entries.filter { entry ->
            val matchesKind = kindFilter == null || entry.kind == kindFilter
            val matchesDisposition = dispositionFilter == null || entry.disposition == dispositionFilter
            val matchesQuery = needle.isEmpty() ||
                entry.name.lowercase().contains(needle) ||
                entry.titleOrRegion.lowercase().contains(needle) ||
                entry.faction.lowercase().contains(needle) ||
                entry.questHook.lowercase().contains(needle) ||
                entry.voiceTranscript.lowercase().contains(needle)
            matchesKind && matchesDisposition && matchesQuery
        }.sortedByDescending { it.updatedAtEpochMs }
    }

    /**
     * Deterministic offline scribe that extracts NPC/lore structure from a voice memo transcript
     * when offline or when Google Services are unprovisioned in CI.
     */
    fun scribeOfflineFromTranscript(
        rawTranscript: String,
        fallbackName: String = "Mysterious Informant",
    ): ScribeResult {
        val cleaned = rawTranscript.trim()
        if (cleaned.isEmpty()) {
            return ScribeResult(
                suggestedName = fallbackName,
                faction = "Independent",
                disposition = Disposition.NEUTRAL,
                questHook = "Investigate their latest tavern rumor at dusk.",
                secretNote = "Carries an unmarked wax seal in their boot.",
                cleanedSummary = "No voice transcript provided yet.",
                isLiveAi = false,
            )
        }

        val lower = cleaned.lowercase()
        val disposition = when {
            listOf("ally", "helped", "trusted", "friend", "saved", "reward").any { it in lower } ->
                Disposition.ALLIED
            listOf("ambush", "betray", "hostile", "attack", "enemy", "curse", "assassin").any { it in lower } ->
                Disposition.HOSTILE
            listOf("secret", "shady", "unknown", "masked").any { it in lower } ->
                Disposition.UNKNOWN
            else -> Disposition.NEUTRAL
        }

        val faction = when {
            "guild" in lower -> "Merchant Guild"
            "order" in lower || "knight" in lower || "paladin" in lower -> "Silver Order"
            "cult" in lower || "obsidian" in lower -> "Obsidian Circle"
            "watch" in lower || "guard" in lower -> "City Watch"
            "ranger" in lower || "forest" in lower -> "Verdant Wardens"
            else -> "Local Faction"
        }

        val sentences = cleaned.split(Regex("[.!?]+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val questHook = sentences.firstOrNull {
            val s = it.lowercase()
            "quest" in s || "seek" in s || "find" in s || "crypt" in s || "vault" in s || "warn" in s
        } ?: sentences.firstOrNull().orEmpty().ifBlank { "Follow up on their lead." }

        val secret = sentences.lastOrNull()?.takeIf { sentences.size > 1 }
            ?: "Offline Scribe extracted key lead; review at next rest."

        return ScribeResult(
            suggestedName = fallbackName.ifBlank { "Session NPC" },
            faction = faction,
            disposition = disposition,
            questHook = questHook.take(180),
            secretNote = secret.take(180),
            cleanedSummary = cleaned.take(360),
            isLiveAi = false,
        )
    }
}
