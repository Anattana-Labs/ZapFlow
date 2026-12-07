package com.shizenworks.zapflow.domain.actions

import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.ActionParam
import com.shizenworks.zapflow.domain.model.ActionType
import com.shizenworks.zapflow.domain.model.ShortcutColorToken

enum class ActionCategory(val label: String) {
    ALL("All"),
    SCRIPTING("Scripting"),
    TEXT("Text"),
    DEVICE("Device"),
    SHARING("Sharing"),
    UTILITIES("Utilities"),
}

sealed interface ActionParamSchema {
    val key: String
    val label: String

    data class Text(
        override val key: String,
        override val label: String,
        val placeholder: String = "",
        val multiline: Boolean = false,
    ) : ActionParamSchema

    data class Switch(
        override val key: String,
        override val label: String,
    ) : ActionParamSchema

    data class Slider(
        override val key: String,
        override val label: String,
        val min: Float = 0f,
        val max: Float = 1f,
    ) : ActionParamSchema

    data class Stepper(
        override val key: String,
        override val label: String,
        val range: IntRange = 1..100,
        val unit: String = "",
    ) : ActionParamSchema

    data class Choice(
        override val key: String,
        override val label: String,
        val options: List<String>,
    ) : ActionParamSchema
}

data class ActionDefinition(
    val type: ActionType,
    val title: String,
    val subtitle: String,
    val category: ActionCategory,
    val iconName: String,
    val colorToken: ShortcutColorToken,
    val defaultParams: Map<String, ActionParam>,
    val paramSchemas: List<ActionParamSchema>,
    val supportsChildren: Boolean = false,
    val supportsElse: Boolean = false,
) {
    fun createDefaultBlock(): ActionBlock = ActionBlock(
        type = type,
        params = defaultParams,
    )
}
