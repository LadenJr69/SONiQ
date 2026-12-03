package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class LyricLine(
    val timestampMs: Long,
    val text: String
)

enum class LyricsSource(val label: String) {
    NONE("No Lyrics"),
    EMBEDDED("Embedded Audio Tag"),
    LOCAL_LRC("Local .lrc File"),
    IMPORTED("Imported Lyrics"),
    USER_EDITED("Custom Edited")
}

@Immutable
data class LyricsState(
    val songId: Long = -1L,
    val lines: List<LyricLine> = emptyList(),
    val plainLines: List<String> = emptyList(),
    val rawText: String = "",
    val source: LyricsSource = LyricsSource.NONE,
    val isSynced: Boolean = false,
    val syncOffsetMs: Long = 0L,
    val isLoading: Boolean = false,
    val providerStatusMessage: String? = null
)

@Immutable
data class EqBandState(
    val index: Int,
    val centerFreqHz: Int,
    val levelMb: Int
)

@Immutable
data class EqPreset(
    val name: String,
    val bandLevelsMb: List<Int>,
    val isCustom: Boolean = false,
    val bassBoostStrength: Int = 0,
    val reverbPreset: Int = 0
)

@Immutable
data class EqualizerState(
    val isEnabled: Boolean = false,
    val isTenBandMode: Boolean = false,
    val isHardwareSupported: Boolean = false,
    val isBassBoostSupported: Boolean = false,
    val isReverbSupported: Boolean = false,
    val hardwareBandCount: Int = 5,
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500,
    val bands: List<EqBandState> = emptyList(),
    val bassBoostStrength: Int = 0,
    val reverbPreset: Int = 0,
    val currentPresetName: String = "Flat",
    val builtInPresets: List<EqPreset> = emptyList(),
    val customPresets: List<EqPreset> = emptyList(),
    val activeAudioSessionId: Int = 0
)

@Immutable
data class SearchResults(
    val query: String = "",
    val songs: List<Song> = emptyList(),
    val albums: List<Album> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val folders: List<Folder> = emptyList()
) {
    val isEmpty: Boolean
        get() = songs.isEmpty() && albums.isEmpty() && artists.isEmpty() &&
            playlists.isEmpty() && folders.isEmpty()
}
