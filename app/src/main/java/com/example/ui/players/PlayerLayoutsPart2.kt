package com.example.ui.players

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lyrics.LrcParser
import com.example.model.LyricsState
import com.example.model.PlaybackState
import com.example.model.PlayerLayoutStyle
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.CadenceHaptics
import com.example.ui.theme.CadenceGlass
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// 5. Rectangular Player C (Asymmetric Frame + Side Action Rail)
@Composable
fun RectangularCPlayerLayout(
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
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.RECTANGULAR_C,
            sleepTimerState = sleepTimerState,
            onCollapse = callbacks.onCollapse,
            onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
            onOpenSleepTimer = callbacks.onOpenSleepTimer
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val artWidth = min(maxWidth, maxHeight * 0.86f).coerceAtMost(310.dp)
                val artHeight = (artWidth / 0.86f).coerceAtMost(maxHeight * 0.96f)
                AlbumArtImage(
                    artworkUri = song.albumArtUri,
                    contentDescription = "${song.title} album art",
                    modifier = Modifier
                        .width(artHeight * 0.86f)
                        .height(artHeight),
                    shape = RoundedCornerShape(16.dp),
                    targetSizePx = 800
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CadenceGlass.containerColor(elevated = true),
                border = CadenceGlass.cardBorder(),
                modifier = Modifier.width(56.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = {
                        CadenceHaptics.performModeToggle(view)
                        callbacks.onToggleFavorite(song)
                    }) {
                        Icon(
                            if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (song.isFavorite) cs.primary else cs.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = callbacks.onOpenLyricsEditor) {
                        Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = callbacks.onOpenEqualizer) {
                        Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizer", tint = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = onShowSpeedDialog) {
                        Icon(Icons.Rounded.Speed, contentDescription = "Speed", tint = cs.onSurfaceVariant)
                    }
                    IconButton(onClick = callbacks.onOpenQueue) {
                        Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = "Queue", tint = cs.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = song.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${song.artist} • ${song.album}",
            style = MaterialTheme.typography.bodyMedium,
            color = cs.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(12.dp))
        PlayerSeekBar(
            positionMsFlow = positionMsFlow,
            durationMs = playbackState.durationMs,
            onSeekTo = callbacks.onSeekTo
        )
        Spacer(modifier = Modifier.height(12.dp))
        PrimaryTransportRow(
            playbackState = playbackState,
            callbacks = callbacks,
            playButtonShape = RoundedCornerShape(22.dp),
            playButtonSize = 72.dp
        )
        Spacer(modifier = Modifier.height(14.dp))
    }
}

// 6. Round Rectangular Player (Sculpted 28dp Card + Tonal Control Dock)
@Composable
fun RoundRectangularPlayerLayout(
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
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.ROUND_RECTANGULAR,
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
            val side = min(maxWidth * 0.84f, maxHeight * 0.94f).coerceAtMost(320.dp)
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = CadenceGlass.containerColor(),
                border = CadenceGlass.cardBorder(),
                modifier = Modifier.size(side)
            ) {
                Box(modifier = Modifier.padding(10.dp)) {
                    AlbumArtImage(
                        artworkUri = song.albumArtUri,
                        contentDescription = "${song.title} album art",
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(24.dp),
                        targetSizePx = 800
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = CadenceGlass.containerColor(elevated = true),
            border = CadenceGlass.cardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                SongTitleFavoriteRow(
                    song = song,
                    onToggleFavorite = { callbacks.onToggleFavorite(song) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                PlayerSeekBar(
                    positionMsFlow = positionMsFlow,
                    durationMs = playbackState.durationMs,
                    onSeekTo = callbacks.onSeekTo
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrimaryTransportRow(
                    playbackState = playbackState,
                    callbacks = callbacks,
                    playButtonShape = RoundedCornerShape(18.dp),
                    playButtonSize = 62.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                PlayerQuickActionsRow(
                    song = song,
                    playbackSpeed = playbackState.playbackSpeed,
                    callbacks = callbacks,
                    onShowSpeedDialog = onShowSpeedDialog
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

// 7. Vinyl Player (Spinning Turntable Disc + Animated Tonearm)
@Composable
fun VinylPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    val spinRotation = remember { Animatable(0f) }
    LaunchedEffect(playbackState.isPlaying, song.id) {
        if (playbackState.isPlaying) {
            while (true) {
                val start = spinRotation.value % 360f
                spinRotation.snapTo(start)
                spinRotation.animateTo(
                    targetValue = start + 360f,
                    animationSpec = tween(durationMillis = 9000, easing = LinearEasing)
                )
            }
        }
    }
    val tonearmRotation by animateFloatAsState(
        targetValue = if (playbackState.isPlaying) 24f else 0f,
        animationSpec = tween(durationMillis = 420),
        label = "tonearm_angle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.VINYL,
            sleepTimerState = sleepTimerState,
            onCollapse = callbacks.onCollapse,
            onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
            onOpenSleepTimer = callbacks.onOpenSleepTimer
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            val discSize = min(maxWidth * 0.84f, maxHeight * 0.94f).coerceAtMost(310.dp)
            Box(
                modifier = Modifier.size(discSize),
                contentAlignment = Alignment.Center
            ) {
            // Vinyl grooves & spinning disc (GPU graphicsLayer rotation)
            Box(
                modifier = Modifier
                    .fillMaxSize(0.88f)
                    .graphicsLayer { rotationZ = spinRotation.value },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    drawCircle(color = Color(0xFF09090B), radius = radius)
                    val grooveRadii = listOf(0.92f, 0.84f, 0.76f, 0.68f, 0.60f)
                    grooveRadii.forEach { factor ->
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = radius * factor,
                            style = Stroke(width = 2f)
                        )
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.32f),
                        radius = radius * 0.98f,
                        style = Stroke(width = 2.5f)
                    )
                }

                AlbumArtImage(
                    artworkUri = song.albumArtUri,
                    contentDescription = "${song.title} vinyl label",
                    modifier = Modifier.fillMaxSize(0.46f),
                    shape = CircleShape,
                    targetSizePx = 420
                )

                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(cs.background)
                )
            }

            // Animated monochrome turntable tonearm in top-right
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pivot = Offset(size.width * 0.90f, size.height * 0.12f)
                rotate(degrees = tonearmRotation, pivot = pivot) {
                    drawLine(
                        color = Color(0xFFEAEAEF),
                        start = pivot,
                        end = Offset(size.width * 0.72f, size.height * 0.48f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = cs.primary,
                        radius = 16f,
                        center = pivot
                    )
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(size.width * 0.69f, size.height * 0.46f),
                        size = androidx.compose.ui.geometry.Size(18f, 28f)
                    )
                }
            }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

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
            playButtonSize = 68.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        PlayerQuickActionsRow(
            song = song,
            playbackSpeed = playbackState.playbackSpeed,
            callbacks = callbacks,
            onShowSpeedDialog = onShowSpeedDialog
        )
        Spacer(modifier = Modifier.height(10.dp))
    }
}

// 8. Lyrics-Integrated Player
@Composable
fun LyricsIntegratedPlayerLayout(
    song: Song,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    lyricsState: LyricsState,
    lyricsFontSizeSp: Int,
    showTimestamps: Boolean,
    callbacks: PlayerCallbacks,
    onShowSpeedDialog: () -> Unit,
    positionMsFlow: StateFlow<Long> = MutableStateFlow(playbackState.positionMs)
) {
    val cs = MaterialTheme.colorScheme
    val view = LocalView.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        PlayerTopBar(
            currentStyle = PlayerLayoutStyle.LYRICS,
            sleepTimerState = sleepTimerState,
            onCollapse = callbacks.onCollapse,
            onOpenLayoutSelector = callbacks.onOpenLayoutSelector,
            onOpenSleepTimer = callbacks.onOpenSleepTimer
        )

        // Compact Track Header
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CadenceGlass.containerColor(elevated = true),
            border = CadenceGlass.cardBorder(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtImage(
                    artworkUri = song.albumArtUri,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    targetSizePx = 192
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${song.artist} • ${lyricsState.source.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = {
                    CadenceHaptics.performModeToggle(view)
                    callbacks.onToggleFavorite(song)
                }) {
                    Icon(
                        if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (song.isFavorite) cs.primary else cs.onSurfaceVariant
                    )
                }
                IconButton(onClick = callbacks.onOpenLyricsEditor) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit or sync lyrics", tint = cs.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Synchronized Lyrics Stage (isolated position collection)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CadenceGlass.containerColor(),
            border = CadenceGlass.cardBorder(),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            SyncedLyricsStage(
                positionMsFlow = positionMsFlow,
                lyricsState = lyricsState,
                lyricsFontSizeSp = lyricsFontSizeSp,
                showTimestamps = showTimestamps,
                callbacks = callbacks
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        PlayerSeekBar(
            positionMsFlow = positionMsFlow,
            durationMs = playbackState.durationMs,
            onSeekTo = callbacks.onSeekTo
        )
        Spacer(modifier = Modifier.height(8.dp))
        PrimaryTransportRow(
            playbackState = playbackState,
            callbacks = callbacks,
            playButtonSize = 60.dp
        )
        Spacer(modifier = Modifier.height(6.dp))
        PlayerQuickActionsRow(
            song = song,
            playbackSpeed = playbackState.playbackSpeed,
            callbacks = callbacks,
            onShowSpeedDialog = onShowSpeedDialog
        )
    }
}

@Composable
private fun SyncedLyricsStage(
    positionMsFlow: StateFlow<Long>,
    lyricsState: LyricsState,
    lyricsFontSizeSp: Int,
    showTimestamps: Boolean,
    callbacks: PlayerCallbacks
) {
    val cs = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val livePosMs by positionMsFlow.collectAsStateWithLifecycle()
    val activeIdx = if (lyricsState.isSynced) {
        LrcParser.activeLineIndex(
            lines = lyricsState.lines,
            positionMs = livePosMs,
            syncOffsetMs = lyricsState.syncOffsetMs
        )
    } else -1

    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0) {
            listState.animateScrollToItem((activeIdx - 2).coerceAtLeast(0))
        }
    }

    when {
        lyricsState.isSynced && lyricsState.lines.isNotEmpty() -> {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("lyrics_player_synced_list")
            ) {
                itemsIndexed(lyricsState.lines) { idx, line ->
                    val isActive = idx == activeIdx
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val seekTarget = (line.timestampMs - lyricsState.syncOffsetMs)
                                    .coerceAtLeast(0L)
                                callbacks.onSeekTo(seekTarget)
                            }
                            .padding(vertical = 4.dp, horizontal = 6.dp)
                    ) {
                        if (showTimestamps) {
                            Text(
                                text = FormatUtils.formatLrcTimestamp(line.timestampMs),
                                style = CadenceMonoStyle,
                                color = if (isActive) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.72f)
                            )
                        }
                        Text(
                            text = line.text,
                            fontSize = if (isActive) (lyricsFontSizeSp + 3).sp else lyricsFontSizeSp.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isActive) cs.primary else Color.White.copy(alpha = 0.78f),
                            lineHeight = (lyricsFontSizeSp + 8).sp
                        )
                    }
                }
            }
        }
        lyricsState.plainLines.isNotEmpty() -> {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(lyricsState.plainLines) { _, line ->
                    Text(
                        text = line,
                        fontSize = lyricsFontSizeSp.sp,
                        color = cs.onSurface.copy(alpha = 0.92f),
                        lineHeight = (lyricsFontSizeSp + 7).sp
                    )
                }
            }
        }
        else -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lyrics,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No Lyrics Found for Track",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Import a local .lrc file or paste & tap-to-sync your own lyrics.",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = callbacks.onOpenLyricsEditor) {
                    Text("Import / Edit Lyrics")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = callbacks.onOpenLayoutSelector) {
                    Text("Switch Player Layout")
                }
            }
        }
    }
}
