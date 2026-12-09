package org.librefiles.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.librefiles.core.common.StorageRepository
import org.librefiles.core.common.StorageVolumeInfo

data class DashboardUiState(
    val isLoading: Boolean = true,
    val volumes: List<StorageVolumeInfo> = emptyList(),
    val loadFailed: Boolean = false,
)

class DashboardViewModel(
    private val storage: StorageRepository,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    /** Re-reads storage. Called whenever the screen is shown, so a removed SD card disappears. */
    fun refresh() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            try {
                val volumes = withContext(ioDispatcher) { storage.volumes() }
                _uiState.value = DashboardUiState(isLoading = false, volumes = volumes)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadFailed = true) }
            }
        }
    }

    companion object {
        fun factory(storage: StorageRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { DashboardViewModel(storage) }
        }
    }
}
