package com.example.data.model

import android.net.Uri

enum class AppLanguage(val code: String, val nativeLabel: String, val flagEmoji: String) {
    RUSSIAN("ru", "Русский", "RU"),
    ENGLISH("en", "English", "EN"),
    UKRAINIAN("uk", "Українська", "UK");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RUSSIAN
    }
}

enum class UiThemeStyle {
    INFINITY,
    MORPHISM
}

enum class RepeatModeState {
    OFF,
    ALL,
    ONE
}

enum class MainTab {
    LIBRARY,
    PLAYLISTS
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: Uri,
    val artworkUri: Uri? = null,
    val isFavorite: Boolean = false,
    val dateAddedSec: Long = 0L
)

data class Playlist(
    val id: Long,
    val name: String,
    val trackIds: List<String>,
    val createdAt: Long
)

data class TopTrackStat(
    val trackId: String,
    val title: String,
    val artist: String,
    val playCount: Int,
    val totalPlayedMs: Long
)

data class UserProfile(
    val nickname: String,
    val avatarUri: String?
)

data class AppPreferences(
    val language: AppLanguage = AppLanguage.RUSSIAN,
    val nickname: String = "Hyper Listener",
    val avatarUri: String? = null,
    val islandEnabled: Boolean = true,
    val uiThemeStyle: UiThemeStyle = UiThemeStyle.INFINITY,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF
)
