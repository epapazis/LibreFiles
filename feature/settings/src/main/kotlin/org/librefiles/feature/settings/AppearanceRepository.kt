package org.librefiles.feature.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.librefiles.core.common.AppearanceSettings
import org.librefiles.core.common.ThemeMode

interface AppearanceRepository {
    val settings: Flow<AppearanceSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setDynamicColor(enabled: Boolean)
}

/** Stores appearance settings on this device only, in a private DataStore file. */
class DataStoreAppearanceRepository internal constructor(
    private val store: DataStore<Preferences>,
) : AppearanceRepository {

    override val settings: Flow<AppearanceSettings> = store.data
        // An unreadable file means "use the defaults", never a crash.
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { AppearanceSettings.fromStored(it[THEME_MODE], it[DYNAMIC_COLOR]) }
        .distinctUntilChanged()

    override suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        store.edit { it[DYNAMIC_COLOR] = enabled }
    }

    companion object {
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")

        fun create(context: Context): AppearanceRepository =
            DataStoreAppearanceRepository(context.applicationContext.appearanceDataStore)
    }
}

// Declared once at top level so the process only ever has one DataStore for this file.
private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(name = "appearance")
