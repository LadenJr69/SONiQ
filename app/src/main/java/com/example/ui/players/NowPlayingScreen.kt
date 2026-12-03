package com.example.ui.players

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.data.UserPreferencesSnapshot
import com.example.model.LyricsState
import com.example.model.PlaybackState
import com.example.model.PlayerLayoutStyle
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.ui.components.EmptyLibraryState
import com.example.ui.theme.CadenceThemeBackdrop
import kotlinx.coroutines.flow.StateFlow

@Composable
fun NowPlayingScreen(
    playbackState: PlaybackState,
    positionMsFlow: StateFlow<Long>,
    preferences: UserPreferencesSnapshot,
    sleepTimerState: SleepTimerState,
    lyricsState: LyricsState,
    onCollapse: () -> Unit,
    onSelectLayoutStyle: (PlayerLayoutStyle) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenLyricsEditor: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenAddToPlaylist: (Song) -> Unit,
    onChangeSpeed: (Float) -> Unit
) {
    BackHandler { onCollapse() }

    var showLayoutSelector by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    val callbacks = remember(
        onCollapse,
        onTogglePlayPause,
        onSeekTo,
        onNext,
        onPrevious,
        onToggleShuffle,
        onCycleRepeat,
        onToggleFavorite,
        onOpenQueue,
        onOpenEqualizer,
        onOpenLyricsEditor,
        onOpenSleepTimer,
        onOpenAddToPlaylist,
        onChangeSpeed
    ) {
        PlayerCallbacks(
            onCollapse = onCollapse,
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onNext = onNext,
            onPrevious = onPrevious,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onToggleFavorite = onToggleFavorite,
            onOpenQueue = onOpenQueue,
            onOpenEqualizer = onOpenEqualizer,
            onOpenLyricsEditor = onOpenLyricsEditor,
            onOpenSleepTimer = onOpenSleepTimer,
            onOpenLayoutSelector = { showLayoutSelector = true },
            onOpenAddToPlaylist = onOpenAddToPlaylist,
            onChangeSpeed = onChangeSpeed
        )
    }

    CadenceThemeBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val song = playbackState.currentSong
            if (song == null) {
                EmptyLibraryState(
                    title = "Nothing Spinning Yet",
                    subtitle = "Pick any track from your library to open the full player.",
                    primaryActionLabel = "Back to Library",
                    onPrimaryAction = onCollapse
                )
            } else {
                when (preferences.playerLayout) {
                    PlayerLayoutStyle.FULL -> FullPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.OVAL -> OvalPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.RECTANGULAR -> RectangularPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.RECTANGULAR_B -> RectangularBPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.RECTANGULAR_C -> RectangularCPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.ROUND_RECTANGULAR -> RoundRectangularPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.VINYL -> VinylPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                    PlayerLayoutStyle.LYRICS -> LyricsIntegratedPlayerLayout(
                        song = song,
                        playbackState = playbackState,
                        positionMsFlow = positionMsFlow,
                        sleepTimerState = sleepTimerState,
                        lyricsState = lyricsState,
                        lyricsFontSizeSp = preferences.lyricsFontSizeSp,
                        showTimestamps = preferences.lyricsShowTimestamps,
                        callbacks = callbacks,
                        onShowSpeedDialog = { showSpeedDialog = true }
                    )
                }
            }
        }
    }

    if (showLayoutSelector) {
        PlayerLayoutSelectorSheet(
            currentStyle = preferences.playerLayout,
            onSelectStyle = onSelectLayoutStyle,
            onDismiss = { showLayoutSelector = false }
        )
    }

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            currentSpeed = playbackState.playbackSpeed,
            onDismiss = { showSpeedDialog = false },
            onSelectSpeed = onChangeSpeed
        )
    }
}
