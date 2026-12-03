package com.example.repository

import android.content.Context
import android.net.Uri
import com.example.data.SettingsDataStore
import com.example.data.UserPreferencesSnapshot
import com.example.database.CadenceDatabase
import com.example.database.CustomEqPresetEntity
import com.example.database.FolderFilterEntity
import com.example.database.LyricsEntity
import com.example.database.PlaylistEntity
import com.example.database.PlaylistSongCrossRef
import com.example.database.SearchHistoryEntity
import com.example.database.SongCacheEntity
import com.example.lyrics.EmbeddedLyricsReader
import com.example.lyrics.LrcParser
import com.example.lyrics.OnlineLyricsLookupResult
import com.example.lyrics.OnlineLyricsProvider
import com.example.lyrics.UnconfiguredLyricsProvider
import com.example.model.Album
import com.example.model.Artist
import com.example.model.BackupEqPreset
import com.example.model.BackupPayload
import com.example.model.BackupPlaylist
import com.example.model.EqPreset
import com.example.model.Folder
import com.example.model.Genre
import com.example.model.LyricsSource
import com.example.model.LyricsState
import com.example.model.Playlist
import com.example.model.SearchResults
import com.example.model.Song
import com.example.model.SongSortOrder
import com.example.scanner.MediaStoreScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class MusicRepository(
    private val context: Context,
    private val database: CadenceDatabase,
    private val scanner: MediaStoreScanner,
    val settings: SettingsDataStore,
    private val embeddedLyricsReader: EmbeddedLyricsReader = EmbeddedLyricsReader(context),
    private val onlineLyricsProvider: OnlineLyricsProvider = UnconfiguredLyricsProvider()
) {
    private val musicDao = database.musicDao()
    private val playlistDao = database.playlistDao()
    private val lyricsDao = database.lyricsDao()
    private val searchDao = database.searchDao()
    private val eqDao = database.equalizerDao()

    private val backupJson = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val preferences: Flow<UserPreferencesSnapshot> = settings.preferences

    val allVisibleSongs: Flow<List<Song>> = combine(
        musicDao.observeVisibleSongs(),
        musicDao.observeFolderFilters(),
        settings.preferences
    ) { entities, folderFilters, prefs ->
        val excludedFolders = folderFilters.filter { !it.isSelected }.map { it.folderPath }.toSet()
        val songs = entities
            .filter { it.folderPath !in excludedFolders }
            .map { it.toModel() }
        sortSongs(songs, prefs.sortOrder)
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val allSongsUnfiltered: Flow<List<Song>> = musicDao.observeVisibleSongs().map { list ->
        list.map { it.toModel() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val hiddenSongs: Flow<List<Song>> = musicDao.observeHiddenSongs().map { list ->
        list.map { it.toModel() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val favoriteSongs: Flow<List<Song>> = musicDao.observeFavoriteSongs().map { list ->
        list.map { it.toModel() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val recentlyPlayedSongs: Flow<List<Song>> = musicDao.observeRecentlyPlayed().map { list ->
        list.map { it.toModel() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val mostPlayedSongs: Flow<List<Song>> = musicDao.observeMostPlayed().map { list ->
        list.map { it.toModel() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val albums: Flow<List<Album>> = allVisibleSongs.map { songs ->
        songs.groupBy { normalizeAlbumKey(it.album) }
            .map { (_, albumSongs) ->
                val representativeId = albumSongs.firstOrNull { it.albumId > 0L }?.albumId
                    ?: albumSongs.first().albumId
                val displayName = albumSongs
                    .map { cleanDisplayAlbumName(it.album) }
                    .firstOrNull { it != "Unknown Album" }
                    ?: "Unknown Album"
                val distinctPrimaryArtists = albumSongs
                    .map { primaryArtistKey(it.artist) }
                    .filter { it.isNotBlank() && it != "unknown artist" }
                    .distinct()
                val displayArtist = if (distinctPrimaryArtists.size > 1) {
                    "Various Artists"
                } else {
                    albumSongs
                        .groupingBy { it.artist.trim().ifBlank { "Unknown Artist" } }
                        .eachCount()
                        .maxByOrNull { it.value }
                        ?.key ?: "Unknown Artist"
                }
                Album(
                    id = representativeId,
                    name = displayName,
                    artist = displayArtist,
                    songCount = albumSongs.size,
                    artworkUri = albumSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty(),
                    totalDurationMs = albumSongs.sumOf { it.durationMs }
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val artists: Flow<List<Artist>> = allVisibleSongs.map { songs ->
        songs.groupBy { it.artist.trim().ifBlank { "Unknown Artist" } }
            .map { (artistName, artistSongs) ->
                Artist(
                    name = artistName,
                    albumCount = artistSongs.map { normalizeAlbumKey(it.album) }.distinct().size,
                    songCount = artistSongs.size,
                    artworkUri = artistSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty()
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val folders: Flow<List<Folder>> = combine(
        musicDao.observeVisibleSongs(),
        musicDao.observeFolderFilters()
    ) { songs, filters ->
        val filterMap = filters.associateBy { it.folderPath }
        songs.groupBy { it.folderPath to it.folderName }
            .map { (key, folderSongs) ->
                Folder(
                    path = key.first,
                    name = key.second,
                    songCount = folderSongs.size,
                    artworkUri = folderSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty(),
                    isSelected = filterMap[key.first]?.isSelected ?: true
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val genres: Flow<List<Genre>> = allVisibleSongs.map { songs ->
        songs.filter { it.genre.isNotBlank() }
            .groupBy { it.genre }
            .map { (genreName, genreSongs) ->
                Genre(
                    name = genreName,
                    songCount = genreSongs.size,
                    artworkUri = genreSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty()
                )
            }
            .sortedBy { it.name.lowercase() }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val playlists: Flow<List<Playlist>> = combine(
        playlistDao.observePlaylists(),
        playlistDao.observeAllCrossRefs(),
        musicDao.observeVisibleSongs()
    ) { entities, crossRefs, songs ->
        val songMap = songs.associateBy { it.id }
        val refsByPlaylist = crossRefs.groupBy { it.playlistId }
        entities.map { entity ->
            val refs = refsByPlaylist[entity.id].orEmpty()
            val resolvedSongs = refs.mapNotNull { songMap[it.songId] }
            val art = entity.artworkUri.ifBlank {
                resolvedSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty()
            }
            Playlist(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                songCount = resolvedSongs.size,
                artworkUri = art,
                isSystem = false,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt
            )
        }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    val searchHistory: Flow<List<String>> = searchDao.observeHistory().map { list ->
        list.map { it.query }
    }.distinctUntilChanged()

    val customEqPresets: Flow<List<EqPreset>> = eqDao.observeCustomPresets().map { list ->
        list.map { entity ->
            EqPreset(
                name = entity.name,
                bandLevelsMb = entity.bandLevelsCsv.split(",").mapNotNull { it.toIntOrNull() },
                isCustom = true,
                bassBoostStrength = entity.bassBoostStrength,
                reverbPreset = entity.reverbPreset
            )
        }
    }.flowOn(Dispatchers.Default).distinctUntilChanged()

    suspend fun rescanDeviceLibrary(): Int = withContext(Dispatchers.IO) {
        val prefs = settings.preferences.first()
        val scanned = scanner.scanDeviceAudio(prefs.minTrackDurationSec)
        val existing = musicDao.getAllSongsSnapshot().associateBy { it.id }
        val existingSaf = existing.values.filter { it.id < 0L }

        val merged = scanned.map { item ->
            val prev = existing[item.id]
            if (prev != null) {
                item.copy(
                    isFavorite = prev.isFavorite,
                    isHidden = prev.isHidden,
                    playCount = prev.playCount,
                    lastPlayedAt = prev.lastPlayedAt
                )
            } else {
                item
            }
        } + existingSaf

        if (merged.isNotEmpty()) {
            val mergedIds = merged.map { it.id }.toSet()
            val removedIds = existing.keys.filter { it !in mergedIds }
            val existingFilters = musicDao.getFolderFiltersSnapshot().associateBy { it.folderPath }
            val newFilters = merged.map { it.folderPath to it.folderName }.distinct().map { (path, name) ->
                existingFilters[path] ?: FolderFilterEntity(folderPath = path, folderName = name, isSelected = true)
            }
            musicDao.syncCatalog(
                upsertList = merged,
                deleteIds = removedIds,
                folderFilters = newFilters
            )
        } else if (existingSaf.isEmpty()) {
            musicDao.clearAllSongs()
        }
        merged.size
    }

    suspend fun scanSafFolder(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        val prefs = settings.preferences.first()
        val scanned = scanner.scanSafTreeFolder(treeUri, prefs.minTrackDurationSec)
        if (scanned.isNotEmpty()) {
            val existing = musicDao.getAllSongsSnapshot().associateBy { it.id }
            val merged = scanned.map { item ->
                val prev = existing[item.id]
                if (prev != null) {
                    item.copy(
                        isFavorite = prev.isFavorite,
                        isHidden = prev.isHidden,
                        playCount = prev.playCount,
                        lastPlayedAt = prev.lastPlayedAt
                    )
                } else item
            }
            val filters = merged.map { it.folderPath to it.folderName }.distinct().map { (path, name) ->
                FolderFilterEntity(folderPath = path, folderName = name, isSelected = true)
            }
            musicDao.syncCatalog(
                upsertList = merged,
                deleteIds = emptyList(),
                folderFilters = filters
            )
        }
        scanned.size
    }

    suspend fun toggleFolderSelected(folderPath: String, folderName: String, selected: Boolean) {
        musicDao.upsertFolderFilter(
            FolderFilterEntity(folderPath = folderPath, folderName = folderName, isSelected = selected)
        )
    }

    suspend fun toggleFavorite(songId: Long, currentFavorite: Boolean) {
        musicDao.setFavorite(songId, !currentFavorite)
    }

    suspend fun setHidden(songId: Long, hidden: Boolean) {
        musicDao.setHidden(songId, hidden)
    }

    suspend fun recordSongPlayed(songId: Long) {
        musicDao.recordSongPlayed(songId, System.currentTimeMillis())
    }

    fun observePlaylistSongs(playlistId: Long): Flow<List<Song>> {
        return playlistDao.observePlaylistSongs(playlistId).map { list -> list.map { it.toModel() } }
    }

    suspend fun createPlaylist(name: String, description: String = "", initialSongIds: List<Long> = emptyList()): Long {
        val trimmed = name.trim().ifBlank { "Untitled Playlist" }
        val id = playlistDao.insertPlaylist(
            PlaylistEntity(name = trimmed, description = description.trim())
        )
        if (initialSongIds.isNotEmpty()) {
            addSongsToPlaylist(id, initialSongIds)
        }
        return id
    }

    suspend fun renamePlaylist(playlistId: Long, newName: String) {
        if (newName.isNotBlank()) {
            playlistDao.renamePlaylist(playlistId, newName.trim())
        }
    }

    suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylist(playlistId)
    }

    suspend fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        val existing = playlistDao.getPlaylistCrossRefs(playlistId)
        val existingIds = existing.map { it.songId }.toSet()
        var nextPos = (existing.maxOfOrNull { it.position } ?: -1) + 1
        val toAdd = songIds.filter { it !in existingIds }.map { songId ->
            PlaylistSongCrossRef(playlistId = playlistId, songId = songId, position = nextPos++)
        }
        if (toAdd.isNotEmpty()) {
            playlistDao.insertPlaylistSongs(toAdd)
        }
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        playlistDao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun reorderPlaylistSongs(playlistId: Long, orderedSongIds: List<Long>) {
        playlistDao.replacePlaylistOrder(playlistId, orderedSongIds)
    }

    suspend fun loadLyricsForSong(song: Song): LyricsState = withContext(Dispatchers.IO) {
        val cached = lyricsDao.getLyrics(song.id)
        if (cached != null) {
            val parsed = LrcParser.parse(cached.rawText)
            val source = runCatching { LyricsSource.valueOf(cached.sourceName) }
                .getOrDefault(LyricsSource.USER_EDITED)
            return@withContext LyricsState(
                songId = song.id,
                lines = parsed.lines,
                plainLines = parsed.plainLines,
                rawText = cached.rawText,
                source = source,
                isSynced = parsed.isSynced,
                syncOffsetMs = cached.syncOffsetMs
            )
        }

        val local = embeddedLyricsReader.findLocalLyrics(song)
        if (local != null) {
            val parsed = LrcParser.parse(local.rawText)
            lyricsDao.upsertLyrics(
                LyricsEntity(
                    songId = song.id,
                    rawText = local.rawText,
                    sourceName = local.source.name,
                    syncOffsetMs = parsed.offsetMs
                )
            )
            return@withContext LyricsState(
                songId = song.id,
                lines = parsed.lines,
                plainLines = parsed.plainLines,
                rawText = local.rawText,
                source = local.source,
                isSynced = parsed.isSynced,
                syncOffsetMs = parsed.offsetMs
            )
        }

        LyricsState(songId = song.id, source = LyricsSource.NONE)
    }

    suspend fun saveCustomLyrics(
        songId: Long,
        rawText: String,
        source: LyricsSource = LyricsSource.USER_EDITED,
        syncOffsetMs: Long = 0L
    ): LyricsState {
        val parsed = LrcParser.parse(rawText)
        val effectiveOffset = if (syncOffsetMs != 0L) syncOffsetMs else parsed.offsetMs
        lyricsDao.upsertLyrics(
            LyricsEntity(
                songId = songId,
                rawText = rawText,
                sourceName = source.name,
                syncOffsetMs = effectiveOffset
            )
        )
        return LyricsState(
            songId = songId,
            lines = parsed.lines,
            plainLines = parsed.plainLines,
            rawText = rawText,
            source = source,
            isSynced = parsed.isSynced,
            syncOffsetMs = effectiveOffset
        )
    }

    suspend fun updateLyricsOffset(songId: Long, offsetMs: Long) {
        lyricsDao.updateSyncOffset(songId, offsetMs)
    }

    suspend fun clearLyrics(songId: Long) {
        lyricsDao.deleteLyrics(songId)
    }

    suspend fun searchOnlineLyrics(song: Song): OnlineLyricsLookupResult {
        return onlineLyricsProvider.searchLyrics(song.title, song.artist, song.album)
    }

    suspend fun importLyricsFromUri(songId: Long, uri: Uri): LyricsState? = withContext(Dispatchers.IO) {
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull() ?: return@withContext null
        saveCustomLyrics(songId, text, LyricsSource.IMPORTED)
    }

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            searchDao.insertHistory(SearchHistoryEntity(query = trimmed))
        }
    }

    suspend fun deleteSearchHistoryItem(query: String) {
        searchDao.deleteQuery(query)
    }

    suspend fun clearSearchHistory() {
        searchDao.clearHistory()
    }

    suspend fun searchAll(query: String): SearchResults {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return SearchResults()
        val songs = allVisibleSongs.first().filter {
            it.title.lowercase().contains(q) ||
                it.artist.lowercase().contains(q) ||
                it.album.lowercase().contains(q)
        }
        val albumsList = albums.first().filter {
            it.name.lowercase().contains(q) || it.artist.lowercase().contains(q)
        }
        val artistsList = artists.first().filter {
            it.name.lowercase().contains(q)
        }
        val playlistsList = playlists.first().filter {
            it.name.lowercase().contains(q)
        }
        val foldersList = folders.first().filter {
            it.name.lowercase().contains(q) || it.path.lowercase().contains(q)
        }
        return SearchResults(
            query = query,
            songs = songs,
            albums = albumsList,
            artists = artistsList,
            playlists = playlistsList,
            folders = foldersList
        )
    }

    suspend fun saveCustomEqPreset(preset: EqPreset) {
        eqDao.upsertPreset(
            CustomEqPresetEntity(
                name = preset.name.trim().ifBlank { "Custom Preset" },
                bandLevelsCsv = preset.bandLevelsMb.joinToString(","),
                bassBoostStrength = preset.bassBoostStrength,
                reverbPreset = preset.reverbPreset
            )
        )
    }

    suspend fun deleteCustomEqPreset(name: String) {
        eqDao.deletePreset(name)
    }

    suspend fun exportBackupToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val allSongs = musicDao.getAllSongsSnapshot()
            val songById = allSongs.associateBy { it.id }
            val favoritePaths = allSongs.filter { it.isFavorite }.map { it.path }.filter { it.isNotBlank() }
            val hiddenPaths = allSongs.filter { it.isHidden }.map { it.path }.filter { it.isNotBlank() }
            val backupPlaylists = playlistDao.getAllPlaylistsSnapshot().map { pl ->
                val refs = playlistDao.getPlaylistCrossRefs(pl.id)
                val paths = refs.mapNotNull { songById[it.songId]?.path }.filter { it.isNotBlank() }
                BackupPlaylist(name = pl.name, description = pl.description, songPaths = paths)
            }
            val eqPresets = eqDao.getCustomPresetsSnapshot().map { eq ->
                BackupEqPreset(
                    name = eq.name,
                    bandLevelsMb = eq.bandLevelsCsv.split(",").mapNotNull { it.toIntOrNull() },
                    bassBoostStrength = eq.bassBoostStrength,
                    reverbPreset = eq.reverbPreset
                )
            }
            val payload = BackupPayload(
                favoriteSongPaths = favoritePaths,
                hiddenSongPaths = hiddenPaths,
                playlists = backupPlaylists,
                customEqPresets = eqPresets
            )
            val jsonStr = backupJson.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { writer ->
                writer.write(jsonStr)
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    suspend fun restoreBackupFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: error("Could not read selected backup file")
            val payload = backupJson.decodeFromString<BackupPayload>(raw)
            val allSongs = musicDao.getAllSongsSnapshot()
            val byPath = allSongs.associateBy { it.path }

            var restoredFavorites = 0
            payload.favoriteSongPaths.forEach { path ->
                byPath[path]?.let { song ->
                    musicDao.setFavorite(song.id, true)
                    restoredFavorites++
                }
            }
            payload.hiddenSongPaths.forEach { path ->
                byPath[path]?.let { song ->
                    musicDao.setHidden(song.id, true)
                }
            }
            var restoredPlaylists = 0
            val existingPlaylistNames = playlistDao.getAllPlaylistsSnapshot().map { it.name.lowercase() }.toSet()
            payload.playlists.forEach { bPl ->
                if (bPl.name.isNotBlank() && bPl.name.lowercase() !in existingPlaylistNames) {
                    val songIds = bPl.songPaths.mapNotNull { byPath[it]?.id }
                    createPlaylist(bPl.name, bPl.description, songIds)
                    restoredPlaylists++
                }
            }
            payload.customEqPresets.forEach { eq ->
                saveCustomEqPreset(
                    EqPreset(
                        name = eq.name,
                        bandLevelsMb = eq.bandLevelsMb,
                        isCustom = true,
                        bassBoostStrength = eq.bassBoostStrength,
                        reverbPreset = eq.reverbPreset
                    )
                )
            }
            "Restored $restoredPlaylists playlists, $restoredFavorites favorites, and ${payload.customEqPresets.size} EQ presets"
        }
    }

    private fun primaryArtistKey(artist: String): String {
        return artist.trim()
            .replace(FEAT_REGEX, "")
            .replace(MULTISPACE_REGEX, " ")
            .lowercase()
    }

    private fun sortSongs(songs: List<Song>, order: SongSortOrder): List<Song> {
        return when (order) {
            SongSortOrder.TITLE_ASC -> songs.sortedBy { it.title.lowercase() }
            SongSortOrder.ARTIST_ASC -> songs.sortedWith(compareBy({ it.artist.lowercase() }, { it.title.lowercase() }))
            SongSortOrder.ALBUM_ASC -> songs.sortedWith(compareBy({ it.album.lowercase() }, { it.trackNumber }, { it.title.lowercase() }))
            SongSortOrder.DURATION_DESC -> songs.sortedByDescending { it.durationMs }
            SongSortOrder.DATE_ADDED_DESC -> songs.sortedByDescending { it.dateAddedSec }
        }
    }

    companion object {
        private val MULTISPACE_REGEX = Regex("\\s+")
        private val FEAT_REGEX = Regex("\\s+(?:feat\\.|ft\\.|feat\\b|ft\\b|featuring\\b|with\\b).*", RegexOption.IGNORE_CASE)

        fun normalizeAlbumKey(albumName: String): String {
            val cleaned = albumName.trim().replace(MULTISPACE_REGEX, " ")
            return (if (cleaned.isBlank() || cleaned == "<unknown>") "unknown album" else cleaned).lowercase()
        }

        fun cleanDisplayAlbumName(albumName: String): String {
            val cleaned = albumName.trim().replace(MULTISPACE_REGEX, " ")
            return if (cleaned.isBlank() || cleaned == "<unknown>") "Unknown Album" else cleaned
        }
    }

    private fun SongCacheEntity.toModel(): Song = Song(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumId = albumId,
        durationMs = durationMs,
        path = path,
        contentUri = contentUri,
        albumArtUri = albumArtUri,
        folderPath = folderPath,
        folderName = folderName,
        genre = genre,
        dateAddedSec = dateAddedSec,
        trackNumber = trackNumber,
        sizeBytes = sizeBytes,
        mimeType = mimeType,
        isFavorite = isFavorite,
        isHidden = isHidden,
        playCount = playCount,
        lastPlayedAt = lastPlayedAt
    )
}
