package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.UserPreferencesSnapshot
import com.example.model.PlaybackState
import com.example.model.WidgetStyleType
import com.example.ui.components.AlbumArtImage
import com.example.widgets.CircularMusicWidgetReceiver
import com.example.widgets.ClassicMusicWidgetReceiver
import com.example.widgets.MiniMusicWidgetReceiver
import com.example.widgets.PracticalMusicWidgetReceiver
import com.example.widgets.SimpleMusicWidgetReceiver
import com.example.widgets.StylishMusicWidgetReceiver
import com.example.widgets.VinylMusicWidgetReceiver

@Composable
fun WidgetManagerScreen(
    playbackState: PlaybackState,
    preferences: UserPreferencesSnapshot,
    onBack: () -> Unit,
    onUpdateWidgetSettings: (Boolean, Boolean, Float) -> Unit,
    onNotifyUser: (String) -> Unit,
    bottomPadding: Dp
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val songTitle = playbackState.currentSong?.title ?: "Midnight Echoes"
    val songArtist = playbackState.currentSong?.artist ?: "SONiQ Studio"
    val artUri = playbackState.currentSong?.albumArtUri.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bottomPadding + 20.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("widget_mgr_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text("Widget Manager", style = MaterialTheme.typography.titleLarge)
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cs.surfaceContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Widget Appearance", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dark Widget Surface", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.widgetDarkTheme,
                            onCheckedChange = {
                                onUpdateWidgetSettings(it, preferences.widgetShowArtwork, preferences.widgetOpacity)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show Album Artwork", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = preferences.widgetShowArtwork,
                            onCheckedChange = {
                                onUpdateWidgetSettings(preferences.widgetDarkTheme, it, preferences.widgetOpacity)
                            }
                        )
                    }
                    Text(
                        text = "Background Opacity (${(preferences.widgetOpacity * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant
                    )
                    Slider(
                        value = preferences.widgetOpacity,
                        onValueChange = {
                            onUpdateWidgetSettings(preferences.widgetDarkTheme, preferences.widgetShowArtwork, it)
                        },
                        valueRange = 0.4f..1f
                    )
                }
            }
        }

        items(WidgetStyleType.entries) { widgetType ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.surfaceContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, cs.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(widgetType.displayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "${widgetType.sizeLabel} • ${widgetType.description}",
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Live Widget Preview
                    WidgetLivePreviewCard(
                        type = widgetType,
                        title = songTitle,
                        artist = songArtist,
                        artworkUri = artUri,
                        isPlaying = playbackState.isPlaying,
                        darkSurface = preferences.widgetDarkTheme,
                        showArt = preferences.widgetShowArtwork,
                        opacity = preferences.widgetOpacity
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val receiverClass = when (widgetType) {
                                WidgetStyleType.MINI -> MiniMusicWidgetReceiver::class.java
                                WidgetStyleType.CLASSIC -> ClassicMusicWidgetReceiver::class.java
                                WidgetStyleType.SIMPLE -> SimpleMusicWidgetReceiver::class.java
                                WidgetStyleType.CIRCULAR -> CircularMusicWidgetReceiver::class.java
                                WidgetStyleType.VINYL -> VinylMusicWidgetReceiver::class.java
                                WidgetStyleType.STYLISH -> StylishMusicWidgetReceiver::class.java
                                WidgetStyleType.PRACTICAL -> PracticalMusicWidgetReceiver::class.java
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                val mgr = AppWidgetManager.getInstance(context)
                                if (mgr.isRequestPinAppWidgetSupported) {
                                    mgr.requestPinAppWidget(ComponentName(context, receiverClass), null, null)
                                } else {
                                    onNotifyUser("Pinning not supported by launcher — add ${widgetType.displayName} from your home screen widget picker.")
                                }
                            } else {
                                onNotifyUser("Long-press your home screen and select ${widgetType.displayName} from Widgets.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_widget_${widgetType.name}")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add ${widgetType.displayName} to Home")
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetLivePreviewCard(
    type: WidgetStyleType,
    title: String,
    artist: String,
    artworkUri: String,
    isPlaying: Boolean,
    darkSurface: Boolean,
    showArt: Boolean,
    opacity: Float
) {
    val bgColor = (if (darkSurface) Color(0xFF171622) else Color(0xFFF3F1F9)).copy(alpha = opacity)
    val textColor = if (darkSurface) Color.White else Color(0xFF171622)
    val subColor = if (darkSurface) Color(0xFFE5E5EA) else Color(0xFF5D5972)
    val accent = MaterialTheme.colorScheme.primary
    val playIcon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow

    Surface(
        shape = RoundedCornerShape(if (type == WidgetStyleType.CIRCULAR) 48.dp else 20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        when (type) {
            WidgetStyleType.MINI, WidgetStyleType.SIMPLE -> {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showArt && type == WidgetStyleType.MINI) {
                        AlbumArtImage(artworkUri, null, Modifier.size(40.dp), RoundedCornerShape(10.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = textColor, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artist, color = subColor, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    if (type == WidgetStyleType.SIMPLE) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = textColor)
                        Spacer(Modifier.width(8.dp))
                    }
                    Icon(playIcon, null, tint = accent)
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.SkipNext, null, tint = textColor)
                }
            }
            WidgetStyleType.CIRCULAR -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(contentAlignment = Alignment.Center) {
                            if (showArt) {
                                AlbumArtImage(artworkUri, null, Modifier.size(64.dp), CircleShape)
                            }
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(playIcon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(title, color = textColor, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
            }
            WidgetStyleType.VINYL -> {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0A0A0E)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (showArt) {
                            AlbumArtImage(artworkUri, null, Modifier.size(44.dp), CircleShape)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = textColor, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(artist, color = subColor, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = textColor)
                            Icon(playIcon, null, tint = accent)
                            Icon(Icons.Rounded.SkipNext, null, tint = textColor)
                        }
                    }
                }
            }
            else -> {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showArt) {
                        AlbumArtImage(artworkUri, null, Modifier.size(72.dp), RoundedCornerShape(14.dp))
                        Spacer(Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, color = textColor, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artist, color = subColor, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = textColor)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(playIcon, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Icon(Icons.Rounded.SkipNext, null, tint = textColor)
                        }
                    }
                }
            }
        }
    }
}
