package com.example.scanner

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.net.toUri
import com.example.database.SongCacheEntity
import com.example.permissions.AudioPermissionHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class MediaStoreScanner(private val context: Context) {

    suspend fun scanDeviceAudio(minDurationSec: Int = 5): List<SongCacheEntity> =
        withContext(Dispatchers.IO) {
            if (!AudioPermissionHelper.hasAudioPermission(context)) {
                return@withContext emptyList()
            }

            val results = mutableListOf<SongCacheEntity>()
            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            }

            val projection = buildList {
                add(MediaStore.Audio.Media._ID)
                add(MediaStore.Audio.Media.TITLE)
                add(MediaStore.Audio.Media.ARTIST)
                add(MediaStore.Audio.Media.ALBUM)
                add(MediaStore.Audio.Media.ALBUM_ID)
                add(MediaStore.Audio.Media.DURATION)
                add(MediaStore.Audio.Media.DATA)
                add(MediaStore.Audio.Media.DATE_ADDED)
                add(MediaStore.Audio.Media.TRACK)
                add(MediaStore.Audio.Media.SIZE)
                add(MediaStore.Audio.Media.MIME_TYPE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    add(MediaStore.Audio.Media.GENRE)
                }
            }.toTypedArray()

            val minDurationMs = (minDurationSec.coerceAtLeast(0)) * 1000L
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
            val selectionArgs = arrayOf(minDurationMs.toString())
            val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

            runCatching {
                context.contentResolver.query(
                    collection,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                    val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                    val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                    val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                    val albumIdCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM_ID)
                    val durationCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                    val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
                    val dateAddedCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                    val trackCol = cursor.getColumnIndex(MediaStore.Audio.Media.TRACK)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                    val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                    val genreCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        cursor.getColumnIndex(MediaStore.Audio.Media.GENRE)
                    } else {
                        -1
                    }

                    if (idCol < 0 || durationCol < 0) return@use

                    val albumArtBaseUri = "content://media/external/audio/albumart".toUri()

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val duration = cursor.getLong(durationCol)
                        val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val path = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                        if (duration <= 0L) continue

                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            id
                        ).toString()
                        val albumId = if (albumIdCol >= 0) cursor.getLong(albumIdCol) else -1L
                        val albumArtUri = if (albumId > 0L) {
                            ContentUris.withAppendedId(albumArtBaseUri, albumId).toString()
                        } else {
                            ""
                        }

                        val parentFile = if (path.isNotBlank()) File(path).parentFile else null
                        val folderPath = parentFile?.absolutePath ?: "/Music"
                        val folderName = parentFile?.name?.takeIf { it.isNotBlank() } ?: "Music"

                        val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty() else ""
                        val title = rawTitle.ifBlank {
                            File(path).nameWithoutExtension.ifBlank { "Unknown Track" }
                        }
                        val artist = if (artistCol >= 0) {
                            cursor.getString(artistCol)
                                ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                                ?: "Unknown Artist"
                        } else {
                            "Unknown Artist"
                        }
                        val album = if (albumCol >= 0) {
                            cursor.getString(albumCol)
                                ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                                ?: "Unknown Album"
                        } else {
                            "Unknown Album"
                        }
                        val genre = if (genreCol >= 0) {
                            cursor.getString(genreCol)?.takeIf { it.isNotBlank() }.orEmpty()
                        } else {
                            ""
                        }

                        results += SongCacheEntity(
                            id = id,
                            title = title,
                            artist = artist,
                            album = album,
                            albumId = albumId,
                            durationMs = duration,
                            path = path,
                            contentUri = contentUri,
                            albumArtUri = albumArtUri,
                            folderPath = folderPath,
                            folderName = folderName,
                            genre = genre,
                            dateAddedSec = if (dateAddedCol >= 0) cursor.getLong(dateAddedCol) else 0L,
                            trackNumber = if (trackCol >= 0) cursor.getInt(trackCol) else 0,
                            sizeBytes = size,
                            mimeType = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                        )
                    }
                }
            }
            results
        }

    suspend fun scanSafTreeFolder(treeUri: Uri, minDurationSec: Int = 5): List<SongCacheEntity> =
        withContext(Dispatchers.IO) {
            val found = mutableListOf<SongCacheEntity>()
            val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
            val folderLabel = rootDocId.substringAfterLast('/').substringAfterLast(':').ifBlank { "Selected Folder" }
            val minDurationMs = minDurationSec * 1000L

            fun traverse(documentId: String, currentFolder: String) {
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
                val projection = arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_SIZE
                )
                runCatching {
                    context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                        val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                        val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                        if (idIdx < 0) return@use
                        while (cursor.moveToNext()) {
                            val childId = cursor.getString(idIdx) ?: continue
                            val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                            val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx).orEmpty() else ""
                            val size = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L
                            if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                                traverse(childId, name.ifBlank { currentFolder })
                            } else if (mime.startsWith("audio/") || hasAudioExtension(name)) {
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                                val extracted = extractMetadataFromUri(
                                    uri = docUri,
                                    fallbackName = name,
                                    folderPath = treeUri.toString(),
                                    folderName = currentFolder,
                                    sizeBytes = size,
                                    mimeType = mime
                                )
                                if (extracted != null && extracted.durationMs >= minDurationMs) {
                                    found += extracted
                                }
                            }
                        }
                    }
                }
            }

            traverse(rootDocId, folderLabel)
            found
        }

    private fun extractMetadataFromUri(
        uri: Uri,
        fallbackName: String,
        folderPath: String,
        folderName: String,
        sizeBytes: Long,
        mimeType: String
    ): SongCacheEntity? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            if (duration <= 0L) return null
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() }
                ?: fallbackName.substringBeforeLast('.')
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                ?.takeIf { it.isNotBlank() } ?: "Unknown Album"
            val genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE).orEmpty()
            val track = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_CD_TRACK_NUMBER)
                ?.substringBefore('/')?.toIntOrNull() ?: 0

            val stableId = uri.toString().hashCode().toLong() and 0x7FFFFFFFL
            SongCacheEntity(
                id = -1_000_000L - stableId,
                title = title,
                artist = artist,
                album = album,
                albumId = -stableId,
                durationMs = duration,
                path = uri.toString(),
                contentUri = uri.toString(),
                albumArtUri = "",
                folderPath = folderPath,
                folderName = folderName,
                genre = genre,
                dateAddedSec = System.currentTimeMillis() / 1000L,
                trackNumber = track,
                sizeBytes = sizeBytes,
                mimeType = mimeType
            )
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun hasAudioExtension(name: String): Boolean {
        val ext = name.substringAfterLast('.', "").lowercase()
        return ext in setOf("mp3", "flac", "wav", "m4a", "aac", "ogg", "opus", "wma", "alac")
    }
}
