package com.northfield.loreturn.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.loreturn.R
import com.northfield.loreturn.ui.components.PaywallSheet
import com.northfield.loreturn.ui.components.QuickCombatRollerDialog
import com.northfield.loreturn.ui.screens.BalancerDeckScreen
import com.northfield.loreturn.ui.screens.CodexDeckScreen
import com.northfield.loreturn.ui.screens.CombatDeckScreen
import com.northfield.loreturn.ui.screens.DossierDeckScreen
import com.northfield.loreturn.ui.theme.LoreTurnTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LoreTurnApp(viewModel: LoreTurnViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage, state.entitlement.statusMessage) {
        val msg = state.snackbarMessage ?: state.entitlement.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LoreTurnTheme(
        darkTheme = state.preferences.darkMode,
        dynamicColor = state.preferences.useDynamicColor,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            val isExpandedDualPane = maxWidth >= 720.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_brand_header),
                                style = MaterialTheme.typography.headlineMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = state.activeCampaign.name,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AssistChip(
                                onClick = { viewModel.setShowPaywall(true) },
                                label = {
                                    Text(
                                        stringResource(
                                            if (state.entitlement.isPro) R.string.badge_pro else R.string.badge_free,
                                        ),
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_pro_badge"),
                            )
                            IconButton(
                                onClick = { viewModel.setShowQuickRoller(true) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_quick_roller"),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Casino,
                                    contentDescription = stringResource(R.string.cd_quick_roller),
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!isExpandedDualPane) {
                        NavigationBar(modifier = Modifier.navigationBarsPadding()) {
                            DeckNavItemData.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = state.selectedTab == tab.tab,
                                    onClick = { viewModel.selectTab(tab.tab) },
                                    icon = { Icon(tab.icon, contentDescription = null) },
                                    label = {
                                        Text(
                                            text = stringResource(tab.labelRes),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                if (isExpandedDualPane) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            DeckNavItemData.entries.forEach { tab ->
                                NavigationRailItem(
                                    selected = state.selectedTab == tab.tab,
                                    onClick = { viewModel.selectTab(tab.tab) },
                                    icon = { Icon(tab.icon, contentDescription = null) },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            CombatDeckScreen(
                                combatState = state.combatState,
                                showNewCombatantSheet = state.showNewCombatantSheet,
                                onRollInitiative = viewModel::rollAllInitiatives,
                                onAdvanceTurn = viewModel::advanceTurn,
                                onSelectCombatant = viewModel::selectActiveCombatant,
                                onAdjustHp = viewModel::adjustCombatantHp,
                                onAddCondition = viewModel::addConditionToCombatant,
                                onIncrementDeathSave = viewModel::incrementDeathSave,
                                onRemoveCombatant = viewModel::removeCombatant,
                                onSetShowNewCombatantSheet = viewModel::setShowNewCombatantSheet,
                                onAddCombatant = viewModel::addCombatant,
                                onShareTurnBanner = viewModel::sharePlayerTurnBanner,
                            )
                        }
                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            ActiveSecondaryDeck(
                                state = state,
                                viewModel = viewModel,
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        when (state.selectedTab) {
                            LoreDeckTab.COMBAT -> CombatDeckScreen(
                                combatState = state.combatState,
                                showNewCombatantSheet = state.showNewCombatantSheet,
                                onRollInitiative = viewModel::rollAllInitiatives,
                                onAdvanceTurn = viewModel::advanceTurn,
                                onSelectCombatant = viewModel::selectActiveCombatant,
                                onAdjustHp = viewModel::adjustCombatantHp,
                                onAddCondition = viewModel::addConditionToCombatant,
                                onIncrementDeathSave = viewModel::incrementDeathSave,
                                onRemoveCombatant = viewModel::removeCombatant,
                                onSetShowNewCombatantSheet = viewModel::setShowNewCombatantSheet,
                                onAddCombatant = viewModel::addCombatant,
                                onShareTurnBanner = viewModel::sharePlayerTurnBanner,
                            )
                            else -> ActiveSecondaryDeck(state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }

        if (state.showQuickRoller) {
            QuickCombatRollerDialog(onDismiss = { viewModel.setShowQuickRoller(false) })
        }

        if (state.showPaywall) {
            PaywallSheet(
                entitlement = state.entitlement,
                onDismiss = { viewModel.setShowPaywall(false) },
                onSelectOffer = viewModel::launchBillingPurchase,
                onRestorePurchases = viewModel::restorePurchases,
                onToggleProPreview = viewModel::setProPreviewEnabled,
            )
        }
    }
}

@Composable
private fun ActiveSecondaryDeck(
    state: LoreTurnUiState,
    viewModel: LoreTurnViewModel,
) {
    when (state.selectedTab) {
        LoreDeckTab.BALANCER -> BalancerDeckScreen(
            campaign = state.activeCampaign,
            encounterSlots = state.encounterSlots,
            difficultyResult = state.difficultyResult,
            isPro = state.entitlement.isPro,
            isAiBusy = state.isAiBusy,
            lastSuggestion = state.lastRebalanceSuggestion,
            onUpdateParty = viewModel::updatePartyConfig,
            onAddMonster = viewModel::addMonsterFromBestiary,
            onUpdateSlotCount = viewModel::updateSlotCount,
            onLoadWavePreset = viewModel::loadWavePreset,
            onDeployToCombat = viewModel::sendBalancedEncounterToCombat,
            onRequestAiRebalance = viewModel::requestAiEncounterRebalance,
            onApplyRebalance = viewModel::applyRebalanceSuggestion,
        )
        LoreDeckTab.CODEX -> CodexDeckScreen(
            entries = state.codexEntries,
            query = state.codexQuery,
            kindFilter = state.codexKindFilter,
            isPro = state.entitlement.isPro,
            isAiBusy = state.isAiBusy,
            isRecordingAudio = state.isRecordingAudio,
            playingAudioEntryId = state.playingAudioEntryId,
            lastScribeResult = state.lastScribeResult,
            onQueryChange = viewModel::setCodexQuery,
            onKindFilterChange = viewModel::setCodexKindFilter,
            onSaveEntry = viewModel::saveCodexEntry,
            onDeleteEntry = viewModel::deleteCodexEntry,
            onStartRecording = viewModel::startVoiceNoteRecording,
            onStopRecording = viewModel::stopVoiceNoteRecording,
            onTogglePlayback = viewModel::toggleVoiceClipPlayback,
            onRunAiScribe = viewModel::runAiLoreScribe,
            onSaveScribeNpc = viewModel::saveScribeResultAsNpc,
            onDismissScribe = viewModel::dismissScribeResult,
        )
        LoreDeckTab.DOSSIER, LoreDeckTab.COMBAT -> DossierDeckScreen(
            campaigns = state.campaigns,
            activeCampaign = state.activeCampaign,
            preferences = state.preferences,
            entitlement = state.entitlement,
            cloudAccount = state.cloudAccount,
            onSwitchCampaign = viewModel::switchCampaign,
            onCreateCampaign = viewModel::createNewCampaign,
            onExportMarkdown = viewModel::exportMarkdownRecap,
            onExportCsv = viewModel::exportCombatCsv,
            onExportPdf = viewModel::exportProPdfDossier,
            onOpenPaywall = { viewModel.setShowPaywall(true) },
            onToggleProPreview = viewModel::setProPreviewEnabled,
            onSignInGoogle = viewModel::signInWithGoogle,
            onSignOut = viewModel::signOut,
            onSyncCloudNow = viewModel::syncCloudNow,
            onToggleDarkMode = viewModel::setDarkMode,
            onToggleDynamicColor = viewModel::setDynamicColor,
            onTogglePlayerSafeShare = viewModel::setPlayerSafeShare,
        )
    }
}

private enum class DeckNavItemData(
    val tab: LoreDeckTab,
    val labelRes: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String,
) {
    COMBAT(LoreDeckTab.COMBAT, R.string.nav_combat, Icons.Default.Shield, "tab_combat"),
    BALANCER(LoreDeckTab.BALANCER, R.string.nav_balancer, Icons.Default.Balance, "tab_balancer"),
    CODEX(LoreDeckTab.CODEX, R.string.nav_codex, Icons.Default.Book, "tab_codex"),
    DOSSIER(LoreDeckTab.DOSSIER, R.string.nav_dossier, Icons.Default.FolderShared, "tab_dossier"),
}
