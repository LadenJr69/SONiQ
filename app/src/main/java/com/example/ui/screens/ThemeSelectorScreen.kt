package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.R
import com.example.data.UserPreferencesSnapshot
import com.example.model.AppThemeMode
import com.example.model.ColorThemePreset
import com.example.model.ImageThemePreset
import com.example.model.PlayerLayoutStyle
import com.example.ui.players.PlayerStyleMiniPreview

private enum class ThemeTab(val label: String) {
    COLOR("Colors"),
    IMAGE("Images"),
    PLAYER("Players")
}

@Composable
fun ThemeSelectorScreen(
    preferences: UserPreferencesSnapshot,
    onBack: () -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectColorPreset: (ColorThemePreset) -> Unit,
    onSelectImagePreset: (ImageThemePreset) -> Unit,
    onPickCustomPhoto: () -> Unit,
    onSelectPlayerLayout: (PlayerLayoutStyle) -> Unit,
    onRestoreDefault: () -> Unit,
    bottomPadding: Dp
) {
    val cs = MaterialTheme.colorScheme
    var selectedTab by remember { mutableStateOf(ThemeTab.COLOR) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("theme_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Text("Themes & Customization", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            IconButton(onClick = onRestoreDefault, modifier = Modifier.testTag("theme_restore_default_button")) {
                Icon(Icons.Rounded.Restore, contentDescription = "Restore default theme")
            }
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            ThemeTab.entries.forEachIndexed { idx, tab ->
                SegmentedButton(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    shape = SegmentedButtonDefaults.itemShape(idx, ThemeTab.entries.size),
                    modifier = Modifier.testTag("theme_tab_${tab.name.lowercase()}")
                ) {
                    Text(tab.label)
                }
            }
        }

        when (selectedTab) {
            ThemeTab.COLOR -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val active = preferences.themeMode == mode
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) cs.primary else cs.surfaceContainer,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectThemeMode(mode) }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) cs.onPrimary else cs.onSurface
                                    )
                                }
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, bottomPadding + 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(ColorThemePreset.entries) { preset ->
                            val isSelected = preferences.colorTheme == preset
                            val isGlassMono = preset == ColorThemePreset.APPLE_MUSIC ||
                                preset == ColorThemePreset.SPOTIFY_CRYSTAL ||
                                preset == ColorThemePreset.PURE_MONOCHROME ||
                                preset == ColorThemePreset.FROST_WHITE
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isGlassMono && !preset.isLightPreferred) {
                                    Color(0xB81C1C1F)
                                } else {
                                    Color(preset.surfaceHex).copy(alpha = if (isGlassMono) 0.85f else 0.90f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 0.7.dp,
                                    color = if (isSelected) Color(preset.primaryHex) else Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { onSelectColorPreset(preset) }
                                    .testTag("color_theme_${preset.name}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(Modifier.size(20.dp).clip(CircleShape).background(Color(preset.primaryHex)))
                                            Box(Modifier.size(20.dp).clip(CircleShape).background(Color(preset.secondaryHex)))
                                            Box(Modifier.size(20.dp).clip(CircleShape).background(Color(preset.tertiaryHex)))
                                        }
                                        if (isSelected) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Active",
                                                tint = Color(preset.primaryHex),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (preset.isLightPreferred) Color(0xFF0E0E12) else Color.White
                                    )
                                    Text(
                                        text = when (preset) {
                                            ColorThemePreset.APPLE_MUSIC -> "OLED Black + Apple Red Glass"
                                            ColorThemePreset.SPOTIFY_CRYSTAL -> "Jet Black + Green Crystal"
                                            ColorThemePreset.PURE_MONOCHROME -> "Black & White Glass"
                                            ColorThemePreset.FROST_WHITE -> "White Frosted Glass"
                                            else -> if (preset.isLightPreferred) "Light Accent" else "Dark Studio"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (preset.isLightPreferred) Color(0xFF565662) else Color(0xFFE5E5EA)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ThemeTab.IMAGE -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onPickCustomPhoto,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pick_custom_theme_image_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pick Local Photo")
                        }
                        OutlinedButton(
                            onClick = { onSelectImagePreset(ImageThemePreset.NONE) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear Image")
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, bottomPadding + 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(ImageThemePreset.entries) { imgPreset ->
                            val isSelected = preferences.imageTheme == imgPreset
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = cs.surfaceContainer,
                                border = BorderStroke(
                                    if (isSelected) 2.5.dp else 1.dp,
                                    if (isSelected) cs.primary else cs.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        if (imgPreset == ImageThemePreset.CUSTOM_URI && preferences.customThemeImageUri.isBlank()) {
                                            onPickCustomPhoto()
                                        } else {
                                            onSelectImagePreset(imgPreset)
                                        }
                                    }
                                    .testTag("image_theme_${imgPreset.name}")
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1.25f)
                                    ) {
                                        when (imgPreset) {
                                            ImageThemePreset.NONE -> Box(
                                                Modifier
                                                    .fillMaxSize()
                                                    .background(Color(preferences.colorTheme.backgroundHex)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("Color Only", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                            }
                                            ImageThemePreset.AURORA -> Image(
                                                painterResource(R.drawable.img_theme_aurora),
                                                contentDescription = imgPreset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            ImageThemePreset.SUNSET_VINYL -> Image(
                                                painterResource(R.drawable.img_theme_sunset_vinyl),
                                                contentDescription = imgPreset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            ImageThemePreset.COSMIC_NEBULA -> Image(
                                                painterResource(R.drawable.img_theme_nebula),
                                                contentDescription = imgPreset.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            ImageThemePreset.CUSTOM_URI -> {
                                                if (preferences.customThemeImageUri.isNotBlank()) {
                                                    AsyncImage(
                                                        model = preferences.customThemeImageUri.toUri(),
                                                        contentDescription = imgPreset.displayName,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(
                                                        Modifier
                                                            .fillMaxSize()
                                                            .background(cs.surfaceVariant),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Rounded.PhotoLibrary, null, tint = cs.primary)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = imgPreset.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = imgPreset.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = cs.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            ThemeTab.PLAYER -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, bottomPadding + 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(PlayerLayoutStyle.entries) { style ->
                        val selected = preferences.playerLayout == style
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.5f) else cs.surfaceContainer,
                            border = BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) cs.primary else cs.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectPlayerLayout(style) }
                                .testTag("theme_player_style_${style.name}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                PlayerStyleMiniPreview(
                                    style = style,
                                    accentColor = cs.primary,
                                    surfaceColor = cs.surface
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(style.displayName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    style.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
