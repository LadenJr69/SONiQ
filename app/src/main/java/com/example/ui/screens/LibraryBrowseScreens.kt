package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.Album
import com.example.model.Artist
import com.example.model.Folder
import com.example.model.Genre
import com.example.model.PlaybackState
import com.example.model.Song
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongListRow
import com.example.ui.theme.CadenceGlass
import com.example.utils.FormatUtils

@Composable
fun AlbumsScreen(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    onRescan: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Albums", style = MaterialTheme.typography.headlineMedium)
                Text("${albums.size} albums", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
        if (albums.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Rounded.Album,
                title = "No Albums Yet",
                subtitle = "Albums appear here once local music is indexed.",
                primaryActionLabel = "Scan Music",
                onPrimaryAction = onRescan
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> 4
                    maxWidth >= 600.dp -> 3
                    else -> 2
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 6.dp,
                        bottom = bottomPadding + 16.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(albums, key = { "album_${it.name.lowercase()}_${it.id}" }) { album ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onAlbumClick(album) }
                                .testTag("album_card_${album.id}")
                        ) {
                            AlbumArtImage(
                                artworkUri = album.artworkUri,
                                contentDescription = album.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                                shape = RoundedCornerShape(12.dp),
                                targetSizePx = 360,
                                crossfadeMs = 60
                            )
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = album.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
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
    }
}

@Composable
fun ArtistsScreen(
    artists: List<Artist>,
    onArtistClick: (Artist) -> Unit,
    onRescan: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Artists", style = MaterialTheme.typography.headlineMedium)
            Text("${artists.size} artists", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        if (artists.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Rounded.Person,
                title = "No Artists Found",
                subtitle = "Artists are grouped automatically from your audio metadata.",
                primaryActionLabel = "Scan Music",
                onPrimaryAction = onRescan
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = bottomPadding + 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(artists, key = { it.name }) { artist ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CadenceGlass.containerColor(),
                        border = CadenceGlass.cardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onArtistClick(artist) }
                            .testTag("artist_row_${artist.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlbumArtImage(
                                artworkUri = artist.artworkUri,
                                contentDescription = artist.name,
                                modifier = Modifier.size(54.dp),
                                shape = CircleShape,
                                targetSizePx = 160,
                                crossfadeMs = 0
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = artist.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${artist.albumCount} albums • ${artist.songCount} songs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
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
fun FoldersScreen(
    folders: List<Folder>,
    onFolderClick: (Folder) -> Unit,
    onToggleFolderSelected: (Folder) -> Unit,
    onPickSafFolder: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Folders", style = MaterialTheme.typography.headlineMedium)
                Text("${folders.size} music folders", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            OutlinedButton(
                onClick = onPickSafFolder,
                modifier = Modifier.testTag("folders_add_saf_button")
            ) {
                Icon(Icons.Rounded.CreateNewFolder, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add Folder")
            }
        }
        if (folders.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Rounded.Folder,
                title = "No Music Folders",
                subtitle = "Add a local folder using Storage Access Framework or grant audio permission.",
                primaryActionLabel = "Pick Folder",
                onPrimaryAction = onPickSafFolder
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = bottomPadding + 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(folders, key = { it.path }) { folder ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CadenceGlass.containerColor(),
                        border = CadenceGlass.cardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onFolderClick(folder) }
                            .testTag("folder_row_${folder.name}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cs.primaryContainer,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Folder, null, tint = cs.primary)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${folder.songCount} songs • ${folder.path}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Checkbox(
                                checked = folder.isSelected,
                                onCheckedChange = { onToggleFolderSelected(folder) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GenresScreen(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Genres", style = MaterialTheme.typography.headlineMedium)
            Text("${genres.size} genres from audio metadata", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        if (genres.isEmpty()) {
            EmptyLibraryState(
                icon = Icons.Rounded.Category,
                title = "No Genre Tags Found",
                subtitle = "Audio files with embedded Genre ID3 metadata will appear here automatically."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = bottomPadding + 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(genres, key = { it.name }) { genre ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CadenceGlass.containerColor(),
                        border = CadenceGlass.cardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onGenreClick(genre) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlbumArtImage(
                                artworkUri = genre.artworkUri,
                                contentDescription = genre.name,
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                targetSizePx = 160,
                                crossfadeMs = 0
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(genre.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${genre.songCount} tracks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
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
fun CollectionDetailScreen(
    title: String,
    subtitle: String,
    artworkUri: String,
    songs: List<Song>,
    relatedAlbums: List<Album> = emptyList(),
    playbackState: PlaybackState,
    onBack: () -> Unit,
    onPlaySongs: (List<Song>, Int, Boolean) -> Unit,
    onAlbumClick: ((Album) -> Unit)? = null,
    onToggleFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onOpenLyrics: (Song) -> Unit,
    onHideSong: (Song) -> Unit,
    onShowSongInfo: (Song) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    val totalDuration = songs.sumOf { it.durationMs }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Navigate back")
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtImage(
                    artworkUri = artworkUri,
                    contentDescription = title,
                    modifier = Modifier.size(116.dp),
                    shape = RoundedCornerShape(20.dp),
                    targetSizePx = 360,
                    crossfadeMs = 60
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(4.dp))
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
                    Text(
                        text = "${songs.size} tracks • ${FormatUtils.formatDurationMs(totalDuration)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.primary
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CadenceGlass.containerColor(elevated = true),
                    border = CadenceGlass.cardBorder(width = 0.5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = songs.isNotEmpty()) { onPlaySongs(songs, 0, false) }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = cs.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = cs.primary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CadenceGlass.containerColor(elevated = true),
                    border = CadenceGlass.cardBorder(width = 0.5.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = songs.isNotEmpty()) { onPlaySongs(songs, songs.indices.random(), true) }
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Shuffle, null, tint = cs.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Shuffle", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = cs.primary)
                    }
                }
            }
        }

        if (relatedAlbums.isNotEmpty() && onAlbumClick != null) {
            item {
                SectionHeader(title = "Albums")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(relatedAlbums, key = { "rel_album_${it.name.lowercase()}_${it.id}" }) { album ->
                        Column(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onAlbumClick(album) }
                                .padding(4.dp)
                        ) {
                            AlbumArtImage(
                                artworkUri = album.artworkUri,
                                contentDescription = album.name,
                                modifier = Modifier.size(112.dp),
                                shape = RoundedCornerShape(14.dp),
                                targetSizePx = 240,
                                crossfadeMs = 50
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(album.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Tracks")
        }

        itemsIndexed(songs, key = { _, s -> "detail_song_${s.id}" }) { idx, song ->
            SongListRow(
                song = song,
                isCurrentSong = playbackState.currentSong?.id == song.id,
                isPlaying = playbackState.isPlaying,
                isSelectionMode = false,
                isSelected = false,
                onClick = { onPlaySongs(songs, idx, false) },
                onLongClick = {},
                onToggleFavorite = { onToggleFavorite(song) },
                onPlayNext = { onPlayNext(song) },
                onAddToQueue = { onAddToQueue(song) },
                onAddToPlaylist = { onAddToPlaylist(song) },
                onOpenLyrics = { onOpenLyrics(song) },
                onHideSong = { onHideSong(song) },
                onShowInfo = { onShowSongInfo(song) }
            )
        }
    }
}
