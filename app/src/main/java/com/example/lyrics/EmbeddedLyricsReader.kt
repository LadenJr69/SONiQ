package com.example.lyrics

import android.content.Context
import androidx.core.net.toUri
import com.example.model.LyricsSource
import com.example.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

data class LocalLyricsResult(
    val rawText: String,
    val source: LyricsSource
)

class EmbeddedLyricsReader(private val context: Context) {

    suspend fun findLocalLyrics(song: Song): LocalLyricsResult? = withContext(Dispatchers.IO) {
        // 1. Check companion .lrc file alongside the audio file when path is readable
        if (song.path.isNotBlank() && !song.path.startsWith("content://")) {
            val audioFile = File(song.path)
            val lrcFile = File(audioFile.parentFile, "${audioFile.nameWithoutExtension}.lrc")
            if (lrcFile.exists() && lrcFile.canRead()) {
                val content = runCatching { lrcFile.readText(StandardCharsets.UTF_8) }.getOrNull()
                if (!content.isNullOrBlank()) {
                    return@withContext LocalLyricsResult(content, LyricsSource.LOCAL_LRC)
                }
            }
        }

        // 2. Inspect embedded ID3v2 USLT lyrics in local MP3 files
        if (song.path.isNotBlank() && song.path.endsWith(".mp3", ignoreCase = true)) {
            val file = File(song.path)
            if (file.exists() && file.canRead()) {
                val id3Lyrics = readId3v2Uslt(file)
                if (!id3Lyrics.isNullOrBlank()) {
                    return@withContext LocalLyricsResult(id3Lyrics, LyricsSource.EMBEDDED)
                }
            }
        }

        // 3. Fallback: inspect via ContentResolver stream for ID3v2 header
        if (song.contentUri.startsWith("content://")) {
            val streamLyrics = runCatching {
                context.contentResolver.openInputStream(song.contentUri.toUri())?.use { stream ->
                    val header = ByteArray(10)
                    if (stream.read(header) == 10 &&
                        header[0] == 'I'.code.toByte() &&
                        header[1] == 'D'.code.toByte() &&
                        header[2] == '3'.code.toByte()
                    ) {
                        val majorVersion = header[3].toInt() and 0xFF
                        val tagSize = syncSafeInt(header, 6).coerceAtMost(512 * 1024)
                        val body = ByteArray(tagSize)
                        val readBytes = stream.read(body)
                        if (readBytes > 0) {
                            parseUsltFromId3Body(body, readBytes, majorVersion)
                        } else null
                    } else null
                }
            }.getOrNull()
            if (!streamLyrics.isNullOrBlank()) {
                return@withContext LocalLyricsResult(streamLyrics, LyricsSource.EMBEDDED)
            }
        }

        null
    }

    private fun readId3v2Uslt(file: File): String? {
        return runCatching {
            RandomAccessFile(file, "r").use { raf ->
                val header = ByteArray(10)
                if (raf.read(header) != 10) return null
                if (header[0] != 'I'.code.toByte() ||
                    header[1] != 'D'.code.toByte() ||
                    header[2] != '3'.code.toByte()
                ) return null
                val majorVersion = header[3].toInt() and 0xFF
                val tagSize = syncSafeInt(header, 6).coerceAtMost(1024 * 1024)
                val body = ByteArray(tagSize)
                val readBytes = raf.read(body)
                if (readBytes <= 0) return null
                parseUsltFromId3Body(body, readBytes, majorVersion)
            }
        }.getOrNull()
    }

    private fun parseUsltFromId3Body(body: ByteArray, length: Int, majorVersion: Int): String? {
        var offset = 0
        while (offset + 10 <= length) {
            val frameId = String(body, offset, 4, StandardCharsets.ISO_8859_1)
            if (frameId.all { it == '\u0000' }) break
            val frameSize = if (majorVersion >= 4) {
                syncSafeInt(body, offset + 4)
            } else {
                bigEndianInt(body, offset + 4)
            }
            if (frameSize <= 0 || offset + 10 + frameSize > length) break

            if (frameId == "USLT") {
                val frameStart = offset + 10
                return decodeUsltFrame(body, frameStart, frameSize)
            }
            offset += 10 + frameSize
        }
        return null
    }

    private fun decodeUsltFrame(data: ByteArray, start: Int, size: Int): String? {
        if (size < 5) return null
        val encodingByte = data[start].toInt() and 0xFF
        val charset: Charset = when (encodingByte) {
            0 -> StandardCharsets.ISO_8859_1
            1 -> StandardCharsets.UTF_16
            2 -> StandardCharsets.UTF_16BE
            3 -> StandardCharsets.UTF_8
            else -> StandardCharsets.UTF_8
        }
        // Skip encoding (1) + language (3)
        var pos = start + 4
        val end = start + size
        val isTwoByteNull = encodingByte == 1 || encodingByte == 2
        // Skip content descriptor until null terminator
        while (pos < end) {
            if (isTwoByteNull) {
                if (pos + 1 < end && data[pos] == 0.toByte() && data[pos + 1] == 0.toByte()) {
                    pos += 2
                    break
                }
                pos += 2
            } else {
                if (data[pos] == 0.toByte()) {
                    pos += 1
                    break
                }
                pos += 1
            }
        }
        if (pos >= end) return null
        return String(data, pos, end - pos, charset).trim().takeIf { it.isNotEmpty() }
    }

    private fun syncSafeInt(bytes: ByteArray, offset: Int): Int {
        return ((bytes[offset].toInt() and 0x7F) shl 21) or
            ((bytes[offset + 1].toInt() and 0x7F) shl 14) or
            ((bytes[offset + 2].toInt() and 0x7F) shl 7) or
            (bytes[offset + 3].toInt() and 0x7F)
    }

    private fun bigEndianInt(bytes: ByteArray, offset: Int): Int {
        return ((bytes[offset].toInt() and 0xFF) shl 24) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
            (bytes[offset + 3].toInt() and 0xFF)
    }
}
