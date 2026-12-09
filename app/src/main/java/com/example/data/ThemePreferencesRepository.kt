package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.studioPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ai_studio_preferences"
)

class ThemePreferencesRepository(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val themeMode: Flow<ThemeMode> = context.studioPrefsDataStore.data
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else emit(emptyPreferences())
        }
        .map { prefs ->
            ThemeMode.fromName(prefs[themeModeKey])
        }

    suspend fun setThemeMode(mode: ThemeMode) {
        try {
            context.studioPrefsDataStore.edit { prefs ->
                prefs[themeModeKey] = mode.name
            }
        } catch (_: Exception) {
        }
    }
}
