package com.example.widgets

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.MainActivity
import com.example.R

private data class WidgetUiSnapshot(
    val title: String,
    val artist: String,
    val artworkUri: String,
    val isPlaying: Boolean,
    val revision: Long
)

private class WidgetBitmapCache(private val circular: Boolean) {
    private var cachedRev = -1L
    private var cachedArtUri = ""
    private var cachedBitmap: Bitmap? = null

    fun resolve(context: Context, snap: WidgetUiSnapshot): Bitmap? {
        if (snap.revision != cachedRev || snap.artworkUri != cachedArtUri) {
            cachedRev = snap.revision
            cachedArtUri = snap.artworkUri
            cachedBitmap = WidgetArtworkLoader.loadDownsampledBitmap(
                context = context,
                artworkUri = snap.artworkUri,
                targetSizePx = 144,
                circular = circular
            )
        }
        return cachedBitmap
    }
}

@Composable
private fun readWidgetSnapshot(): WidgetUiSnapshot {
    val prefs = currentState<Preferences>()
    return WidgetUiSnapshot(
        title = prefs[WidgetStateKeys.TITLE]?.takeIf { it.isNotBlank() } ?: "SONiQ Music",
        artist = prefs[WidgetStateKeys.ARTIST]?.takeIf { it.isNotBlank() } ?: "Tap to open library",
        artworkUri = prefs[WidgetStateKeys.ARTWORK_URI].orEmpty(),
        isPlaying = prefs[WidgetStateKeys.IS_PLAYING] ?: false,
        revision = prefs[WidgetStateKeys.REVISION] ?: 0L
    )
}

@Composable
private fun TransportIconButton(
    iconRes: Int,
    contentDescription: String,
    action: String,
    sizeDp: Int = 36
) {
    Image(
        provider = ImageProvider(iconRes),
        contentDescription = contentDescription,
        modifier = GlanceModifier
            .size(sizeDp.dp)
            .cornerRadius((sizeDp / 2).dp)
            .padding(6.dp)
            .clickable(
                actionRunCallback<WidgetPlaybackActionCallback>(
                    actionParametersOf(WidgetStateKeys.PARAM_ACTION to action)
                )
            )
    )
}

// 1. Mini Widget (4x1 compact bar)
class MiniMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = false)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF171622)))
                    .cornerRadius(20.dp)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (art != null) {
                    Image(
                        provider = ImageProvider(art),
                        contentDescription = "Album art",
                        modifier = GlanceModifier.size(40.dp).cornerRadius(10.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(GlanceModifier.width(10.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snap.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = snap.artist,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFE5E5EA)),
                            fontSize = 12.sp
                        )
                    )
                }
                TransportIconButton(
                    iconRes = if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                    contentDescription = if (snap.isPlaying) "Pause" else "Play",
                    action = WidgetStateKeys.ACTION_PLAY_PAUSE
                )
                TransportIconButton(
                    iconRes = R.drawable.ic_widget_next,
                    contentDescription = "Next",
                    action = WidgetStateKeys.ACTION_NEXT
                )
            }
        }
    }
}

class MiniMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MiniMusicWidget()
}

// 2. Classic Widget (4x2 square art + full controls)
class ClassicMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = false)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF14131E)))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (art != null) {
                    Image(
                        provider = ImageProvider(art),
                        contentDescription = "Album art",
                        modifier = GlanceModifier.size(84.dp).cornerRadius(16.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(GlanceModifier.width(14.dp))
                }
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snap.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = snap.artist,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFE5E5EA)),
                            fontSize = 13.sp
                        )
                    )
                    Spacer(GlanceModifier.height(10.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TransportIconButton(
                            iconRes = R.drawable.ic_widget_prev,
                            contentDescription = "Previous",
                            action = WidgetStateKeys.ACTION_PREVIOUS,
                            sizeDp = 38
                        )
                        Spacer(GlanceModifier.width(8.dp))
                        Box(
                            modifier = GlanceModifier
                                .size(42.dp)
                                .cornerRadius(21.dp)
                                .background(ColorProvider(Color(0xFFFF6B4A)))
                                .clickable(
                                    actionRunCallback<WidgetPlaybackActionCallback>(
                                        actionParametersOf(
                                            WidgetStateKeys.PARAM_ACTION to WidgetStateKeys.ACTION_PLAY_PAUSE
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(
                                    if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                                ),
                                contentDescription = if (snap.isPlaying) "Pause" else "Play",
                                modifier = GlanceModifier.size(22.dp)
                            )
                        }
                        Spacer(GlanceModifier.width(8.dp))
                        TransportIconButton(
                            iconRes = R.drawable.ic_widget_next,
                            contentDescription = "Next",
                            action = WidgetStateKeys.ACTION_NEXT,
                            sizeDp = 38
                        )
                    }
                }
            }
        }
    }
}

class ClassicMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ClassicMusicWidget()
}

// 3. Simple Widget (4x1 clean typographic pill)
class SimpleMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val snap = readWidgetSnapshot()
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF1F1D2C)))
                    .cornerRadius(28.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snap.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = snap.artist,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFFFB77C)),
                            fontSize = 12.sp
                        )
                    )
                }
                TransportIconButton(
                    iconRes = R.drawable.ic_widget_prev,
                    contentDescription = "Previous",
                    action = WidgetStateKeys.ACTION_PREVIOUS
                )
                TransportIconButton(
                    iconRes = if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                    contentDescription = if (snap.isPlaying) "Pause" else "Play",
                    action = WidgetStateKeys.ACTION_PLAY_PAUSE
                )
                TransportIconButton(
                    iconRes = R.drawable.ic_widget_next,
                    contentDescription = "Next",
                    action = WidgetStateKeys.ACTION_NEXT
                )
            }
        }
    }
}

class SimpleMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SimpleMusicWidget()
}

// 4. Circular Widget (2x2 centered circular disc & play/pause)
class CircularMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = true)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF161522)))
                    .cornerRadius(60.dp)
                    .padding(10.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        if (art != null) {
                            Image(
                                provider = ImageProvider(art),
                                contentDescription = "Album art",
                                modifier = GlanceModifier.size(64.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Box(
                            modifier = GlanceModifier
                                .size(34.dp)
                                .cornerRadius(17.dp)
                                .background(ColorProvider(Color(0xCCFF6B4A)))
                                .clickable(
                                    actionRunCallback<WidgetPlaybackActionCallback>(
                                        actionParametersOf(
                                            WidgetStateKeys.PARAM_ACTION to WidgetStateKeys.ACTION_PLAY_PAUSE
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                provider = ImageProvider(
                                    if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                                ),
                                contentDescription = if (snap.isPlaying) "Pause" else "Play",
                                modifier = GlanceModifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(GlanceModifier.height(4.dp))
                    Text(
                        text = snap.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

class CircularMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CircularMusicWidget()
}

// 5. Vinyl Widget (3x2 turntable vinyl disc look)
class VinylMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = true)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF1A1412)))
                    .cornerRadius(24.dp)
                    .padding(12.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = GlanceModifier
                        .size(86.dp)
                        .cornerRadius(43.dp)
                        .background(ColorProvider(Color(0xFF0B0B0E))),
                    contentAlignment = Alignment.Center
                ) {
                    if (art != null) {
                        Image(
                            provider = ImageProvider(art),
                            contentDescription = "Vinyl label",
                            modifier = GlanceModifier.size(54.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Box(
                        modifier = GlanceModifier
                            .size(12.dp)
                            .cornerRadius(6.dp)
                            .background(ColorProvider(Color(0xFF1A1412)))
                    ) {}
                }
                Spacer(GlanceModifier.width(12.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = snap.title,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFFFF3E6)),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = snap.artist,
                        maxLines = 1,
                        style = TextStyle(
                            color = ColorProvider(Color(0xFFD6A87C)),
                            fontSize = 12.sp
                        )
                    )
                    Spacer(GlanceModifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TransportIconButton(
                            iconRes = R.drawable.ic_widget_prev,
                            contentDescription = "Previous",
                            action = WidgetStateKeys.ACTION_PREVIOUS
                        )
                        TransportIconButton(
                            iconRes = if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                            contentDescription = if (snap.isPlaying) "Pause" else "Play",
                            action = WidgetStateKeys.ACTION_PLAY_PAUSE
                        )
                        TransportIconButton(
                            iconRes = R.drawable.ic_widget_next,
                            contentDescription = "Next",
                            action = WidgetStateKeys.ACTION_NEXT
                        )
                    }
                }
            }
        }
    }
}

class VinylMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VinylMusicWidget()
}

