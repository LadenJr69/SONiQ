package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestorePage
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferencesSnapshot
import com.example.model.Song
import com.example.ui.theme.CadenceMonoStyle
import com.example.utils.FormatUtils
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    preferences: UserPreferencesSnapshot,
    songs: List<Song>,
    hiddenSongs: List<Song>,
    onBack: () -> Unit,
    onRescanLibrary: () -> Unit,
    onOpenFolders: () -> Unit,
    onUnhideSong: (Song) -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWidgets: () -> Unit,
    onSetCrossfadeSeconds: (Int) -> Unit,
    onSetMinTrackDuration: (Int) -> Unit,
    onSetLyricsSettings: (Int, Boolean) -> Unit,
    onSetNotificationArtwork: (Boolean) -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var showHiddenDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val totalAudioBytes = remember(songs) { songs.sumOf { it.sizeBytes } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Settings", style = MaterialTheme.typography.titleLarge)
            }
        }

        item { SettingsSectionTitle("Music Library") }
        item {
            SettingsCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Refresh,
                    title = "Scan Music Library",
                    subtitle = "Re-index device MediaStore audio files (${songs.size} tracks)",
                    onClick = onRescanLibrary
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Folder,
                    title = "Folder Selection",
                    subtitle = "Choose included folders or add folders via Storage Access Framework",
                    onClick = onOpenFolders
                )
                SettingsNavRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Hidden Songs",
                    subtitle = "${hiddenSongs.size} hidden tracks — tap to manage or restore",
                    onClick = { showHiddenDialog = true }
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Minimum Track Duration", style = MaterialTheme.typography.titleSmall)
                        Text("${preferences.minTrackDurationSec} sec", style = CadenceMonoStyle, color = cs.primary)
                    }
                    Slider(
                        value = preferences.minTrackDurationSec.toFloat(),
                        onValueChange = { onSetMinTrackDuration(it.roundToInt()) },
                        valueRange = 0f..60f
                    )
                }
            }
        }

        item { SettingsSectionTitle("Playback & Audio Effects") }
        item {
            SettingsCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Equalizer,
                    title = "Equalizer & Bass Boost",
                    subtitle = if (preferences.eqEnabled) "Active (${preferences.eqPresetName})" else "Tap to configure 5/10-band EQ",
                    onClick = onOpenEqualizer
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Bedtime,
                    title = "Sleep Timer",
                    subtitle = "Auto-stop playback after fixed or custom duration",
                    onClick = onOpenSleepTimer
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Crossfade Smooth Transition", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (preferences.crossfadeSeconds == 0) "Off" else "${preferences.crossfadeSeconds}s",
                            style = CadenceMonoStyle,
                            color = cs.primary
                        )
                    }
                    Slider(
                        value = preferences.crossfadeSeconds.toFloat(),
                        onValueChange = { onSetCrossfadeSeconds(it.roundToInt()) },
                        valueRange = 0f..12f
                    )
                }
                SettingsSwitchRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notification Artwork",
                    subtitle = "Display album art in system media notification & lock screen",
                    checked = preferences.showNotificationArtwork,
                    onCheckedChange = onSetNotificationArtwork
                )
            }
        }

        item { SettingsSectionTitle("Appearance, Player & Lyrics") }
        item {
            SettingsCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Palette,
                    title = "Theme Customization",
                    subtitle = "${preferences.colorTheme.displayName} • ${preferences.imageTheme.displayName}",
                    onClick = onOpenThemes
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Style,
                    title = "Player Customization",
                    subtitle = "Active design: ${preferences.playerLayout.displayName} (8 layouts available)",
                    onClick = onOpenThemes
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Widgets,
                    title = "Home Screen Widgets",
                    subtitle = "Preview & pin 7 widget designs",
                    onClick = onOpenWidgets
                )
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Lyrics Font Size", style = MaterialTheme.typography.titleSmall)
                        Text("${preferences.lyricsFontSizeSp} sp", style = CadenceMonoStyle, color = cs.primary)
                    }
                    Slider(
                        value = preferences.lyricsFontSizeSp.toFloat(),
                        onValueChange = { onSetLyricsSettings(it.roundToInt(), preferences.lyricsShowTimestamps) },
                        valueRange = 13f..28f
                    )
                }
                SettingsSwitchRow(
                    icon = Icons.Rounded.Lyrics,
                    title = "Show LRC Timestamps",
                    subtitle = "Display [mm:ss.xx] tags alongside synchronized lyrics lines",
                    checked = preferences.lyricsShowTimestamps,
                    onCheckedChange = { onSetLyricsSettings(preferences.lyricsFontSizeSp, it) }
                )
            }
        }

        item { SettingsSectionTitle("Backup, Restore & Storage") }
        item {
            SettingsCard {
                SettingsNavRow(
                    icon = Icons.Rounded.Backup,
                    title = "Export Playlists & Settings Backup",
                    subtitle = "Save playlists, favorites, hidden songs, and EQ presets to JSON",
                    onClick = onExportBackup
                )
                SettingsNavRow(
                    icon = Icons.Rounded.RestorePage,
                    title = "Restore From Backup",
                    subtitle = "Import a previously exported SONiQ JSON backup",
                    onClick = onRestoreBackup
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Storage,
                    title = "Storage Information",
                    subtitle = "${songs.size} indexed tracks • ${FormatUtils.formatFileSize(totalAudioBytes)} total audio",
                    onClick = {}
                )
                SettingsNavRow(
                    icon = Icons.Rounded.Info,
                    title = "About SONiQ",
                    subtitle = "Version 1.0 • Native Media3, AudioEffect & Glance Architecture",
                    onClick = { showAboutDialog = true }
                )
            }
        }
    }

    if (showHiddenDialog) {
        AlertDialog(
            onDismissRequest = { showHiddenDialog = false },
            title = { Text("Hidden Songs (${hiddenSongs.size})") },
            text = {
                if (hiddenSongs.isEmpty()) {
                    Text("No songs are currently hidden.")
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                        items(hiddenSongs, key = { it.id }) { song ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(song.artist, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
                                }
                                IconButton(onClick = { onUnhideSong(song) }) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = "Unhide ${song.title}", tint = cs.primary)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showHiddenDialog = false }) { Text("Close") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About SONiQ Music Player") },
            text = {
                Text(
                    "SONiQ is a native Kotlin & Jetpack Compose music player powered by " +
                        "AndroidX Media3 ExoPlayer & MediaSessionService, Android AudioEffect DSP " +
                        "(5/10-band Equalizer, BassBoost, PresetReverb), Room persistence, DataStore " +
                        "preferences, synchronized LRC lyrics studio, 8 selectable player designs, " +
                        "and 7 Jetpack Glance home screen widgets."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("OK") }
            }
        )
    }
}

@Composable
private fun SettingsSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, cs.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = cs.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
