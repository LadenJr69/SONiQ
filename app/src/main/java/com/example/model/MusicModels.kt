package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val durationMs: Long,
    val path: String,
    val contentUri: String,
    val albumArtUri: String,
    val folderPath: String,
    val folderName: String,
    val genre: String = "",
    val dateAddedSec: Long = 0L,
    val trackNumber: Int = 0,
    val sizeBytes: Long = 0L,
    val mimeType: String = "",
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedAt: Long = 0L
)

@Immutable
data class Album(
    val id: Long,
    val name: String,
    val artist: String,
    val songCount: Int,
    val artworkUri: String,
    val totalDurationMs: Long = 0L
)

@Immutable
data class Artist(
    val name: String,
    val albumCount: Int,
    val songCount: Int,
    val artworkUri: String
)

@Immutable
data class Folder(
    val path: String,
    val name: String,
    val songCount: Int,
    val artworkUri: String,
    val isSelected: Boolean = true
)

@Immutable
data class Genre(
    val name: String,
    val songCount: Int,
    val artworkUri: String
)

@Immutable
data class Playlist(
    val id: Long,
    val name: String,
    val description: String = "",
    val songCount: Int = 0,
    val artworkUri: String = "",
    val isSystem: Boolean = false,
    val systemType: SystemPlaylistType? = null,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

enum class SystemPlaylistType {
    FAVORITES,
    RECENTLY_PLAYED,
    MOST_PLAYED
}

enum class SongSortOrder(val label: String) {
    TITLE_ASC("Title (A-Z)"),
    ARTIST_ASC("Artist"),
    ALBUM_ASC("Album"),
    DURATION_DESC("Duration"),
    DATE_ADDED_DESC("Date Added")
}

enum class RepeatModeOption(val label: String) {
    OFF("Off"),
    ALL("Repeat All"),
    ONE("Repeat One")
}

@Immutable
data class PlaybackState(
    val currentSong: Song? = null,
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val playbackSpeed: Float = 1.0f,
    val audioSessionId: Int = 0,
    val isConnected: Boolean = false
)

@Immutable
data class SleepTimerState(
    val isActive: Boolean = false,
    val remainingMs: Long = 0L,
    val totalMs: Long = 0L,
    val stopAfterCurrentTrack: Boolean = false
)
