package com.example

import android.view.HapticFeedbackConstants
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.model.PlaybackState
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.ui.components.CadenceHaptics
import com.example.ui.components.MiniPlayerBar
import com.example.ui.players.PlayerCallbacks
import com.example.ui.players.PrimaryTransportRow
import com.example.ui.players.RectangularBPlayerLayout
import com.example.ui.theme.CadenceTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-420dpi")
class PlayerHapticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @After
    fun tearDown() {
        CadenceHaptics.testObserver = null
    }

    private fun sampleSong() = Song(
        id = 1L,
        title = "Midnight Echoes",
        artist = "Cadence Studio",
        album = "Nocturne",
        albumId = 10L,
        durationMs = 210_000L,
        path = "/music/midnight.mp3",
        contentUri = "content://media/external/audio/media/1",
        albumArtUri = "",
        folderPath = "/music",
        folderName = "music"
    )

    private fun noopCallbacks(
        onTogglePlayPause: () -> Unit = {},
        onNext: () -> Unit = {},
        onPrevious: () -> Unit = {}
    ) = PlayerCallbacks(
        onCollapse = {},
        onTogglePlayPause = onTogglePlayPause,
        onSeekTo = {},
        onNext = onNext,
        onPrevious = onPrevious,
        onToggleShuffle = {},
        onCycleRepeat = {},
        onToggleFavorite = {},
        onOpenQueue = {},
        onOpenEqualizer = {},
        onOpenLyricsEditor = {},
        onOpenSleepTimer = {},
        onOpenLayoutSelector = {},
        onOpenAddToPlaylist = {},
        onChangeSpeed = {}
    )

    @Test
    fun `mini player triggers distinct haptics for play pause and skip next`() {
        val recorded = mutableListOf<Int>()
        CadenceHaptics.testObserver = { recorded += it }
        val song = sampleSong()
        val positionFlow = MutableStateFlow(15_000L)
        var toggles = 0
        var skips = 0

        composeRule.setContent {
            CadenceTheme {
                MiniPlayerBar(
                    playbackState = PlaybackState(currentSong = song, isPlaying = false, durationMs = 210_000L),
                    positionMsFlow = positionFlow,
                    onOpenFullPlayer = {},
                    onTogglePlayPause = { toggles++ },
                    onSkipNext = { skips++ },
                    onSkipPrevious = {},
                    onOpenQueue = {}
                )
            }
        }

        composeRule.onNodeWithTag("mini_player_play_pause").performClick()
        composeRule.onNodeWithTag("mini_player_next").performClick()
        composeRule.waitForIdle()

        assertEquals(1, toggles)
        assertEquals(1, skips)
        assertEquals(
            listOf(HapticFeedbackConstants.CONFIRM, HapticFeedbackConstants.VIRTUAL_KEY),
            recorded
        )
    }

    @Test
    fun `primary transport row triggers play pause and skip haptics`() {
        val recorded = mutableListOf<Int>()
        CadenceHaptics.testObserver = { recorded += it }
        var toggles = 0
        var nexts = 0
        var prevs = 0

        composeRule.setContent {
            CadenceTheme {
                PrimaryTransportRow(
                    playbackState = PlaybackState(currentSong = sampleSong(), isPlaying = true),
                    callbacks = noopCallbacks(
                        onTogglePlayPause = { toggles++ },
                        onNext = { nexts++ },
                        onPrevious = { prevs++ }
                    )
                )
            }
        }

        composeRule.onNodeWithTag("player_previous_button").performClick()
        composeRule.onNodeWithTag("player_play_pause_button").performClick()
        composeRule.onNodeWithTag("player_next_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, prevs)
        assertEquals(1, toggles)
        assertEquals(1, nexts)
        assertEquals(
            listOf(
                HapticFeedbackConstants.VIRTUAL_KEY,
                HapticFeedbackConstants.CLOCK_TICK,
                HapticFeedbackConstants.VIRTUAL_KEY
            ),
            recorded
        )
    }

    @Test
    fun `rectangular b player layout triggers haptics on transport controls`() {
        val recorded = mutableListOf<Int>()
        CadenceHaptics.testObserver = { recorded += it }
        val song = sampleSong()

        composeRule.setContent {
            CadenceTheme {
                RectangularBPlayerLayout(
                    song = song,
                    playbackState = PlaybackState(currentSong = song, isPlaying = false, durationMs = 210_000L),
                    sleepTimerState = SleepTimerState(),
                    callbacks = noopCallbacks(),
                    onShowSpeedDialog = {}
                )
            }
        }

        composeRule.onNodeWithTag("player_play_pause_button").performClick()
        composeRule.onNodeWithTag("player_next_button").performClick()
        composeRule.onNodeWithTag("player_previous_button").performClick()
        composeRule.waitForIdle()

        assertEquals(
            listOf(
                HapticFeedbackConstants.CONFIRM,
                HapticFeedbackConstants.VIRTUAL_KEY,
                HapticFeedbackConstants.VIRTUAL_KEY
            ),
            recorded
        )
    }
}
