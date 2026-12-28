package com.northfield.loreturn.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.loreturn.R
import com.northfield.loreturn.domain.engine.InitiativeEngine
import com.northfield.loreturn.domain.model.CombatState
import com.northfield.loreturn.domain.model.Combatant
import com.northfield.loreturn.domain.model.CombatantRole
import com.northfield.loreturn.ui.NewCombatantInput
import com.northfield.loreturn.ui.components.InitiativeTurnRailCanvas
import com.northfield.loreturn.ui.components.SwipeHpGesturePill
import com.northfield.loreturn.ui.theme.BurnishedBrassAccent
import com.northfield.loreturn.ui.theme.TabularNumTextStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CombatDeckScreen(
    combatState: CombatState,
    showNewCombatantSheet: Boolean,
    onRollInitiative: () -> Unit,
    onAdvanceTurn: () -> Unit,
    onSelectCombatant: (String) -> Unit,
    onAdjustHp: (String, Int) -> Unit,
    onAddCondition: (String, String, Int, Boolean) -> Unit,
    onIncrementDeathSave: (String, Boolean) -> Unit,
    onRemoveCombatant: (String) -> Unit,
    onSetShowNewCombatantSheet: (Boolean) -> Unit,
    onAddCombatant: (NewCombatantInput) -> Unit,
    onShareTurnBanner: (Activity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    var conditionTarget by remember { mutableStateOf<Combatant?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
    ) {
        // Encounter Controls Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = combatState.encounterTitle,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("txt_encounter_title"),
                        )
                        Text(
                            text = stringResource(
                                R.string.combat_round_and_count,
                                combatState.round,
                                combatState.combatants.size,
                            ),
                            style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.testTag("txt_combat_round"),
                        )
                    }
                    OutlinedButton(
                        onClick = { if (activity != null) onShareTurnBanner(activity) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_turn_banner"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = stringResource(R.string.cd_share_banner),
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                        Text(stringResource(R.string.btn_table_banner))
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onAdvanceTurn,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_next_turn"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                        Text(stringResource(R.string.btn_next_turn))
                    }
                    OutlinedButton(
                        onClick = onRollInitiative,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_roll_initiative"),
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                        Text(stringResource(R.string.btn_roll_all))
                    }
                    OutlinedButton(
                        onClick = { onSetShowNewCombatantSheet(true) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_combatant"),
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                        Text(stringResource(R.string.btn_add_combatant))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (combatState.combatants.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.combat_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.combat_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = { onSetShowNewCombatantSheet(true) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.btn_add_combatant))
                    }
                }
            }
        } else {
            // Edge-Pinned Animated Initiative Turn Rail + Turn Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                InitiativeTurnRailCanvas(
                    combatants = combatState.combatants,
                    activeCombatantId = combatState.activeCombatantId,
                    round = combatState.round,
                    onSelectCombatant = onSelectCombatant,
                    modifier = Modifier.fillMaxHeight(),
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("list_combatants"),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(combatState.combatants, key = { _, item -> item.id }) { idx, combatant ->
                        val isActive = combatant.id == combatState.activeCombatantId
                        CombatantTurnCard(
                            index = idx,
                            combatant = combatant,
                            isActive = isActive,
                            onSelect = { onSelectCombatant(combatant.id) },
                            onAdjustHp = { delta -> onAdjustHp(combatant.id, delta) },
                            onOpenCondition = { conditionTarget = combatant },
                            onIncrementDeathSave = { success -> onIncrementDeathSave(combatant.id, success) },
                            onRemove = { onRemoveCombatant(combatant.id) },
                        )
                    }
                }
            }
        }
    }

    if (showNewCombatantSheet) {
        AddCombatantModalSheet(
            onDismiss = { onSetShowNewCombatantSheet(false) },
            onSave = onAddCombatant,
        )
    }

    conditionTarget?.let { target ->
        AddConditionDialog(
            combatant = target,
            onDismiss = { conditionTarget = null },
            onAddCondition = { name, rounds, isConc ->
                onAddCondition(target.id, name, rounds, isConc)
                conditionTarget = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CombatantTurnCard(
    index: Int,
    combatant: Combatant,
    isActive: Boolean,
    onSelect: () -> Unit,
    onAdjustHp: (Int) -> Unit,
    onOpenCondition: () -> Unit,
    onIncrementDeathSave: (Boolean) -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_combatant_$index"),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = if (isActive) BorderStroke(1.5.dp, BurnishedBrassAccent) else null,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isActive) {
                                stringResource(R.string.badge_active_turn)
                            } else {
                                "#${index + 1}"
                            },
                            style = TabularNumTextStyle.copy(
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                        Text(
                            text = combatant.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.combatant_stat_line,
                            combatant.initiativeTotal,
                            combatant.dexModifier,
                            combatant.armorClass,
                        ),
                        style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_remove_combatant_$index"),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_combatant),
                    )
                }
            }

            // Signature Swipe-to-Damage/Heal HP Gesture Pill
            SwipeHpGesturePill(
                combatant = combatant,
                onHpDelta = onAdjustHp,
                modifier = Modifier.testTag("pill_hp_swipe_$index"),
            )

            // Quick 1-tap deterministic HP buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = { onAdjustHp(-5) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_dmg5_$index"),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text("-5", style = TabularNumTextStyle)
                }
                OutlinedButton(
                    onClick = { onAdjustHp(-1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_dmg1_$index"),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text("-1", style = TabularNumTextStyle)
                }
                OutlinedButton(
                    onClick = { onAdjustHp(1) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_heal1_$index"),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text("+1", style = TabularNumTextStyle)
                }
                OutlinedButton(
                    onClick = { onAdjustHp(5) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_heal5_$index"),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                ) {
                    Text("+5", style = TabularNumTextStyle)
                }
            }

            if (combatant.isDown && combatant.isPlayer) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onIncrementDeathSave(true) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.death_save_pass, combatant.deathSaveSuccesses))
                    }
                    OutlinedButton(
                        onClick = { onIncrementDeathSave(false) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.death_save_fail, combatant.deathSaveFailures))
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (combatant.isConcentrating) {
                    AssistChip(
                        onClick = onOpenCondition,
                        label = {
                            Text(
                                text = stringResource(
                                    R.string.chip_concentrating,
                                    combatant.concentrationSpell.ifBlank { "Spell" },
                                ),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                combatant.conditions.forEach { cond ->
                    AssistChip(
                        onClick = onOpenCondition,
                        label = {
                            Text(
                                text = "${cond.name} (${cond.remainingRounds}r)",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
                AssistChip(
                    onClick = onOpenCondition,
                    label = { Text(stringResource(R.string.btn_add_condition)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_condition_$index"),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddCombatantModalSheet(
    onDismiss: () -> Unit,
    onSave: (NewCombatantInput) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var hpText by rememberSaveable { mutableStateOf("28") }
    var acText by rememberSaveable { mutableStateOf("15") }
    var dexText by rememberSaveable { mutableStateOf("2") }
    var manualInitText by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf(CombatantRole.PLAYER) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_new_combatant_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.field_combatant_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_combatant_name"),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CombatantRole.entries.forEach { entry ->
                    FilterChip(
                        selected = role == entry,
                        onClick = { role = entry },
                        label = { Text(entry.name) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hpText,
                    onValueChange = { hpText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.field_max_hp)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_combatant_hp"),
                )
                OutlinedTextField(
                    value = acText,
                    onValueChange = { acText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.field_ac)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_combatant_ac"),
                )
                OutlinedTextField(
                    value = dexText,
                    onValueChange = { dexText = it },
                    label = { Text(stringResource(R.string.field_dex_mod)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_combatant_dex"),
                )
            }
            OutlinedTextField(
                value = manualInitText,
                onValueChange = { manualInitText = it.filter { ch -> ch.isDigit() || ch == '-' } },
                label = { Text(stringResource(R.string.field_manual_init_optional)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    onSave(
                        NewCombatantInput(
                            name = name,
                            role = role,
                            dexMod = dexText.toIntOrNull() ?: 0,
                            maxHp = hpText.toIntOrNull() ?: 20,
                            armorClass = acText.toIntOrNull() ?: 13,
                            manualInit = manualInitText.toIntOrNull(),
                        ),
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_combatant"),
            ) {
                Text(stringResource(R.string.btn_save_combatant))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AddConditionDialog(
    combatant: Combatant,
    onDismiss: () -> Unit,
    onAddCondition: (String, Int, Boolean) -> Unit,
) {
    var selectedCond by remember { mutableStateOf("Poisoned") }
    var rounds by remember { mutableIntStateOf(3) }
    var isConc by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_condition_title, combatant.name)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    InitiativeEngine.commonConditions.forEach { cond ->
                        FilterChip(
                            selected = selectedCond == cond,
                            onClick = { selectedCond = cond },
                            label = { Text(cond) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_cond_${cond.lowercase()}"),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_duration_rounds, rounds),
                        style = TabularNumTextStyle,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { rounds = (rounds - 1).coerceAtLeast(1) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("-1")
                        }
                        OutlinedButton(
                            onClick = { rounds = (rounds + 1).coerceAtMost(20) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("+1")
                        }
                    }
                }
                FilterChip(
                    selected = isConc,
                    onClick = { isConc = !isConc },
                    label = { Text(stringResource(R.string.label_mark_concentration)) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAddCondition(selectedCond, rounds, isConc) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_condition"),
            ) {
                Text(stringResource(R.string.btn_apply))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        },
    )
}
