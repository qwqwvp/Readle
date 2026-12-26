package com.readle.app.ui.settings

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for Settings screen.
 * Manages AI settings, reading preferences, and storage options.
 */
class SettingsViewModel : ViewModel() {

    private val _yandexApiKey = MutableStateFlow("")
    private val _useYandex = MutableStateFlow(false)
    private val _useGemini = MutableStateFlow(false)
    private val _offlineMode = MutableStateFlow(false)

    val yandexApiKey: StateFlow<String> = _yandexApiKey.asStateFlow()
    val useYandex: StateFlow<Boolean> = _useYandex.asStateFlow()
    val useGemini: StateFlow<Boolean> = _useGemini.asStateFlow()
    val offlineMode: StateFlow<Boolean> = _offlineMode.asStateFlow()

    fun saveYandexApiKey(key: String) {
        _yandexApiKey.value = key
    }

    fun toggleYandex(enabled: Boolean) {
        _useYandex.value = enabled
    }

    fun toggleGemini(enabled: Boolean) {
        _useGemini.value = enabled
    }

    fun toggleOfflineMode(enabled: Boolean) {
        _offlineMode.value = enabled
    }
}
