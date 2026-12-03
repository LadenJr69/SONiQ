package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.ColorThemePreset
import com.example.model.ImageThemePreset
import com.example.model.PlayerLayoutStyle
import com.example.model.RepeatModeOption
import com.example.model.SongSortOrder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cadenceDataStore: DataStore<Preferences> by preferencesDataStore(name = "cadence_settings")

data class UserPreferencesSnapshot(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val colorTheme: ColorThemePreset = ColorThemePreset.APPLE_MUSIC,
    val imageTheme: ImageThemePreset = ImageThemePreset.NONE,
    val customThemeImageUri: String = "",
    val playerLayout: PlayerLayoutStyle = PlayerLayoutStyle.FULL,
    val sortOrder: SongSortOrder = SongSortOrder.TITLE_ASC,
    val minTrackDurationSec: Int = 5,
    val crossfadeSeconds: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val lastSongId: Long = -1L,
    val lastPositionMs: Long = 0L,
    val lastQueueIds: List<Long> = emptyList(),
    val eqEnabled: Boolean = false,
    val eqTenBandMode: Boolean = false,
    val eqPresetName: String = "Flat",
    val eqBandLevelsMb: List<Int> = emptyList(),
    val eqBassBoostStrength: Int = 0,
    val eqReverbPreset: Int = 0,
    val lyricsFontSizeSp: Int = 18,
    val lyricsShowTimestamps: Boolean = false,
    val showNotificationArtwork: Boolean = true,
    val widgetDarkTheme: Boolean = true,
    val widgetShowArtwork: Boolean = true,
    val widgetOpacity: Float = 0.92f
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val IMAGE_THEME = stringPreferencesKey("image_theme")
        val CUSTOM_IMAGE_URI = stringPreferencesKey("custom_image_uri")
        val PLAYER_LAYOUT = stringPreferencesKey("player_layout")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val MIN_DURATION_SEC = intPreferencesKey("min_duration_sec")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = stringPreferencesKey("repeat_mode")
        val LAST_SONG_ID = longPreferencesKey("last_song_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val LAST_QUEUE_IDS = stringPreferencesKey("last_queue_ids")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_TEN_BAND = booleanPreferencesKey("eq_ten_band")
        val EQ_PRESET_NAME = stringPreferencesKey("eq_preset_name")
        val EQ_BAND_LEVELS = stringPreferencesKey("eq_band_levels")
        val EQ_BASS_BOOST = intPreferencesKey("eq_bass_boost")
        val EQ_REVERB = intPreferencesKey("eq_reverb")
        val LYRICS_FONT_SIZE = intPreferencesKey("lyrics_font_size")
        val LYRICS_TIMESTAMPS = booleanPreferencesKey("lyrics_timestamps")
        val NOTIFICATION_ARTWORK = booleanPreferencesKey("notification_artwork")
        val WIDGET_DARK = booleanPreferencesKey("widget_dark")
        val WIDGET_SHOW_ART = booleanPreferencesKey("widget_show_art")
        val WIDGET_OPACITY = floatPreferencesKey("widget_opacity")
    }

    val preferences: Flow<UserPreferencesSnapshot> = context.cadenceDataStore.data.map { prefs ->
        UserPreferencesSnapshot(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.DARK,
            colorTheme = prefs[Keys.COLOR_THEME]?.let { runCatching { ColorThemePreset.valueOf(it) }.getOrNull() }
                ?: ColorThemePreset.APPLE_MUSIC,
            imageTheme = prefs[Keys.IMAGE_THEME]?.let { runCatching { ImageThemePreset.valueOf(it) }.getOrNull() }
                ?: ImageThemePreset.NONE,
            customThemeImageUri = prefs[Keys.CUSTOM_IMAGE_URI].orEmpty(),
            playerLayout = prefs[Keys.PLAYER_LAYOUT]?.let { runCatching { PlayerLayoutStyle.valueOf(it) }.getOrNull() }
                ?: PlayerLayoutStyle.FULL,
            sortOrder = prefs[Keys.SORT_ORDER]?.let { runCatching { SongSortOrder.valueOf(it) }.getOrNull() }
                ?: SongSortOrder.TITLE_ASC,
            minTrackDurationSec = prefs[Keys.MIN_DURATION_SEC] ?: 5,
            crossfadeSeconds = prefs[Keys.CROSSFADE_SEC] ?: 0,
            playbackSpeed = prefs[Keys.PLAYBACK_SPEED] ?: 1.0f,
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            repeatMode = prefs[Keys.REPEAT_MODE]?.let { runCatching { RepeatModeOption.valueOf(it) }.getOrNull() }
                ?: RepeatModeOption.OFF,
            lastSongId = prefs[Keys.LAST_SONG_ID] ?: -1L,
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            lastQueueIds = prefs[Keys.LAST_QUEUE_IDS]
                ?.split(",")
                ?.mapNotNull { it.toLongOrNull() }
                .orEmpty(),
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: false,
            eqTenBandMode = prefs[Keys.EQ_TEN_BAND] ?: false,
            eqPresetName = prefs[Keys.EQ_PRESET_NAME] ?: "Flat",
            eqBandLevelsMb = prefs[Keys.EQ_BAND_LEVELS]
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                .orEmpty(),
            eqBassBoostStrength = prefs[Keys.EQ_BASS_BOOST] ?: 0,
            eqReverbPreset = prefs[Keys.EQ_REVERB] ?: 0,
            lyricsFontSizeSp = prefs[Keys.LYRICS_FONT_SIZE] ?: 18,
            lyricsShowTimestamps = prefs[Keys.LYRICS_TIMESTAMPS] ?: false,
            showNotificationArtwork = prefs[Keys.NOTIFICATION_ARTWORK] ?: true,
            widgetDarkTheme = prefs[Keys.WIDGET_DARK] ?: true,
            widgetShowArtwork = prefs[Keys.WIDGET_SHOW_ART] ?: true,
            widgetOpacity = prefs[Keys.WIDGET_OPACITY] ?: 0.92f
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.cadenceDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setColorTheme(preset: ColorThemePreset) {
        context.cadenceDataStore.edit {
            it[Keys.COLOR_THEME] = preset.name
            it[Keys.THEME_MODE] = if (preset.isLightPreferred) AppThemeMode.LIGHT.name else AppThemeMode.DARK.name
        }
    }

    suspend fun setImageTheme(preset: ImageThemePreset, customUri: String? = null) {
        context.cadenceDataStore.edit {
            it[Keys.IMAGE_THEME] = preset.name
            if (customUri != null) {
                it[Keys.CUSTOM_IMAGE_URI] = customUri
            }
        }
    }

    suspend fun restoreDefaultTheme() {
        context.cadenceDataStore.edit {
            it[Keys.THEME_MODE] = AppThemeMode.DARK.name
            it[Keys.COLOR_THEME] = ColorThemePreset.APPLE_MUSIC.name
            it[Keys.IMAGE_THEME] = ImageThemePreset.NONE.name
            it[Keys.CUSTOM_IMAGE_URI] = ""
        }
    }

    suspend fun setPlayerLayout(style: PlayerLayoutStyle) {
        context.cadenceDataStore.edit { it[Keys.PLAYER_LAYOUT] = style.name }
    }

    suspend fun setSortOrder(order: SongSortOrder) {
        context.cadenceDataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    suspend fun setMinTrackDurationSec(seconds: Int) {
        context.cadenceDataStore.edit { it[Keys.MIN_DURATION_SEC] = seconds.coerceIn(0, 120) }
    }

    suspend fun setCrossfadeSeconds(seconds: Int) {
        context.cadenceDataStore.edit { it[Keys.CROSSFADE_SEC] = seconds.coerceIn(0, 12) }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.cadenceDataStore.edit { it[Keys.PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun savePlaybackResumption(
        songId: Long,
        positionMs: Long,
        queueIds: List<Long>,
        shuffle: Boolean,
        repeat: RepeatModeOption
    ) {
        context.cadenceDataStore.edit {
            it[Keys.LAST_SONG_ID] = songId
            it[Keys.LAST_POSITION_MS] = positionMs
            it[Keys.LAST_QUEUE_IDS] = queueIds.take(500).joinToString(",")
            it[Keys.SHUFFLE_ENABLED] = shuffle
            it[Keys.REPEAT_MODE] = repeat.name
        }
    }

    suspend fun saveEqualizerSettings(
        enabled: Boolean,
        tenBandMode: Boolean,
        presetName: String,
        bandLevelsMb: List<Int>,
        bassBoostStrength: Int,
        reverbPreset: Int
    ) {
        context.cadenceDataStore.edit {
            it[Keys.EQ_ENABLED] = enabled
            it[Keys.EQ_TEN_BAND] = tenBandMode
            it[Keys.EQ_PRESET_NAME] = presetName
            it[Keys.EQ_BAND_LEVELS] = bandLevelsMb.joinToString(",")
            it[Keys.EQ_BASS_BOOST] = bassBoostStrength
            it[Keys.EQ_REVERB] = reverbPreset
        }
    }

    suspend fun setLyricsSettings(fontSizeSp: Int, showTimestamps: Boolean) {
        context.cadenceDataStore.edit {
            it[Keys.LYRICS_FONT_SIZE] = fontSizeSp.coerceIn(13, 28)
            it[Keys.LYRICS_TIMESTAMPS] = showTimestamps
        }
    }

    suspend fun setShowNotificationArtwork(show: Boolean) {
        context.cadenceDataStore.edit { it[Keys.NOTIFICATION_ARTWORK] = show }
    }

    suspend fun setWidgetSettings(darkTheme: Boolean, showArtwork: Boolean, opacity: Float) {
        context.cadenceDataStore.edit {
            it[Keys.WIDGET_DARK] = darkTheme
            it[Keys.WIDGET_SHOW_ART] = showArtwork
            it[Keys.WIDGET_OPACITY] = opacity.coerceIn(0.4f, 1.0f)
        }
    }
}
