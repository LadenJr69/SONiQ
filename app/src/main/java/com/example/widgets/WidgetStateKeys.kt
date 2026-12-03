package com.example.widgets

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.service.CadencePlaybackService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

object WidgetStateKeys {
    val SONG_ID = longPreferencesKey("widget_song_id")
    val TITLE = stringPreferencesKey("widget_title")
    val ARTIST = stringPreferencesKey("widget_artist")
    val ARTWORK_URI = stringPreferencesKey("widget_artwork_uri")
    val IS_PLAYING = booleanPreferencesKey("widget_is_playing")
    val REVISION = longPreferencesKey("widget_revision")

    val PARAM_ACTION = ActionParameters.Key<String>("action")
    const val ACTION_PLAY_PAUSE = "play_pause"
    const val ACTION_NEXT = "next"
    const val ACTION_PREVIOUS = "previous"
}

class WidgetPlaybackActionCallback : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val action = parameters[WidgetStateKeys.PARAM_ACTION] ?: return
        val sessionToken = SessionToken(
            context,
            ComponentName(context, CadencePlaybackService::class.java)
        )
        val controller = withContext(Dispatchers.Main) {
            awaitController(context, sessionToken)
        } ?: return

        try {
            withContext(Dispatchers.Main) {
                when (action) {
                    WidgetStateKeys.ACTION_PLAY_PAUSE -> {
                        if (controller.isPlaying) {
                            controller.pause()
                        } else {
                            if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                                controller.prepare()
                            }
                            controller.play()
                        }
                    }
                    WidgetStateKeys.ACTION_NEXT -> {
                        if (controller.hasNextMediaItem()) {
                            controller.seekToNextMediaItem()
                            if (!controller.isPlaying) controller.play()
                        }
                    }
                    WidgetStateKeys.ACTION_PREVIOUS -> {
                        if (controller.currentPosition > 3000L) {
                            controller.seekTo(0L)
                        } else if (controller.hasPreviousMediaItem()) {
                            controller.seekToPreviousMediaItem()
                        }
                    }
                }
            }
        } finally {
            controller.release()
        }
    }

    private suspend fun awaitController(context: Context, token: SessionToken): MediaController? {
        return suspendCancellableCoroutine { cont ->
            val future = MediaController.Builder(context, token).buildAsync()
            future.addListener(
                {
                    val result = runCatching { future.get() }.getOrNull()
                    if (cont.isActive) cont.resume(result)
                },
                ContextCompat.getMainExecutor(context)
            )
            cont.invokeOnCancellation {
                MediaController.releaseFuture(future)
            }
        }
    }
}

object WidgetArtworkLoader {
    fun loadDownsampledBitmap(
        context: Context,
        artworkUri: String,
        targetSizePx: Int = 144,
        circular: Boolean = false
    ): Bitmap? {
        val rawBitmap = if (artworkUri.isNotBlank()) {
            runCatching {
                val uri = artworkUri.toUri()
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, boundsOpts)
                }
                var sampleSize = 1
                if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                    while (boundsOpts.outWidth / sampleSize > targetSizePx * 2 ||
                        boundsOpts.outHeight / sampleSize > targetSizePx * 2
                    ) {
                        sampleSize *= 2
                    }
                }
                val decodeOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            }.getOrNull()
        } else {
            null
        } ?: runCatching {
            val opts = BitmapFactory.Options().apply {
                inSampleSize = 2
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeResource(context.resources, R.drawable.img_default_album_art, opts)
        }.getOrNull() ?: return null

        val scaled = rawBitmap.scale(targetSizePx, targetSizePx)
        if (!circular) return scaled

        val output = createBitmap(targetSizePx, targetSizePx)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rect = Rect(0, 0, targetSizePx, targetSizePx)
        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawCircle(
            targetSizePx / 2f,
            targetSizePx / 2f,
            targetSizePx / 2f,
            paint
        )
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(scaled, rect, rect, paint)
        return output
    }
}

object WidgetUpdateCoordinator {
    suspend fun updateAllWidgets(
        context: Context,
        songId: Long,
        title: String,
        artist: String,
        artworkUri: String,
        isPlaying: Boolean
    ) {
        val manager = GlanceAppWidgetManager(context)
        val widgets: List<Pair<Class<out GlanceAppWidget>, GlanceAppWidget>> = listOf(
            MiniMusicWidget::class.java to MiniMusicWidget(),
            ClassicMusicWidget::class.java to ClassicMusicWidget(),
            SimpleMusicWidget::class.java to SimpleMusicWidget(),
            CircularMusicWidget::class.java to CircularMusicWidget(),
            VinylMusicWidget::class.java to VinylMusicWidget(),
            StylishMusicWidget::class.java to StylishMusicWidget(),
            PracticalMusicWidget::class.java to PracticalMusicWidget()
        )
        val revision = System.currentTimeMillis()
        for ((clazz, widget) in widgets) {
            runCatching {
                val ids = manager.getGlanceIds(clazz)
                for (id in ids) {
                    updateAppWidgetState(context, id) { prefs: androidx.datastore.preferences.core.MutablePreferences ->
                        prefs[WidgetStateKeys.SONG_ID] = songId
                        prefs[WidgetStateKeys.TITLE] = title
                        prefs[WidgetStateKeys.ARTIST] = artist
                        prefs[WidgetStateKeys.ARTWORK_URI] = artworkUri
                        prefs[WidgetStateKeys.IS_PLAYING] = isPlaying
                        prefs[WidgetStateKeys.REVISION] = revision
                    }
                    widget.update(context, id)
                }
            }
        }
    }
}
