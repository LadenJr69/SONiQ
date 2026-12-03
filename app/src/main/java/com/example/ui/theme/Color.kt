package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.model.ColorThemePreset

val AppleMusicRed = Color(0xFFFA243C)
val AppleMusicRose = Color(0xFFFF375F)
val AppleMutedText = Color(0xFFE5E5EA)
val SpotifyGreen = Color(0xFF1ED760)
val SpotifyDeepGreen = Color(0xFF1DB954)
val JetBlack = Color(0xFF000000)

fun buildCadenceColorScheme(preset: ColorThemePreset, darkTheme: Boolean): ColorScheme {
    val isMonoPreset = preset == ColorThemePreset.PURE_MONOCHROME || preset == ColorThemePreset.FROST_WHITE
    val isAppleMusic = preset == ColorThemePreset.APPLE_MUSIC
    val isSpotifyCrystal = preset == ColorThemePreset.SPOTIFY_CRYSTAL

    val primary = when {
        isAppleMusic -> AppleMusicRed
        isSpotifyCrystal && darkTheme -> SpotifyGreen
        isSpotifyCrystal && !darkTheme -> SpotifyDeepGreen
        isMonoPreset && darkTheme -> Color(0xFFFFFFFF)
        isMonoPreset && !darkTheme -> Color(0xFF0A0A0D)
        else -> Color(preset.primaryHex)
    }
    val secondary = when {
        isAppleMusic -> AppleMusicRose
        isSpotifyCrystal -> SpotifyDeepGreen
        isMonoPreset && darkTheme -> Color(0xFFF2F2F7)
        isMonoPreset && !darkTheme -> Color(0xFF3A3A44)
        else -> Color(preset.secondaryHex)
    }
    val tertiary = when {
        isAppleMusic && darkTheme -> Color(0xFFFFFFFF)
        isAppleMusic && !darkTheme -> Color(0xFF1C1C1E)
        isSpotifyCrystal && darkTheme -> Color(0xFFFFFFFF)
        isMonoPreset && darkTheme -> Color(0xFFE5E5EA)
        isMonoPreset && !darkTheme -> Color(0xFF666672)
        else -> Color(preset.tertiaryHex)
    }

    val onPrimaryColor = when {
        isAppleMusic -> Color.White
        isSpotifyCrystal && darkTheme -> Color.Black
        isMonoPreset && darkTheme -> Color.Black
        else -> if (darkTheme) Color(0xFF0A0A0D) else Color.White
    }

    return if (darkTheme) {
        val bg = when {
            isAppleMusic || isSpotifyCrystal || isMonoPreset -> JetBlack
            preset.isLightPreferred -> JetBlack
            else -> Color(preset.backgroundHex)
        }
        val surfaceBase = if (isAppleMusic) Color(0xFF1C1C1E) else if (preset.isLightPreferred) Color(0xFF141417) else Color(preset.surfaceHex)
        val surfaceVarBase = if (isAppleMusic) Color(0xFF2C2C2E) else if (preset.isLightPreferred) Color(0xFF222226) else Color(preset.surfaceVariantHex)

        val glassSurface = if (isAppleMusic) Color(0xFF1C1C1E).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.06f)
        val glassSurfaceVar = if (isAppleMusic) Color(0xFF2C2C2E).copy(alpha = 0.68f) else Color.White.copy(alpha = 0.10f)

        darkColorScheme(
            primary = primary,
            onPrimary = onPrimaryColor,
            primaryContainer = primary.copy(alpha = if (isMonoPreset) 0.16f else 0.20f),
            onPrimaryContainer = Color(0xFFFFFFFF),
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = secondary.copy(alpha = 0.18f),
            onSecondaryContainer = Color(0xFFFFFFFF),
            tertiary = tertiary,
            onTertiary = Color(0xFF000000),
            background = bg,
            onBackground = Color(0xFFFFFFFF),
            surface = if (isAppleMusic || isSpotifyCrystal || isMonoPreset) glassSurface else surfaceBase.copy(alpha = 0.70f),
            onSurface = Color(0xFFFFFFFF),
            surfaceVariant = if (isAppleMusic || isSpotifyCrystal || isMonoPreset) glassSurfaceVar else surfaceVarBase.copy(alpha = 0.62f),
            onSurfaceVariant = AppleMutedText,
            surfaceContainerLowest = Color(0xCC0A0A0C),
            surfaceContainerLow = Color(0xE8141417),
            surfaceContainer = Color(0xEC1A1A1E),
            surfaceContainerHigh = Color(0xF2222226),
            surfaceContainerHighest = Color(0xF62A2A30),
            outline = Color.White.copy(alpha = 0.26f),
            outlineVariant = Color.White.copy(alpha = 0.14f),
            error = Color(0xFFFF453A),
            onError = Color.White
        )
    } else {
        val bg = when {
            isAppleMusic -> Color(0xFFFFFFFF)
            !preset.isLightPreferred -> Color(0xFFF2F2F7)
            else -> Color(preset.backgroundHex)
        }
        val surfaceBase = when {
            isAppleMusic -> Color(0xFFF2F2F7)
            !preset.isLightPreferred -> Color(0xFFFFFFFF)
            else -> Color(preset.surfaceHex)
        }
        val surfaceVarBase = when {
            isAppleMusic -> Color(0xFFE5E5EA)
            !preset.isLightPreferred -> Color(0xFFE6E6EC)
            else -> Color(preset.surfaceVariantHex)
        }

        val glassSurface = surfaceBase.copy(alpha = 0.85f)
        val glassSurfaceVar = surfaceVarBase.copy(alpha = 0.72f)

        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = if (isMonoPreset) 0.10f else 0.14f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = Color.White,
            secondaryContainer = secondary.copy(alpha = 0.12f),
            onSecondaryContainer = Color(0xFF1C1C1E),
            tertiary = tertiary,
            onTertiary = Color.White,
            background = bg,
            onBackground = Color(0xFF000000),
            surface = glassSurface,
            onSurface = Color(0xFF000000),
            surfaceVariant = glassSurfaceVar,
            onSurfaceVariant = Color(0xFF636366),
            surfaceContainerLowest = Color.White.copy(alpha = 0.88f),
            surfaceContainerLow = surfaceBase.copy(alpha = 0.90f),
            surfaceContainer = surfaceVarBase.copy(alpha = 0.82f),
            surfaceContainerHigh = surfaceBase.copy(alpha = 0.94f),
            surfaceContainerHighest = surfaceVarBase.copy(alpha = 0.96f),
            outline = Color.Black.copy(alpha = 0.18f),
            outlineVariant = Color.Black.copy(alpha = 0.09f),
            error = Color(0xFFFF3B30),
            onError = Color.White
        )
    }
}
