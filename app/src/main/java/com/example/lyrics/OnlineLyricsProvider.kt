package com.example.lyrics

sealed class OnlineLyricsLookupResult {
    data class Found(val lrcOrPlainText: String, val providerName: String) : OnlineLyricsLookupResult()
    data class NotConfigured(val message: String) : OnlineLyricsLookupResult()
    data class NotFound(val message: String) : OnlineLyricsLookupResult()
    data class Error(val message: String) : OnlineLyricsLookupResult()
}

interface OnlineLyricsProvider {
    val isConfigured: Boolean
    val providerName: String
    suspend fun searchLyrics(title: String, artist: String, album: String): OnlineLyricsLookupResult
}

class UnconfiguredLyricsProvider : OnlineLyricsProvider {
    override val isConfigured: Boolean = false
    override val providerName: String = "No Online Provider Configured"

    override suspend fun searchLyrics(
        title: String,
        artist: String,
        album: String
    ): OnlineLyricsLookupResult {
        return OnlineLyricsLookupResult.NotConfigured(
            "Online lyrics search is not configured with an external API provider. " +
                "Import an .lrc file from device storage or paste & synchronize lyrics manually."
        )
    }
}
