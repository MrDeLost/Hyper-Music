package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppPreferences
import com.example.data.model.RepeatModeState
import com.example.data.model.UiThemeStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hyper_music_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val NICKNAME = stringPreferencesKey("profile_nickname")
        val AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val ISLAND_ENABLED = booleanPreferencesKey("island_enabled")
        val UI_THEME_STYLE = stringPreferencesKey("ui_theme_style")
        val SHUFFLE = booleanPreferencesKey("shuffle_enabled")
        val REPEAT = stringPreferencesKey("repeat_mode")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            nickname = prefs[Keys.NICKNAME] ?: "Hyper Listener",
            avatarUri = prefs[Keys.AVATAR_URI],
            islandEnabled = prefs[Keys.ISLAND_ENABLED] ?: true,
            uiThemeStyle = prefs[Keys.UI_THEME_STYLE]?.let {
                runCatching { UiThemeStyle.valueOf(it) }.getOrNull()
            } ?: UiThemeStyle.INFINITY,
            shuffleEnabled = prefs[Keys.SHUFFLE] ?: false,
            repeatMode = prefs[Keys.REPEAT]?.let {
                runCatching { RepeatModeState.valueOf(it) }.getOrNull()
            } ?: RepeatModeState.OFF
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setNickname(nickname: String) {
        val cleaned = nickname.trim().take(32).ifEmpty { "Hyper Listener" }
        context.dataStore.edit { it[Keys.NICKNAME] = cleaned }
    }

    suspend fun setAvatarUri(uriString: String?) {
        context.dataStore.edit {
            if (uriString.isNullOrBlank()) {
                it.remove(Keys.AVATAR_URI)
            } else {
                it[Keys.AVATAR_URI] = uriString
            }
        }
    }

    suspend fun setIslandEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ISLAND_ENABLED] = enabled }
    }

    suspend fun setUiThemeStyle(style: UiThemeStyle) {
        context.dataStore.edit { it[Keys.UI_THEME_STYLE] = style.name }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE] = enabled }
    }

    suspend fun setRepeatMode(mode: RepeatModeState) {
        context.dataStore.edit { it[Keys.REPEAT] = mode.name }
    }
}
