package com.example.navigation

import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object SongsRoute
@Serializable object AlbumsRoute
@Serializable object ArtistsRoute
@Serializable object FoldersRoute
@Serializable object GenresRoute
@Serializable object PlaylistsRoute
@Serializable object SearchRoute
@Serializable object EqualizerRoute
@Serializable object ThemeSelectorRoute
@Serializable object WidgetManagerRoute
@Serializable object SettingsRoute
@Serializable object LyricsEditorRoute

@Serializable
data class AlbumDetailRoute(
    val albumId: Long,
    val albumName: String
)

@Serializable
data class ArtistDetailRoute(
    val artistName: String
)

@Serializable
data class FolderDetailRoute(
    val folderPath: String,
    val folderName: String
)

@Serializable
data class GenreDetailRoute(
    val genreName: String
)

@Serializable
data class PlaylistDetailRoute(
    val playlistId: Long = -1L,
    val systemType: String = ""
)
