package com.northfield.loreturn.domain.engine

import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CampaignExportBundle
import com.northfield.loreturn.domain.model.CombatLogEvent
import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.NpcEntry
import kotlinx.serialization.json.Json

/**
 * Pure-Kotlin Markdown, CSV (with formula-injection escaping), and size-bounded JSON export/import engine.
 */
object LoreExportEngine {

    const val MAX_IMPORT_BYTES: Int = 2 * 1024 * 1024
    const val MAX_IMPORT_RECORDS: Int = 2000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Escapes spreadsheet formula injection prefixes (=, +, -, @, \t, \r) per OWASP CSV rules
     * and RFC 4180 quotes cells containing delimiters or newlines.
     */
    fun escapeCsvCell(raw: String): String {
        val normalized = raw.replace("\r\n", "\n")
        val firstNonSpace = normalized.firstOrNull { it != ' ' }
        val dangerousChars = charArrayOf('=', '+', '-', '@', '\t', '\r')
        val startsDangerous = normalized.isNotEmpty() &&
            (normalized[0] in dangerousChars || (firstNonSpace != null && firstNonSpace in dangerousChars))
        val safeValue = if (startsDangerous) "'$normalized" else normalized
        val needsQuotes = safeValue.contains(',') ||
            safeValue.contains('"') ||
            safeValue.contains('\n') ||
            safeValue.contains('\r')
        return if (needsQuotes) {
            "\"${safeValue.replace("\"", "\"\"")}\""
        } else {
            safeValue
        }
    }

    fun exportMarkdownSessionRecap(
        campaign: Campaign,
        combatState: CombatState,
        difficulty: EncounterDifficultyResult,
        codexEntries: List<NpcEntry>,
    ): String = buildString {
        appendLine("# ${campaign.name} — Session Recap")
        appendLine("- **Party:** ${campaign.partySize} heroes (Level ${campaign.partyLevel})")
        appendLine("- **Active Encounter:** ${combatState.encounterTitle} (Round ${combatState.round})")
        appendLine(
            "- **Difficulty:** ${difficulty.difficulty.name} " +
                "(${difficulty.adjustedXp} adj XP · ${difficulty.multiplier}x)",
        )
        appendLine()
        appendLine("## Initiative & Status")
        InitiativeEngine.sortTurnOrder(combatState.combatants).forEachIndexed { idx, c ->
            val conc = if (c.isConcentrating) " | Conc: ${c.concentrationSpell}" else ""
            val conds = if (c.conditions.isNotEmpty()) {
                " | Conditions: " + c.conditions.joinToString { "${it.name}(${it.remainingRounds}r)" }
            } else {
                ""
            }
            appendLine(
                "${idx + 1}. **${c.name}** — Init `${c.initiativeTotal}` | " +
                    "HP `${c.currentHp}/${c.maxHp}` | AC `${c.armorClass}`$conc$conds",
            )
        }
        appendLine()
        appendLine("## Codex Highlights (${codexEntries.size})")
        codexEntries.take(10).forEach { npc ->
            appendLine("- **${npc.name}** (${npc.disposition.name} · ${npc.faction}): ${npc.questHook}")
        }
    }

    fun exportCombatLogCsv(
        campaign: Campaign,
        combatants: List<Combatant>,
        logs: List<CombatLogEvent>,
    ): String = buildString {
        appendLine("Type,Campaign,Round,Actor,HP_or_Delta,AC_or_Notes,Details")
        combatants.forEach { c ->
            val row = listOf(
                "COMBATANT",
                campaign.name,
                c.initiativeTotal.toString(),
                c.name,
                "${c.currentHp}/${c.maxHp}",
                "AC ${c.armorClass}",
                c.notes,
            ).joinToString(",") { escapeCsvCell(it) }
            appendLine(row)
        }
        logs.forEach { ev ->
            val row = listOf(
                "EVENT",
                campaign.name,
                ev.roundNumber.toString(),
                ev.actorName,
                ev.damageDelta.toString(),
                ev.summary,
                ev.createdAtEpochMs.toString(),
            ).joinToString(",") { escapeCsvCell(it) }
            appendLine(row)
        }
    }

    fun encodeCampaignJson(
        campaign: Campaign,
        combatants: List<Combatant>,
        encounterSlots: List<EncounterMonsterSlot>,
        codexEntries: List<NpcEntry>,
        combatLogs: List<CombatLogEvent>,
    ): String {
        val bundle = CampaignExportBundle(
            campaign = campaign,
            combatants = combatants,
            encounterSlots = encounterSlots,
            codexEntries = codexEntries,
            combatLogs = combatLogs,
        )
        return json.encodeToString(CampaignExportBundle.serializer(), bundle)
    }

    fun decodeCampaignJsonBounded(rawJsonBytes: ByteArray): Result<CampaignExportBundle> {
        if (rawJsonBytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Backup file is empty."))
        }
        if (rawJsonBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(
                IllegalArgumentException("Backup exceeds maximum allowed size (${MAX_IMPORT_BYTES / 1024} KB)."),
            )
        }
        return runCatching {
            val bundle = json.decodeFromString(
                CampaignExportBundle.serializer(),
                rawJsonBytes.decodeToString(),
            )
            val totalRecords = bundle.combatants.size +
                bundle.encounterSlots.size +
                bundle.codexEntries.size +
                bundle.combatLogs.size
            require(totalRecords <= MAX_IMPORT_RECORDS) {
                "Backup exceeds maximum $MAX_IMPORT_RECORDS records."
            }
            bundle
        }
    }
}
