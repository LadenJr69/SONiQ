package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.SettingsDataStore
import com.example.database.CadenceDatabase
import com.example.database.SongCacheEntity
import com.example.lyrics.LrcParser
import com.example.lyrics.OnlineLyricsLookupResult
import com.example.lyrics.UnconfiguredLyricsProvider
import com.example.model.BackupPayload
import com.example.model.LyricLine
import com.example.model.SongSortOrder
import com.example.repository.MusicRepository
import com.example.scanner.MediaStoreScanner
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CadenceUnitAndDatabaseTests {

    private lateinit var db: CadenceDatabase
    private lateinit var repository: MusicRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CadenceDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MusicRepository(
            context = context,
            database = db,
            scanner = MediaStoreScanner(context),
            settings = SettingsDataStore(context)
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun lrcParser_parsesSyncedTimestampsOffsetAndMatchesActiveLine() {
        val raw = """
            [ar:Test Artist]
            [offset:500]
            [00:05.00]First lyric line
            [00:12.50][00:45.00]Repeated chorus line
        """.trimIndent()

        val parsed = LrcParser.parse(raw)
        assertTrue(parsed.isSynced)
        assertEquals(500L, parsed.offsetMs)
        assertEquals(3, parsed.lines.size)
        assertEquals(5000L, parsed.lines[0].timestampMs)
        assertEquals("First lyric line", parsed.lines[0].text)
        assertEquals(45000L, parsed.lines[2].timestampMs)

        // With +500ms offset, at 4600ms effective pos is 5100ms -> line 0 active
        assertEquals(0, LrcParser.activeLineIndex(parsed.lines, 4600L, parsed.offsetMs))
        assertEquals(1, LrcParser.activeLineIndex(parsed.lines, 12100L, parsed.offsetMs))

        val serialized = LrcParser.toLrcText(listOf(LyricLine(65430L, "Test Line")), offsetMs = 0L)
        assertEquals("[01:05.43]Test Line", serialized)
    }

    @Test
    fun formatUtils_formatsDurationSizeAndFrequencyAccurately() {
        assertEquals("03:45", FormatUtils.formatDurationMs(225_000L))
        assertEquals("1:02:05", FormatUtils.formatDurationMs(3_725_000L))
        assertEquals("910Hz", FormatUtils.formatFrequencyHz(910))
        assertEquals("14k", FormatUtils.formatFrequencyHz(14000))
        assertEquals("+3.5 dB", FormatUtils.formatDecibelsFromMb(350))
    }

    @Test
    fun unconfiguredOnlineLyricsProvider_explicitlyReportsNotConfigured() = runTest {
        val provider = UnconfiguredLyricsProvider()
        assertFalse(provider.isConfigured)
        val result = provider.searchLyrics("Song", "Artist", "Album")
        assertTrue(result is OnlineLyricsLookupResult.NotConfigured)
    }

    @Test
    fun roomRepository_persistsFavoritesPlaylistsAndReorder() = runTest {
        val song1 = SongCacheEntity(
            id = 101L,
            title = "Aurora Echoes",
            artist = "Nova",
            album = "Skyline",
            albumId = 1L,
            durationMs = 180_000L,
            path = "/music/aurora.mp3",
            contentUri = "content://media/external/audio/media/101",
            albumArtUri = "",
            folderPath = "/music",
            folderName = "music",
            genre = "Electronic",
            dateAddedSec = 1000L,
            trackNumber = 1,
            sizeBytes = 4_000_000L,
            mimeType = "audio/mpeg"
        )
        val song2 = song1.copy(id = 102L, title = "Midnight Vinyl", path = "/music/midnight.mp3")
        db.musicDao().upsertSongs(listOf(song1, song2))

        repository.toggleFavorite(101L, false)
        val favs = repository.favoriteSongs.first()
        assertEquals(1, favs.size)
        assertEquals(101L, favs.first().id)

        val playlistId = repository.createPlaylist("Late Night Mix", initialSongIds = listOf(101L, 102L))
        val initialOrder = repository.observePlaylistSongs(playlistId).first()
        assertEquals(listOf(101L, 102L), initialOrder.map { it.id })

        repository.reorderPlaylistSongs(playlistId, listOf(102L, 101L))
        val reordered = repository.observePlaylistSongs(playlistId).first()
        assertEquals(listOf(102L, 101L), reordered.map { it.id })

        val searchRes = repository.searchAll("Midnight")
        assertEquals(1, searchRes.songs.size)
        assertEquals("Midnight Vinyl", searchRes.songs.first().title)
    }

    @Test
    fun backupPayload_roundTripsThroughKotlinxSerialization() {
        val payload = BackupPayload(
            favoriteSongPaths = listOf("/music/a.mp3"),
            hiddenSongPaths = listOf("/music/b.mp3")
        )
        val jsonStr = Json.encodeToString(payload)
        val decoded = Json.decodeFromString<BackupPayload>(jsonStr)
        assertEquals(payload.favoriteSongPaths, decoded.favoriteSongPaths)
        assertEquals(payload.hiddenSongPaths, decoded.hiddenSongPaths)
    }

    @Test
    fun syncCatalog_handlesMoreThan999SongsAndRemovalsSafely() = runTest {
        val base = SongCacheEntity(
            id = 1L,
            title = "Track",
            artist = "Artist",
            album = "Album",
            albumId = 1L,
            durationMs = 120_000L,
            path = "/music/1.mp3",
            contentUri = "content://media/external/audio/media/1",
            albumArtUri = "",
            folderPath = "/music",
            folderName = "music",
            genre = "Pop",
            dateAddedSec = 100L,
            trackNumber = 1,
            sizeBytes = 1024L,
            mimeType = "audio/mpeg"
        )
        val initialBatch = (1L..1150L).map { idx ->
            base.copy(id = idx, title = "Track $idx", path = "/music/$idx.mp3")
        }
        db.musicDao().syncCatalog(
            upsertList = initialBatch,
            deleteIds = emptyList(),
            folderFilters = emptyList()
        )
        assertEquals(1150, db.musicDao().observeVisibleSongs().first().size)

        val keptSongs = (1051L..1150L).map { idx ->
            base.copy(id = idx, title = "Track $idx", path = "/music/$idx.mp3")
        }
        val removedIds = (1L..1050L).toList()
        db.musicDao().syncCatalog(
            upsertList = keptSongs,
            deleteIds = removedIds,
            folderFilters = emptyList()
        )
        val remaining = db.musicDao().observeVisibleSongs().first().sortedBy { it.id }
        assertEquals(100, remaining.size)
        assertEquals(1051L, remaining.first().id)
    }

    @Test
    fun repository_deduplicatesAlbumsAcrossAlbumIdsWhitespaceAndFeaturedArtists() = runTest {
        val base = SongCacheEntity(
            id = 1L,
            title = "Track 1",
            artist = "The Weeknd",
            album = "After Hours",
            albumId = 10L,
            durationMs = 200_000L,
            path = "/music/ah1.mp3",
            contentUri = "content://media/external/audio/media/1",
            albumArtUri = "content://media/external/audio/albumart/10",
            folderPath = "/music",
            folderName = "music",
            genre = "Synthwave",
            dateAddedSec = 100L,
            trackNumber = 1,
            sizeBytes = 1024L,
            mimeType = "audio/mpeg"
        )
        val songs = listOf(
            base,
            base.copy(
                id = 2L,
                title = "Track 2",
                artist = "The Weeknd feat. Doja Cat",
                album = "  after   hours ",
                albumId = 20L,
                path = "/music/ah2.mp3",
                contentUri = "content://media/external/audio/media/2",
                albumArtUri = ""
            ),
            base.copy(
                id = 3L,
                title = "Track 3",
                artist = "The Weeknd",
                album = "After Hours",
                albumId = -999L, // SAF negative unique id per song
                path = "/music/ah3.mp3",
                contentUri = "content://media/external/audio/media/3"
            ),
            base.copy(
                id = 4L,
                title = "Other Song",
                artist = "Daft Punk",
                album = "Discovery",
                albumId = 30L,
                path = "/music/disc1.mp3",
                contentUri = "content://media/external/audio/media/4"
            )
        )
        db.musicDao().upsertSongs(songs)

        val albums = repository.albums.first()
        assertEquals(2, albums.size)
        val afterHours = albums.first { it.name.equals("After Hours", ignoreCase = true) }
        assertEquals(3, afterHours.songCount)
        assertEquals(600_000L, afterHours.totalDurationMs)
        assertEquals("The Weeknd", afterHours.artist)
    }

    @Test
    fun repository_allVisibleSongs_respectsSongSortOrderOptions() = runTest {
        val base = SongCacheEntity(
            id = 1L,
            title = "Zebra",
            artist = "Alpha",
            album = "Beta",
            albumId = 1L,
            durationMs = 100_000L,
            path = "/music/1.mp3",
            contentUri = "content://media/external/audio/media/1",
            albumArtUri = "",
            folderPath = "/music",
            folderName = "music",
            genre = "Pop",
            dateAddedSec = 100L,
            trackNumber = 1,
            sizeBytes = 1024L,
            mimeType = "audio/mpeg"
        )
        db.musicDao().upsertSongs(
            listOf(
                base.copy(id = 1L, title = "Zebra", artist = "Charlie", album = "Middle", durationMs = 120_000L, dateAddedSec = 10L),
                base.copy(id = 2L, title = "Alpha", artist = "Bravo", album = "Zulu", durationMs = 300_000L, dateAddedSec = 30L, path = "/music/2.mp3"),
                base.copy(id = 3L, title = "Mango", artist = "Alpha", album = "Aardvark", durationMs = 200_000L, dateAddedSec = 20L, path = "/music/3.mp3")
            )
        )

        repository.settings.setSortOrder(SongSortOrder.TITLE_ASC)
        assertEquals(listOf("Alpha", "Mango", "Zebra"), repository.allVisibleSongs.first().map { it.title })

        repository.settings.setSortOrder(SongSortOrder.ARTIST_ASC)
        assertEquals(listOf("Mango", "Alpha", "Zebra"), repository.allVisibleSongs.first().map { it.title })

        repository.settings.setSortOrder(SongSortOrder.ALBUM_ASC)
        assertEquals(listOf("Aardvark", "Middle", "Zulu"), repository.allVisibleSongs.first().map { it.album })

        repository.settings.setSortOrder(SongSortOrder.DURATION_DESC)
        assertEquals(listOf(300_000L, 200_000L, 120_000L), repository.allVisibleSongs.first().map { it.durationMs })

        repository.settings.setSortOrder(SongSortOrder.DATE_ADDED_DESC)
        assertEquals(listOf(30L, 20L, 10L), repository.allVisibleSongs.first().map { it.dateAddedSec })
    }
}
