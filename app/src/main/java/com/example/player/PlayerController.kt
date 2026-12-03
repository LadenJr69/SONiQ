package com.example.player

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.example.data.SettingsDataStore
import com.example.model.PlaybackState
import com.example.model.RepeatModeOption
import com.example.model.Song
import com.example.service.CadencePlaybackService
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PlayerController(
    private val context: Context,
    private val settings: SettingsDataStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var positionJob: Job? = null
    private var hasRestoredSession = false

    private var songLookup: Map<Long, Song> = emptyMap()
    private var pendingPlayRequest: Triple<List<Song>, Int, Boolean>? = null
    private var lastSnapshotKey: String = ""
    private var lastSnapshotSavedAtMs: Long = 0L

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    fun updateCatalogLookup(songs: List<Song>) {
        songLookup = songs.associateBy { it.id }
        val currentQueue = _playbackState.value.queue.map { old -> songLookup[old.id] ?: old }
        val currentSong = _playbackState.value.currentSong?.let { songLookup[it.id] ?: it }
        _playbackState.update { it.copy(queue = currentQueue, currentSong = currentSong) }

        if (!hasRestoredSession && songs.isNotEmpty() && mediaController != null) {
            restoreLastSessionIfEmpty(songs)
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        runCatching {
            val sessionToken = SessionToken(context, ComponentName(context, CadencePlaybackService::class.java))
            val future = MediaController.Builder(context, sessionToken).buildAsync()
            controllerFuture = future
            future.addListener(
                {
                    runCatching {
                        val controller = future.get()
                        mediaController = controller
                        attachListener(controller)
                        syncStateFromController(controller)
                        val pending = pendingPlayRequest
                        if (pending != null) {
                            pendingPlayRequest = null
                            playSongs(pending.first, pending.second, pending.third)
                        } else if (songLookup.isNotEmpty() && !hasRestoredSession) {
                            restoreLastSessionIfEmpty(songLookup.values.toList())
                        }
                        startPositionTicker()
                    }.onFailure {
                        controllerFuture = null
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }.onFailure {
            controllerFuture = null
        }
    }

    private fun attachListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                syncStateFromController(controller)
            }
        })
    }

    private fun syncStateFromController(controller: MediaController) {
        val queue = (0 until controller.mediaItemCount).mapNotNull { idx ->
            val item = controller.getMediaItemAt(idx)
            val id = item.mediaId.toLongOrNull() ?: return@mapNotNull null
            songLookup[id] ?: songFromMediaItem(id, item)
        }
        val currentIdx = controller.currentMediaItemIndex.takeIf { it in queue.indices } ?: -1
        val currentSong = queue.getOrNull(currentIdx)
        val repeatOption = when (controller.repeatMode) {
            Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
            Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
            else -> RepeatModeOption.OFF
        }
        val pos = controller.currentPosition.coerceAtLeast(0L)
        _positionMs.value = pos

        _playbackState.update {
            it.copy(
                currentSong = currentSong,
                queue = queue,
                currentIndex = currentIdx,
                isPlaying = controller.isPlaying,
                positionMs = pos,
                durationMs = controller.duration.coerceAtLeast(currentSong?.durationMs ?: 0L),
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = repeatOption,
                playbackSpeed = controller.playbackParameters.speed,
                isConnected = true
            )
        }
        persistCurrentPlaybackSnapshot(force = false)
    }

    private fun startPositionTicker() {
        positionJob?.cancel()
        positionJob = scope.launch {
            while (true) {
                val controller = mediaController
                if (controller != null && controller.isPlaying) {
                    _positionMs.value = controller.currentPosition.coerceAtLeast(0L)
                }
                delay(250L)
            }
        }
    }

    private fun restoreLastSessionIfEmpty(availableSongs: List<Song>) {
        val controller = mediaController ?: return
        hasRestoredSession = true
        if (controller.mediaItemCount > 0) return

        scope.launch {
            val prefs = settings.preferences.first()
            val byId = availableSongs.associateBy { it.id }
            val restoredQueue = prefs.lastQueueIds.mapNotNull { byId[it] }
            if (restoredQueue.isNotEmpty()) {
                val startIdx = restoredQueue.indexOfFirst { it.id == prefs.lastSongId }.coerceAtLeast(0)
                val items = restoredQueue.map { it.toMediaItem() }
                controller.setMediaItems(items, startIdx, prefs.lastPositionMs.coerceAtLeast(0L))
                controller.shuffleModeEnabled = prefs.shuffleEnabled
                controller.repeatMode = when (prefs.repeatMode) {
                    RepeatModeOption.OFF -> Player.REPEAT_MODE_OFF
                    RepeatModeOption.ALL -> Player.REPEAT_MODE_ALL
                    RepeatModeOption.ONE -> Player.REPEAT_MODE_ONE
                }
                controller.playbackParameters = PlaybackParameters(prefs.playbackSpeed)
                controller.prepare()
                controller.pause()
                syncStateFromController(controller)
            }
        }
    }

    fun playSongs(songs: List<Song>, startIndex: Int = 0, shuffle: Boolean = false) {
        if (songs.isEmpty()) return
        val controller = mediaController
        if (controller == null) {
            pendingPlayRequest = Triple(songs, startIndex, shuffle)
            connect()
            return
        }
        val safeIdx = startIndex.coerceIn(0, songs.lastIndex)
        controller.shuffleModeEnabled = shuffle
        controller.setMediaItems(songs.map { it.toMediaItem() }, safeIdx, 0L)
        controller.prepare()
        controller.play()
        syncStateFromController(controller)
    }

    fun playSingleSong(song: Song) {
        val existingIdx = _playbackState.value.queue.indexOfFirst { it.id == song.id }
        if (existingIdx >= 0) {
            skipToQueueIndex(existingIdx)
        } else {
            playSongs(listOf(song), 0)
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: run {
            connect()
            return
        }
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                controller.prepare()
            }
            controller.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val target = positionMs.coerceAtLeast(0L)
        controller.seekTo(target)
        _positionMs.value = target
        _playbackState.update { it.copy(positionMs = target) }
    }

    fun skipNext() {
        val controller = mediaController ?: return
        if (controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            if (!controller.isPlaying) controller.play()
        }
    }

    fun skipPrevious() {
        val controller = mediaController ?: return
        if (controller.currentPosition > 3000L) {
            controller.seekTo(0L)
            _positionMs.value = 0L
        } else if (controller.hasPreviousMediaItem()) {
            controller.seekToPreviousMediaItem()
        } else {
            controller.seekTo(0L)
            _positionMs.value = 0L
        }
    }

    fun toggleShuffle() {
        val controller = mediaController ?: return
        controller.shuffleModeEnabled = !controller.shuffleModeEnabled
        syncStateFromController(controller)
    }

    fun cycleRepeatMode() {
        val controller = mediaController ?: return
        controller.repeatMode = when (controller.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        syncStateFromController(controller)
    }

    fun setPlaybackSpeed(speed: Float) {
        val controller = mediaController ?: return
        val clamped = speed.coerceIn(0.5f, 2.0f)
        controller.playbackParameters = PlaybackParameters(clamped)
        scope.launch { settings.setPlaybackSpeed(clamped) }
        syncStateFromController(controller)
    }

    fun addToQueue(songs: List<Song>) {
        val controller = mediaController ?: return
        if (songs.isEmpty()) return
        if (controller.mediaItemCount == 0) {
            playSongs(songs, 0)
        } else {
            controller.addMediaItems(songs.map { it.toMediaItem() })
            syncStateFromController(controller)
        }
    }

    fun playNext(song: Song) {
        val controller = mediaController ?: return
        if (controller.mediaItemCount == 0) {
            playSongs(listOf(song), 0)
            return
        }
        val insertIndex = (controller.currentMediaItemIndex + 1).coerceIn(0, controller.mediaItemCount)
        controller.addMediaItem(insertIndex, song.toMediaItem())
        syncStateFromController(controller)
    }

    fun removeFromQueue(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.removeMediaItem(index)
            syncStateFromController(controller)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val controller = mediaController ?: return
        val count = controller.mediaItemCount
        if (fromIndex in 0 until count && toIndex in 0 until count && fromIndex != toIndex) {
            controller.moveMediaItem(fromIndex, toIndex)
            syncStateFromController(controller)
        }
    }

    fun skipToQueueIndex(index: Int) {
        val controller = mediaController ?: return
        if (index in 0 until controller.mediaItemCount) {
            controller.seekTo(index, 0L)
            if (!controller.isPlaying) controller.play()
        }
    }

    fun clearQueue() {
        val controller = mediaController ?: return
        controller.clearMediaItems()
        syncStateFromController(controller)
    }

    fun startSleepTimer(minutes: Int, stopAfterCurrentTrack: Boolean) {
        val controller = mediaController ?: return
        val args = Bundle().apply {
            putInt(CadencePlaybackService.ARG_MINUTES, minutes)
            putBoolean(CadencePlaybackService.ARG_STOP_AFTER_TRACK, stopAfterCurrentTrack)
        }
        controller.sendCustomCommand(
            SessionCommand(CadencePlaybackService.CUSTOM_CMD_START_SLEEP_TIMER, Bundle.EMPTY),
            args
        )
    }

    fun cancelSleepTimer() {
        mediaController?.sendCustomCommand(
            SessionCommand(CadencePlaybackService.CUSTOM_CMD_CANCEL_SLEEP_TIMER, Bundle.EMPTY),
            Bundle.EMPTY
        )
    }

    fun resetSleepTimer() {
        mediaController?.sendCustomCommand(
            SessionCommand(CadencePlaybackService.CUSTOM_CMD_RESET_SLEEP_TIMER, Bundle.EMPTY),
            Bundle.EMPTY
        )
    }

    fun setSleepTimerStopAfterTrack(enabled: Boolean) {
        val args = Bundle().apply {
            putBoolean(CadencePlaybackService.ARG_STOP_AFTER_TRACK, enabled)
        }
        mediaController?.sendCustomCommand(
            SessionCommand(CadencePlaybackService.CUSTOM_CMD_SET_STOP_AFTER_TRACK, Bundle.EMPTY),
            args
        )
    }

    fun persistCurrentPlaybackSnapshot(force: Boolean = true) {
        val state = _playbackState.value
        val currentId = state.currentSong?.id ?: return
        val queueIds = state.queue.map { it.id }
        val key = "$currentId|${queueIds.hashCode()}|${state.shuffleEnabled}|${state.repeatMode}|${state.isPlaying}"
        val now = System.currentTimeMillis()
        if (!force && key == lastSnapshotKey && (now - lastSnapshotSavedAtMs) < 2500L) {
            return
        }
        lastSnapshotKey = key
        lastSnapshotSavedAtMs = now
        val posMs = _positionMs.value
        scope.launch(Dispatchers.IO) {
            settings.savePlaybackResumption(
                songId = currentId,
                positionMs = posMs,
                queueIds = queueIds,
                shuffle = state.shuffleEnabled,
                repeat = state.repeatMode
            )
        }
    }

    private fun Song.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .apply {
                if (albumArtUri.isNotBlank()) {
                    setArtworkUri(albumArtUri.toUri())
                }
            }
            .build()
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun songFromMediaItem(id: Long, item: MediaItem): Song {
        val md = item.mediaMetadata
        return Song(
            id = id,
            title = md.title?.toString().orEmpty().ifBlank { "Unknown Track" },
            artist = md.artist?.toString().orEmpty().ifBlank { "Unknown Artist" },
            album = md.albumTitle?.toString().orEmpty().ifBlank { "Unknown Album" },
            albumId = -1L,
            durationMs = 0L,
            path = "",
            contentUri = item.localConfiguration?.uri?.toString().orEmpty(),
            albumArtUri = md.artworkUri?.toString().orEmpty(),
            folderPath = "",
            folderName = ""
        )
    }

    fun release() {
        persistCurrentPlaybackSnapshot(force = true)
        positionJob?.cancel()
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}
