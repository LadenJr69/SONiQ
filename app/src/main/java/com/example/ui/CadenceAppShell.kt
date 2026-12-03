package com.example.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.model.ImageThemePreset
import com.example.model.Song
import com.example.model.SystemPlaylistType
import com.example.navigation.AlbumDetailRoute
import com.example.navigation.AlbumsRoute
import com.example.navigation.ArtistDetailRoute
import com.example.navigation.ArtistsRoute
import com.example.navigation.EqualizerRoute
import com.example.navigation.FolderDetailRoute
import com.example.navigation.FoldersRoute
import com.example.navigation.GenreDetailRoute
import com.example.navigation.GenresRoute
import com.example.navigation.HomeRoute
import com.example.navigation.LyricsEditorRoute
import com.example.navigation.PlaylistDetailRoute
import com.example.navigation.PlaylistsRoute
import com.example.navigation.SearchRoute
import com.example.navigation.SettingsRoute
import com.example.navigation.SongsRoute
import com.example.navigation.ThemeSelectorRoute
import com.example.navigation.WidgetManagerRoute
import com.example.permissions.AudioPermissionHelper
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.CreateOrRenamePlaylistDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.QueueBottomSheet
import com.example.ui.components.SleepTimerSheet
import com.example.ui.components.SongInfoDialog
import com.example.ui.players.NowPlayingScreen
import com.example.ui.screens.AlbumsScreen
import com.example.ui.screens.ArtistsScreen
import com.example.ui.screens.CollectionDetailScreen
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.GenresScreen
import com.example.ui.screens.LyricsEditorScreen
import com.example.ui.screens.MainMusicScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.ThemeSelectorScreen
import com.example.ui.screens.UserPlaylistDetailScreen
import com.example.ui.screens.WidgetManagerScreen
import com.example.repository.MusicRepository
import com.example.ui.theme.CadenceGlass
import com.example.ui.theme.CadenceTheme
import com.example.ui.theme.CadenceThemeBackdrop
import kotlinx.coroutines.flow.collectLatest

