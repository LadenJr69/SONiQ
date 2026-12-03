package com.example.utils

import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object FormatUtils {

    fun formatDurationMs(durationMs: Long): String {
        val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun formatLrcTimestamp(timestampMs: Long): String {
        val safeMs = timestampMs.coerceAtLeast(0L)
        val minutes = (safeMs / 60000L)
        val seconds = (safeMs % 60000L) / 1000L
        val centiseconds = (safeMs % 1000L) / 10L
        return String.format(Locale.US, "[%02d:%02d.%02d]", minutes, seconds, centiseconds)
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB")
        val digitGroups = (log10(bytes.toDouble()) / log10(1024.0)).toInt()
            .coerceIn(0, units.lastIndex)
        val value = bytes / 1024.0.pow(digitGroups.toDouble())
        return String.format(Locale.US, "%.1f %s", value, units[digitGroups])
    }

    fun formatFrequencyHz(freqHz: Int): String {
        return if (freqHz >= 1000) {
            val khz = freqHz / 1000.0
            if (khz % 1.0 == 0.0) "${khz.toInt()}k" else String.format(Locale.US, "%.1fk", khz)
        } else {
            "${freqHz}Hz"
        }
    }

    fun formatDecibelsFromMb(millibels: Int): String {
        val db = millibels / 100.0
        val prefix = if (db > 0.05) "+" else ""
        return String.format(Locale.US, "%s%.1f dB", prefix, db)
    }

    fun indexLetterFor(text: String): Char {
        val first = text.trim().firstOrNull()?.uppercaseChar() ?: '#'
        return if (first in 'A'..'Z') first else '#'
    }
}