// 6. Stylish Widget (4x2 editorial layered card)
class StylishMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = false)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF121524)))
                    .cornerRadius(24.dp)
                    .padding(14.dp)
                    .clickable(actionStartActivity<MainActivity>())
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = if (snap.isPlaying) "NOW PLAYING" else "SONiQ",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFF7CE8FF)),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.height(4.dp))
                        Text(
                            text = snap.title,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = snap.artist,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFE5E5EA)),
                                fontSize = 13.sp
                            )
                        )
                    }
                    if (art != null) {
                        Spacer(GlanceModifier.width(12.dp))
                        Image(
                            provider = ImageProvider(art),
                            contentDescription = "Album art",
                            modifier = GlanceModifier.size(64.dp).cornerRadius(14.dp),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransportIconButton(
                        iconRes = R.drawable.ic_widget_prev,
                        contentDescription = "Previous",
                        action = WidgetStateKeys.ACTION_PREVIOUS
                    )
                    Spacer(GlanceModifier.width(8.dp))
                    TransportIconButton(
                        iconRes = if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play,
                        contentDescription = if (snap.isPlaying) "Pause" else "Play",
                        action = WidgetStateKeys.ACTION_PLAY_PAUSE
                    )
                    Spacer(GlanceModifier.width(8.dp))
                    TransportIconButton(
                        iconRes = R.drawable.ic_widget_next,
                        contentDescription = "Next",
                        action = WidgetStateKeys.ACTION_NEXT
                    )
                }
            }
        }
    }
}

class StylishMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StylishMusicWidget()
}

// 7. Practical Widget (4x3 spacious dashboard)
class PracticalMusicWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val cache = WidgetBitmapCache(circular = false)
        provideContent {
            val snap = readWidgetSnapshot()
            val art = cache.resolve(context, snap)
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(ColorProvider(Color(0xFF171622)))
                    .cornerRadius(24.dp)
                    .padding(16.dp)
                    .clickable(actionStartActivity<MainActivity>())
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (art != null) {
                        Image(
                            provider = ImageProvider(art),
                            contentDescription = "Album art",
                            modifier = GlanceModifier.size(88.dp).cornerRadius(18.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(GlanceModifier.width(14.dp))
                    }
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = if (snap.isPlaying) "PLAYING" else "PAUSED",
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFFF6B4A)),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(GlanceModifier.height(4.dp))
                        Text(
                            text = snap.title,
                            maxLines = 2,
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = snap.artist,
                            maxLines = 1,
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFE5E5EA)),
                                fontSize = 13.sp
                            )
                        )
                    }
                }
                Spacer(GlanceModifier.height(10.dp))
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(ColorProvider(Color(0xFF232132)))
                        .cornerRadius(18.dp)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TransportIconButton(
                        iconRes = R.drawable.ic_widget_prev,
                        contentDescription = "Previous",
                        action = WidgetStateKeys.ACTION_PREVIOUS,
                        sizeDp = 40
                    )
                    Spacer(GlanceModifier.width(18.dp))
                    Box(
                        modifier = GlanceModifier
                            .size(44.dp)
                            .cornerRadius(22.dp)
                            .background(ColorProvider(Color(0xFFFF6B4A)))
                            .clickable(
                                actionRunCallback<WidgetPlaybackActionCallback>(
                                    actionParametersOf(
                                        WidgetStateKeys.PARAM_ACTION to WidgetStateKeys.ACTION_PLAY_PAUSE
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            provider = ImageProvider(
                                if (snap.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play
                            ),
                            contentDescription = if (snap.isPlaying) "Pause" else "Play",
                            modifier = GlanceModifier.size(24.dp)
                        )
                    }
                    Spacer(GlanceModifier.width(18.dp))
                    TransportIconButton(
                        iconRes = R.drawable.ic_widget_next,
                        contentDescription = "Next",
                        action = WidgetStateKeys.ACTION_NEXT,
                        sizeDp = 40
                    )
                }
            }
        }
    }
}

class PracticalMusicWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PracticalMusicWidget()
}
