package com.example.model

import kotlinx.serialization.Serializable

enum class PlayerLayoutStyle(
    val displayName: String,
    val subtitle: String
) {
    FULL("Full Player", "Edge-to-edge art with rich atmospheric glow"),
    OVAL("Oval Player", "Framed pill-oval artwork stage with floating controls"),
    RECTANGULAR("Rectangular Player", "Crisp architectural square card layout"),
    RECTANGULAR_B("Rectangular Player B", "Editorial split top panel with bold typography"),
    RECTANGULAR_C("Rectangular Player C", "Asymmetric frame with vertical side action rail"),
    ROUND_RECTANGULAR("Round Rectangular", "Soft sculpted 28dp card with tonal dock"),
    VINYL("Vinyl Player", "Spinning turntable vinyl disc with animated tonearm"),
    LYRICS("Player with Lyrics", "Synchronized lyrics stage integrated into player")
}

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    DARK("Dark"),
    LIGHT("Light")
}

enum class ColorThemePreset(
    val displayName: String,
    val isLightPreferred: Boolean,
    val primaryHex: Long,
    val secondaryHex: Long,
    val tertiaryHex: Long,
    val backgroundHex: Long,
    val surfaceHex: Long,
    val surfaceVariantHex: Long
) {
    APPLE_MUSIC(
        displayName = "Apple Music",
        isLightPreferred = false,
        primaryHex = 0xFFFA243C,
        secondaryHex = 0xFFFF375F,
        tertiaryHex = 0xFFFFFFFF,
        backgroundHex = 0xFF000000,
        surfaceHex = 0xFF1C1C1E,
        surfaceVariantHex = 0xFF2C2C2E
    ),
    SPOTIFY_CRYSTAL(
        displayName = "Spotify Jet Crystal",
        isLightPreferred = false,
        primaryHex = 0xFF1ED760,
        secondaryHex = 0xFF1DB954,
        tertiaryHex = 0xFFFFFFFF,
        backgroundHex = 0xFF000000,
        surfaceHex = 0xFF09090B,
        surfaceVariantHex = 0xFF141418
    ),
    PURE_MONOCHROME(
        displayName = "Obsidian Glass",
        isLightPreferred = false,
        primaryHex = 0xFFFFFFFF,
        secondaryHex = 0xFFD4D4DC,
        tertiaryHex = 0xFF9E9EA8,
        backgroundHex = 0xFF000000,
        surfaceHex = 0xFF0A0A0D,
        surfaceVariantHex = 0xFF16161B
    ),
    FROST_WHITE(
        displayName = "Crystal Frost",
        isLightPreferred = true,
        primaryHex = 0xFF0A0A0D,
        secondaryHex = 0xFF3E3E46,
        tertiaryHex = 0xFF6B6B76,
        backgroundHex = 0xFFF2F2F6,
        surfaceHex = 0xFFFFFFFF,
        surfaceVariantHex = 0xFFE6E6EC
    ),
    OBSIDIAN_CORAL(
        displayName = "Obsidian Coral",
        isLightPreferred = false,
        primaryHex = 0xFFFF6B4A,
        secondaryHex = 0xFFFFB77C,
        tertiaryHex = 0xFF7CE8FF,
        backgroundHex = 0xFF0E0D15,
        surfaceHex = 0xFF171622,
        surfaceVariantHex = 0xFF232132
    ),
    MIDNIGHT_BLUE(
        displayName = "Midnight Blue",
        isLightPreferred = false,
        primaryHex = 0xFF4DA6FF,
        secondaryHex = 0xFF80D4FF,
        tertiaryHex = 0xFFA5B4FC,
        backgroundHex = 0xFF09111E,
        surfaceHex = 0xFF111C2E,
        surfaceVariantHex = 0xFF1B2B44
    ),
    ROYAL_PURPLE(
        displayName = "Royal Purple",
        isLightPreferred = false,
        primaryHex = 0xFFB388FF,
        secondaryHex = 0xFFE0B0FF,
        tertiaryHex = 0xFFFF80AB,
        backgroundHex = 0xFF120C1E,
        surfaceHex = 0xFF1C142D,
        surfaceVariantHex = 0xFF2A1F42
    ),
    EMERALD_FOREST(
        displayName = "Emerald Studio",
        isLightPreferred = false,
        primaryHex = 0xFF2EE59D,
        secondaryHex = 0xFF80FFD4,
        tertiaryHex = 0xFF56CCF2,
        backgroundHex = 0xFF081410,
        surfaceHex = 0xFF10221B,
        surfaceVariantHex = 0xFF183228
    ),
    SUNSET_ORANGE(
        displayName = "Amber Vinyl",
        isLightPreferred = false,
        primaryHex = 0xFFFF9F43,
        secondaryHex = 0xFFFFD166,
        tertiaryHex = 0xFFFF6B6B,
        backgroundHex = 0xFF17100A,
        surfaceHex = 0xFF241810,
        surfaceVariantHex = 0xFF332318
    ),
    CRIMSON_RED(
        displayName = "Crimson Pulse",
        isLightPreferred = false,
        primaryHex = 0xFFFF4D6D,
        secondaryHex = 0xFFFF8FA3,
        tertiaryHex = 0xFFFFB703,
        backgroundHex = 0xFF180A0F,
        surfaceHex = 0xFF251118,
        surfaceVariantHex = 0xFF361923
    ),
    DAYLIGHT_CREAM(
        displayName = "Warm Paper",
        isLightPreferred = true,
        primaryHex = 0xFFD9482B,
        secondaryHex = 0xFF7B4B2A,
        tertiaryHex = 0xFF1F6E8C,
        backgroundHex = 0xFFFAF6F0,
        surfaceHex = 0xFFF2ECE1,
        surfaceVariantHex = 0xFFE5DDD0
    ),
    SKY_BREEZE(
        displayName = "Sky Daylight",
        isLightPreferred = true,
        primaryHex = 0xFF1565C0,
        secondaryHex = 0xFF00838F,
        tertiaryHex = 0xFF5E35B1,
        backgroundHex = 0xFFF3F7FC,
        surfaceHex = 0xFFE7EFF9,
        surfaceVariantHex = 0xFFD8E4F3
    )
}

