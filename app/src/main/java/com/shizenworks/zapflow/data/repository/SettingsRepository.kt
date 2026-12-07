package com.shizenworks.zapflow.data.repository

import com.shizenworks.zapflow.data.preferences.SettingsDataStore
import com.shizenworks.zapflow.data.preferences.ThemeMode
import com.shizenworks.zapflow.data.preferences.UserSettings
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val dataStore: SettingsDataStore,
) {
    val settings: Flow<UserSettings> = dataStore.settings

    suspend fun setThemeMode(mode: ThemeMode) = dataStore.setThemeMode(mode)
    suspend fun setReduceTransparency(enabled: Boolean) = dataStore.setReduceTransparency(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = dataStore.setHapticsEnabled(enabled)
}
