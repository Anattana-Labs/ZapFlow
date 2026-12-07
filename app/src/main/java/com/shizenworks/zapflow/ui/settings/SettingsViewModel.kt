package com.shizenworks.zapflow.ui.settings

import com.shizenworks.zapflow.data.preferences.ThemeMode
import com.shizenworks.zapflow.data.preferences.UserSettings
import com.shizenworks.zapflow.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val settings: StateFlow<UserSettings> = repository.settings
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun setThemeMode(mode: ThemeMode) {
        scope.launch { repository.setThemeMode(mode) }
    }

    fun setReduceTransparency(enabled: Boolean) {
        scope.launch { repository.setReduceTransparency(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        scope.launch { repository.setHapticsEnabled(enabled) }
    }
}
