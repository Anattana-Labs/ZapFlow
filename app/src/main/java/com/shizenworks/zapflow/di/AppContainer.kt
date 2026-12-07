package com.shizenworks.zapflow.di

import android.content.Context
import com.shizenworks.zapflow.data.local.ZapFlowDatabase
import com.shizenworks.zapflow.data.preferences.SettingsDataStore
import com.shizenworks.zapflow.data.repository.SettingsRepository
import com.shizenworks.zapflow.data.repository.ShortcutRepository
import com.shizenworks.zapflow.domain.engine.WorkflowEngine
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(val appContext: Context) {
    private val database: ZapFlowDatabase by lazy { ZapFlowDatabase.create(appContext) }
    private val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(appContext) }

    val actionRegistry: ActionRegistry by lazy { ActionRegistry() }
    val workflowEngine: WorkflowEngine by lazy { WorkflowEngine(actionRegistry) }
    val shortcutRepository: ShortcutRepository by lazy { ShortcutRepository(database.shortcutDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(settingsDataStore) }

    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        initScope.launch {
            shortcutRepository.seedStarterShortcutsIfEmpty()
        }
    }
}
