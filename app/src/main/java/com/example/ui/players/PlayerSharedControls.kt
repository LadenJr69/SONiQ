package com.example.ui.players

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.LyricsState
import com.example.model.PlaybackState
import com.example.model.PlayerLayoutStyle
import com.example.model.RepeatModeOption
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.ui.components.CadenceHaptics
import com.example.ui.theme.CadenceGlass
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.StateFlow

data class PlayerCallbacks(
    val onCollapse: () -> Unit,
    val onTogglePlayPause: () -> Unit,
    val onSeekTo: (Long) -> Unit,
    val onNext: () -> Unit,
    val onPrevious: () -> Unit,
    val onToggleShuffle: () -> Unit,
    val onCycleRepeat: () -> Unit,
    val onToggleFavorite: (Song) -> Unit,
    val onOpenQueue: () -> Unit,
    val onOpenEqualizer: () -> Unit,
    val onOpenLyricsEditor: () -> Unit,
    val onOpenSleepTimer: () -> Unit,
    val onOpenLayoutSelector: () -> Unit,
    val onOpenAddToPlaylist: (Song) -> Unit,
    val onChangeSpeed: (Float) -> Unit
)

@Composable
fun PlayerTopBar(
    currentStyle: PlayerLayoutStyle,
    sleepTimerState: SleepTimerState,
    onCollapse: () -> Unit,
    onOpenLayoutSelector: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Apple Music iOS sheet grabber handle
        Box(
            modifier = Modifier
                .padding(top = 2.dp, bottom = 6.dp)
                .width(38.dp)
                .height(5.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.34f))
                .clickable(onClick = onCollapse)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = CadenceGlass.containerColor(elevated = true),
                border = CadenceGlass.cardBorder(),
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier.testTag("player_collapse_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Collapse player",
                        tint = cs.onBackground,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = CadenceGlass.containerColor(elevated = true),
                border = CadenceGlass.cardBorder(),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenLayoutSelector)
                    .testTag("player_layout_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = currentStyle.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = cs.onSurface
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = CadenceGlass.containerColor(elevated = true),
                border = CadenceGlass.cardBorder(selected = sleepTimerState.isActive),
                modifier = Modifier.size(40.dp)
            ) {
                IconButton(
                    onClick = onOpenSleepTimer,
                    modifier = Modifier.testTag("player_sleep_timer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Sleep timer",
                        tint = if (sleepTimerState.isActive) cs.primary else cs.onBackground,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun PlayerSeekBar(
    positionMsFlow: StateFlow<Long>,
    durationMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val livePositionMs by positionMsFlow.collectAsStateWithLifecycle()
    PlayerSeekBar(
        positionMs = livePositionMs,
        durationMs = durationMs,
        onSeekTo = onSeekTo,
        modifier = modifier
    )
}

@Composable
fun PlayerSeekBar(
    positionMs: Long,
    durationMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeDuration = durationMs.coerceAtLeast(1L)
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val currentFraction = if (isDragging) {
        dragFraction
    } else {
        (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
    }

    val displayMs = if (isDragging) {
        (dragFraction * safeDuration).toLong()
    } else {
        positionMs
    }

    Column(modifier = modifier.fillMaxWidth()) {
        val barActiveColor = if (isDragging) Color.White else Color.White.copy(alpha = 0.92f)
        Slider(
            value = currentFraction,
            onValueChange = {
                isDragging = true
                dragFraction = it
            },
            onValueChangeFinished = {
                onSeekTo((dragFraction * safeDuration).toLong())
                isDragging = false
            },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = barActiveColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.24f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_seek_bar")
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = FormatUtils.formatDurationMs(displayMs),
                style = CadenceMonoStyle,
                color = Color.White.copy(alpha = 0.88f)
            )
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "Lossless",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.90f),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
            Text(
                text = FormatUtils.formatDurationMs(durationMs),
                style = CadenceMonoStyle,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun PrimaryTransportRow(
    playbackState: PlaybackState,
    callbacks: PlayerCallbacks,
    playButtonShape: androidx.compose.ui.graphics.Shape = CircleShape,
    playButtonSize: androidx.compose.ui.unit.Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (playbackState.shuffleEnabled) cs.primary.copy(alpha = 0.22f) else Color.Transparent,
            modifier = Modifier.size(44.dp)
        ) {
            IconButton(
                onClick = {
                    CadenceHaptics.performModeToggle(view)
                    callbacks.onToggleShuffle()
                },
                modifier = Modifier.testTag("player_shuffle_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playbackState.shuffleEnabled) cs.primary else Color.White.copy(alpha = 0.82f)
                )
            }
        }

        IconButton(
            onClick = {
                CadenceHaptics.performTrackSkip(view)
                callbacks.onPrevious()
            },
            modifier = Modifier
                .size(56.dp)
                .testTag("player_previous_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous track",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        // Apple Music iconic borderless large Play / Pause icon
        Surface(
            shape = playButtonShape,
            color = Color.Transparent,
            modifier = Modifier.size(playButtonSize)
        ) {
            IconButton(
                onClick = {
                    CadenceHaptics.performPlayPauseToggle(view, playbackState.isPlaying)
                    callbacks.onTogglePlayPause()
                },
                modifier = Modifier.testTag("player_play_pause_button")
            ) {
                Icon(
                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }

        IconButton(
            onClick = {
                CadenceHaptics.performTrackSkip(view)
                callbacks.onNext()
            },
            modifier = Modifier
                .size(56.dp)
                .testTag("player_next_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next track",
                tint = Color.White,
                modifier = Modifier.size(38.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (playbackState.repeatMode != RepeatModeOption.OFF) cs.primary.copy(alpha = 0.22f) else Color.Transparent,
            modifier = Modifier.size(44.dp)
        ) {
            IconButton(
                onClick = {
                    CadenceHaptics.performModeToggle(view)
                    callbacks.onCycleRepeat()
                },
                modifier = Modifier.testTag("player_repeat_button")
            ) {
                Icon(
                    imageVector = if (playbackState.repeatMode == RepeatModeOption.ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    },
                    contentDescription = "Repeat mode: ${playbackState.repeatMode.label}",
                    tint = if (playbackState.repeatMode != RepeatModeOption.OFF) cs.primary else Color.White.copy(alpha = 0.82f)
                )
            }
        }
    }
}

@Composable
fun PlayerQuickActionsRow(
    song: Song,
    playbackSpeed: Float,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = callbacks.onOpenLyricsEditor,
            modifier = Modifier.testTag("player_lyrics_button")
        ) {
            Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = Color.White.copy(alpha = 0.90f))
        }
        IconButton(
            onClick = callbacks.onOpenEqualizer,
            modifier = Modifier.testTag("player_eq_button")
        ) {
            Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizer", tint = Color.White.copy(alpha = 0.90f))
        }
        IconButton(
            onClick = onShowSpeedDialog,
            modifier = Modifier.testTag("player_speed_button")
        ) {
            if (playbackSpeed != 1.0f) {
                Text(
                    text = "${playbackSpeed}x",
                    style = CadenceMonoStyle,
                    color = cs.primary
                )
            } else {
                Icon(Icons.Rounded.Speed, contentDescription = "Playback speed", tint = Color.White.copy(alpha = 0.90f))
            }
        }
        IconButton(
            onClick = { callbacks.onOpenAddToPlaylist(song) },
            modifier = Modifier.testTag("player_add_playlist_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, contentDescription = "Add to playlist", tint = Color.White.copy(alpha = 0.90f))
        }
        IconButton(
            onClick = callbacks.onOpenQueue,
            modifier = Modifier.testTag("player_queue_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Queue", tint = Color.White.copy(alpha = 0.90f))
        }
    }
}

@Composable
fun SongTitleFavoriteRow(
    song: Song,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${song.artist} — ${song.album}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.14f),
            modifier = Modifier.size(40.dp)
        ) {
            IconButton(
                onClick = {
                    CadenceHaptics.performModeToggle(view)
                    onToggleFavorite()
                },
                modifier = Modifier.testTag("player_favorite_button")
            ) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (song.isFavorite) "Remove favorite" else "Add favorite",
                    tint = if (song.isFavorite) cs.primary else Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun PlaybackSpeedDialog(
    currentSpeed: Float,
    onDismiss: () -> Unit,
    onSelectSpeed: (Float) -> Unit
) {
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.15f, 1.25f, 1.5f, 2.0f)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playback Speed") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                speeds.chunked(3).forEach { rowSpeeds ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowSpeeds.forEach { spd ->
                            FilterChip(
                                selected = kotlin.math.abs(currentSpeed - spd) < 0.02f,
                                onClick = {
                                    onSelectSpeed(spd)
                                    onDismiss()
                                },
                                label = { Text("${spd}x") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerLayoutSelectorSheet(
    currentStyle: PlayerLayoutStyle,
    onSelectStyle: (PlayerLayoutStyle) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val cs = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = cs.surfaceContainerHigh,
        contentColor = cs.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Select Player Design",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = "Choose from 8 distinct player layouts & artwork compositions",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                items(PlayerLayoutStyle.entries) { style ->
                    val selected = style == currentStyle
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) cs.primaryContainer.copy(alpha = 0.55f) else cs.surfaceVariant.copy(alpha = 0.6f),
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) cs.primary else cs.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectStyle(style)
                                onDismiss()
                            }
                            .testTag("player_style_option_${style.name}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PlayerStyleMiniPreview(style = style, accentColor = cs.primary, surfaceColor = cs.surface)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = cs.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = style.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerStyleMiniPreview(
    style: PlayerLayoutStyle,
    accentColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(86.dp),
        shape = RoundedCornerShape(12.dp),
        color = surfaceColor
    ) {
        when (style) {
            PlayerLayoutStyle.FULL -> Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.35f))
                )
                Box(Modifier.fillMaxWidth(0.8f).height(4.dp).background(accentColor, CircleShape))
                Box(Modifier.size(18.dp).clip(CircleShape).background(accentColor))
            }
            PlayerLayoutStyle.OVAL -> Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .width(34.dp)
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.4f))
                )
                Box(Modifier.fillMaxWidth(0.7f).height(12.dp).clip(CircleShape).background(accentColor))
            }
            PlayerLayoutStyle.RECTANGULAR -> Column(
                modifier = Modifier.padding(6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(Modifier.fillMaxWidth().height(42.dp).background(accentColor.copy(alpha = 0.35f)))
                Box(Modifier.fillMaxWidth().height(3.dp).background(accentColor))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Box(Modifier.size(14.dp).background(accentColor))
                    Box(Modifier.size(14.dp).background(accentColor.copy(alpha = 0.5f)))
                }
            }
            PlayerLayoutStyle.RECTANGULAR_B -> Column(
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                        .background(accentColor.copy(alpha = 0.42f))
                )
                Row(
                    Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(42.dp).height(8.dp).background(accentColor.copy(alpha = 0.6f)))
                    Box(Modifier.size(18.dp).clip(RoundedCornerShape(6.dp)).background(accentColor))
                }
            }
            PlayerLayoutStyle.RECTANGULAR_C -> Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.35f))
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.7f)))
                    }
                }
            }
            PlayerLayoutStyle.ROUND_RECTANGULAR -> Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.75f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.4f))
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.25f))
                )
            }
            PlayerLayoutStyle.VINYL -> Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF121218)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(20.dp).clip(CircleShape).background(accentColor))
                }
                Box(Modifier.fillMaxWidth(0.7f).height(4.dp).background(accentColor, CircleShape))
            }
            PlayerLayoutStyle.LYRICS -> Column(
                modifier = Modifier.padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(16.dp).clip(RoundedCornerShape(4.dp)).background(accentColor))
                    Spacer(Modifier.width(6.dp))
                    Box(Modifier.width(46.dp).height(6.dp).background(accentColor.copy(alpha = 0.5f)))
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.fillMaxWidth(0.9f).height(5.dp).background(accentColor))
                    Box(Modifier.fillMaxWidth(0.65f).height(5.dp).background(accentColor.copy(alpha = 0.45f)))
                    Box(Modifier.fillMaxWidth(0.75f).height(5.dp).background(accentColor.copy(alpha = 0.45f)))
                }
            }
        }
    }
}