enum class ImageThemePreset(
    val displayName: String,
    val description: String
) {
    NONE("Solid / Gradient", "Uses your active color theme without background imagery"),
    AURORA("Aurora Silk", "Deep emerald northern lights wave backdrop"),
    SUNSET_VINYL("Sunset Vinyl", "Warm amber & coral analog studio ambiance"),
    COSMIC_NEBULA("Cosmic Nebula", "Deep indigo & violet cosmic mist backdrop"),
    CUSTOM_URI("Custom Photo", "Personal image selected from your device")
}

enum class WidgetStyleType(
    val displayName: String,
    val sizeLabel: String,
    val description: String
) {
    MINI("Mini Widget", "4 x 1", "Compact transport bar with album art and next/play"),
    CLASSIC("Classic Widget", "4 x 2", "Balanced square album art with full playback controls"),
    SIMPLE("Simple Widget", "4 x 1", "Minimal typography pill with clean action icons"),
    CIRCULAR("Circular Widget", "2 x 2", "Centered circular artwork badge with play/pause"),
    VINYL("Vinyl Widget", "3 x 2", "Turntable vinyl disc card with transport buttons"),
    STYLISH("Stylish Widget", "4 x 2", "Layered editorial card with contrast accent bar"),
    PRACTICAL("Practical Widget", "4 x 3", "Full dashboard with track info, time, and quick actions")
}

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val favoriteSongPaths: List<String> = emptyList(),
    val hiddenSongPaths: List<String> = emptyList(),
    val playlists: List<BackupPlaylist> = emptyList(),
    val customEqPresets: List<BackupEqPreset> = emptyList()
)

@Serializable
data class BackupPlaylist(
    val name: String,
    val description: String = "",
    val songPaths: List<String> = emptyList()
)

@Serializable
data class BackupEqPreset(
    val name: String,
    val bandLevelsMb: List<Int> = emptyList(),
    val bassBoostStrength: Int = 0,
    val reverbPreset: Int = 0
)
