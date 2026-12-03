package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Album
import com.example.model.PlaybackState
import com.example.model.SleepTimerState
import com.example.model.Song
import com.example.model.SystemPlaylistType
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.PermissionPromptCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CadenceGlass
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils

private data class AppleTopPickCard(
    val id: String,
    val eyebrow: String,
    val title: String,
    val subtitle: String,
    val artworkUri: String? = null,
    val icon: ImageVector = Icons.Rounded.MusicNote,
    val gradient: List<Color>,
    val testTag: String? = null,
    val onClick: () -> Unit
)

@Composable
fun MainMusicScreen(
    songs: List<Song>,
    albums: List<Album>,
    recentlyPlayed: List<Song>,
    mostPlayed: List<Song>,
    favorites: List<Song>,
    playbackState: PlaybackState,
    sleepTimerState: SleepTimerState,
    hasAudioPermission: Boolean,
    isScanning: Boolean,
    onRequestPermission: () -> Unit,
    onPickSafFolder: () -> Unit,
    onRescan: () -> Unit,
    onShuffleAll: () -> Unit,
    onPlaySongs: (List<Song>, Int) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSongs: () -> Unit,
    onOpenAlbums: () -> Unit,
    onOpenArtists: () -> Unit,
    onOpenFolders: () -> Unit,
    onOpenGenres: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onOpenSystemPlaylist: (SystemPlaylistType) -> Unit,
    onOpenAlbum: (Album) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    val topPicks = remember(songs.size, albums, favorites.size, mostPlayed.size, recentlyPlayed.size) {
        buildList {
            add(
                AppleTopPickCard(
                    id = "favorites_mix",
                    eyebrow = "MADE FOR YOU",
                    title = "Favorites Mix",
                    subtitle = "${favorites.size} loved tracks",
                    icon = Icons.Rounded.Favorite,
                    gradient = listOf(Color(0xFFFA243C), Color(0xFF7D0D23)),
                    testTag = "home_favorites_card",
                    onClick = { onOpenSystemPlaylist(SystemPlaylistType.FAVORITES) }
                )
            )
            add(
                AppleTopPickCard(
                    id = "heavy_rotation",
                    eyebrow = "ON REPEAT",
                    title = "Heavy Rotation",
                    subtitle = "${mostPlayed.size} top tracks",
                    icon = Icons.Rounded.Equalizer,
                    gradient = listOf(Color(0xFF3A1C71), Color(0xFFD76D77)),
                    testTag = "home_most_played_card",
                    onClick = { onOpenSystemPlaylist(SystemPlaylistType.MOST_PLAYED) }
                )
            )
            if (songs.isNotEmpty()) {
                add(
                    AppleTopPickCard(
                        id = "personal_station",
                        eyebrow = "PERSONAL STATION",
                        title = "Discovery Station",
                        subtitle = "Shuffle all ${songs.size} songs",
                        icon = Icons.Rounded.Shuffle,
                        gradient = listOf(Color(0xFFFF375F), Color(0xFF1F1F26)),
                        testTag = "home_shuffle_all_button",
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onShuffleAll()
                        }
                    )
                )
            }
            albums.take(4).forEach { album ->
                add(
                    AppleTopPickCard(
                        id = "top_pick_album_${album.id}",
                        eyebrow = "ALBUM PICK",
                        title = album.name,
                        subtitle = album.artist,
                        artworkUri = album.artworkUri,
                        gradient = listOf(Color(0xFF2C2C2E), Color(0xFF121214)),
                        onClick = { onOpenAlbum(album) }
                    )
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(bottom = bottomPadding + 22.dp)
    ) {
        // Apple Music iOS Large Title Navigation Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_soniq_logo),
                            contentDescription = "SONiQ logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "SONiQ • LISTEN NOW",
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.primary
                        )
                    }
                    Text(
                        text = "Home",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (sleepTimerState.isActive) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CadenceGlass.containerColor(elevated = true),
                            border = CadenceGlass.cardBorder(selected = true),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSleepTimer)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Bedtime,
                                    contentDescription = "Sleep timer active",
                                    tint = cs.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = FormatUtils.formatDurationMs(sleepTimerState.remainingMs),
                                    style = CadenceMonoStyle,
                                    color = cs.primary
                                )
                            }
                        }
                    }
                    AppleHeaderIconButton(
                        icon = Icons.Rounded.Search,
                        contentDescription = "Search music",
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("home_search_button")
                    )
                    AppleHeaderIconButton(
                        icon = Icons.Rounded.Equalizer,
                        contentDescription = "Equalizer",
                        onClick = onOpenEqualizer,
                        modifier = Modifier.testTag("home_eq_button")
                    )
                    AppleHeaderIconButton(
                        icon = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    )
                    Surface(
                        shape = RoundedCornerShape(11.dp),
                        color = Color.Black,
                        border = CadenceGlass.cardBorder(),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .clickable(onClick = onOpenThemes)
                            .testTag("home_soniq_logo_button")
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_soniq_logo),
                            contentDescription = "SONiQ Themes",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Apple Music Top Picks Featured Carousel
        item {
            SectionHeader(title = "Top Picks for You")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(topPicks, key = { it.id }) { card ->
                    AppleFeaturedCard(card = card)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Permission / Empty Prompt or Apple Music Resume Bar
        if (!hasAudioPermission && songs.isEmpty()) {
            item {
                PermissionPromptCard(
                    onGrantPermission = onRequestPermission,
                    onAddFolder = onPickSafFolder
                )
            }
        } else if (songs.isEmpty()) {
            item {
                EmptyLibraryState(
                    title = if (isScanning) "Scanning your library..." else "Your Library is Empty",
                    subtitle = "Scan your phone to bring in your audio files, or choose a folder manually.",
                    primaryActionLabel = "Scan Music",
                    onPrimaryAction = onRescan,
                    secondaryActionLabel = "Choose Folder",
                    onSecondaryAction = onPickSafFolder
                )
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CadenceGlass.containerColor(elevated = true),
                    border = CadenceGlass.cardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CadenceGlass.cardBrush())
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = playbackState.currentSong?.let {
                                    if (playbackState.isPlaying) "NOW PLAYING" else "CONTINUE LISTENING"
                                } ?: "LOCAL LIBRARY",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.primary
                            )
                            Text(
                                text = playbackState.currentSong?.title ?: "${songs.size} Songs • ${albums.size} Albums",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = playbackState.currentSong?.artist ?: "Spatial & Lossless-ready local player",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRescan,
                            modifier = Modifier.testTag("home_rescan_button")
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = cs.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Rescan library",
                                    tint = cs.primary
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = cs.primary,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onShuffleAll()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play shuffle mix",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Apple Music Shelf 1: Recently Played (Pure edge-rounded square covers + text below)
        if (recentlyPlayed.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recently Played",
                    actionLabel = "See All",
                    onActionClick = { onOpenSystemPlaylist(SystemPlaylistType.RECENTLY_PLAYED) }
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(recentlyPlayed.take(12), key = { _, s -> "recent_${s.id}" }) { idx, song ->
                        Column(
                            modifier = Modifier
                                .width(142.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPlaySongs(recentlyPlayed, idx) }
                        ) {
                            AlbumArtImage(
                                artworkUri = song.albumArtUri,
                                contentDescription = song.title,
                                modifier = Modifier.size(142.dp),
                                shape = RoundedCornerShape(10.dp),
                                targetSizePx = 300,
                                crossfadeMs = 50
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = cs.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Apple Music Shelf 2: Albums in Your Library
        if (albums.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Albums",
                    actionLabel = "See All",
                    onActionClick = onOpenAlbums
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(albums.take(12), key = { "album_${it.name.lowercase()}_${it.id}" }) { album ->
                        Column(
                            modifier = Modifier
                                .width(142.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onOpenAlbum(album) }
                        ) {
                            AlbumArtImage(
                                artworkUri = album.artworkUri,
                                contentDescription = album.name,
                                modifier = Modifier.size(142.dp),
                                shape = RoundedCornerShape(10.dp),
                                targetSizePx = 300,
                                crossfadeMs = 50
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = album.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                color = cs.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = album.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Apple Music Library Shortcuts Row (preserves home_tools_row & home_chip_themes)
        item {
            SectionHeader(title = "Library")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.testTag("home_tools_row")
            ) {
                val shortcuts = listOf(
                    Triple("Songs", Icons.Rounded.MusicNote, onOpenSongs),
                    Triple("Albums", Icons.Rounded.Album, onOpenAlbums),
                    Triple("Artists", Icons.Rounded.Person, onOpenArtists),
                    Triple("Folders", Icons.Rounded.Folder, onOpenFolders),
                    Triple("Genres", Icons.Rounded.Category, onOpenGenres),
                    Triple("Playlists", Icons.AutoMirrored.Rounded.PlaylistPlay, onOpenPlaylists),
                    Triple("Sleep", Icons.Rounded.Bedtime, onOpenSleepTimer),
                    Triple("Themes", Icons.Rounded.Palette, onOpenThemes),
                    Triple("Widgets", Icons.Rounded.Widgets, onOpenWidgets)
                )
                items(shortcuts) { (label, icon, action) ->
                    AppleLibraryShortcutChip(
                        label = label,
                        icon = icon,
                        onClick = action
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Apple Music Clean Track List ("Stations & Songs")
        if (songs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Songs in Your Library",
                    actionLabel = "See All",
                    onActionClick = onOpenSongs
                )
            }
            itemsIndexed(songs.take(8), key = { _, s -> "home_song_${s.id}" }) { idx, song ->
                val isCurrent = playbackState.currentSong?.id == song.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlaySongs(songs, idx) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtImage(
                            artworkUri = song.albumArtUri,
                            contentDescription = song.title,
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            targetSizePx = 160,
                            crossfadeMs = 0
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isCurrent) cs.primary else cs.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${song.artist} — ${song.album}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = FormatUtils.formatDurationMs(song.durationMs),
                            style = CadenceMonoStyle,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                        thickness = 0.5.dp,
                        color = cs.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AppleFeaturedCard(
    card: AppleTopPickCard
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .width(236.dp)
            .let { mod -> if (card.testTag != null) mod.testTag(card.testTag) else mod }
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = card.onClick)
    ) {
        Text(
            text = card.eyebrow,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.8.sp,
            color = cs.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CadenceGlass.containerColor(elevated = true),
            border = CadenceGlass.cardBorder(),
            modifier = Modifier
                .fillMaxWidth()
                .height(254.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (card.artworkUri != null) {
                    AlbumArtImage(
                        artworkUri = card.artworkUri,
                        contentDescription = card.title,
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(16.dp),
                        targetSizePx = 360,
                        crossfadeMs = 60
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(card.gradient)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = card.icon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.90f),
                            modifier = Modifier
                                .padding(bottom = 44.dp)
                                .size(68.dp)
                        )
                    }
                }

                // Frosted bottom editorial strip matching Apple Music Top Picks cards
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xCC0D0D10),
                                    Color(0xF00A0A0D)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = card.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play ${card.title}",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppleHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = CircleShape,
        color = CadenceGlass.containerColor(elevated = true),
        border = CadenceGlass.cardBorder(),
        modifier = Modifier.size(38.dp)
    ) {
        IconButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun AppleLibraryShortcutChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CadenceGlass.containerColor(elevated = true),
        border = CadenceGlass.cardBorder(),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("home_chip_${label.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .background(CadenceGlass.cardBrush())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = cs.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
                color = cs.onSurface
            )
        }
    }
}
