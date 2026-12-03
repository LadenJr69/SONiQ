package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.CadenceApplication
import com.example.data.UserPreferencesSnapshot
import com.example.lyrics.LrcParser
import com.example.lyrics.OnlineLyricsLookupResult
import com.example.model.Album
import com.example.model.AppThemeMode
import com.example.model.Artist
import com.example.model.ColorThemePreset
import com.example.model.EqPreset
import com.example.model.EqualizerState
import com.example.model.Folder
import com.example.model.Genre
import com.example.model.ImageThemePreset
import com.example.model.LyricLine
import com.example.model.LyricsSource
import com.example.model.LyricsState
import com.example.model.PlaybackState
import com.example.model.PlayerLayoutStyle
import com.example.model.Playlist
import com.example.model.SearchResults
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.model.SongSortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as CadenceApplication
    private val repository = app.repository
    private val playerController = app.playerController
    private val audioEffectsManager = app.audioEffectsManager

    val songs: StateFlow<List<Song>> = repository.allVisibleSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSongsUnfiltered: StateFlow<List<Song>> = repository.allSongsUnfiltered
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenSongs: StateFlow<List<Song>> = repository.hiddenSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<Song>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayedSongs: StateFlow<List<Song>> = repository.recentlyPlayedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayedSongs: StateFlow<List<Song>> = repository.mostPlayedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albums: StateFlow<List<Album>> = repository.albums
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artists: StateFlow<List<Artist>> = repository.artists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val folders: StateFlow<List<Folder>> = repository.folders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val genres: StateFlow<List<Genre>> = repository.genres
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<Playlist>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<UserPreferencesSnapshot> = repository.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesSnapshot())

    val playbackState: StateFlow<PlaybackState> = playerController.playbackState
    val positionMs: StateFlow<Long> = playerController.positionMs
    val sleepTimerState: StateFlow<SleepTimerState> = app.sleepTimerState
    val equalizerState: StateFlow<EqualizerState> = audioEffectsManager.state

    val searchHistory: StateFlow<List<String>> = repository.searchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _selectedSongIds = MutableStateFlow<Set<Long>>(emptySet())
    val selectedSongIds: StateFlow<Set<Long>> = _selectedSongIds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow(SearchResults())
    val searchResults: StateFlow<SearchResults> = _searchResults.asStateFlow()

    private val _lyricsState = MutableStateFlow(LyricsState())
    val lyricsState: StateFlow<LyricsState> = _lyricsState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    init {
        playerController.connect()
        viewModelScope.launch {
            allSongsUnfiltered.collectLatest { catalog ->
                playerController.updateCatalogLookup(catalog)
            }
        }
        viewModelScope.launch {
            playbackState
                .map { it.currentSong }
                .distinctUntilChanged { old, new -> old?.id == new?.id }
                .collectLatest { song ->
                    if (song != null) {
                        loadLyricsForSong(song)
                    } else {
                        _lyricsState.value = LyricsState()
                    }
                }
        }
    }

    fun emitMessage(msg: String) {
        _toastEvents.tryEmit(msg)
    }

    fun scanLibrary(silent: Boolean = false) {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            val count = runCatching { repository.rescanDeviceLibrary() }.getOrDefault(0)
            _isScanning.value = false
            if (!silent) {
                emitMessage(
                    if (count > 0) "Found $count tracks on your device"
                    else "No audio tracks found yet — try adding a folder"
                )
            }
        }
    }

    fun addSafFolder(treeUri: Uri) {
        viewModelScope.launch {
            _isScanning.value = true
            val count = runCatching { repository.scanSafFolder(treeUri) }.getOrDefault(0)
            _isScanning.value = false
            emitMessage(if (count > 0) "Added $count tracks from folder" else "No audio tracks found in selected folder")
        }
    }

    fun toggleFolderSelected(folder: Folder) {
        viewModelScope.launch {
            repository.toggleFolderSelected(folder.path, folder.name, !folder.isSelected)
        }
    }

    fun setSortOrder(order: SongSortOrder) {
        viewModelScope.launch { repository.settings.setSortOrder(order) }
    }

    // Multi-selection actions
    fun toggleSongSelection(songId: Long) {
        _selectedSongIds.update { current ->
            if (songId in current) current - songId else current + songId
        }
    }

    fun selectAllSongs(visibleSongs: List<Song>) {
        _selectedSongIds.value = visibleSongs.map { it.id }.toSet()
    }

    fun clearSongSelection() {
        _selectedSongIds.value = emptySet()
    }

    fun playSelectedSongs() {
        val ids = _selectedSongIds.value
        val selected = songs.value.filter { it.id in ids }
        if (selected.isNotEmpty()) {
            playerController.playSongs(selected, 0)
            clearSongSelection()
        }
    }

    fun addSelectedToQueue() {
        val ids = _selectedSongIds.value
        val selected = songs.value.filter { it.id in ids }
        if (selected.isNotEmpty()) {
            playerController.addToQueue(selected)
            emitMessage("Added ${selected.size} tracks to queue")
            clearSongSelection()
        }
    }

    fun favoriteSelectedSongs() {
        val ids = _selectedSongIds.value
        viewModelScope.launch {
            songs.value.filter { it.id in ids && !it.isFavorite }.forEach {
                repository.toggleFavorite(it.id, false)
            }
            emitMessage("Added ${ids.size} tracks to Favorites")
            clearSongSelection()
        }
    }

    fun hideSelectedSongs() {
        val ids = _selectedSongIds.value
        viewModelScope.launch {
            ids.forEach { repository.setHidden(it, true) }
            emitMessage("Hidden ${ids.size} tracks")
            clearSongSelection()
        }
    }

    // Playback actions
    fun playSongs(list: List<Song>, startIndex: Int = 0, shuffle: Boolean = false) {
        playerController.playSongs(list, startIndex, shuffle)
    }

    fun shuffleAll() {
        val all = songs.value
        if (all.isNotEmpty()) {
            playerController.playSongs(all, (all.indices).random(), shuffle = true)
        }
    }

    fun togglePlayPause() = playerController.togglePlayPause()
    fun seekTo(posMs: Long) = playerController.seekTo(posMs)
    fun skipNext() = playerController.skipNext()
    fun skipPrevious() = playerController.skipPrevious()
    fun toggleShuffle() = playerController.toggleShuffle()
    fun cycleRepeatMode() = playerController.cycleRepeatMode()
    fun setPlaybackSpeed(speed: Float) = playerController.setPlaybackSpeed(speed)
    fun playNext(song: Song) {
        playerController.playNext(song)
        emitMessage("Playing \"${song.title}\" next")
    }
    fun addToQueue(songsToAdd: List<Song>) {
        playerController.addToQueue(songsToAdd)
        emitMessage("Added ${songsToAdd.size} track(s) to queue")
    }
    fun removeFromQueue(index: Int) = playerController.removeFromQueue(index)
    fun moveQueueItem(from: Int, to: Int) = playerController.moveQueueItem(from, to)
    fun skipToQueueIndex(index: Int) = playerController.skipToQueueIndex(index)
    fun clearQueue() = playerController.clearQueue()

    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.toggleFavorite(song.id, song.isFavorite)
        }
    }

    fun setSongHidden(songId: Long, hidden: Boolean) {
        viewModelScope.launch {
            repository.setHidden(songId, hidden)
            emitMessage(if (hidden) "Song hidden from library" else "Song restored to library")
        }
    }

    // Playlists
    fun observePlaylistSongs(playlistId: Long): Flow<List<Song>> =
        repository.observePlaylistSongs(playlistId)

    fun createPlaylist(name: String, description: String = "", songIds: List<Long> = emptyList()) {
        viewModelScope.launch {
            repository.createPlaylist(name, description, songIds)
            emitMessage("Playlist \"$name\" created")
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        viewModelScope.launch {
            repository.renamePlaylist(playlistId, newName)
            emitMessage("Playlist renamed")
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
            emitMessage("Playlist deleted")
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        viewModelScope.launch {
            repository.addSongsToPlaylist(playlistId, songIds)
            emitMessage("Added to playlist")
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun reorderPlaylistSongs(playlistId: Long, orderedSongIds: List<Long>) {
        viewModelScope.launch {
            repository.reorderPlaylistSongs(playlistId, orderedSongIds)
        }
    }

    // Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = repository.searchAll(query)
        }
    }

    fun commitSearchToHistory(query: String) {
        viewModelScope.launch { repository.saveSearchQuery(query) }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch { repository.deleteSearchHistoryItem(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    // Lyrics
    fun loadLyricsForSong(song: Song) {
        viewModelScope.launch {
            _lyricsState.update { it.copy(isLoading = true, providerStatusMessage = null) }
            val loaded = repository.loadLyricsForSong(song)
            _lyricsState.value = loaded
        }
    }

    fun saveCustomLyrics(songId: Long, rawText: String, syncOffsetMs: Long = _lyricsState.value.syncOffsetMs) {
        viewModelScope.launch {
            val updated = repository.saveCustomLyrics(songId, rawText, LyricsSource.USER_EDITED, syncOffsetMs)
            _lyricsState.value = updated
            emitMessage("Lyrics saved")
        }
    }

    fun saveSyncedLyricLines(songId: Long, lines: List<LyricLine>) {
        val lrcText = LrcParser.toLrcText(lines, _lyricsState.value.syncOffsetMs)
        saveCustomLyrics(songId, lrcText, _lyricsState.value.syncOffsetMs)
    }

    fun shiftLyricsOffset(deltaMs: Long) {
        val current = _lyricsState.value
        if (current.songId <= 0L) return
        val newOffset = current.syncOffsetMs + deltaMs
        viewModelScope.launch {
            repository.updateLyricsOffset(current.songId, newOffset)
            _lyricsState.update { it.copy(syncOffsetMs = newOffset) }
        }
    }

    fun importLyricsUri(songId: Long, uri: Uri) {
        viewModelScope.launch {
            val state = repository.importLyricsFromUri(songId, uri)
            if (state != null) {
                _lyricsState.value = state
                emitMessage("Imported lyrics")
            } else {
                emitMessage("Could not read lyrics file")
            }
        }
    }

    fun searchOnlineLyrics(song: Song) {
        viewModelScope.launch {
            _lyricsState.update { it.copy(isLoading = true) }
            when (val res = repository.searchOnlineLyrics(song)) {
                is OnlineLyricsLookupResult.Found -> {
                    val saved = repository.saveCustomLyrics(song.id, res.lrcOrPlainText, LyricsSource.IMPORTED)
                    _lyricsState.value = saved
                }
                is OnlineLyricsLookupResult.NotConfigured -> {
                    _lyricsState.update { it.copy(isLoading = false, providerStatusMessage = res.message) }
                }
                is OnlineLyricsLookupResult.NotFound -> {
                    _lyricsState.update { it.copy(isLoading = false, providerStatusMessage = res.message) }
                }
                is OnlineLyricsLookupResult.Error -> {
                    _lyricsState.update { it.copy(isLoading = false, providerStatusMessage = res.message) }
                }
            }
        }
    }

    fun clearLyrics(songId: Long) {
        viewModelScope.launch {
            repository.clearLyrics(songId)
            _lyricsState.value = LyricsState(songId = songId, source = LyricsSource.NONE)
            emitMessage("Lyrics cleared")
        }
    }

    // Equalizer
    fun setEqEnabled(enabled: Boolean) {
        audioEffectsManager.setEnabled(enabled)
        persistEqState()
    }

    fun setEqTenBandMode(tenBand: Boolean) {
        audioEffectsManager.setTenBandMode(tenBand)
        persistEqState()
    }

    fun setEqBandLevel(bandIndex: Int, levelMb: Int) {
        audioEffectsManager.setBandLevel(bandIndex, levelMb)
        persistEqState()
    }

    fun applyEqPreset(preset: EqPreset) {
        audioEffectsManager.applyPreset(preset)
        persistEqState()
    }

    fun setBassBoost(strength: Int) {
        audioEffectsManager.setBassBoost(strength)
        persistEqState()
    }

    fun setReverbPreset(preset: Int) {
        audioEffectsManager.setReverbPreset(preset)
        persistEqState()
    }

    fun resetEq() {
        audioEffectsManager.resetToDefault()
        persistEqState()
    }

    fun saveCustomEqPreset(name: String) {
        val eq = equalizerState.value
        viewModelScope.launch {
            val preset = EqPreset(
                name = name.trim().ifBlank { "Custom Preset" },
                bandLevelsMb = eq.bands.map { it.levelMb },
                isCustom = true,
                bassBoostStrength = eq.bassBoostStrength,
                reverbPreset = eq.reverbPreset
            )
            repository.saveCustomEqPreset(preset)
            audioEffectsManager.applyPreset(preset)
            persistEqState()
            emitMessage("Saved EQ preset \"${preset.name}\"")
        }
    }

    fun deleteCustomEqPreset(name: String) {
        viewModelScope.launch {
            repository.deleteCustomEqPreset(name)
            emitMessage("Deleted EQ preset")
        }
    }

    private fun persistEqState() {
        val eq = audioEffectsManager.state.value
        viewModelScope.launch {
            repository.settings.saveEqualizerSettings(
                enabled = eq.isEnabled,
                tenBandMode = eq.isTenBandMode,
                presetName = eq.currentPresetName,
                bandLevelsMb = eq.bands.map { it.levelMb },
                bassBoostStrength = eq.bassBoostStrength,
                reverbPreset = eq.reverbPreset
            )
        }
    }

    // Sleep timer
    fun startSleepTimer(minutes: Int, stopAfterCurrentTrack: Boolean) {
        playerController.startSleepTimer(minutes, stopAfterCurrentTrack)
        emitMessage("Sleep timer set for $minutes min")
    }

    fun cancelSleepTimer() {
        playerController.cancelSleepTimer()
        emitMessage("Sleep timer cancelled")
    }

    fun resetSleepTimer() {
        playerController.resetSleepTimer()
        emitMessage("Sleep timer reset")
    }

    fun setSleepTimerStopAfterTrack(enabled: Boolean) {
        playerController.setSleepTimerStopAfterTrack(enabled)
    }

    // Theme & Settings
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { repository.settings.setThemeMode(mode) }
    }

    fun setColorTheme(preset: ColorThemePreset) {
        viewModelScope.launch { repository.settings.setColorTheme(preset) }
    }

    fun setImageTheme(preset: ImageThemePreset, customUri: String? = null) {
        viewModelScope.launch { repository.settings.setImageTheme(preset, customUri) }
    }

    fun restoreDefaultTheme() {
        viewModelScope.launch {
            repository.settings.restoreDefaultTheme()
            emitMessage("Default theme restored")
        }
    }

    fun setPlayerLayout(style: PlayerLayoutStyle) {
        viewModelScope.launch { repository.settings.setPlayerLayout(style) }
    }

    fun setCrossfadeSeconds(seconds: Int) {
        viewModelScope.launch { repository.settings.setCrossfadeSeconds(seconds) }
    }

    fun setMinTrackDurationSec(seconds: Int) {
        viewModelScope.launch { repository.settings.setMinTrackDurationSec(seconds) }
    }

    fun setLyricsSettings(fontSizeSp: Int, showTimestamps: Boolean) {
        viewModelScope.launch { repository.settings.setLyricsSettings(fontSizeSp, showTimestamps) }
    }

    fun setShowNotificationArtwork(show: Boolean) {
        viewModelScope.launch { repository.settings.setShowNotificationArtwork(show) }
    }

    fun setWidgetSettings(darkTheme: Boolean, showArt: Boolean, opacity: Float) {
        viewModelScope.launch { repository.settings.setWidgetSettings(darkTheme, showArt, opacity) }
    }

    // Backup & Restore
    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val ok = repository.exportBackupToUri(uri)
            emitMessage(if (ok) "Backup exported successfully" else "Failed to export backup")
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            val res = repository.restoreBackupFromUri(uri)
            emitMessage(res.getOrElse { "Restore failed: ${it.message}" })
        }
    }
}
