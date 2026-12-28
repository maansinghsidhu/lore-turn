package com.northfield.loreturn.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.loreturn.R
import com.northfield.loreturn.data.billing.EntitlementState
import com.northfield.loreturn.data.local.LorePreferences
import com.northfield.loreturn.data.remote.CloudAccountState
import com.northfield.loreturn.domain.model.Campaign
import com.northfield.loreturn.ui.theme.TabularNumTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DossierDeckScreen(
    campaigns: List<Campaign>,
    activeCampaign: Campaign,
    preferences: LorePreferences,
    entitlement: EntitlementState,
    cloudAccount: CloudAccountState,
    onSwitchCampaign: (String) -> Unit,
    onCreateCampaign: (String, String, Int, Int) -> Unit,
    onExportMarkdown: (Activity) -> Unit,
    onExportCsv: (Activity) -> Unit,
    onExportPdf: (Activity) -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onSignInGoogle: (Activity) -> Unit,
    onSignOut: () -> Unit,
    onSyncCloudNow: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onTogglePlayerSafeShare: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    var newCampaignName by rememberSaveable { mutableStateOf("") }
    var newCampaignSetting by rememberSaveable { mutableStateOf("5e Dark Fantasy") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("list_dossier"),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pro & Billing Card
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
                            if (entitlement.isPro) R.string.dossier_pro_active else R.string.dossier_free_tier,
                        ),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.dossier_tier_summary),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.debug_pro_preview_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = entitlement.proPreviewEnabled,
                            onCheckedChange = onToggleProPreview,
                            modifier = Modifier.testTag("switch_pro_preview_dossier"),
                        )
                    }
                    Button(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_paywall"),
                    ) {
                        Text(stringResource(R.string.btn_manage_pro_plans))
                    }
                }
            }
        }

        // Campaign Selector & Lethality Analytics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(stringResource(R.string.section_campaigns), style = MaterialTheme.typography.titleLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        campaigns.forEach { camp ->
                            FilterChip(
                                selected = camp.id == activeCampaign.id,
                                onClick = { onSwitchCampaign(camp.id) },
                                label = { Text(camp.name) },
                                modifier = Modifier.heightIn(min = 48.dp),
                            )
                        }
                    }

                    Text(
                        text = stringResource(
                            R.string.lethality_stats_line,
                            activeCampaign.totalDamageDealt,
                            activeCampaign.totalHealingDone,
                            activeCampaign.playerDowns,
                        ),
                        style = TabularNumTextStyle.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCampaignName,
                            onValueChange = { newCampaignName = it },
                            label = { Text(stringResource(R.string.field_new_campaign_name)) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_new_campaign_name"),
                        )
                        Button(
                            onClick = {
                                onCreateCampaign(
                                    newCampaignName,
                                    newCampaignSetting,
                                    activeCampaign.partySize,
                                    activeCampaign.partyLevel,
                                )
                                newCampaignName = ""
                            },
                            enabled = newCampaignName.isNotBlank(),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_create_campaign"),
                        ) {
                            Text(stringResource(R.string.btn_add_short))
                        }
                    }
                }
            }
        }

        // Exports Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.section_exports), style = MaterialTheme.typography.titleLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { if (activity != null) onExportMarkdown(activity) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_export_markdown"),
                        ) {
                            Text(stringResource(R.string.export_markdown_label))
                        }
                        OutlinedButton(
                            onClick = { if (activity != null) onExportCsv(activity) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_export_csv"),
                        ) {
                            Text(stringResource(R.string.export_csv_label))
                        }
                        Button(
                            onClick = { if (activity != null) onExportPdf(activity) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_export_pdf"),
                        ) {
                            Text(stringResource(R.string.export_pdf_label))
                        }
                    }
                }
            }
        }

        // Optional Cloud Sync Card (Google Credential Manager + Tenant Auth + Named Firestore)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.section_cloud_sync), style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = cloudAccount.email ?: cloudAccount.statusMessage
                            ?: stringResource(R.string.cloud_sync_offline_default),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!cloudAccount.isSignedIn) {
                            OutlinedButton(
                                onClick = { if (activity != null) onSignInGoogle(activity) },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_google_signin"),
                            ) {
                                Text(stringResource(R.string.btn_google_signin))
                            }
                        } else {
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.btn_sign_out))
                            }
                        }
                        Button(
                            onClick = onSyncCloudNow,
                            enabled = !cloudAccount.isSyncing,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_sync_cloud"),
                        ) {
                            Text(stringResource(R.string.btn_sync_now))
                        }
                    }
                }
            }
        }

        // Table & Theme Settings
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.section_table_settings), style = MaterialTheme.typography.titleLarge)
                    SettingSwitchRow(
                        label = stringResource(R.string.setting_dark_dm_screen),
                        checked = preferences.darkMode,
                        onCheckedChange = onToggleDarkMode,
                        tag = "switch_dark_mode",
                    )
                    SettingSwitchRow(
                        label = stringResource(R.string.setting_dynamic_color),
                        checked = preferences.useDynamicColor,
                        onCheckedChange = onToggleDynamicColor,
                        tag = "switch_dynamic_color",
                    )
                    SettingSwitchRow(
                        label = stringResource(R.string.setting_hide_monster_hp),
                        checked = preferences.playerSafeShare,
                        onCheckedChange = onTogglePlayerSafeShare,
                        tag = "switch_player_safe_share",
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
