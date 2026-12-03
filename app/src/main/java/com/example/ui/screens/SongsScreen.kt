package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PlaybackState
import com.example.model.Song
import com.example.model.SongSortOrder
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.PermissionPromptCard
import com.example.ui.components.SongListRow
import com.example.ui.theme.CadenceGlass
import com.example.utils.FormatUtils
import kotlinx.coroutines.launch

@Composable
fun SongsScreen(
    songs: List<Song>,
    playbackState: PlaybackState,
    sortOrder: SongSortOrder,
    selectedSongIds: Set<Long>,
    hasAudioPermission: Boolean,
    onRequestPermission: () -> Unit,
    onPickSafFolder: () -> Unit,
    onRescan: () -> Unit,
    onSortChange: (SongSortOrder) -> Unit,
    onPlaySongs: (List<Song>, Int, Boolean) -> Unit,
    onToggleSongSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onPlaySelected: () -> Unit,
    onAddSelectedToQueue: () -> Unit,
    onAddSelectedToPlaylist: () -> Unit,
    onFavoriteSelected: () -> Unit,
    onHideSelected: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onOpenLyrics: (Song) -> Unit,
    onHideSong: (Song) -> Unit,
    onShowSongInfo: (Song) -> Unit,
    onOpenSearch: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var sortMenuOpen by remember { mutableStateOf(false) }
    val isSelectionMode = selectedSongIds.isNotEmpty()

    val letterIndexMap = remember(songs, sortOrder) {
        val map = mutableMapOf<Char, Int>()
        songs.forEachIndexed { index, song ->
            val targetText = when (sortOrder) {
                SongSortOrder.ARTIST_ASC -> song.artist
                SongSortOrder.ALBUM_ASC -> song.album
                else -> song.title
            }
            val letter = FormatUtils.indexLetterFor(targetText)
            if (!map.containsKey(letter)) {
                map[letter] = index
            }
        }
        map
    }
    val alphabet = remember { ('A'..'Z').toList() + '#' }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isSelectionMode) {
            Surface(
                color = CadenceGlass.containerColor(elevated = true),
                border = CadenceGlass.cardBorder(selected = true),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClearSelection) {
                        Icon(Icons.Rounded.Close, contentDescription = "Exit selection")
                    }
                    Text(
                        text = "${selectedSongIds.size} selected",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onSelectAll) {
                        Icon(Icons.Rounded.SelectAll, contentDescription = "Select all")
                    }
                    IconButton(onClick = onPlaySelected) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play selected")
                    }
                    IconButton(onClick = onAddSelectedToQueue) {
                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Add to queue")
                    }
                    IconButton(onClick = onAddSelectedToPlaylist) {
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Add to playlist")
                    }
                    IconButton(onClick = onFavoriteSelected) {
                        Icon(Icons.Rounded.Favorite, contentDescription = "Favorite selected")
                    }
                    IconButton(onClick = onHideSelected) {
                        Icon(Icons.Rounded.VisibilityOff, contentDescription = "Hide selected")
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Songs", style = MaterialTheme.typography.headlineMedium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${songs.size} tracks",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CadenceGlass.containerColor(elevated = true),
                            border = CadenceGlass.cardBorder(width = 0.5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { sortMenuOpen = true }
                                .testTag("songs_sort_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.Sort,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = sortOrder.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.onSurface
                                )
                            }
                        }
                    }
                }
                Row {
                    IconButton(onClick = onOpenSearch) {
                        Icon(Icons.Rounded.Search, contentDescription = "Search")
                    }
                    Box {
                        IconButton(
                            onClick = { sortMenuOpen = true },
                            modifier = Modifier.testTag("songs_sort_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Sort songs")
                        }
                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false }
                        ) {
                            SongSortOrder.entries.forEach { order ->
                                DropdownMenuItem(
                                    text = { Text(order.label) },
                                    trailingIcon = {
                                        if (order == sortOrder) {
                                            Icon(Icons.Rounded.Check, null, tint = cs.primary)
                                        }
                                    },
                                    onClick = {
                                        sortMenuOpen = false
                                        onSortChange(order)
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = onRescan) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Rescan songs")
                    }
                }
            }
        }

        if (!hasAudioPermission && songs.isEmpty()) {
            PermissionPromptCard(
                onGrantPermission = onRequestPermission,
                onAddFolder = onPickSafFolder
            )
        } else if (songs.isEmpty()) {
            EmptyLibraryState(
                title = "No Tracks Here Yet",
                subtitle = "Scan your phone to bring in your audio files, or choose a music folder manually.",
                primaryActionLabel = "Scan Music",
                onPrimaryAction = onRescan,
                secondaryActionLabel = "Choose Folder",
                onSecondaryAction = onPickSafFolder
            )
        } else {
            // Apple Music side-by-side Play & Shuffle rounded-rectangle buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CadenceGlass.containerColor(elevated = true),
                    border = CadenceGlass.cardBorder(width = 0.5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlaySongs(songs, 0, false)
                        }
                        .testTag("songs_play_all_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Play",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CadenceGlass.containerColor(elevated = true),
                    border = CadenceGlass.cardBorder(width = 0.5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPlaySongs(songs, songs.indices.random(), true)
                        }
                        .testTag("songs_shuffle_button")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Shuffle, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Shuffle",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.primary
                        )
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(
                        start = 6.dp,
                        end = 26.dp,
                        top = 4.dp,
                        bottom = bottomPadding + 16.dp
                    ),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                        SongListRow(
                            song = song,
                            isCurrentSong = playbackState.currentSong?.id == song.id,
                            isPlaying = playbackState.isPlaying,
                            isSelectionMode = isSelectionMode,
                            isSelected = song.id in selectedSongIds,
                            onClick = {
                                if (isSelectionMode) {
                                    onToggleSongSelection(song.id)
                                } else {
                                    onPlaySongs(songs, idx, false)
                                }
                            },
                            onLongClick = { onToggleSongSelection(song.id) },
                            onToggleFavorite = { onToggleFavorite(song) },
                            onPlayNext = { onPlayNext(song) },
                            onAddToQueue = { onAddToQueue(song) },
                            onAddToPlaylist = { onAddToPlaylist(song) },
                            onOpenLyrics = { onOpenLyrics(song) },
                            onHideSong = { onHideSong(song) },
                            onShowInfo = { onShowSongInfo(song) }
                        )
                    }
                }

                // Apple Music A-Z Scrubber Rail
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 4.dp, top = 8.dp, bottom = bottomPadding + 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    alphabet.forEach { ch ->
                        val hasSection = letterIndexMap.containsKey(ch)
                        Text(
                            text = ch.toString(),
                            fontSize = 10.sp,
                            fontWeight = if (hasSection) FontWeight.Bold else FontWeight.Normal,
                            color = if (hasSection) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier
                                .clickable(enabled = hasSection) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    letterIndexMap[ch]?.let { targetIdx ->
                                        scope.launch { listState.scrollToItem(targetIdx) }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}
