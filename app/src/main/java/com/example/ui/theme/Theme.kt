package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppThemeMode
import com.example.model.ColorThemePreset
import com.example.model.ImageThemePreset

data class CadenceThemeTokens(
    val colorPreset: ColorThemePreset = ColorThemePreset.APPLE_MUSIC,
    val imagePreset: ImageThemePreset = ImageThemePreset.NONE,
    val customImageUri: String = "",
    val isDark: Boolean = true,
    val hasImageBackdrop: Boolean = false
)

val LocalCadenceTokens = staticCompositionLocalOf { CadenceThemeTokens() }

@Composable
fun CadenceTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    colorPreset: ColorThemePreset = ColorThemePreset.APPLE_MUSIC,
    imagePreset: ImageThemePreset = ImageThemePreset.NONE,
    customImageUri: String = "",
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
    }
    val hasImage = imagePreset != ImageThemePreset.NONE &&
        (imagePreset != ImageThemePreset.CUSTOM_URI || customImageUri.isNotBlank())

    val colorScheme = buildCadenceColorScheme(colorPreset, darkTheme = useDark || hasImage)

    val tokens = remember(colorPreset, imagePreset, customImageUri, useDark, hasImage) {
        CadenceThemeTokens(
            colorPreset = colorPreset,
            imagePreset = imagePreset,
            customImageUri = customImageUri,
            isDark = useDark || hasImage,
            hasImageBackdrop = hasImage
        )
    }

    CompositionLocalProvider(LocalCadenceTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

/**
 * SONiQ Apple-inspired Liquid Glass surface tokens over pure OLED Black.
 */
object CadenceGlass {
    @Composable
    fun cardBrush(highlightAlpha: Float = 1f): Brush {
        val isDark = LocalCadenceTokens.current.isDark
        return remember(isDark, highlightAlpha) {
            if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = (0.09f * highlightAlpha).coerceAtMost(0.24f)),
                        Color.White.copy(alpha = (0.025f * highlightAlpha).coerceAtMost(0.10f))
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.94f),
                        Color(0xFFF2F2F7).copy(alpha = 0.85f)
                    )
                )
            }
        }
    }

    @Composable
    fun cardBorder(selected: Boolean = false, width: Dp = 0.6.dp): BorderStroke {
        val isDark = LocalCadenceTokens.current.isDark
        val cs = MaterialTheme.colorScheme
        return remember(selected, isDark, cs.primary, cs.secondary, width) {
            val brush = if (selected) {
                Brush.linearGradient(
                    colors = listOf(
                        cs.primary.copy(alpha = 0.90f),
                        cs.secondary.copy(alpha = 0.60f)
                    )
                )
            } else if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.08f),
                        Color.Black.copy(alpha = 0.12f)
                    )
                )
            }
            BorderStroke(width = width, brush = brush)
        }
    }

    @Composable
    fun containerColor(elevated: Boolean = false): Color {
        val isDark = LocalCadenceTokens.current.isDark
        return if (isDark) {
            if (elevated) Color(0xB81C1C1F) else Color(0x8A161619)
        } else {
            if (elevated) Color(0xF2F2F2F7) else Color(0xD9F8F8FA)
        }
    }

    @Composable
    fun dockColor(): Color {
        val isDark = LocalCadenceTokens.current.isDark
        return if (isDark) Color(0xD6161619) else Color(0xEBFFFFFF)
    }
}

@Composable
fun CadenceThemeBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val tokens = LocalCadenceTokens.current
    val cs = MaterialTheme.colorScheme

    Box(modifier = modifier.fillMaxSize()) {
        when (tokens.imagePreset) {
            ImageThemePreset.AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_theme_aurora),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ImageThemePreset.SUNSET_VINYL -> {
                Image(
                    painter = painterResource(id = R.drawable.img_theme_sunset_vinyl),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ImageThemePreset.COSMIC_NEBULA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_theme_nebula),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            ImageThemePreset.CUSTOM_URI -> {
                if (tokens.customImageUri.isNotBlank()) {
                    AsyncImage(
                        model = tokens.customImageUri.toUri(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            ImageThemePreset.NONE -> Unit
        }

        if (tokens.hasImageBackdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x8C000000),
                                Color(0xB8000000),
                                Color(0xEB000000)
                            )
                        )
                    )
            )
        } else {
            val primaryColor = cs.primary
            val secondaryColor = cs.secondary
            val bgColor = cs.background
            val isDark = tokens.isDark
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(bgColor)
                    .drawWithCache {
                        val topRadius = size.width * 0.88f
                        val center = Offset(size.width * 0.50f, -size.height * 0.04f)
                        val glowBrush = Brush.radialGradient(
                            colors = listOf(
                                primaryColor.copy(alpha = if (isDark) 0.10f else 0.06f),
                                secondaryColor.copy(alpha = if (isDark) 0.03f else 0.015f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = topRadius.coerceAtLeast(1f)
                        )
                        onDrawBehind {
                            drawCircle(
                                brush = glowBrush,
                                center = center,
                                radius = topRadius
                            )
                        }
                    }
            )
        }

        content()
    }
}
