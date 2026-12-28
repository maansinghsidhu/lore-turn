package com.northfield.loreturn.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.loreturn.R
import com.northfield.loreturn.domain.model.CodexKind
import com.northfield.loreturn.domain.model.Disposition
import com.northfield.loreturn.domain.model.NpcEntry
import com.northfield.loreturn.domain.model.ScribeResult
import com.northfield.loreturn.ui.NewCodexEntryInput
import com.northfield.loreturn.ui.theme.TabularNumTextStyle

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CodexDeckScreen(
    entries: List<NpcEntry>,
    query: String,
    kindFilter: CodexKind?,
    isPro: Boolean,
    isAiBusy: Boolean,
    isRecordingAudio: Boolean,
    playingAudioEntryId: String?,
    lastScribeResult: ScribeResult?,
    onQueryChange: (String) -> Unit,
    onKindFilterChange: (CodexKind?) -> Unit,
    onSaveEntry: (NewCodexEntryInput) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onStartRecording: (String) -> Unit,
    onStopRecording: (NpcEntry?) -> Unit,
    onTogglePlayback: (NpcEntry) -> Unit,
    onRunAiScribe: (String, String, String?) -> Unit,
    onSaveScribeNpc: (ScribeResult) -> Unit,
    onDismissScribe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var showNewEntrySheet by rememberSaveable { mutableStateOf(false) }
    var showAiScribeSheet by rememberSaveable { mutableStateOf(false) }
    var activeRecordingTarget by remember { mutableStateOf<NpcEntry?>(null) }
    var pendingEntryForPermission by remember { mutableStateOf<NpcEntry?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val target = pendingEntryForPermission
        pendingEntryForPermission = null
        if (granted && target != null) {
            activeRecordingTarget = target
            onStartRecording(target.id)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(stringResource(R.string.codex_search_label)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_codex_search"),
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = kindFilter == null,
                onClick = { onKindFilterChange(null) },
                label = { Text(stringResource(R.string.filter_all)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_filter_all"),
            )
            FilterChip(
                selected = kindFilter == CodexKind.NPC,
                onClick = { onKindFilterChange(CodexKind.NPC) },
                label = { Text(stringResource(R.string.filter_npcs)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_filter_npc"),
            )
            FilterChip(
                selected = kindFilter == CodexKind.LOCATION,
                onClick = { onKindFilterChange(CodexKind.LOCATION) },
                label = { Text(stringResource(R.string.filter_locations)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_filter_location"),
            )
            Button(
                onClick = { showNewEntrySheet = true },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_new_codex_entry"),
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                Text(stringResource(R.string.btn_add_codex))
            }
            OutlinedButton(
                onClick = { showAiScribeSheet = true },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_open_ai_scribe"),
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.padding(horizontal = 2.dp))
                Text(
                    stringResource(
                        if (isPro) R.string.btn_ai_scribe_pro else R.string.btn_ai_scribe_locked,
                    ),
                )
            }
        }

        if (entries.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(stringResource(R.string.codex_empty_title), style = MaterialTheme.typography.titleLarge)
                    Text(stringResource(R.string.codex_empty_body), style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            val codexListState = rememberLazyListState()
            val topEntryId = entries.firstOrNull()?.id
            LaunchedEffect(topEntryId) {
                if (topEntryId != null) {
                    codexListState.scrollToItem(0)
                }
            }

            LazyColumn(
                state = codexListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("list_codex"),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(entries, key = { _, item -> item.id }) { idx, entry ->
                    CodexEntryCard(
                        index = idx,
                        entry = entry,
                        isRecordingThis = isRecordingAudio && activeRecordingTarget?.id == entry.id,
                        isPlayingThis = playingAudioEntryId == entry.id,
                        onRecordToggle = {
                            if (isRecordingAudio) {
                                onStopRecording(activeRecordingTarget)
                                activeRecordingTarget = null
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    activeRecordingTarget = entry
                                    onStartRecording(entry.id)
                                } else {
                                    pendingEntryForPermission = entry
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        onPlayToggle = { onTogglePlayback(entry) },
                        onScribeThis = {
                            onRunAiScribe(entry.name, entry.voiceTranscript, entry.audioFilePath)
                            showAiScribeSheet = true
                        },
                        onDelete = { onDeleteEntry(entry.id) },
                    )
                }
            }
        }
    }

    if (showNewEntrySheet) {
        NewCodexModalSheet(
            onDismiss = { showNewEntrySheet = false },
            onSave = { input ->
                onSaveEntry(input)
                showNewEntrySheet = false
            },
        )
    }

    if (showAiScribeSheet) {
        AiLoreScribeModalSheet(
            isAiBusy = isAiBusy,
            lastScribeResult = lastScribeResult,
            onDismiss = {
                onDismissScribe()
                showAiScribeSheet = false
            },
            onRunScribe = { nameHint, transcript ->
                onRunAiScribe(nameHint, transcript, null)
            },
            onSaveScribeNpc = { res ->
                onSaveScribeNpc(res)
                showAiScribeSheet = false
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CodexEntryCard(
    index: Int,
    entry: NpcEntry,
    isRecordingThis: Boolean,
    isPlayingThis: Boolean,
    onRecordToggle: () -> Unit,
    onPlayToggle: () -> Unit,
    onScribeThis: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_codex_$index"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${entry.kind.name} · ${entry.disposition.name} · ${entry.faction}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_codex),
                    )
                }
            }

            Text(
                text = entry.questHook,
                style = MaterialTheme.typography.bodyLarge,
            )
            if (entry.secretDmNote.isNotBlank()) {
                Text(
                    text = stringResource(R.string.codex_secret_prefix, entry.secretDmNote),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
            if (entry.voiceTranscript.isNotBlank()) {
                Text(
                    text = stringResource(R.string.codex_voice_memo_prefix, entry.voiceTranscript),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRecordToggle,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_record_voice_$index"),
                ) {
                    Icon(
                        imageVector = if (isRecordingThis) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(
                        stringResource(
                            if (isRecordingThis) R.string.btn_stop_voice else R.string.btn_record_voice,
                        ),
                    )
                }
                if (!entry.audioFilePath.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = onPlayToggle,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_play_voice_$index"),
                    ) {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                        Text(
                            text = if (isPlayingThis) {
                                stringResource(R.string.btn_stop_playback)
                            } else {
                                stringResource(R.string.btn_play_voice_sec, entry.audioDurationSec)
                            },
                            style = TabularNumTextStyle,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onScribeThis,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 3.dp))
                    Text(stringResource(R.string.btn_scribe_card))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun NewCodexModalSheet(
    onDismiss: () -> Unit,
    onSave: (NewCodexEntryInput) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(CodexKind.NPC) }
    var region by rememberSaveable { mutableStateOf("") }
    var faction by rememberSaveable { mutableStateOf("") }
    var disposition by rememberSaveable { mutableStateOf(Disposition.NEUTRAL) }
    var questHook by rememberSaveable { mutableStateOf("") }
    var secretNote by rememberSaveable { mutableStateOf("") }
    var transcript by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.sheet_new_codex_title), style = MaterialTheme.typography.headlineMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CodexKind.entries.forEach { k ->
                    FilterChip(
                        selected = kind == k,
                        onClick = { kind = k },
                        label = { Text(k.name) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.field_npc_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_npc_name"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text(stringResource(R.string.field_region)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = faction,
                    onValueChange = { faction = it },
                    label = { Text(stringResource(R.string.field_faction)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_npc_faction"),
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Disposition.entries.forEach { d ->
                    FilterChip(
                        selected = disposition == d,
                        onClick = { disposition = d },
                        label = { Text(d.name) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
            OutlinedTextField(
                value = questHook,
                onValueChange = { questHook = it },
                label = { Text(stringResource(R.string.field_quest_hook)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_npc_hook"),
            )
            OutlinedTextField(
                value = secretNote,
                onValueChange = { secretNote = it },
                label = { Text(stringResource(R.string.field_secret_note)) },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = transcript,
                onValueChange = { transcript = it },
                label = { Text(stringResource(R.string.field_voice_transcript)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_npc_transcript"),
            )
            Button(
                onClick = {
                    onSave(
                        NewCodexEntryInput(
                            name = name,
                            kind = kind,
                            region = region,
                            faction = faction,
                            disposition = disposition,
                            questHook = questHook,
                            secretNote = secretNote,
                            voiceTranscript = transcript,
                        ),
                    )
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_codex_entry"),
            ) {
                Text(stringResource(R.string.btn_save_codex))
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
private fun AiLoreScribeModalSheet(
    isAiBusy: Boolean,
    lastScribeResult: ScribeResult?,
    onDismiss: () -> Unit,
    onRunScribe: (String, String) -> Unit,
    onSaveScribeNpc: (ScribeResult) -> Unit,
) {
    var npcHint by rememberSaveable { mutableStateOf("") }
    var voiceMemo by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(stringResource(R.string.ai_scribe_sheet_title), style = MaterialTheme.typography.headlineMedium)
            Text(
                stringResource(R.string.ai_scribe_sheet_desc),
                style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
                value = npcHint,
                onValueChange = { npcHint = it },
                label = { Text(stringResource(R.string.field_npc_name_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_scribe_hint"),
            )
            OutlinedTextField(
                value = voiceMemo,
                onValueChange = { voiceMemo = it },
                label = { Text(stringResource(R.string.field_voice_transcript)) },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_scribe_memo"),
            )
            Button(
                onClick = { onRunScribe(npcHint, voiceMemo) },
                enabled = !isAiBusy && voiceMemo.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_run_ai_scribe"),
            ) {
                if (isAiBusy) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(stringResource(R.string.btn_transcribe_lore))
                }
            }
            lastScribeResult?.let { res ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_scribe_result"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${res.suggestedName} · ${res.faction} (${res.disposition.name})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(res.questHook, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = stringResource(R.string.codex_secret_prefix, res.secretNote),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Button(
                            onClick = { onSaveScribeNpc(res) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_save_scribe_npc"),
                        ) {
                            Text(stringResource(R.string.btn_save_to_codex))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}
