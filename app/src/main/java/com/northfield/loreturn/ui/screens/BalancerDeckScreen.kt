package com.northfield.loreturn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.loreturn.R
import com.northfield.loreturn.domain.engine.EncounterBalancer
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.domain.model.DifficultyTier
import com.northfield.loreturn.domain.model.EncounterDifficultyResult
import com.northfield.loreturn.domain.model.EncounterMonsterSlot
import com.northfield.loreturn.domain.model.MonsterTemplate
import com.northfield.loreturn.domain.model.RebalanceSuggestion
import com.northfield.loreturn.domain.model.WavePreset
import com.northfield.loreturn.ui.components.EncounterDifficultyGaugeCanvas
import com.northfield.loreturn.ui.theme.TabularNumTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BalancerDeckScreen(
    campaign: Campaign,
    encounterSlots: List<EncounterMonsterSlot>,
    difficultyResult: EncounterDifficultyResult,
    isPro: Boolean,
    isAiBusy: Boolean,
    lastSuggestion: RebalanceSuggestion?,
    onUpdateParty: (Int, Int) -> Unit,
    onAddMonster: (MonsterTemplate) -> Unit,
    onUpdateSlotCount: (EncounterMonsterSlot, Int) -> Unit,
    onLoadWavePreset: (WavePreset) -> Unit,
    onDeployToCombat: () -> Unit,
    onRequestAiRebalance: (DifficultyTier) -> Unit,
    onApplyRebalance: (RebalanceSuggestion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val presets = EncounterBalancer.wavePresets(campaign.id)
    var targetDifficulty by rememberSaveable { mutableStateOf(DifficultyTier.HARD) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("list_balancer"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.balancer_title),
                        style = MaterialTheme.typography.titleLarge,
                    )

                    // Party Size & Level steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.party_size_label, campaign.partySize),
                                style = TabularNumTextStyle.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.testTag("txt_party_size"),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateParty(campaign.partySize - 1, campaign.partyLevel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_party_size_minus"),
                                ) {
                                    Text("-")
                                }
                                OutlinedButton(
                                    onClick = { onUpdateParty(campaign.partySize + 1, campaign.partyLevel) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_party_size_plus"),
                                ) {
                                    Text("+")
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.party_level_label, campaign.partyLevel),
                                style = TabularNumTextStyle.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.testTag("txt_party_level"),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateParty(campaign.partySize, campaign.partyLevel - 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_party_level_minus"),
                                ) {
                                    Text("-")
                                }
                                OutlinedButton(
                                    onClick = { onUpdateParty(campaign.partySize, campaign.partyLevel + 1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_party_level_plus"),
                                ) {
                                    Text("+")
                                }
                            }
                        }
                    }

                    EncounterDifficultyGaugeCanvas(result = difficultyResult)

                    Text(
                        text = stringResource(
                            R.string.balancer_daily_budget,
                            difficultyResult.dailyBudgetPercent,
                            difficultyResult.dailyBudgetXp,
                        ),
                        style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
            }
        }

        // Pro Gemini 2.5 Flash Encounter Rebalancer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(
                            if (isPro) R.string.ai_rebalance_title_pro else R.string.ai_rebalance_title_locked,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            DifficultyTier.EASY,
                            DifficultyTier.MEDIUM,
                            DifficultyTier.HARD,
                            DifficultyTier.DEADLY,
                        ).forEach { tier ->
                            FilterChip(
                                selected = targetDifficulty == tier,
                                onClick = { targetDifficulty = tier },
                                label = { Text(tier.name) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }
                    Button(
                        onClick = { onRequestAiRebalance(targetDifficulty) },
                        enabled = !isAiBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_ai_rebalance"),
                    ) {
                        if (isAiBusy) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                            Text(stringResource(R.string.btn_ai_rebalance))
                        }
                    }
                    lastSuggestion?.let { suggestion ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = suggestion.adjustedSummary,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = suggestion.tacticalNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Button(
                                    onClick = { onApplyRebalance(suggestion) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_apply_rebalance"),
                                ) {
                                    Text(stringResource(R.string.btn_apply_rebalance))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Encounter Roster
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_active_roster, difficultyResult.totalMonsterCount),
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = onDeployToCombat,
                    enabled = encounterSlots.isNotEmpty(),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_deploy_to_combat"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.btn_send_to_combat))
                }
            }
        }

        itemsIndexed(encounterSlots, key = { _, slot -> slot.id }) { idx, slot ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${slot.count}x ${slot.monsterName}",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(
                                R.string.monster_slot_meta,
                                slot.challengeRating,
                                slot.xpPerMonster,
                                slot.armorClass,
                                slot.maxHp,
                            ),
                            style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onUpdateSlotCount(slot, -1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_slot_minus_$idx"),
                        ) {
                            Text("-")
                        }
                        OutlinedButton(
                            onClick = { onUpdateSlotCount(slot, 1) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_slot_plus_$idx"),
                        ) {
                            Text("+")
                        }
                    }
                }
            }
        }

        // Wave Presets
        item {
            Text(
                text = stringResource(R.string.section_wave_presets),
                style = MaterialTheme.typography.titleLarge,
            )
            FlowRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                presets.forEach { preset ->
                    OutlinedButton(
                        onClick = { onLoadWavePreset(preset) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_preset_${preset.id}"),
                    ) {
                        Text("${preset.title} · ${preset.environment}")
                    }
                }
            }
        }

        // SRD Bestiary Quick Add
        item {
            Text(
                text = stringResource(R.string.section_srd_bestiary),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        items(EncounterBalancer.srdBestiary, key = { it.id }) { monster ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = monster.name,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = stringResource(
                                R.string.bestiary_meta,
                                monster.challengeRating,
                                monster.xpValue,
                                monster.roleHint,
                            ),
                            style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        )
                    }
                    OutlinedButton(
                        onClick = { onAddMonster(monster) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_monster_${monster.id}"),
                    ) {
                        Text(stringResource(R.string.btn_add_short))
                    }
                }
            }
        }
    }
}
