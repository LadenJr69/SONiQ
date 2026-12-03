package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.PlaybackState
import com.example.model.Playlist
import com.example.model.SearchResults
import com.example.model.Song
import com.example.model.SystemPlaylistType
import com.example.ui.components.AlbumArtImage
import com.example.ui.components.CreateOrRenamePlaylistDialog
import com.example.ui.components.EmptyLibraryState
import com.example.ui.components.SectionHeader
import com.example.ui.components.SongListRow

@Composable
fun PlaylistsScreen(
    playlists: List<Playlist>,
    favoritesCount: Int,
    recentCount: Int,
    mostPlayedCount: Int,
    onCreatePlaylist: (String) -> Unit,
    onRenamePlaylist: (Long, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onOpenUserPlaylist: (Playlist) -> Unit,
    onOpenSystemPlaylist: (SystemPlaylistType) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var showCreateDialog by remember { mutableStateOf(false) }
    var renamingPlaylist by remember { mutableStateOf<Playlist?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomPadding + 80.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Playlists", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Your personal mixes & smart collections",
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
            }

            item {
                SystemPlaylistCard(
                    title = "Favorites",
                    subtitle = "$favoritesCount loved tracks",
                    icon = Icons.Rounded.Favorite,
                    onClick = { onOpenSystemPlaylist(SystemPlaylistType.FAVORITES) }
                )
            }
            item {
                SystemPlaylistCard(
                    title = "Recently Played",
                    subtitle = "$recentCount recent tracks",
                    icon = Icons.Rounded.History,
                    onClick = { onOpenSystemPlaylist(SystemPlaylistType.RECENTLY_PLAYED) }
                )
            }
            item {
                SystemPlaylistCard(
                    title = "Most Played",
                    subtitle = "$mostPlayedCount top tracks",
                    icon = Icons.Rounded.Equalizer,
                    onClick = { onOpenSystemPlaylist(SystemPlaylistType.MOST_PLAYED) }
                )
            }

            item {
                SectionHeader(
                    title = "Your Playlists",
                    actionLabel = "+ New",
                    onActionClick = { showCreateDialog = true }
                )
            }

            if (playlists.isEmpty()) {
                item {
                    EmptyLibraryState(
                        icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                        title = "No custom playlists yet",
                        subtitle = "Group tracks for workouts, late-night drives, or quiet mornings.",
                        primaryActionLabel = "Create Playlist",
                        onPrimaryAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(playlists, key = { it.id }) { playlist ->
                    var menuOpen by remember { mutableStateOf(false) }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = com.example.ui.theme.CadenceGlass.containerColor(elevated = true),
                        border = com.example.ui.theme.CadenceGlass.cardBorder(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenUserPlaylist(playlist) }
                            .testTag("playlist_card_${playlist.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AlbumArtImage(
                                artworkUri = playlist.artworkUri,
                                contentDescription = playlist.name,
                                modifier = Modifier.size(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                targetSizePx = 160,
                                crossfadeMs = 0
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(playlist.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "${playlist.songCount} tracks",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant
                                )
                            }
                            Box {
                                IconButton(onClick = { menuOpen = true }) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "Playlist options")
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Rename") },
                                        leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                        onClick = {
                                            menuOpen = false
                                            renamingPlaylist = playlist
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete") },
                                        leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                                        onClick = {
                                            menuOpen = false
                                            onDeletePlaylist(playlist.id)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = cs.primary,
            contentColor = cs.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = bottomPadding + 18.dp)
                .testTag("create_playlist_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create playlist")
        }
    }

    if (showCreateDialog) {
        CreateOrRenamePlaylistDialog(
            title = "Create Playlist",
            confirmLabel = "Create",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreatePlaylist(name)
                showCreateDialog = false
            }
        )
    }

    renamingPlaylist?.let { target ->
        CreateOrRenamePlaylistDialog(
            title = "Rename Playlist",
            initialName = target.name,
            confirmLabel = "Rename",
            onDismiss = { renamingPlaylist = null },
            onConfirm = { newName ->
                onRenamePlaylist(target.id, newName)
                renamingPlaylist = null
            }
        )
    }
}

@Composable
private fun SystemPlaylistCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = com.example.ui.theme.CadenceGlass.containerColor(elevated = true),
        border = com.example.ui.theme.CadenceGlass.cardBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = cs.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = cs.onPrimary)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun UserPlaylistDetailScreen(
    playlist: Playlist?,
    songs: List<Song>,
    allLibrarySongs: List<Song>,
    playbackState: PlaybackState,
    isEditableUserPlaylist: Boolean,
    systemTitle: String,
    onBack: () -> Unit,
    onPlaySongs: (List<Song>, Int, Boolean) -> Unit,
    onRenamePlaylist: (String) -> Unit,
    onDeletePlaylist: () -> Unit,
    onAddSongs: (List<Long>) -> Unit,
    onRemoveSong: (Long) -> Unit,
    onReorderSongs: (List<Long>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onOpenLyrics: (Song) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var showAddSongsDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val displayName = playlist?.name ?: systemTitle

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = displayName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (isEditableUserPlaylist) {
                IconButton(onClick = { showAddSongsDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add songs to playlist")
                }
                IconButton(onClick = { showRenameDialog = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename playlist")
                }
                IconButton(onClick = {
                    onDeletePlaylist()
                    onBack()
                }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist")
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { if (songs.isNotEmpty()) onPlaySongs(songs, 0, false) },
                enabled = songs.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Play (${songs.size})")
            }
            OutlinedButton(
                onClick = { if (songs.isNotEmpty()) onPlaySongs(songs, songs.indices.random(), true) },
                enabled = songs.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Shuffle")
            }
        }

        if (songs.isEmpty()) {
            EmptyLibraryState(
                title = "Playlist is Empty",
                subtitle = if (isEditableUserPlaylist) "Tap + above to add songs to this playlist." else "Play or favorite songs to populate this smart playlist.",
                primaryActionLabel = if (isEditableUserPlaylist) "Add Songs" else null,
                onPrimaryAction = if (isEditableUserPlaylist) { { showAddSongsDialog = true } } else null
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(songs, key = { idx, s -> "${s.id}_$idx" }) { idx, song ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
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
                                onAddToPlaylist = {},
                                onOpenLyrics = { onOpenLyrics(song) },
                                onHideSong = {},
                                onShowInfo = {}
                            )
                        }
                        if (isEditableUserPlaylist) {
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        val mutable = songs.map { it.id }.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx - 1, item)
                                        onReorderSongs(mutable)
                                    }
                                },
                                enabled = idx > 0
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = {
                                    if (idx < songs.lastIndex) {
                                        val mutable = songs.map { it.id }.toMutableList()
                                        val item = mutable.removeAt(idx)
                                        mutable.add(idx + 1, item)
                                        onReorderSongs(mutable)
                                    }
                                },
                                enabled = idx < songs.lastIndex
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onRemoveSong(song.id) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog && playlist != null) {
        CreateOrRenamePlaylistDialog(
            title = "Rename Playlist",
            initialName = playlist.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = {
                onRenamePlaylist(it)
                showRenameDialog = false
            }
        )
    }

    if (showAddSongsDialog) {
        val existingIds = songs.map { it.id }.toSet()
        val candidates = allLibrarySongs.filter { it.id !in existingIds }
        var picked by remember { mutableStateOf<Set<Long>>(emptySet()) }
        AlertDialog(
            onDismissRequest = { showAddSongsDialog = false },
            title = { Text("Add Songs to $displayName") },
            text = {
                if (candidates.isEmpty()) {
                    Text("All library songs are already in this playlist.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        items(candidates, key = { it.id }) { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        picked = if (s.id in picked) picked - s.id else picked + s.id
                                    }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = s.id in picked,
                                    onCheckedChange = {
                                        picked = if (s.id in picked) picked - s.id else picked + s.id
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(s.artist, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddSongs(picked.toList())
                        showAddSongsDialog = false
                    },
                    enabled = picked.isNotEmpty()
                ) { Text("Add (${picked.size})") }
            },
            dismissButton = {
                TextButton(onClick = { showAddSongsDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    query: String,
    results: SearchResults,
    history: List<String>,
    playbackState: PlaybackState,
    onQueryChange: (String) -> Unit,
    onCommitQuery: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit,
    onPlaySong: (List<Song>, Int) -> Unit,
    onAlbumClick: (Album) -> Unit,
    onArtistClick: (Artist) -> Unit,
    onPlaylistClick: (Playlist) -> Unit,
    onFolderClick: (Folder) -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Songs", "Albums", "Artists", "Playlists", "Folders")

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Artists, Songs, Albums, and More") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = cs.onSurfaceVariant) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_input_field")
            )
        }

        if (query.isBlank()) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (history.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Searches", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onClearHistory) { Text("Clear All") }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        history.forEach { term ->
                            InputChip(
                                selected = false,
                                onClick = { onQueryChange(term) },
                                label = { Text(term) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Remove $term",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onDeleteHistoryItem(term) }
                                    )
                                }
                            )
                        }
                    }
                } else {
                    EmptyLibraryState(
                        icon = Icons.Rounded.Search,
                        title = "Search Your Library",
                        subtitle = "Find any song, album, artist, playlist, or folder instantaneously."
                    )
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }

            if (results.isEmpty) {
                EmptyLibraryState(
                    icon = Icons.Rounded.Search,
                    title = "Nothing matched \"$query\"",
                    subtitle = "Check spelling or try searching by artist, album, or folder name."
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = bottomPadding + 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if ((selectedCategory == "All" || selectedCategory == "Songs") && results.songs.isNotEmpty()) {
                        item { SectionHeader("Songs (${results.songs.size})") }
                        itemsIndexed(results.songs, key = { _, s -> "sr_song_${s.id}" }) { idx, song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommitQuery(query)
                                        onPlaySong(results.songs, idx)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtImage(
                                    artworkUri = song.albumArtUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(46.dp),
                                    targetSizePx = 160,
                                    crossfadeMs = 0
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        song.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (playbackState.currentSong?.id == song.id) cs.primary else cs.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${song.artist} • ${song.album}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if ((selectedCategory == "All" || selectedCategory == "Albums") && results.albums.isNotEmpty()) {
                        item { SectionHeader("Albums (${results.albums.size})") }
                        items(results.albums, key = { "sr_album_${it.name.lowercase()}_${it.id}" }) { album ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommitQuery(query)
                                        onAlbumClick(album)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtImage(
                                    artworkUri = album.artworkUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(46.dp),
                                    targetSizePx = 160,
                                    crossfadeMs = 0
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(album.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${album.artist} • ${album.songCount} tracks", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if ((selectedCategory == "All" || selectedCategory == "Artists") && results.artists.isNotEmpty()) {
                        item { SectionHeader("Artists (${results.artists.size})") }
                        items(results.artists, key = { "sr_artist_${it.name}" }) { artist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommitQuery(query)
                                        onArtistClick(artist)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtImage(
                                    artworkUri = artist.artworkUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(46.dp),
                                    shape = CircleShape,
                                    targetSizePx = 160,
                                    crossfadeMs = 0
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(artist.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${artist.songCount} songs", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if ((selectedCategory == "All" || selectedCategory == "Playlists") && results.playlists.isNotEmpty()) {
                        item { SectionHeader("Playlists (${results.playlists.size})") }
                        items(results.playlists, key = { "sr_pl_${it.id}" }) { pl ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommitQuery(query)
                                        onPlaylistClick(pl)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtImage(
                                    artworkUri = pl.artworkUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(46.dp),
                                    targetSizePx = 160,
                                    crossfadeMs = 0
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(pl.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${pl.songCount} tracks", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    if ((selectedCategory == "All" || selectedCategory == "Folders") && results.folders.isNotEmpty()) {
                        item { SectionHeader("Folders (${results.folders.size})") }
                        items(results.folders, key = { "sr_folder_${it.path}" }) { folder ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCommitQuery(query)
                                        onFolderClick(folder)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(folder.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${folder.songCount} tracks • ${folder.path}", style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
