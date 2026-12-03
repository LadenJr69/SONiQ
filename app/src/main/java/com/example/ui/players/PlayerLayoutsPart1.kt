package com.example.ui.players

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.model.PlaybackState
import com.example.model.PlayerLayoutStyle
import com.example.model.RepeatModeOption
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.CadenceHaptics
import com.example.ui.theme.CadenceGlass
import com.example.ui.theme.CadenceMonoStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// 1. Full Player
@Composable
fun FullPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        cs.primary.copy(alpha = 0.24f),
                        cs.secondary.copy(alpha = 0.12f),
                        cs.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PlayerTopBar(
                currentStyle = PlayerLayoutStyle.FULL,
                sleepTimerState = sleepTimerState,
                onCollapse = callbacks.onCollapse,
                onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
                onOpenSleepTimer = callbacks.onOpenSleepTimer
            )
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                val artSide = min(maxWidth * 0.90f, maxHeight * 0.94f).coerceAtMost(360.dp)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CadenceGlass.containerColor(),
                    border = CadenceGlass.cardBorder(width = 0.6.dp),
                    shadowElevation = 28.dp,
                    modifier = Modifier.size(artSide)
                ) {
                    AlbumArtImage(
                        artworkUri = song.albumArtUri,
                        contentDescription = "${song.title} album art",
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(14.dp),
                        targetSizePx = 900
                    )
                }
            }
            SongTitleFavoriteRow(
                song = song,
                onToggleFavorite = { callbacks.onToggleFavorite(song) }
            )
            Spacer(modifier = Modifier.height(14.dp))
            PlayerSeekBar(
                positionMsFlow = positionMsFlow,
                durationMs = playbackState.durationMs,
                onSeekTo = callbacks.onSeekTo
            )
            Spacer(modifier = Modifier.height(14.dp))
            PrimaryTransportRow(
                playbackState = playbackState,
                callbacks = callbacks,
                playButtonSize = 70.dp
            )
            Spacer(modifier = Modifier.height(18.dp))
            PlayerQuickActionsRow(
                song = song,
                playbackSpeed = playbackState.playbackSpeed,
                callbacks = callbacks,
                onShowSpeedDialog = onShowSpeedDialog
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

// 2. Oval Player
@Composable
fun OvalPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.OVAL,
            sleepTimerState = sleepTimerState,
            onCollapse = callbacks.onCollapse,
            onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
            onOpenSleepTimer = callbacks.onOpenSleepTimer
        )
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val ovalW = min(maxWidth * 0.68f, maxHeight * 0.72f).coerceAtMost(260.dp)
            val ovalH = (ovalW / 0.76f).coerceAtMost(maxHeight * 0.94f)
            Surface(
                shape = CircleShape,
                color = CadenceGlass.containerColor(),
                border = CadenceGlass.cardBorder(),
                modifier = Modifier
                    .width(ovalH * 0.76f)
                    .height(ovalH)
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    AlbumArtImage(
                        artworkUri = song.albumArtUri,
                        contentDescription = "${song.title} album art",
                        modifier = Modifier.fillMaxSize(),
                        shape = CircleShape,
                        targetSizePx = 800
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(50),
            color = CadenceGlass.containerColor(elevated = true),
            border = CadenceGlass.cardBorder()
        ) {
            Text(
                text = song.artist,
                style = MaterialTheme.typography.labelLarge,
                color = cs.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = song.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = song.album,
            style = MaterialTheme.typography.bodySmall,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(10.dp))

        PlayerSeekBar(
            positionMsFlow = positionMsFlow,
            durationMs = playbackState.durationMs,
            onSeekTo = callbacks.onSeekTo
        )
        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = CircleShape,
            color = CadenceGlass.containerColor(elevated = true),
            border = CadenceGlass.cardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            PrimaryTransportRow(
                playbackState = playbackState,
                callbacks = callbacks,
                playButtonSize = 62.dp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                CadenceHaptics.performModeToggle(view)
                callbacks.onToggleFavorite(song)
            }) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (song.isFavorite) cs.primary else cs.onSurfaceVariant
                )
            }
            PlayerQuickActionsRow(
                song = song,
                playbackSpeed = playbackState.playbackSpeed,
                callbacks = callbacks,
                onShowSpeedDialog = onShowSpeedDialog,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// 3. Rectangular Player
@Composable
fun RectangularPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.RECTANGULAR,
            sleepTimerState = sleepTimerState,
            onCollapse = callbacks.onCollapse,
            onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
            onOpenSleepTimer = callbacks.onOpenSleepTimer
        )
        Spacer(modifier = Modifier.height(10.dp))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            val artSide = min(maxWidth * 0.94f, maxHeight * 0.96f).coerceAtMost(350.dp)
            Surface(
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.5.dp, cs.outline),
                modifier = Modifier.size(artSide)
            ) {
                AlbumArtImage(
                    artworkUri = song.albumArtUri,
                    contentDescription = "${song.title} album art",
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(4.dp),
                    targetSizePx = 900
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        SongTitleFavoriteRow(
            song = song,
            onToggleFavorite = { callbacks.onToggleFavorite(song) }
        )
        Spacer(modifier = Modifier.height(12.dp))
        PlayerSeekBar(
            positionMsFlow = positionMsFlow,
            durationMs = playbackState.durationMs,
            onSeekTo = callbacks.onSeekTo
        )
        Spacer(modifier = Modifier.height(14.dp))
        PrimaryTransportRow(
            playbackState = playbackState,
            callbacks = callbacks,
            playButtonShape = RoundedCornerShape(8.dp),
            playButtonSize = 64.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        PlayerQuickActionsRow(
            song = song,
            playbackSpeed = playbackState.playbackSpeed,
            callbacks = callbacks,
            onShowSpeedDialog = onShowSpeedDialog
        )
    }
}

// 4. Rectangular Player B (Editorial Split Panel)
@Composable
fun RectangularBPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
            color = cs.surfaceContainer,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AlbumArtImage(
                    artworkUri = song.albumArtUri,
                    contentDescription = "${song.title} album art",
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                    targetSizePx = 900
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    cs.background.copy(alpha = 0.65f),
                                    cs.background.copy(alpha = 0.1f),
                                    cs.background.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                PlayerTopBar(
                    currentStyle = PlayerLayoutStyle.RECTANGULAR_B,
                    sleepTimerState = sleepTimerState,
                    onCollapse = callbacks.onCollapse,
                    onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
                    onOpenSleepTimer = callbacks.onOpenSleepTimer,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = cs.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${song.artist} • ${song.album}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = cs.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cs.surface.copy(alpha = 0.85f)
                    ) {
                        IconButton(onClick = {
                            CadenceHaptics.performModeToggle(view)
                            callbacks.onToggleFavorite(song)
                        }) {
                            Icon(
                                imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (song.isFavorite) cs.primary else cs.onSurface
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.85f)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            PlayerSeekBar(
                positionMsFlow = positionMsFlow,
                durationMs = playbackState.durationMs,
                onSeekTo = callbacks.onSeekTo
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        CadenceHaptics.performModeToggle(view)
                        callbacks.onToggleShuffle()
                    },
                    modifier = Modifier.testTag("player_shuffle_button")
                ) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.shuffleEnabled) cs.primary else cs.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        CadenceHaptics.performTrackSkip(view)
                        callbacks.onPrevious()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("player_previous_button")
                ) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(32.dp))
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = cs.primary,
                    modifier = Modifier
                        .width(88.dp)
                        .height(58.dp)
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
                            tint = cs.onPrimary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        CadenceHaptics.performTrackSkip(view)
                        callbacks.onNext()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("player_next_button")
                ) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", modifier = Modifier.size(32.dp))
                }
                IconButton(
                    onClick = {
                        CadenceHaptics.performModeToggle(view)
                        callbacks.onCycleRepeat()
                    },
                    modifier = Modifier.testTag("player_repeat_button")
                ) {
                    Icon(
                        if (playbackState.repeatMode == RepeatModeOption.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = if (playbackState.repeatMode != RepeatModeOption.OFF) cs.primary else cs.onSurfaceVariant
                    )
                }
            }

            PlayerQuickActionsRow(
                song = song,
                playbackSpeed = playbackState.playbackSpeed,
                callbacks = callbacks,
                onShowSpeedDialog = onShowSpeedDialog
            )
        }
    }
}