private data class TopNavItem(
    val route: Any,
    val label: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun CadenceAppShell(
    viewModel: MusicViewModel,
    initialOpenPlayer: Boolean = false
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val hiddenSongs by viewModel.hiddenSongs.collectAsStateWithLifecycle()
    val favorites by viewModel.favoriteSongs.collectAsStateWithLifecycle()
    val recentlyPlayed by viewModel.recentlyPlayedSongs.collectAsStateWithLifecycle()
    val mostPlayed by viewModel.mostPlayedSongs.collectAsStateWithLifecycle()
    val albums by viewModel.albums.collectAsStateWithLifecycle()
    val artists by viewModel.artists.collectAsStateWithLifecycle()
    val folders by viewModel.folders.collectAsStateWithLifecycle()
    val genres by viewModel.genres.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val sleepTimerState by viewModel.sleepTimerState.collectAsStateWithLifecycle()
    val eqState by viewModel.equalizerState.collectAsStateWithLifecycle()
    val lyricsState by viewModel.lyricsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val isScanning by viewModel.isScanning.collectAsStateWithLifecycle()
    val selectedSongIds by viewModel.selectedSongIds.collectAsStateWithLifecycle()

    var hasAudioPermission by remember {
        mutableStateOf(AudioPermissionHelper.hasAudioPermission(context))
    }
    var showFullPlayer by remember(initialOpenPlayer) { mutableStateOf(initialOpenPlayer) }
    var showQueueSheet by remember { mutableStateOf(false) }
    var showSleepTimerSheet by remember { mutableStateOf(false) }
    var songInfoTarget by remember { mutableStateOf<Song?>(null) }
    var addToPlaylistSongIds by remember { mutableStateOf<List<Long>?>(null) }
    var showSaveQueuePlaylistDialog by remember { mutableStateOf(false) }
    var lyricsTargetSong by remember { mutableStateOf<Song?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            viewModel.scanLibrary(silent = false)
        } else {
            viewModel.emitMessage("Audio permission denied — you can still pick folders manually")
        }
    }

    val safFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.addSafFolder(uri)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            viewModel.setImageTheme(ImageThemePreset.CUSTOM_URI, uri.toString())
        }
    }

    val lrcImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val targetId = (lyricsTargetSong ?: playbackState.currentSong)?.id ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            viewModel.importLyricsUri(targetId, uri)
        }
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup(uri)
        }
    }

    val backupRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.restoreBackup(uri)
        }
    }

    LaunchedEffect(Unit) {
        hasAudioPermission = AudioPermissionHelper.hasAudioPermission(context)
        if (hasAudioPermission) {
            viewModel.scanLibrary(silent = true)
        }
        viewModel.toastEvents.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val topDestinations = remember {
        listOf(
            TopNavItem(HomeRoute, "Home", Icons.Rounded.Home, "nav_home"),
            TopNavItem(SongsRoute, "Songs", Icons.Rounded.MusicNote, "nav_songs"),
            TopNavItem(AlbumsRoute, "Albums", Icons.Rounded.Album, "nav_albums"),
            TopNavItem(FoldersRoute, "Folders", Icons.Rounded.Folder, "nav_folders"),
            TopNavItem(PlaylistsRoute, "Playlists", Icons.AutoMirrored.Rounded.PlaylistPlay, "nav_playlists")
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val showBottomNavigation = topDestinations.any { item ->
        when (item.route) {
            is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
            is SongsRoute -> currentDest?.hasRoute<SongsRoute>() == true
            is AlbumsRoute -> currentDest?.hasRoute<AlbumsRoute>() == true
            is FoldersRoute -> currentDest?.hasRoute<FoldersRoute>() == true
            is PlaylistsRoute -> currentDest?.hasRoute<PlaylistsRoute>() == true
            else -> false
        }
    }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CadenceTheme(
        themeMode = preferences.themeMode,
        colorPreset = preferences.colorTheme,
        imagePreset = preferences.imageTheme,
        customImageUri = preferences.customThemeImageUri
    ) {
        CadenceThemeBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp
                val miniPlayerOffsetPadding = if (playbackState.currentSong != null) 78.dp else 0.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!isWideScreen) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                MiniPlayerBar(
                                    playbackState = playbackState,
                                    positionMsFlow = viewModel.positionMs,
                                    onOpenFullPlayer = { showFullPlayer = true },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    onSkipPrevious = viewModel::skipPrevious,
                                    onOpenQueue = { showQueueSheet = true }
                                )
                                if (showBottomNavigation) {
                                    Surface(
                                        shape = RoundedCornerShape(26.dp),
                                        color = CadenceGlass.dockColor(),
                                        border = CadenceGlass.cardBorder(width = 0.6.dp),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        NavigationBar(
                                            containerColor = Color.Transparent,
                                            tonalElevation = 0.dp,
                                            windowInsets = WindowInsets(0, 0, 0, 0)
                                        ) {
                                            val cs = MaterialTheme.colorScheme
                                            val navItemColors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = cs.primary,
                                                selectedTextColor = cs.primary,
                                                indicatorColor = Color.Transparent,
                                                unselectedIconColor = cs.onSurfaceVariant,
                                                unselectedTextColor = cs.onSurfaceVariant
                                            )
                                            topDestinations.forEach { item ->
                                                val selected = when (item.route) {
                                                    is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                                    is SongsRoute -> currentDest?.hasRoute<SongsRoute>() == true
                                                    is AlbumsRoute -> currentDest?.hasRoute<AlbumsRoute>() == true
                                                    is FoldersRoute -> currentDest?.hasRoute<FoldersRoute>() == true
                                                    is PlaylistsRoute -> currentDest?.hasRoute<PlaylistsRoute>() == true
                                                    else -> false
                                                }
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { navigateTopLevel(item.route) },
                                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                                    label = {
                                                        Text(
                                                            text = item.label,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = navItemColors,
                                                    modifier = Modifier.testTag(item.tag)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(bottom = if (isWideScreen) 0.dp else innerPadding.calculateBottomPadding())
                    ) {
                        if (isWideScreen) {
                            Surface(
                                color = CadenceGlass.dockColor(),
                                border = CadenceGlass.cardBorder(),
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                NavigationRail(
                                    containerColor = Color.Transparent,
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    val cs = MaterialTheme.colorScheme
                                    val railItemColors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = cs.primary,
                                        selectedTextColor = cs.primary,
                                        indicatorColor = Color.Transparent,
                                        unselectedIconColor = cs.onSurfaceVariant,
                                        unselectedTextColor = cs.onSurfaceVariant
                                    )
                                    topDestinations.forEach { item ->
                                        val selected = when (item.route) {
                                            is HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                            is SongsRoute -> currentDest?.hasRoute<SongsRoute>() == true
                                            is AlbumsRoute -> currentDest?.hasRoute<AlbumsRoute>() == true
                                            is FoldersRoute -> currentDest?.hasRoute<FoldersRoute>() == true
                                            is PlaylistsRoute -> currentDest?.hasRoute<PlaylistsRoute>() == true
                                            else -> false
                                        }
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { navigateTopLevel(item.route) },
                                            icon = { Icon(item.icon, contentDescription = item.label) },
                                            label = {
                                                Text(
                                                    text = item.label,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            colors = railItemColors
                                        )
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                            val navEasing = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
                            NavHost(
                                navController = navController,
                                startDestination = HomeRoute,
                                enterTransition = {
                                    fadeIn(tween(210, easing = navEasing)) +
                                        slideInHorizontally(tween(220, easing = navEasing)) { it / 14 }
                                },
                                exitTransition = {
                                    fadeOut(tween(180, easing = navEasing)) +
                                        slideOutHorizontally(tween(200, easing = navEasing)) { -it / 18 }
                                },
                                popEnterTransition = {
                                    fadeIn(tween(210, easing = navEasing)) +
                                        slideInHorizontally(tween(220, easing = navEasing)) { -it / 14 }
                                },
                                popExitTransition = {
                                    fadeOut(tween(180, easing = navEasing)) +
                                        slideOutHorizontally(tween(200, easing = navEasing)) { it / 14 }
                                },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable<HomeRoute> {
                                    MainMusicScreen(
                                        songs = songs,
                                        albums = albums,
                                        recentlyPlayed = recentlyPlayed,
                                        mostPlayed = mostPlayed,
                                        favorites = favorites,
                                        playbackState = playbackState,
                                        sleepTimerState = sleepTimerState,
                                        hasAudioPermission = hasAudioPermission,
                                        isScanning = isScanning,
                                        onRequestPermission = {
                                            audioPermissionLauncher.launch(AudioPermissionHelper.requiredAudioPermission())
                                        },
                                        onPickSafFolder = { safFolderLauncher.launch(null) },
                                        onRescan = { viewModel.scanLibrary(silent = false) },
                                        onShuffleAll = viewModel::shuffleAll,
                                        onPlaySongs = { list, idx -> viewModel.playSongs(list, idx) },
                                        onOpenSearch = { navController.navigate(SearchRoute) },
                                        onOpenEqualizer = { navController.navigate(EqualizerRoute) },
                                        onOpenSleepTimer = { showSleepTimerSheet = true },
                                        onOpenThemes = { navController.navigate(ThemeSelectorRoute) },
                                        onOpenWidgets = { navController.navigate(WidgetManagerRoute) },
                                        onOpenSettings = { navController.navigate(SettingsRoute) },
                                        onOpenSongs = { navigateTopLevel(SongsRoute) },
                                        onOpenAlbums = { navigateTopLevel(AlbumsRoute) },
                                        onOpenArtists = { navController.navigate(ArtistsRoute) },
                                        onOpenFolders = { navigateTopLevel(FoldersRoute) },
                                        onOpenGenres = { navController.navigate(GenresRoute) },
                                        onOpenPlaylists = { navigateTopLevel(PlaylistsRoute) },
                                        onOpenSystemPlaylist = { sysType ->
                                            navController.navigate(PlaylistDetailRoute(playlistId = -1L, systemType = sysType.name))
                                        },
                                        onOpenAlbum = { album ->
                                            navController.navigate(AlbumDetailRoute(album.id, album.name))
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<SongsRoute> {
                                    SongsScreen(
                                        songs = songs,
                                        playbackState = playbackState,
                                        sortOrder = preferences.sortOrder,
                                        selectedSongIds = selectedSongIds,
                                        hasAudioPermission = hasAudioPermission,
                                        onRequestPermission = {
                                            audioPermissionLauncher.launch(AudioPermissionHelper.requiredAudioPermission())
                                        },
                                        onPickSafFolder = { safFolderLauncher.launch(null) },
                                        onRescan = { viewModel.scanLibrary(silent = false) },
                                        onSortChange = viewModel::setSortOrder,
                                        onPlaySongs = viewModel::playSongs,
                                        onToggleSongSelection = viewModel::toggleSongSelection,
                                        onSelectAll = { viewModel.selectAllSongs(songs) },
                                        onClearSelection = viewModel::clearSongSelection,
                                        onPlaySelected = viewModel::playSelectedSongs,
                                        onAddSelectedToQueue = viewModel::addSelectedToQueue,
                                        onAddSelectedToPlaylist = {
                                            addToPlaylistSongIds = selectedSongIds.toList()
                                            viewModel.clearSongSelection()
                                        },
                                        onFavoriteSelected = viewModel::favoriteSelectedSongs,
                                        onHideSelected = viewModel::hideSelectedSongs,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        onHideSong = { viewModel.setSongHidden(it.id, true) },
                                        onShowSongInfo = { songInfoTarget = it },
                                        onOpenSearch = { navController.navigate(SearchRoute) },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<AlbumsRoute> {
                                    AlbumsScreen(
                                        albums = albums,
                                        onAlbumClick = { album ->
                                            navController.navigate(AlbumDetailRoute(album.id, album.name))
                                        },
                                        onRescan = { viewModel.scanLibrary(silent = false) },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<AlbumDetailRoute> { entry ->
                                    val route = entry.toRoute<AlbumDetailRoute>()
                                    val albumKey = remember(route.albumName) {
                                        MusicRepository.normalizeAlbumKey(route.albumName)
                                    }
                                    val albumSongs = remember(songs, albumKey) {
                                        songs.filter { MusicRepository.normalizeAlbumKey(it.album) == albumKey }
                                            .sortedWith(
                                                compareBy<Song>(
                                                    { if (it.trackNumber > 0) it.trackNumber else Int.MAX_VALUE },
                                                    { it.title.lowercase() }
                                                )
                                            )
                                    }
                                    val albumObj = albums.firstOrNull {
                                        MusicRepository.normalizeAlbumKey(it.name) == albumKey || it.id == route.albumId
                                    }
                                    CollectionDetailScreen(
                                        title = MusicRepository.cleanDisplayAlbumName(route.albumName),
                                        subtitle = albumObj?.artist ?: "Album",
                                        artworkUri = albumObj?.artworkUri ?: albumSongs.firstOrNull { it.albumArtUri.isNotBlank() }?.albumArtUri.orEmpty(),
                                        songs = albumSongs,
                                        playbackState = playbackState,
                                        onBack = { navController.popBackStack() },
                                        onPlaySongs = viewModel::playSongs,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        onHideSong = { viewModel.setSongHidden(it.id, true) },
                                        onShowSongInfo = { songInfoTarget = it },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<ArtistsRoute> {
                                    ArtistsScreen(
                                        artists = artists,
                                        onArtistClick = { artist ->
                                            navController.navigate(ArtistDetailRoute(artist.name))
                                        },
                                        onRescan = { viewModel.scanLibrary(silent = false) },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<ArtistDetailRoute> { entry ->
                                    val route = entry.toRoute<ArtistDetailRoute>()
                                    val artistSongs = remember(songs, route.artistName) {
                                        songs.filter { it.artist.trim().ifBlank { "Unknown Artist" } == route.artistName }
                                    }
                                    val artistAlbums = remember(albums, artistSongs) {
                                        val artistAlbumKeys = artistSongs.map { MusicRepository.normalizeAlbumKey(it.album) }.toSet()
                                        albums.filter { MusicRepository.normalizeAlbumKey(it.name) in artistAlbumKeys }
                                    }
                                    CollectionDetailScreen(
                                        title = route.artistName,
                                        subtitle = "${artistAlbums.size} albums",
                                        artworkUri = artistSongs.firstOrNull()?.albumArtUri.orEmpty(),
                                        songs = artistSongs,
                                        relatedAlbums = artistAlbums,
                                        playbackState = playbackState,
                                        onBack = { navController.popBackStack() },
                                        onPlaySongs = viewModel::playSongs,
                                        onAlbumClick = { album ->
                                            navController.navigate(AlbumDetailRoute(album.id, album.name))
                                        },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        onHideSong = { viewModel.setSongHidden(it.id, true) },
                                        onShowSongInfo = { songInfoTarget = it },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<FoldersRoute> {
                                    FoldersScreen(
                                        folders = folders,
                                        onFolderClick = { folder ->
                                            navController.navigate(FolderDetailRoute(folder.path, folder.name))
                                        },
                                        onToggleFolderSelected = viewModel::toggleFolderSelected,
                                        onPickSafFolder = { safFolderLauncher.launch(null) },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<FolderDetailRoute> { entry ->
                                    val route = entry.toRoute<FolderDetailRoute>()
                                    val folderSongs = remember(songs, route.folderPath) {
                                        songs.filter { it.folderPath == route.folderPath }
                                    }
                                    CollectionDetailScreen(
                                        title = route.folderName,
                                        subtitle = route.folderPath,
                                        artworkUri = folderSongs.firstOrNull()?.albumArtUri.orEmpty(),
                                        songs = folderSongs,
                                        playbackState = playbackState,
                                        onBack = { navController.popBackStack() },
                                        onPlaySongs = viewModel::playSongs,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        onHideSong = { viewModel.setSongHidden(it.id, true) },
                                        onShowSongInfo = { songInfoTarget = it },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<GenresRoute> {
                                    GenresScreen(
                                        genres = genres,
                                        onGenreClick = { genre ->
                                            navController.navigate(GenreDetailRoute(genre.name))
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<GenreDetailRoute> { entry ->
                                    val route = entry.toRoute<GenreDetailRoute>()
                                    val genreSongs = remember(songs, route.genreName) {
                                        songs.filter { it.genre == route.genreName }
                                    }
                                    CollectionDetailScreen(
                                        title = route.genreName,
                                        subtitle = "Genre",
                                        artworkUri = genreSongs.firstOrNull()?.albumArtUri.orEmpty(),
                                        songs = genreSongs,
                                        playbackState = playbackState,
                                        onBack = { navController.popBackStack() },
                                        onPlaySongs = viewModel::playSongs,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        onHideSong = { viewModel.setSongHidden(it.id, true) },
                                        onShowSongInfo = { songInfoTarget = it },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<PlaylistsRoute> {
                                    PlaylistsScreen(
                                        playlists = playlists,
                                        favoritesCount = favorites.size,
                                        recentCount = recentlyPlayed.size,
                                        mostPlayedCount = mostPlayed.size,
                                        onCreatePlaylist = { viewModel.createPlaylist(it) },
                                        onRenamePlaylist = viewModel::renamePlaylist,
                                        onDeletePlaylist = viewModel::deletePlaylist,
                                        onOpenUserPlaylist = { pl ->
                                            navController.navigate(PlaylistDetailRoute(playlistId = pl.id))
                                        },
                                        onOpenSystemPlaylist = { sys ->
                                            navController.navigate(PlaylistDetailRoute(playlistId = -1L, systemType = sys.name))
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<PlaylistDetailRoute> { entry ->
                                    val route = entry.toRoute<PlaylistDetailRoute>()
                                    val sysType = route.systemType.takeIf { it.isNotBlank() }?.let {
                                        runCatching { SystemPlaylistType.valueOf(it) }.getOrNull()
                                    }
                                    val userPlaylist = playlists.firstOrNull { it.id == route.playlistId }
                                    val userSongs by if (route.playlistId > 0L) {
                                        viewModel.observePlaylistSongs(route.playlistId).collectAsStateWithLifecycle(emptyList())
                                    } else {
                                        remember { mutableStateOf(emptyList()) }
                                    }

                                    val resolvedSongs = when (sysType) {
                                        SystemPlaylistType.FAVORITES -> favorites
                                        SystemPlaylistType.RECENTLY_PLAYED -> recentlyPlayed
                                        SystemPlaylistType.MOST_PLAYED -> mostPlayed
                                        null -> userSongs
                                    }
                                    val systemTitle = when (sysType) {
                                        SystemPlaylistType.FAVORITES -> "Favorites"
                                        SystemPlaylistType.RECENTLY_PLAYED -> "Recently Played"
                                        SystemPlaylistType.MOST_PLAYED -> "Most Played"
                                        null -> "Playlist"
                                    }

                                    UserPlaylistDetailScreen(
                                        playlist = userPlaylist,
                                        songs = resolvedSongs,
                                        allLibrarySongs = songs,
                                        playbackState = playbackState,
                                        isEditableUserPlaylist = sysType == null && route.playlistId > 0L,
                                        systemTitle = systemTitle,
                                        onBack = { navController.popBackStack() },
                                        onPlaySongs = viewModel::playSongs,
                                        onRenamePlaylist = { newName ->
                                            viewModel.renamePlaylist(route.playlistId, newName)
                                        },
                                        onDeletePlaylist = {
                                            viewModel.deletePlaylist(route.playlistId)
                                        },
                                        onAddSongs = { ids ->
                                            viewModel.addSongsToPlaylist(route.playlistId, ids)
                                        },
                                        onRemoveSong = { songId ->
                                            viewModel.removeSongFromPlaylist(route.playlistId, songId)
                                        },
                                        onReorderSongs = { ordered ->
                                            viewModel.reorderPlaylistSongs(route.playlistId, ordered)
                                        },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onPlayNext = viewModel::playNext,
                                        onAddToQueue = { viewModel.addToQueue(listOf(it)) },
                                        onOpenLyrics = { song ->
                                            lyricsTargetSong = song
                                            viewModel.loadLyricsForSong(song)
                                            navController.navigate(LyricsEditorRoute)
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<SearchRoute> {
                                    SearchScreen(
                                        query = searchQuery,
                                        results = searchResults,
                                        history = searchHistory,
                                        playbackState = playbackState,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onCommitQuery = viewModel::commitSearchToHistory,
                                        onDeleteHistoryItem = viewModel::deleteSearchHistoryItem,
                                        onClearHistory = viewModel::clearSearchHistory,
                                        onBack = { navController.popBackStack() },
                                        onPlaySong = { list, idx -> viewModel.playSongs(list, idx) },
                                        onAlbumClick = { album ->
                                            navController.navigate(AlbumDetailRoute(album.id, album.name))
                                        },
                                        onArtistClick = { artist ->
                                            navController.navigate(ArtistDetailRoute(artist.name))
                                        },
                                        onPlaylistClick = { pl ->
                                            navController.navigate(PlaylistDetailRoute(playlistId = pl.id))
                                        },
                                        onFolderClick = { folder ->
                                            navController.navigate(FolderDetailRoute(folder.path, folder.name))
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<EqualizerRoute> {
                                    EqualizerScreen(
                                        state = eqState,
                                        onBack = { navController.popBackStack() },
                                        onSetEnabled = viewModel::setEqEnabled,
                                        onSetTenBandMode = viewModel::setEqTenBandMode,
                                        onSetBandLevel = viewModel::setEqBandLevel,
                                        onApplyPreset = viewModel::applyEqPreset,
                                        onSaveCustomPreset = viewModel::saveCustomEqPreset,
                                        onDeleteCustomPreset = viewModel::deleteCustomEqPreset,
                                        onSetBassBoost = viewModel::setBassBoost,
                                        onSetReverbPreset = viewModel::setReverbPreset,
                                        onReset = viewModel::resetEq,
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<ThemeSelectorRoute> {
                                    ThemeSelectorScreen(
                                        preferences = preferences,
                                        onBack = { navController.popBackStack() },
                                        onSelectThemeMode = viewModel::setThemeMode,
                                        onSelectColorPreset = viewModel::setColorTheme,
                                        onSelectImagePreset = { viewModel.setImageTheme(it) },
                                        onPickCustomPhoto = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onSelectPlayerLayout = viewModel::setPlayerLayout,
                                        onRestoreDefault = viewModel::restoreDefaultTheme,
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<WidgetManagerRoute> {
                                    WidgetManagerScreen(
                                        playbackState = playbackState,
                                        preferences = preferences,
                                        onBack = { navController.popBackStack() },
                                        onUpdateWidgetSettings = viewModel::setWidgetSettings,
                                        onNotifyUser = viewModel::emitMessage,
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<LyricsEditorRoute> {
                                    val activeSong = lyricsTargetSong ?: playbackState.currentSong
                                    LyricsEditorScreen(
                                        song = activeSong,
                                        positionMsFlow = viewModel.positionMs,
                                        lyricsState = lyricsState,
                                        onBack = {
                                            lyricsTargetSong = null
                                            navController.popBackStack()
                                        },
                                        onImportLrcFile = {
                                            lrcImportLauncher.launch(arrayOf("text/*", "application/octet-stream"))
                                        },
                                        onSearchOnline = {
                                            activeSong?.let { viewModel.searchOnlineLyrics(it) }
                                        },
                                        onSaveLyrics = { raw ->
                                            activeSong?.let { viewModel.saveCustomLyrics(it.id, raw) }
                                        },
                                        onSaveSyncedLines = { lines ->
                                            activeSong?.let { viewModel.saveSyncedLyricLines(it.id, lines) }
                                        },
                                        onShiftOffset = viewModel::shiftLyricsOffset,
                                        onClearLyrics = {
                                            activeSong?.let { viewModel.clearLyrics(it.id) }
                                        },
                                        onSeekTo = viewModel::seekTo,
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }

                                composable<SettingsRoute> {
                                    SettingsScreen(
                                        preferences = preferences,
                                        songs = songs,
                                        hiddenSongs = hiddenSongs,
                                        onBack = { navController.popBackStack() },
                                        onRescanLibrary = { viewModel.scanLibrary(silent = false) },
                                        onOpenFolders = { navigateTopLevel(FoldersRoute) },
                                        onUnhideSong = { viewModel.setSongHidden(it.id, false) },
                                        onOpenEqualizer = { navController.navigate(EqualizerRoute) },
                                        onOpenSleepTimer = { showSleepTimerSheet = true },
                                        onOpenThemes = { navController.navigate(ThemeSelectorRoute) },
                                        onOpenWidgets = { navController.navigate(WidgetManagerRoute) },
                                        onSetCrossfadeSeconds = viewModel::setCrossfadeSeconds,
                                        onSetMinTrackDuration = viewModel::setMinTrackDurationSec,
                                        onSetLyricsSettings = viewModel::setLyricsSettings,
                                        onSetNotificationArtwork = viewModel::setShowNotificationArtwork,
                                        onExportBackup = {
                                            backupExportLauncher.launch("soniq_backup.json")
                                        },
                                        onRestoreBackup = {
                                            backupRestoreLauncher.launch(arrayOf("application/json", "*/*"))
                                        },
                                        bottomPadding = if (isWideScreen) miniPlayerOffsetPadding else 8.dp
                                    )
                                }
                            }

                            if (isWideScreen) {
                                MiniPlayerBar(
                                    playbackState = playbackState,
                                    positionMsFlow = viewModel.positionMs,
                                    onOpenFullPlayer = { showFullPlayer = true },
                                    onTogglePlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    onSkipPrevious = viewModel::skipPrevious,
                                    onOpenQueue = { showQueueSheet = true },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                )
                            }
                        }
                    }
                }

                // Full-screen Now Playing Player Overlay
                AnimatedVisibility(
                    visible = showFullPlayer,
                    enter = slideInVertically(
                        animationSpec = spring(
                            dampingRatio = 0.90f,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { it } + fadeIn(animationSpec = tween(220)),
                    exit = slideOutVertically(
                        animationSpec = spring(
                            dampingRatio = 0.95f,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) { it } + fadeOut(animationSpec = tween(180))
                ) {
                    NowPlayingScreen(
                        playbackState = playbackState,
                        positionMsFlow = viewModel.positionMs,
                        preferences = preferences,
                        sleepTimerState = sleepTimerState,
                        lyricsState = lyricsState,
                        onCollapse = { showFullPlayer = false },
                        onSelectLayoutStyle = viewModel::setPlayerLayout,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onSeekTo = viewModel::seekTo,
                        onNext = viewModel::skipNext,
                        onPrevious = viewModel::skipPrevious,
                        onToggleShuffle = viewModel::toggleShuffle,
                        onCycleRepeat = viewModel::cycleRepeatMode,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onOpenQueue = { showQueueSheet = true },
                        onOpenEqualizer = {
                            showFullPlayer = false
                            navController.navigate(EqualizerRoute)
                        },
                        onOpenLyricsEditor = {
                            showFullPlayer = false
                            lyricsTargetSong = playbackState.currentSong
                            navController.navigate(LyricsEditorRoute)
                        },
                        onOpenSleepTimer = { showSleepTimerSheet = true },
                        onOpenAddToPlaylist = { addToPlaylistSongIds = listOf(it.id) },
                        onChangeSpeed = viewModel::setPlaybackSpeed
                    )
                }
            }
        }

        // Global Sheets & Dialogs
        if (showQueueSheet) {
            QueueBottomSheet(
                playbackState = playbackState,
                onDismiss = { showQueueSheet = false },
                onSkipToIndex = viewModel::skipToQueueIndex,
                onMoveItem = viewModel::moveQueueItem,
                onRemoveItem = viewModel::removeFromQueue,
                onClearQueue = viewModel::clearQueue,
                onSaveQueueAsPlaylist = {
                    showQueueSheet = false
                    showSaveQueuePlaylistDialog = true
                }
            )
        }

        if (showSleepTimerSheet) {
            SleepTimerSheet(
                state = sleepTimerState,
                onDismiss = { showSleepTimerSheet = false },
                onStartMinutes = viewModel::startSleepTimer,
                onCancelTimer = viewModel::cancelSleepTimer,
                onResetTimer = viewModel::resetSleepTimer,
                onToggleStopAfterTrack = viewModel::setSleepTimerStopAfterTrack
            )
        }

        songInfoTarget?.let { song ->
            SongInfoDialog(song = song, onDismiss = { songInfoTarget = null })
        }

        addToPlaylistSongIds?.let { idsToAdd ->
            AddToPlaylistDialog(
                playlists = playlists,
                onDismiss = { addToPlaylistSongIds = null },
                onSelectPlaylist = { pl ->
                    viewModel.addSongsToPlaylist(pl.id, idsToAdd)
                    addToPlaylistSongIds = null
                },
                onCreateAndAdd = { name ->
                    viewModel.createPlaylist(name = name, songIds = idsToAdd)
                    addToPlaylistSongIds = null
                }
            )
        }

        if (showSaveQueuePlaylistDialog) {
            CreateOrRenamePlaylistDialog(
                title = "Save Queue as Playlist",
                confirmLabel = "Save",
                onDismiss = { showSaveQueuePlaylistDialog = false },
                onConfirm = { name ->
                    viewModel.createPlaylist(
                        name = name,
                        songIds = playbackState.queue.map { it.id }
                    )
                    showSaveQueuePlaylistDialog = false
                }
            )
        }
    }
}
