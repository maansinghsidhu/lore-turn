package com.northfield.loreturn.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.loreturn.LoreTurnApplication
import com.northfield.loreturn.R
import com.northfield.loreturn.data.billing.EntitlementState
import com.northfield.loreturn.data.local.LorePreferences
import com.northfield.loreturn.data.local.LoreSeedData
import com.northfield.loreturn.data.local.PlayerTurnBannerExporter
import com.northfield.loreturn.data.local.toEntity
import com.northfield.loreturn.data.remote.CloudAccountState
import com.northfield.loreturn.domain.engine.CodexEngine
import com.northfield.loreturn.domain.engine.EncounterBalancer
import com.northfield.loreturn.domain.engine.InitiativeEngine
import com.northfield.loreturn.domain.engine.LoreExportEngine
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.CombatLogEvent
import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.MonsterTemplate
import com.northfield.loreturn.domain.model.NpcEntry
import com.northfield.loreturn.domain.model.RebalanceSuggestion
import com.northfield.loreturn.domain.model.ScribeResult
import com.northfield.loreturn.domain.model.WavePreset
import com.northfield.loreturn.widget.LoreTurnTableWidget
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoreDeckTab {
    COMBAT,
    BALANCER,
    CODEX,
    DOSSIER,
}

data class LoreTurnUiState(
    val selectedTab: LoreDeckTab = LoreDeckTab.COMBAT,
    val campaigns: List<Campaign> = emptyList(),
    val activeCampaign: Campaign = LoreSeedData.defaultCampaign(0L),
    val combatState: CombatState = CombatState(
        encounterTitle = "Ashen Keep Reliquary",
        round = 1,
        activeCombatantId = null,
        combatants = emptyList(),
    ),
    val encounterSlots: List<EncounterMonsterSlot> = emptyList(),
    val difficultyResult: EncounterDifficultyResult = EncounterBalancer.evaluateEncounter(4, 5, emptyList()),
    val codexEntries: List<NpcEntry> = emptyList(),
    val codexQuery: String = "",
    val codexKindFilter: CodexKind? = null,
    val combatLogs: List<CombatLogEvent> = emptyList(),
    val preferences: LorePreferences = LorePreferences(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudAccount: CloudAccountState = CloudAccountState(),
    val lastScribeResult: ScribeResult? = null,
    val lastRebalanceSuggestion: RebalanceSuggestion? = null,
    val isAiBusy: Boolean = false,
    val isRecordingAudio: Boolean = false,
    val playingAudioEntryId: String? = null,
    val showQuickRoller: Boolean = false,
    val showPaywall: Boolean = false,
    val showNewCombatantSheet: Boolean = false,
    val snackbarMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class LoreTurnViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {

    private val app = application as LoreTurnApplication
    private val dao = app.database.loreDao()
    private val prefsRepo = app.preferencesRepository
    private val billingManager = app.billingManager
    private val aiScribeRepo = app.aiScribeRepository
    private val cloudSyncRepo = app.cloudSyncRepository
    private val voiceRecorder = app.voiceNoteRecorder

    private val selectedTabState = MutableStateFlow(
        runCatching {
            LoreDeckTab.valueOf(savedStateHandle.get<String>("selected_tab") ?: LoreDeckTab.COMBAT.name)
        }.getOrDefault(LoreDeckTab.COMBAT),
    )
    private val codexQueryState = MutableStateFlow(savedStateHandle.get<String>("codex_query") ?: "")
    private val codexKindState = MutableStateFlow<CodexKind?>(null)
    private val transientState = MutableStateFlow(TransientUiFlags())

    private data class TransientUiFlags(
        val lastScribeResult: ScribeResult? = null,
        val lastRebalanceSuggestion: RebalanceSuggestion? = null,
        val isAiBusy: Boolean = false,
        val isRecordingAudio: Boolean = false,
        val playingAudioEntryId: String? = null,
        val showQuickRoller: Boolean = false,
        val showPaywall: Boolean = false,
        val showNewCombatantSheet: Boolean = false,
        val snackbarMessage: String? = null,
    )

    private val activeCampaignIdFlow = prefsRepo.preferencesFlow
        .flatMapLatest { prefs ->
            combine(
                dao.observeCampaigns(),
                dao.observeCombatants(prefs.activeCampaignId),
                dao.observeEncounterSlots(prefs.activeCampaignId),
                dao.observeCodexEntries(prefs.activeCampaignId),
                dao.observeCombatLogs(prefs.activeCampaignId),
            ) { campaigns, combatants, slots, codex, logs ->
                DatabaseBundle(
                    prefs = prefs,
                    campaigns = campaigns.map { it.toDomain() },
                    combatants = combatants.map { it.toDomain() },
                    slots = slots.map { it.toDomain() },
                    codex = codex.map { it.toDomain() },
                    logs = logs.map { it.toDomain() },
                )
            }
        }

    private data class DatabaseBundle(
        val prefs: LorePreferences,
        val campaigns: List<Campaign>,
        val combatants: List<Combatant>,
        val slots: List<EncounterMonsterSlot>,
        val codex: List<NpcEntry>,
        val logs: List<CombatLogEvent>,
    )

    private val filtersFlow = combine(
        selectedTabState,
        codexQueryState,
        codexKindState,
        transientState,
    ) { tab, query, kind, flags ->
        FilterBundle(tab, query, kind, flags)
    }

    private data class FilterBundle(
        val tab: LoreDeckTab,
        val query: String,
        val kind: CodexKind?,
        val flags: TransientUiFlags,
    )

    val uiState: StateFlow<LoreTurnUiState> = combine(
        activeCampaignIdFlow,
        filtersFlow,
        billingManager.state,
        cloudSyncRepo.accountState,
    ) { db, filters, entitlement, cloud ->
        val activeCampaign = db.campaigns.firstOrNull { it.id == db.prefs.activeCampaignId }
            ?: db.campaigns.firstOrNull()
            ?: LoreSeedData.defaultCampaign(System.currentTimeMillis())

        val sortedCombatants = InitiativeEngine.sortTurnOrder(db.combatants)
        val activeId = db.prefs.activeCombatantId?.takeIf { id -> sortedCombatants.any { it.id == id } }
            ?: sortedCombatants.firstOrNull()?.id
        val combatState = CombatState(
            encounterTitle = db.prefs.encounterTitle,
            round = db.prefs.currentRound.coerceAtLeast(1),
            activeCombatantId = activeId,
            combatants = sortedCombatants,
            recentLog = db.logs.take(8).map { "R${it.roundNumber}: ${it.summary}" },
        )

        val difficulty = EncounterBalancer.evaluateEncounter(
            partySize = activeCampaign.partySize,
            partyLevel = activeCampaign.partyLevel,
            slots = db.slots,
        )

        val filteredCodex = CodexEngine.filterEntries(
            entries = db.codex,
            query = filters.query,
            kindFilter = filters.kind,
        )

        LoreTurnUiState(
            selectedTab = filters.tab,
            campaigns = db.campaigns,
            activeCampaign = activeCampaign,
            combatState = combatState,
            encounterSlots = db.slots,
            difficultyResult = difficulty,
            codexEntries = filteredCodex,
            codexQuery = filters.query,
            codexKindFilter = filters.kind,
            combatLogs = db.logs,
            preferences = db.prefs,
            entitlement = entitlement,
            cloudAccount = cloud,
            lastScribeResult = filters.flags.lastScribeResult,
            lastRebalanceSuggestion = filters.flags.lastRebalanceSuggestion,
            isAiBusy = filters.flags.isAiBusy,
            isRecordingAudio = filters.flags.isRecordingAudio,
            playingAudioEntryId = filters.flags.playingAudioEntryId,
            showQuickRoller = filters.flags.showQuickRoller,
            showPaywall = filters.flags.showPaywall,
            showNewCombatantSheet = filters.flags.showNewCombatantSheet,
            snackbarMessage = filters.flags.snackbarMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LoreTurnUiState(),
    )

    init {
        seedInitialDataIfNeeded()
    }

    private fun seedInitialDataIfNeeded() {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.campaignCount() == 0) {
                val now = System.currentTimeMillis()
                val camp = LoreSeedData.defaultCampaign(now)
                dao.upsertCampaign(camp.toEntity())
                dao.upsertCombatants(LoreSeedData.defaultCombatants(camp.id).map { it.toEntity() })
                dao.upsertEncounterSlots(LoreSeedData.defaultEncounterSlots(camp.id).map { it.toEntity() })
                dao.upsertCodexEntries(LoreSeedData.defaultCodexEntries(now, camp.id).map { it.toEntity() })
                dao.upsertCombatLogs(LoreSeedData.defaultLogs(now, camp.id).map { it.toEntity() })
                prefsRepo.updateCombatSession(
                    campaignId = camp.id,
                    encounterTitle = "Ashen Keep Reliquary",
                    round = 2,
                    activeCombatantId = "pc_lyra",
                )
            }
        }
    }

    fun selectTab(tab: LoreDeckTab) {
        savedStateHandle["selected_tab"] = tab.name
        selectedTabState.value = tab
    }

    fun handleShortcutAction(action: String?) {
        when (action) {
            "com.northfield.loreturn.ACTION_QUICK_ROLL" -> setShowQuickRoller(true)
            "com.northfield.loreturn.ACTION_NEW_ENCOUNTER" -> selectTab(LoreDeckTab.BALANCER)
        }
    }

    fun setShowQuickRoller(show: Boolean) {
        transientState.update { it.copy(showQuickRoller = show) }
    }

    fun setShowPaywall(show: Boolean) {
        transientState.update { it.copy(showPaywall = show) }
    }

    fun setShowNewCombatantSheet(show: Boolean) {
        transientState.update { it.copy(showNewCombatantSheet = show) }
    }

    fun clearSnackbar() {
        transientState.update { it.copy(snackbarMessage = null) }
        billingManager.clearStatusMessage()
    }

    fun showMessage(msg: String) {
        transientState.update { it.copy(snackbarMessage = msg) }
    }

    fun rollAllInitiatives() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val rolled = InitiativeEngine.rollAllInitiatives(current.combatState)
            dao.upsertCombatants(rolled.combatants.map { it.toEntity() })
            prefsRepo.updateCombatSession(
                campaignId = current.activeCampaign.id,
                encounterTitle = rolled.encounterTitle,
                round = rolled.round,
                activeCombatantId = rolled.activeCombatantId,
            )
            logCombatEvent(
                campaignId = current.activeCampaign.id,
                round = 1,
                actorName = "DM Screen",
                summary = "Initiative rolled for ${rolled.combatants.size} combatants",
                delta = 0,
            )
            updateHomeWidget()
        }
    }

    fun advanceTurn() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val next = InitiativeEngine.advanceTurn(current.combatState)
            dao.upsertCombatants(next.combatants.map { it.toEntity() })
            prefsRepo.updateCombatSession(
                campaignId = current.activeCampaign.id,
                encounterTitle = next.encounterTitle,
                round = next.round,
                activeCombatantId = next.activeCombatantId,
            )
            val actor = next.combatants.firstOrNull { it.id == next.activeCombatantId }
            if (actor != null) {
                logCombatEvent(
                    campaignId = current.activeCampaign.id,
                    round = next.round,
                    actorName = actor.name,
                    summary = "${actor.name} started turn (R${next.round})",
                    delta = 0,
                )
            }
            updateHomeWidget()
        }
    }

    fun selectActiveCombatant(combatantId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            prefsRepo.updateCombatSession(
                campaignId = current.activeCampaign.id,
                encounterTitle = current.combatState.encounterTitle,
                round = current.combatState.round,
                activeCombatantId = combatantId,
            )
            updateHomeWidget()
        }
    }

    fun adjustCombatantHp(combatantId: String, delta: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val next = InitiativeEngine.applyHpDelta(current.combatState, combatantId, delta)
            val updatedTarget = next.combatants.firstOrNull { it.id == combatantId } ?: return@launch
            dao.upsertCombatant(updatedTarget.toEntity())

            val camp = current.activeCampaign
            val updatedCampaign = camp.copy(
                totalDamageDealt = camp.totalDamageDealt + if (delta < 0) -delta else 0,
                totalHealingDone = camp.totalHealingDone + if (delta > 0) delta else 0,
                playerDowns = camp.playerDowns + if (updatedTarget.isPlayer && updatedTarget.currentHp == 0) 1 else 0,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertCampaign(updatedCampaign.toEntity())

            val summaryText = if (delta < 0) {
                "${updatedTarget.name} took ${-delta} dmg (${updatedTarget.currentHp}/${updatedTarget.maxHp} HP)"
            } else {
                "${updatedTarget.name} healed +$delta (${updatedTarget.currentHp}/${updatedTarget.maxHp} HP)"
            }
            logCombatEvent(camp.id, current.combatState.round, updatedTarget.name, summaryText, delta)

            next.pendingConcentrationPrompt?.let { conc ->
                showMessage(
                    app.getString(
                        R.string.msg_concentration_check,
                        conc.combatantName,
                        conc.spellName,
                        conc.dc,
                    ),
                )
            }
            updateHomeWidget()
        }
    }

    fun addConditionToCombatant(combatantId: String, conditionName: String, rounds: Int, isConcentration: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val target = uiState.value.combatState.combatants.firstOrNull { it.id == combatantId } ?: return@launch
            val updated = InitiativeEngine.addCondition(target, conditionName, rounds, isConcentration)
            dao.upsertCombatant(updated.toEntity())
        }
    }

    fun incrementDeathSave(combatantId: String, success: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val target = uiState.value.combatState.combatants.firstOrNull { it.id == combatantId } ?: return@launch
            val updated = if (success) {
                target.copy(deathSaveSuccesses = (target.deathSaveSuccesses + 1).coerceAtMost(3))
            } else {
                target.copy(deathSaveFailures = (target.deathSaveFailures + 1).coerceAtMost(3))
            }
            dao.upsertCombatant(updated.toEntity())
        }
    }

    fun addCombatant(
        name: String,
        role: CombatantRole,
        dexMod: Int,
        maxHp: Int,
        armorClass: Int,
        manualInit: Int?,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val campId = uiState.value.activeCampaign.id
            val rolledInit = manualInit ?: InitiativeEngine.rollInitiativeTotal(dexMod)
            val entity = Combatant(
                id = "comb_${UUID.randomUUID().toString().take(8)}",
                campaignId = campId,
                name = cleanName,
                role = role,
                initiativeTotal = rolledInit,
                dexModifier = dexMod.coerceIn(-5, 10),
                maxHp = maxHp.coerceIn(1, 999),
                currentHp = maxHp.coerceIn(1, 999),
                armorClass = armorClass.coerceIn(5, 30),
            ).toEntity()
            dao.upsertCombatant(entity)
            setShowNewCombatantSheet(false)
            showMessage(app.getString(R.string.msg_added_combatant, cleanName, rolledInit))
            updateHomeWidget()
        }
    }

    fun removeCombatant(combatantId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCombatant(combatantId)
            updateHomeWidget()
        }
    }

    fun updatePartyConfig(partySize: Int, partyLevel: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val camp = uiState.value.activeCampaign
            dao.upsertCampaign(
                camp.copy(
                    partySize = partySize.coerceIn(1, 12),
                    partyLevel = partyLevel.coerceIn(1, 20),
                    updatedAtEpochMs = System.currentTimeMillis(),
                ).toEntity(),
            )
        }
    }

    fun addMonsterFromBestiary(template: MonsterTemplate) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val campId = current.activeCampaign.id
            val existing = current.encounterSlots.firstOrNull {
                it.monsterName.equals(template.name, ignoreCase = true)
            }
            val updated = existing?.copy(count = (existing.count + 1).coerceAtMost(20))
                ?: EncounterMonsterSlot(
                    id = "slot_${template.id}_${campId.take(6)}",
                    campaignId = campId,
                    monsterName = template.name,
                    challengeRating = template.challengeRating,
                    xpPerMonster = template.xpValue,
                    count = 1,
                    maxHp = template.defaultMaxHp,
                    armorClass = template.armorClass,
                    dexModifier = template.dexModifier,
                )
            dao.upsertEncounterSlot(updated.toEntity())
        }
    }

    fun updateSlotCount(slot: EncounterMonsterSlot, delta: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val next = slot.count + delta
            if (next <= 0) {
                dao.deleteEncounterSlot(slot.id)
            } else {
                dao.upsertEncounterSlot(slot.copy(count = next.coerceAtMost(20)).toEntity())
            }
        }
    }

    fun loadWavePreset(preset: WavePreset) {
        viewModelScope.launch(Dispatchers.IO) {
            val campId = uiState.value.activeCampaign.id
            dao.clearEncounterSlots(campId)
            dao.upsertEncounterSlots(
                preset.slots.mapIndexed { idx, s ->
                    s.copy(id = "slot_${preset.id}_$idx", campaignId = campId).toEntity()
                },
            )
            prefsRepo.updateCombatSession(
                campaignId = campId,
                encounterTitle = preset.title,
                round = uiState.value.combatState.round,
                activeCombatantId = uiState.value.combatState.activeCombatantId,
            )
            showMessage(app.getString(R.string.msg_loaded_preset, preset.title))
        }
    }

    fun sendBalancedEncounterToCombat() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val campId = current.activeCampaign.id
            if (current.encounterSlots.isEmpty()) return@launch
            dao.clearMonstersForCampaign(campId)
            val spawned = mutableListOf<Combatant>()
            current.encounterSlots.forEach { slot ->
                repeat(slot.count) { idx ->
                    val label = if (slot.count > 1) "${slot.monsterName} #${idx + 1}" else slot.monsterName
                    val init = InitiativeEngine.rollInitiativeTotal(slot.dexModifier)
                    spawned.add(
                        Combatant(
                            id = "mon_${slot.id}_${idx}_${UUID.randomUUID().toString().take(4)}",
                            campaignId = campId,
                            name = label,
                            role = if (slot.xpPerMonster >= 1800) CombatantRole.BOSS else CombatantRole.MONSTER,
                            initiativeTotal = init,
                            dexModifier = slot.dexModifier,
                            maxHp = slot.maxHp,
                            currentHp = slot.maxHp,
                            armorClass = slot.armorClass,
                            notes = "CR ${slot.challengeRating} · ${slot.xpPerMonster} XP",
                        ),
                    )
                }
            }
            dao.upsertCombatants(spawned.map { it.toEntity() })
            val allAfter = InitiativeEngine.sortTurnOrder(
                current.combatState.combatants.filter { it.isPlayer } + spawned,
            )
            prefsRepo.updateCombatSession(
                campaignId = campId,
                encounterTitle = current.combatState.encounterTitle,
                round = 1,
                activeCombatantId = allAfter.firstOrNull()?.id,
            )
            selectTab(LoreDeckTab.COMBAT)
            showMessage(app.getString(R.string.msg_deployed_monsters, spawned.size))
            updateHomeWidget()
        }
    }

    fun requestAiEncounterRebalance(targetDifficulty: DifficultyTier) {
        if (!uiState.value.entitlement.isPro) {
            setShowPaywall(true)
            return
        }
        viewModelScope.launch {
            transientState.update { it.copy(isAiBusy = true) }
            val current = uiState.value
            val suggestion = aiScribeRepo.rebalanceEncounter(
                partySize = current.activeCampaign.partySize,
                partyLevel = current.activeCampaign.partyLevel,
                slots = current.encounterSlots,
                targetDifficulty = targetDifficulty,
            )
            transientState.update {
                it.copy(
                    isAiBusy = false,
                    lastRebalanceSuggestion = suggestion,
                )
            }
        }
    }

    fun applyRebalanceSuggestion(suggestion: RebalanceSuggestion) {
        viewModelScope.launch(Dispatchers.IO) {
            val campId = uiState.value.activeCampaign.id
            dao.clearEncounterSlots(campId)
            dao.upsertEncounterSlots(
                suggestion.recommendedSlots.map { it.copy(campaignId = campId).toEntity() },
            )
            transientState.update {
                it.copy(
                    lastRebalanceSuggestion = null,
                    snackbarMessage = app.getString(R.string.msg_applied_rebalance),
                )
            }
        }
    }

    fun setCodexQuery(query: String) {
        savedStateHandle["codex_query"] = query
        codexQueryState.value = query
    }

    fun setCodexKindFilter(kind: CodexKind?) {
        codexKindState.value = kind
    }

    fun saveCodexEntry(
        name: String,
        kind: CodexKind,
        region: String,
        faction: String,
        disposition: Disposition,
        questHook: String,
        secretNote: String,
        voiceTranscript: String,
        audioPath: String? = null,
        audioDurationSec: Int = 0,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val campId = uiState.value.activeCampaign.id
            val entry = NpcEntry(
                id = "codex_${UUID.randomUUID().toString().take(8)}",
                campaignId = campId,
                name = cleanName,
                kind = kind,
                titleOrRegion = region.ifBlank { "Borderlands" },
                faction = faction.ifBlank { "Independent" },
                disposition = disposition,
                questHook = questHook.ifBlank { "Open investigation lead" },
                secretDmNote = secretNote,
                voiceTranscript = voiceTranscript,
                audioFilePath = audioPath,
                audioDurationSec = audioDurationSec,
                updatedAtEpochMs = System.currentTimeMillis(),
            )
            dao.upsertCodexEntry(entry.toEntity())
            showMessage(app.getString(R.string.msg_codex_saved, cleanName))
        }
    }

    fun deleteCodexEntry(entryId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteCodexEntry(entryId)
        }
    }

    fun startVoiceNoteRecording(entryId: String) {
        val result = voiceRecorder.startRecording(entryId)
        if (result.isSuccess) {
            transientState.update { it.copy(isRecordingAudio = true) }
        } else {
            showMessage(app.getString(R.string.msg_mic_unavailable))
        }
    }

    fun stopVoiceNoteRecording(targetEntry: NpcEntry?) {
        val (path, sec) = voiceRecorder.stopRecording()
        transientState.update { it.copy(isRecordingAudio = false) }
        if (path != null && targetEntry != null) {
            viewModelScope.launch(Dispatchers.IO) {
                dao.upsertCodexEntry(
                    targetEntry.copy(
                        audioFilePath = path,
                        audioDurationSec = sec,
                        updatedAtEpochMs = System.currentTimeMillis(),
                    ).toEntity(),
                )
                showMessage(app.getString(R.string.msg_voice_clip_attached, sec))
            }
        }
    }

    fun toggleVoiceClipPlayback(entry: NpcEntry) {
        val path = entry.audioFilePath ?: return
        if (uiState.value.playingAudioEntryId == entry.id) {
            voiceRecorder.stopPlayback()
            transientState.update { it.copy(playingAudioEntryId = null) }
        } else {
            val res = voiceRecorder.playClip(path) {
                transientState.update { it.copy(playingAudioEntryId = null) }
            }
            if (res.isSuccess) {
                transientState.update { it.copy(playingAudioEntryId = entry.id) }
            } else {
                showMessage(app.getString(R.string.msg_voice_clip_missing))
            }
        }
    }

    fun runAiLoreScribe(npcNameHint: String, transcriptText: String, audioPath: String?) {
        if (!uiState.value.entitlement.isPro) {
            setShowPaywall(true)
            return
        }
        viewModelScope.launch {
            transientState.update { it.copy(isAiBusy = true) }
            val result = aiScribeRepo.scribeVoiceNoteToLore(
                npcNameHint = npcNameHint,
                transcriptText = transcriptText,
                audioFilePath = audioPath,
            )
            transientState.update {
                it.copy(
                    isAiBusy = false,
                    lastScribeResult = result,
                )
            }
        }
    }

    fun saveScribeResultAsNpc(scribe: ScribeResult) {
        saveCodexEntry(
            name = scribe.suggestedName,
            kind = CodexKind.NPC,
            region = "Session Voice Scribe",
            faction = scribe.faction,
            disposition = scribe.disposition,
            questHook = scribe.questHook,
            secretNote = scribe.secretNote,
            voiceTranscript = scribe.cleanedSummary,
        )
        transientState.update { it.copy(lastScribeResult = null) }
    }

    fun dismissScribeResult() {
        transientState.update { it.copy(lastScribeResult = null) }
    }

    fun createNewCampaign(name: String, setting: String, partySize: Int, partyLevel: Int) {
        if (!uiState.value.entitlement.isPro && uiState.value.campaigns.isNotEmpty()) {
            setShowPaywall(true)
            return
        }
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val camp = Campaign(
                id = "camp_${UUID.randomUUID().toString().take(8)}",
                name = cleanName,
                settingTag = setting.ifBlank { "5e Homebrew" },
                partySize = partySize.coerceIn(1, 12),
                partyLevel = partyLevel.coerceIn(1, 20),
                updatedAtEpochMs = now,
            )
            dao.upsertCampaign(camp.toEntity())
            prefsRepo.updateCombatSession(camp.id, cleanName, 1, null)
            showMessage(app.getString(R.string.msg_campaign_created, cleanName))
        }
    }

    fun switchCampaign(campaignId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            prefsRepo.setActiveCampaign(campaignId)
            updateHomeWidget()
        }
    }

    fun sharePlayerTurnBanner(activity: Activity) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val uri = PlayerTurnBannerExporter.generateTurnBannerPngUri(
                context = app,
                encounterTitle = current.combatState.encounterTitle,
                round = current.combatState.round,
                activeCombatantId = current.combatState.activeCombatantId,
                combatants = current.combatState.combatants,
                hideMonsterHp = current.preferences.playerSafeShare,
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "${current.combatState.encounterTitle} — Round ${current.combatState.round}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.runOnUiThread {
                activity.startActivity(
                    Intent.createChooser(shareIntent, app.getString(R.string.share_turn_banner_title)),
                )
            }
        }
    }

    fun exportMarkdownRecap(activity: Activity) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val markdown = LoreExportEngine.exportMarkdownSessionRecap(
                campaign = current.activeCampaign,
                encounterTitle = current.combatState.encounterTitle,
                round = current.combatState.round,
                combatants = current.combatState.combatants,
                difficulty = current.difficultyResult,
                codexEntries = current.codexEntries,
            )
            val uri = PlayerTurnBannerExporter.writeTextExportUri(app, "loreturn_recap.md", markdown)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/markdown"
                putExtra(Intent.EXTRA_TEXT, markdown)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.runOnUiThread {
                activity.startActivity(Intent.createChooser(intent, app.getString(R.string.export_markdown_label)))
            }
        }
    }

    fun exportCombatCsv(activity: Activity) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val csv = LoreExportEngine.exportCombatLogCsv(
                campaign = current.activeCampaign,
                combatants = current.combatState.combatants,
                logs = current.combatLogs,
            )
            val uri = PlayerTurnBannerExporter.writeTextExportUri(app, "loreturn_combat_log.csv", csv)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.runOnUiThread {
                activity.startActivity(Intent.createChooser(intent, app.getString(R.string.export_csv_label)))
            }
        }
    }

    fun exportProPdfDossier(activity: Activity) {
        if (!uiState.value.entitlement.isPro) {
            setShowPaywall(true)
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            val current = uiState.value
            val uri = PlayerTurnBannerExporter.generateSessionDossierPdfUri(
                context = app,
                campaign = current.activeCampaign,
                encounterTitle = current.combatState.encounterTitle,
                round = current.combatState.round,
                difficulty = current.difficultyResult,
                combatants = current.combatState.combatants,
                codexEntries = current.codexEntries,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            activity.runOnUiThread {
                activity.startActivity(Intent.createChooser(intent, app.getString(R.string.export_pdf_label)))
            }
        }
    }

    fun launchBillingPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        billingManager.setProPreviewEnabled(enabled)
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncRepo.signInWithGoogle(activity)
        }
    }

    fun signOut() {
        cloudSyncRepo.signOut()
    }

    fun syncCloudNow() {
        if (!uiState.value.entitlement.isPro) {
            setShowPaywall(true)
            return
        }
        viewModelScope.launch {
            val current = uiState.value
            cloudSyncRepo.syncCampaignNow(
                campaign = current.activeCampaign,
                combatants = current.combatState.combatants,
                encounterSlots = current.encounterSlots,
                codexEntries = current.codexEntries,
            )
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColor(enabled) }
    }

    fun setPlayerSafeShare(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPlayerSafeShare(enabled) }
    }

    private suspend fun logCombatEvent(
        campaignId: String,
        round: Int,
        actorName: String,
        summary: String,
        delta: Int,
    ) {
        dao.upsertCombatLog(
            CombatLogEvent(
                id = "log_${UUID.randomUUID().toString().take(8)}",
                campaignId = campaignId,
                roundNumber = round,
                actorName = actorName,
                summary = summary,
                damageDelta = delta,
                createdAtEpochMs = System.currentTimeMillis(),
            ).toEntity(),
        )
    }

    private suspend fun updateHomeWidget() {
        runCatching {
            LoreTurnTableWidget().updateAll(app)
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceRecorder.releaseAll()
    }
}
