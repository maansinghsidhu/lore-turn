package com.northfield.loreturn.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.loreturn.R
import com.northfield.loreturn.ui.theme.TabularNumTextStyle
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun QuickCombatRollerDialog(
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    var dieSides by rememberSaveable { mutableIntStateOf(20) }
    var modifierBonus by rememberSaveable { mutableIntStateOf(2) }
    var lastRaw by rememberSaveable { mutableIntStateOf(16) }
    var rollHistory by remember { mutableStateOf(listOf(18)) }

    val diceOptions = listOf(4, 6, 8, 10, 12, 20, 100)
    val total = lastRaw + modifierBonus

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = {
            Text(
                text = stringResource(R.string.roller_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .semantics { testTagsAsResourceId = true },
            ) {
                Text(
                    text = total.toString(),
                    style = TabularNumTextStyle.copy(
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("txt_quick_roll_total"),
                )
                Text(
                    text = stringResource(R.string.roller_breakdown, dieSides, lastRaw, modifierBonus),
                    style = TabularNumTextStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    diceOptions.forEach { sides ->
                        FilterChip(
                            selected = dieSides == sides,
                            onClick = { dieSides = sides },
                            label = { Text("d$sides", style = TabularNumTextStyle) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { modifierBonus = (modifierBonus - 1).coerceAtLeast(-5) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.mod_minus_one))
                    }
                    OutlinedButton(
                        onClick = { modifierBonus = (modifierBonus + 1).coerceAtMost(15) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.mod_plus_one))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.roller_recent, rollHistory.joinToString(" · ")),
                    style = TabularNumTextStyle.copy(
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    val rolled = Random.nextInt(1, dieSides + 1)
                    lastRaw = rolled
                    rollHistory = (listOf(rolled + modifierBonus) + rollHistory).take(5)
                },
                modifier = Modifier
                    .semantics { testTagsAsResourceId = true }
                    .heightIn(min = 48.dp)
                    .testTag("btn_roll_die_now"),
            ) {
                Text(stringResource(R.string.btn_roll_now, dieSides))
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
