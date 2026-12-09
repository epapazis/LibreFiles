package org.librefiles.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.librefiles.core.designsystem.LibreFilesTheme
import org.librefiles.feature.settings.SettingsViewModel

class MainActivity : ComponentActivity() {

    private val container: AppContainer
        get() = (application as LibreFilesApplication).container

    private val settingsViewModel: SettingsViewModel by viewModels {
        SettingsViewModel.factory(container.appearanceRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            // Until the saved theme has been read (a few milliseconds) only the window background shows.
            settings?.let { loaded ->
                LibreFilesTheme(loaded) {
                    LibreFilesApp(
                        container = container,
                        settings = loaded,
                        onThemeModeSelected = settingsViewModel::setThemeMode,
                        onDynamicColorChanged = settingsViewModel::setDynamicColor,
                    )
                }
            }
        }
    }
}
