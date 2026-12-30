package com.agon.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.PreferencesManager
import com.agon.app.data.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)

    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _confirmDestructive = MutableStateFlow(true)
    val confirmDestructive: StateFlow<Boolean> = _confirmDestructive.asStateFlow()

    private val _showExtensions = MutableStateFlow(true)
    val showExtensions: StateFlow<Boolean> = _showExtensions.asStateFlow()

    private val _historyCleared = MutableStateFlow(false)
    val historyCleared: StateFlow<Boolean> = _historyCleared.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.themeMode.collect { _themeMode.value = it }
        }
        viewModelScope.launch {
            prefs.confirmDestructive.collect { _confirmDestructive.value = it }
        }
        viewModelScope.launch {
            prefs.showFileExtensions.collect { _showExtensions.value = it }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setConfirmDestructive(value: Boolean) {
        viewModelScope.launch { prefs.setConfirmDestructive(value) }
    }

    fun setShowExtensions(value: Boolean) {
        viewModelScope.launch { prefs.setShowFileExtensions(value) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            prefs.clearRecentDocuments()
            _historyCleared.value = true
        }
    }

    fun dismissHistoryCleared() {
        _historyCleared.value = false
    }
}
