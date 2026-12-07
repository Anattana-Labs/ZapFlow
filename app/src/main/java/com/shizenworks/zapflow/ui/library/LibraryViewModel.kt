package com.shizenworks.zapflow.ui.library

import com.shizenworks.zapflow.data.repository.ShortcutRepository
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.ShortcutColorToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val repository: ShortcutRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val shortcuts: StateFlow<List<Shortcut>> = repository.observeShortcuts()
        .stateIn(scope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    fun refresh() {
        if (_isRefreshing.value) return
        scope.launch {
            _isRefreshing.value = true
            repository.seedStarterShortcutsIfEmpty()
            delay(350)
            _isRefreshing.value = false
        }
    }

    fun createNewShortcut(onCreated: (Shortcut) -> Unit) {
        scope.launch {
            val palette = ShortcutColorToken.entries
            val nextColor = palette[shortcuts.value.size % palette.size]
            val created = Shortcut(
                name = "New Shortcut",
                iconName = "bolt.fill",
                colorToken = nextColor,
            )
            repository.saveShortcut(created)
            onCreated(created)
        }
    }

    fun duplicate(shortcut: Shortcut) {
        scope.launch {
            repository.duplicateShortcut(shortcut)
        }
    }

    fun delete(id: String) {
        scope.launch {
            repository.deleteShortcut(id)
        }
    }
}
