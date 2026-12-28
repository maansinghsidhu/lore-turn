package com.northfield.loreturn.data.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.loreturn.domain.engine.CodexEngine
import com.northfield.loreturn.domain.engine.EncounterBalancer
import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.RebalanceSuggestion
import com.northfield.loreturn.domain.model.ScribeResult
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class AiNpcJson(
    val suggestedName: String = "",
    val faction: String = "Independent",
    val disposition: String = "NEUTRAL",
    val questHook: String = "",
    val secretNote: String = "",
    val cleanedSummary: String = "",
)

@Serializable
private data class AiSlotAdjustmentJson(
    val monsterName: String,
    val count: Int,
)

@Serializable
private data class AiRebalanceJson(
    val summary: String = "",
    val tacticalNote: String = "",
    val slots: List<AiSlotAdjustmentJson> = emptyList(),
)

/**
 * Firebase AI Logic (gemini-2.5-flash) Scribe & Encounter Rebalancer with automatic
 * deterministic offline/CI fallback when Firebase is uninitialized or offline.
 */
class FirebaseAiScribeRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun scribeVoiceNoteToLore(
        npcNameHint: String,
        transcriptText: String,
        audioFilePath: String?,
    ): ScribeResult = withContext(Dispatchers.IO) {
        val offlineFallback = CodexEngine.scribeOfflineFromTranscript(
            rawTranscript = transcriptText,
            fallbackName = npcNameHint,
        )

        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!firebaseReady) {
            return@withContext offlineFallback
        }

        val audioBytes = audioFilePath?.let { path ->
            runCatching {
                val file = File(path)
                if (file.exists() && file.length() in 1L..20_000_000L) {
                    file.inputStream().use { it.readBytes() }
                } else {
                    null
                }
            }.getOrNull()
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
            val prompt = buildString {
                appendLine("You are an expert tabletop RPG Dungeon Master Scribe.")
                appendLine("Extract a structured NPC/Location lore card from the DM voice note.")
                appendLine("Return ONLY valid JSON with keys: suggestedName, faction, disposition ")
                appendLine("(ALLIED|NEUTRAL|HOSTILE|UNKNOWN), questHook, secretNote, cleanedSummary.")
                appendLine("Name hint: $npcNameHint")
                appendLine("Transcript: ${transcriptText.ifBlank { "(Use attached audio memo)" }}")
            }

            val response = if (audioBytes != null) {
                model.generateContent(
                    content {
                        inlineData(audioBytes, "audio/mp4")
                        text(prompt)
                    },
                )
            } else {
                model.generateContent(prompt)
            }

            val rawJson = extractJsonObject(response.text.orEmpty())
            val parsed = json.decodeFromString(AiNpcJson.serializer(), rawJson)
            val parsedDisp = runCatching {
                Disposition.valueOf(parsed.disposition.uppercase())
            }.getOrDefault(offlineFallback.disposition)

            ScribeResult(
                suggestedName = parsed.suggestedName.ifBlank { offlineFallback.suggestedName },
                faction = parsed.faction.ifBlank { offlineFallback.faction },
                disposition = parsedDisp,
                questHook = parsed.questHook.ifBlank { offlineFallback.questHook },
                secretNote = parsed.secretNote.ifBlank { offlineFallback.secretNote },
                cleanedSummary = parsed.cleanedSummary.ifBlank { offlineFallback.cleanedSummary },
                isLiveAi = true,
            )
        }.getOrElse { offlineFallback }
    }

    suspend fun rebalanceEncounter(
        partySize: Int,
        partyLevel: Int,
        slots: List<EncounterMonsterSlot>,
        targetDifficulty: DifficultyTier,
    ): RebalanceSuggestion = withContext(Dispatchers.IO) {
        val offlineFallback = EncounterBalancer.rebalanceOffline(
            partySize = partySize,
            partyLevel = partyLevel,
            slots = slots,
            targetDifficulty = targetDifficulty,
        )

        val firebaseReady = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!firebaseReady || slots.isEmpty()) {
            return@withContext offlineFallback
        }

        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
            val rosterLines = slots.joinToString("\n") {
                "- ${it.monsterName} (CR ${it.challengeRating}, XP ${it.xpPerMonster}, count ${it.count})"
            }
            val prompt = buildString {
                appendLine("You are a 5e SRD encounter designer.")
                appendLine(
                    "Party: $partySize heroes at Level $partyLevel. " +
                        "Target difficulty: ${targetDifficulty.name}.",
                )
                appendLine("Current monsters:\n$rosterLines")
                appendLine(
                    "Return ONLY JSON: {\"summary\":\"...\",\"tacticalNote\":\"...\"," +
                        "\"slots\":[{\"monsterName\":\"...\",\"count\":2}]}",
                )
            }
            val response = model.generateContent(prompt)
            val rawJson = extractJsonObject(response.text.orEmpty())
            val parsed = json.decodeFromString(AiRebalanceJson.serializer(), rawJson)

            val updatedSlots = slots.mapNotNull { original ->
                val match = parsed.slots.firstOrNull {
                    it.monsterName.equals(original.monsterName, ignoreCase = true)
                }
                val nextCount = (match?.count ?: original.count).coerceIn(0, 16)
                if (nextCount <= 0) null else original.copy(count = nextCount)
            }.ifEmpty { offlineFallback.recommendedSlots }

            RebalanceSuggestion(
                targetDifficulty = targetDifficulty,
                adjustedSummary = parsed.summary.ifBlank { offlineFallback.adjustedSummary },
                recommendedSlots = updatedSlots,
                tacticalNote = parsed.tacticalNote.ifBlank { offlineFallback.tacticalNote },
                isLiveAi = true,
            )
        }.getOrElse { offlineFallback }
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else "{}"
    }
}
