package org.librefiles.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.librefiles.core.common.AppearanceSettings
import org.librefiles.core.common.ThemeMode

class SettingsViewModel(private val repository: AppearanceRepository) : ViewModel() {

    /** `null` until the stored settings have been read, so the UI never flashes the wrong theme. */
    val settings: StateFlow<AppearanceSettings?> = repository.settings
        .stateIn<AppearanceSettings?>(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.setDynamicColor(enabled) }
    }

    companion object {
        fun factory(repository: AppearanceRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { SettingsViewModel(repository) }
        }
    }
}
