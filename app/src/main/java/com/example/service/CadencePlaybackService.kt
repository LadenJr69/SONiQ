package com.example.service

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.CadenceApplication
import com.example.MainActivity
import com.example.widgets.WidgetUpdateCoordinator
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class CadencePlaybackService : MediaSessionService() {

    private var exoPlayer: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var crossfadeJob: Job? = null
    private var pendingStopAfterTrack: Boolean = false
    @Volatile
    private var cachedCrossfadeSec: Int = 0
    @Volatile
    private var lastWidgetKey: String = ""

    companion object {
        const val EXTRA_OPEN_PLAYER = "extra_open_player"
        const val CUSTOM_CMD_START_SLEEP_TIMER = "cadence.cmd.START_SLEEP_TIMER"
        const val CUSTOM_CMD_CANCEL_SLEEP_TIMER = "cadence.cmd.CANCEL_SLEEP_TIMER"
        const val CUSTOM_CMD_RESET_SLEEP_TIMER = "cadence.cmd.RESET_SLEEP_TIMER"
        const val CUSTOM_CMD_SET_STOP_AFTER_TRACK = "cadence.cmd.SET_STOP_AFTER_TRACK"
        const val ARG_MINUTES = "minutes"
        const val ARG_STOP_AFTER_TRACK = "stop_after_track"
    }

    override fun onCreate() {
        super.onCreate()
        val app = application as CadenceApplication

        serviceScope.launch(Dispatchers.Default) {
            runCatching {
                app.repository.preferences
                    .map { it.crossfadeSeconds }
                    .distinctUntilChanged()
                    .collectLatest { cachedCrossfadeSec = it }
            }
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        exoPlayer = player

        app.bindSleepTimerController(
            SleepTimerController(serviceScope) {
                val currentPlayer = exoPlayer ?: return@SleepTimerController
                if (app.sleepTimerState.value.stopAfterCurrentTrack && currentPlayer.isPlaying) {
                    pendingStopAfterTrack = true
                } else {
                    currentPlayer.pause()
                    pendingStopAfterTrack = false
                }
            }
        )

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (audioSessionId > 0) {
                    app.audioEffectsManager.attachToAudioSession(audioSessionId)
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateWidgetsNow()
                if (isPlaying) {
                    startCrossfadeWatcher(app)
                } else {
                    crossfadeJob?.cancel()
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (pendingStopAfterTrack && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    pendingStopAfterTrack = false
                    player.pause()
                }
                player.volume = 1f
                mediaItem?.mediaId?.toLongOrNull()?.let { songId ->
                    serviceScope.launch(Dispatchers.IO) {
                        app.repository.recordSongPlayed(songId)
                    }
                }
                updateWidgetsNow()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED && pendingStopAfterTrack) {
                    pendingStopAfterTrack = false
                    player.pause()
                }
                updateWidgetsNow()
            }
        })

        val openPlayerIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_PLAYER, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            1001,
            openPlayerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val callback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo
            ): MediaSession.ConnectionResult {
                val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                    .buildUpon()
                    .add(SessionCommand(CUSTOM_CMD_START_SLEEP_TIMER, Bundle.EMPTY))
                    .add(SessionCommand(CUSTOM_CMD_CANCEL_SLEEP_TIMER, Bundle.EMPTY))
                    .add(SessionCommand(CUSTOM_CMD_RESET_SLEEP_TIMER, Bundle.EMPTY))
                    .add(SessionCommand(CUSTOM_CMD_SET_STOP_AFTER_TRACK, Bundle.EMPTY))
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle
            ): ListenableFuture<SessionResult> {
                when (customCommand.customAction) {
                    CUSTOM_CMD_START_SLEEP_TIMER -> {
                        val mins = args.getInt(ARG_MINUTES, 15)
                        val stopAfter = args.getBoolean(ARG_STOP_AFTER_TRACK, false)
                        app.sleepTimerController?.startTimer(mins, stopAfter)
                    }
                    CUSTOM_CMD_CANCEL_SLEEP_TIMER -> {
                        pendingStopAfterTrack = false
                        app.sleepTimerController?.cancelTimer()
                    }
                    CUSTOM_CMD_RESET_SLEEP_TIMER -> {
                        pendingStopAfterTrack = false
                        app.sleepTimerController?.resetTimer()
                    }
                    CUSTOM_CMD_SET_STOP_AFTER_TRACK -> {
                        val stopAfter = args.getBoolean(ARG_STOP_AFTER_TRACK, false)
                        app.sleepTimerController?.setStopAfterCurrentTrack(stopAfter)
                    }
                }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
        }

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .setCallback(callback)
            .build()

        setMediaNotificationProvider(DefaultMediaNotificationProvider.Builder(this).build())
    }

    private fun startCrossfadeWatcher(app: CadenceApplication) {
        crossfadeJob?.cancel()
        crossfadeJob = serviceScope.launch {
            while (true) {
                val player = exoPlayer ?: break
                val crossfadeSec = cachedCrossfadeSec
                if (crossfadeSec > 0 && player.isPlaying && player.hasNextMediaItem()) {
                    val duration = player.duration
                    val pos = player.currentPosition
                    if (duration > 0L && pos > 0L) {
                        val remainingMs = duration - pos
                        val fadeMs = crossfadeSec * 1000L
                        if (remainingMs in 1L..fadeMs) {
                            val ratio = (remainingMs.toFloat() / fadeMs.toFloat()).coerceIn(0.15f, 1f)
                            player.volume = ratio
                        } else if (pos < fadeMs / 2) {
                            val ratio = (pos.toFloat() / (fadeMs / 2f).coerceAtLeast(1f)).coerceIn(0.25f, 1f)
                            player.volume = ratio
                        } else if (player.volume != 1f) {
                            player.volume = 1f
                        }
                    }
                } else if (player.volume != 1f) {
                    player.volume = 1f
                }
                delay(200L)
            }
        }
    }

    private fun updateWidgetsNow() {
        val player = exoPlayer ?: return
        val metadata = player.currentMediaItem?.mediaMetadata
        val title = metadata?.title?.toString().orEmpty()
        val artist = metadata?.artist?.toString().orEmpty()
        val artworkUri = metadata?.artworkUri?.toString().orEmpty()
        val songId = player.currentMediaItem?.mediaId?.toLongOrNull() ?: -1L
        val isPlaying = player.isPlaying
        val key = "$songId|$title|$artist|$artworkUri|$isPlaying"
        if (key == lastWidgetKey) return
        lastWidgetKey = key
        serviceScope.launch(Dispatchers.IO) {
            WidgetUpdateCoordinator.updateAllWidgets(
                context = applicationContext,
                songId = songId,
                title = title,
                artist = artist,
                artworkUri = artworkUri,
                isPlaying = isPlaying
            )
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = exoPlayer
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        crossfadeJob?.cancel()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        exoPlayer = null
        (application as CadenceApplication).audioEffectsManager.releaseEffects()
        serviceScope.cancel()
        super.onDestroy()
    }
}
