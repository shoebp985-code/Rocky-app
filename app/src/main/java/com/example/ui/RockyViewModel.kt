package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.model.AppOrientation
import com.example.model.DisplayMode
import com.example.model.PwaConfig
import com.example.model.PwaFileTab
import com.example.model.RockyNavTab
import com.example.model.ThemeSwatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class RockyUiState(
    val config: PwaConfig = PwaConfig(),
    val selectedTab: RockyNavTab = RockyNavTab.HOME,
    val selectedFileTab: PwaFileTab = PwaFileTab.MANIFEST,
    val showStandalonePreview: Boolean = false,
    val previewInstalled: Boolean = false,
    val previewPromptVisible: Boolean = false,
)

class RockyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RockyUiState())
    val uiState: StateFlow<RockyUiState> = _uiState.asStateFlow()

    fun selectNavTab(tab: RockyNavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectFileTab(tab: PwaFileTab) {
        _uiState.update { it.copy(selectedFileTab = tab) }
    }

    fun updateAppName(value: String) {
        if (value.length <= 30) {
            _uiState.update { state ->
                state.copy(config = state.config.copy(appName = value))
            }
        }
    }

    fun updateShortName(value: String) {
        if (value.length <= 15) {
            _uiState.update { state ->
                state.copy(config = state.config.copy(shortName = value))
            }
        }
    }

    fun updateStartUrl(value: String) {
        if (value.length <= 80) {
            _uiState.update { state ->
                state.copy(config = state.config.copy(startUrl = value))
            }
        }
    }

    fun updateCacheName(value: String) {
        if (value.length <= 40) {
            _uiState.update { state ->
                state.copy(config = state.config.copy(cacheName = value))
            }
        }
    }

    fun selectDisplayMode(mode: DisplayMode) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(displayMode = mode))
        }
    }

    fun selectOrientation(orientation: AppOrientation) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(orientation = orientation))
        }
    }

    fun selectThemeSwatch(swatch: ThemeSwatch) {
        _uiState.update { state ->
            state.copy(config = state.config.copy(themeSwatch = swatch))
        }
    }

    fun openStandalonePreview() {
        _uiState.update {
            it.copy(showStandalonePreview = true, previewPromptVisible = false)
        }
    }

    fun closeStandalonePreview() {
        _uiState.update {
            it.copy(showStandalonePreview = false, previewPromptVisible = false)
        }
    }

    fun showInstallPromptDemo() {
        _uiState.update { it.copy(previewPromptVisible = true) }
    }

    fun dismissInstallPromptDemo() {
        _uiState.update { it.copy(previewPromptVisible = false) }
    }

    fun acceptInstallPromptDemo() {
        _uiState.update {
            it.copy(previewInstalled = true, previewPromptVisible = false)
        }
    }

    fun resetInstallPromptDemo() {
        _uiState.update {
            it.copy(previewInstalled = false, previewPromptVisible = false)
        }
    }

    fun resetDefaults() {
        _uiState.update {
            it.copy(config = PwaConfig(), previewInstalled = false, previewPromptVisible = false)
        }
    }
}
