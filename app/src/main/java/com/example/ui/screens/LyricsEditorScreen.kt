package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TravelExplore
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lyrics.LrcParser
import com.example.model.LyricLine
import com.example.model.LyricsState
import com.example.model.Song
import com.example.ui.components.EmptyLibraryState
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.StateFlow

private enum class LyricsStudioTab(val label: String) {
    VIEW("View"),
    EDIT("Edit"),
    SYNC("Sync")
}

@Composable
fun LyricsEditorScreen(
    song: Song?,
    positionMsFlow: StateFlow<Long>,
    lyricsState: LyricsState,
    onBack: () -> Unit,
    onImportLrcFile: () -> Unit,
    onSearchOnline: () -> Unit,
    onSaveLyrics: (String) -> Unit,
    onSaveSyncedLines: (List<LyricLine>) -> Unit,
    onShiftOffset: (Long) -> Unit,
    onClearLyrics: () -> Unit,
    onSeekTo: (Long) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    val positionMs by positionMsFlow.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(LyricsStudioTab.VIEW) }
    var editedText by remember(lyricsState.rawText, song?.id) {
        mutableStateOf(lyricsState.rawText)
    }

    val syncCandidates = remember(lyricsState.rawText, song?.id) {
        val parsed = LrcParser.parse(lyricsState.rawText)
        val initial = if (parsed.lines.isNotEmpty()) {
            parsed.lines
        } else {
            parsed.plainLines.map { LyricLine(timestampMs = 0L, text = it) }
        }
        mutableStateListOf<LyricLine>().apply { addAll(initial) }
    }
    var syncCursor by remember(song?.id) { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("lyrics_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song?.title ?: "Lyrics Studio",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (song != null) {
                    Text(
                        text = "${song.artist} • ${lyricsState.source.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            if (song != null) {
                IconButton(onClick = onImportLrcFile, modifier = Modifier.testTag("lyrics_import_button")) {
                    Icon(Icons.Rounded.FileOpen, contentDescription = "Import LRC file")
                }
                IconButton(onClick = onSearchOnline, modifier = Modifier.testTag("lyrics_online_search_button")) {
                    Icon(Icons.Rounded.TravelExplore, contentDescription = "Search online lyrics")
                }
                if (lyricsState.rawText.isNotBlank()) {
                    IconButton(onClick = onClearLyrics) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Clear lyrics")
                    }
                }
            }
        }

        if (song == null) {
            EmptyLibraryState(
                title = "No Active Track",
                subtitle = "Play any track to view, import, edit, or synchronize its lyrics."
            )
            return
        }

        if (!lyricsState.providerStatusMessage.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cs.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = lyricsState.providerStatusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            LyricsStudioTab.entries.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    shape = SegmentedButtonDefaults.itemShape(idx, LyricsStudioTab.entries.size),
                    modifier = Modifier.testTag("lyrics_tab_${tab.name.lowercase()}")
                ) {
                    Text(tab.label)
                }
            }
        }

        when (selectedTab) {
            LyricsStudioTab.VIEW -> {
                if (lyricsState.isSynced) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Timing Offset: ${lyricsState.syncOffsetMs} ms",
                            style = CadenceMonoStyle,
                            color = cs.primary
                        )
                        Row {
                            IconButton(onClick = { onShiftOffset(-500L) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Delay -0.5s")
                            }
                            IconButton(onClick = { onShiftOffset(500L) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Advance +0.5s")
                            }
                        }
                    }
                }

                if (lyricsState.lines.isEmpty() && lyricsState.plainLines.isEmpty()) {
                    EmptyLibraryState(
                        title = "No Lyrics Available",
                        subtitle = "Import a .lrc file from storage or switch to Edit to paste lyrics.",
                        primaryActionLabel = "Import .lrc File",
                        onPrimaryAction = onImportLrcFile,
                        secondaryActionLabel = "Write / Paste Lyrics",
                        onSecondaryAction = { selectedTab = LyricsStudioTab.EDIT }
                    )
                } else {
                    val activeIdx = if (lyricsState.isSynced) {
                        LrcParser.activeLineIndex(
                            lyricsState.lines,
                            positionMs,
                            lyricsState.syncOffsetMs
                        )
                    } else -1

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, bottomPadding + 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (lyricsState.isSynced) {
                            itemsIndexed(lyricsState.lines) { idx, line ->
                                val isActive = idx == activeIdx
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isActive) cs.primaryContainer.copy(alpha = 0.5f) else cs.surface.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSeekTo((line.timestampMs - lyricsState.syncOffsetMs).coerceAtLeast(0L))
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = FormatUtils.formatLrcTimestamp(line.timestampMs),
                                            style = CadenceMonoStyle,
                                            color = cs.primary
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = line.text,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isActive) cs.primary else cs.onSurface
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(lyricsState.plainLines) { _, line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            LyricsStudioTab.EDIT -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = bottomPadding + 16.dp)
                ) {
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { editedText = it },
                        label = { Text("Paste plain text or [mm:ss.xx] LRC lyrics") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("lyrics_edit_textfield")
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onImportLrcFile,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.FileOpen, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import .lrc")
                        }
                        Button(
                            onClick = {
                                onSaveLyrics(editedText)
                                selectedTab = LyricsStudioTab.VIEW
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lyrics_save_button")
                        ) {
                            Icon(Icons.Rounded.Save, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Lyrics")
                        }
                    }
                }
            }

            LyricsStudioTab.SYNC -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = bottomPadding + 16.dp)
                ) {
                    if (syncCandidates.isEmpty()) {
                        EmptyLibraryState(
                            icon = Icons.Rounded.Edit,
                            title = "Add Lyrics Text First",
                            subtitle = "Paste lyrics in the Edit tab, then return here to stamp timestamps while playing.",
                            primaryActionLabel = "Go to Edit",
                            onPrimaryAction = { selectedTab = LyricsStudioTab.EDIT }
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cs.primaryContainer.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Current Time: ${FormatUtils.formatLrcTimestamp(positionMs)}",
                                        style = CadenceMonoStyle,
                                        color = cs.primary
                                    )
                                    Text(
                                        text = "Tap Stamp to sync line ${syncCursor + 1}/${syncCandidates.size}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (syncCursor in syncCandidates.indices) {
                                            val cur = syncCandidates[syncCursor]
                                            syncCandidates[syncCursor] = cur.copy(timestampMs = positionMs)
                                            if (syncCursor < syncCandidates.lastIndex) {
                                                syncCursor++
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("lyrics_stamp_button")
                                ) {
                                    Icon(Icons.Rounded.Sync, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Stamp")
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            itemsIndexed(syncCandidates) { idx, line ->
                                val isCursor = idx == syncCursor
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isCursor) cs.primaryContainer.copy(alpha = 0.55f) else cs.surfaceContainer.copy(alpha = 0.65f),
                                    border = if (isCursor) BorderStroke(1.5.dp, cs.primary) else null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { syncCursor = idx }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = FormatUtils.formatLrcTimestamp(line.timestampMs),
                                            style = CadenceMonoStyle,
                                            color = cs.primary
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = line.text,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                onSaveSyncedLines(syncCandidates.toList())
                                selectedTab = LyricsStudioTab.VIEW
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lyrics_save_sync_button")
                        ) {
                            Icon(Icons.Rounded.Check, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Synchronized LRC")
                        }
                    }
                }
            }
        }
    }
}
