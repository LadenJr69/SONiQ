package com.example.lyrics

import com.example.model.LyricLine
import com.example.utils.FormatUtils

object LrcParser {

    private val timestampRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
    private val metadataTagRegex = Regex("""^\[(ar|ti|al|by|offset|re|ve):(.*)]$""", RegexOption.IGNORE_CASE)

    data class ParsedLrc(
        val lines: List<LyricLine>,
        val plainLines: List<String>,
        val offsetMs: Long,
        val isSynced: Boolean
    )

    fun parse(rawText: String): ParsedLrc {
        if (rawText.isBlank()) {
            return ParsedLrc(emptyList(), emptyList(), 0L, false)
        }

        val syncedLines = mutableListOf<LyricLine>()
        val plainLines = mutableListOf<String>()
        var offsetMs = 0L

        rawText.lineSequence().forEach { rawLine ->
            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) return@forEach

            val metaMatch = metadataTagRegex.matchEntire(trimmed)
            if (metaMatch != null) {
                val tag = metaMatch.groupValues[1].lowercase()
                val value = metaMatch.groupValues[2].trim()
                if (tag == "offset") {
                    offsetMs = value.toLongOrNull() ?: 0L
                }
                return@forEach
            }

            val matches = timestampRegex.findAll(trimmed).toList()
            if (matches.isNotEmpty()) {
                val cleanText = timestampRegex.replace(trimmed, "").trim()
                matches.forEach { match ->
                    val minutes = match.groupValues[1].toLongOrNull() ?: 0L
                    val seconds = match.groupValues[2].toLongOrNull() ?: 0L
                    val fracStr = match.groupValues[3]
                    val millis = when (fracStr.length) {
                        0 -> 0L
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                        2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                        else -> fracStr.take(3).toLongOrNull() ?: 0L
                    }
                    val ts = minutes * 60_000L + seconds * 1_000L + millis
                    if (cleanText.isNotEmpty()) {
                        syncedLines += LyricLine(timestampMs = ts, text = cleanText)
                    }
                }
            } else {
                plainLines += trimmed
            }
        }

        val sortedSynced = syncedLines.sortedBy { it.timestampMs }
        return if (sortedSynced.isNotEmpty()) {
            ParsedLrc(
                lines = sortedSynced,
                plainLines = sortedSynced.map { it.text },
                offsetMs = offsetMs,
                isSynced = true
            )
        } else {
            ParsedLrc(
                lines = emptyList(),
                plainLines = plainLines,
                offsetMs = 0L,
                isSynced = false
            )
        }
    }

    fun toLrcText(lines: List<LyricLine>, offsetMs: Long = 0L): String {
        val sb = StringBuilder()
        if (offsetMs != 0L) {
            sb.appendLine("[offset:$offsetMs]")
        }
        lines.sortedBy { it.timestampMs }.forEach { line ->
            sb.append(FormatUtils.formatLrcTimestamp(line.timestampMs))
            sb.appendLine(line.text)
        }
        return sb.toString().trimEnd()
    }

    fun activeLineIndex(
        lines: List<LyricLine>,
        positionMs: Long,
        syncOffsetMs: Long = 0L
    ): Int {
        if (lines.isEmpty()) return -1
        val effectivePos = positionMs + syncOffsetMs
        var active = -1
        for (i in lines.indices) {
            if (lines[i].timestampMs <= effectivePos) {
                active = i
            } else {
                break
            }
        }
        return active
    }
}
