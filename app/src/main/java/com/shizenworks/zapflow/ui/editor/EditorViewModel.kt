package com.shizenworks.zapflow.ui.editor

import com.shizenworks.zapflow.data.repository.ShortcutRepository
import com.shizenworks.zapflow.domain.actions.ActionDefinition
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.ShortcutColorToken
import com.shizenworks.zapflow.ui.components.BranchTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditorViewModel(
    private val shortcutId: String,
    private val repository: ShortcutRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _shortcut = MutableStateFlow<Shortcut?>(null)
    val shortcut: StateFlow<Shortcut?> = _shortcut.asStateFlow()

    init {
        scope.launch {
            _shortcut.value = repository.getShortcut(shortcutId)
        }
    }

    fun updateName(name: String) {
        updateAndSave { it.copy(name = name) }
    }

    fun updateIcon(iconName: String) {
        updateAndSave { it.copy(iconName = iconName) }
    }

    fun updateColor(colorToken: ShortcutColorToken) {
        updateAndSave { it.copy(colorToken = colorToken) }
    }

    fun reorderTopLevel(reordered: List<ActionBlock>) {
        updateAndSave { it.copy(actions = reordered) }
    }

    fun addAction(
        definition: ActionDefinition,
        parentId: String? = null,
        branch: BranchTarget = BranchTarget.THEN,
    ) {
        val newBlock = definition.createDefaultBlock()
        if (parentId == null) {
            updateAndSave { it.copy(actions = it.actions + newBlock) }
        } else {
            updateAndSave { s ->
                s.copy(actions = insertIntoParent(s.actions, parentId, branch, newBlock))
            }
        }
    }

    fun updateBlock(updated: ActionBlock) {
        updateAndSave { s ->
            s.copy(actions = replaceBlock(s.actions, updated))
        }
    }

    fun deleteBlock(blockId: String) {
        updateAndSave { s ->
            s.copy(actions = removeBlock(s.actions, blockId))
        }
    }

    private fun insertIntoParent(
        list: List<ActionBlock>,
        parentId: String,
        branch: BranchTarget,
        newBlock: ActionBlock,
    ): List<ActionBlock> = list.map { block ->
        if (block.id == parentId) {
            when (branch) {
                BranchTarget.THEN -> block.copy(children = block.children + newBlock)
                BranchTarget.ELSE -> block.copy(elseChildren = block.elseChildren + newBlock)
            }
        } else {
            block.copy(
                children = insertIntoParent(block.children, parentId, branch, newBlock),
                elseChildren = insertIntoParent(block.elseChildren, parentId, branch, newBlock),
            )
        }
    }

    private fun replaceBlock(list: List<ActionBlock>, updated: ActionBlock): List<ActionBlock> =
        list.map { block ->
            if (block.id == updated.id) updated
            else block.copy(
                children = replaceBlock(block.children, updated),
                elseChildren = replaceBlock(block.elseChildren, updated),
            )
        }

    private fun removeBlock(list: List<ActionBlock>, blockId: String): List<ActionBlock> =
        list.filterNot { it.id == blockId }.map { block ->
            block.copy(
                children = removeBlock(block.children, blockId),
                elseChildren = removeBlock(block.elseChildren, blockId),
            )
        }

    private fun updateAndSave(transform: (Shortcut) -> Shortcut) {
        val current = _shortcut.value ?: return
        val next = transform(current)
        _shortcut.value = next
        scope.launch {
            repository.saveShortcut(next)
        }
    }
}
