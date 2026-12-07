package com.shizenworks.zapflow.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ActionType {
    TEXT,
    ASK_FOR_INPUT,
    SHOW_ALERT,
    SHOW_NOTIFICATION,
    SET_VARIABLE,
    GET_VARIABLE,
    IF_OTHERWISE,
    REPEAT,
    WAIT,
    OPEN_URL,
    OPEN_APP,
    COPY_TO_CLIPBOARD,
    SET_VOLUME,
    TOGGLE_FLASHLIGHT,
    GET_CURRENT_DATE,
    SHARE_TEXT,
}

@Serializable
sealed interface ActionParam {
    @Serializable
    data class TextValue(val value: String) : ActionParam

    @Serializable
    data class NumberValue(val value: Int) : ActionParam

    @Serializable
    data class FloatValue(val value: Float) : ActionParam

    @Serializable
    data class BooleanValue(val value: Boolean) : ActionParam

    @Serializable
    data class ChoiceValue(val value: String) : ActionParam
}

@Serializable
data class ActionBlock(
    val id: String = UUID.randomUUID().toString(),
    val type: ActionType,
    val params: Map<String, ActionParam> = emptyMap(),
    val children: List<ActionBlock> = emptyList(),
    val elseChildren: List<ActionBlock> = emptyList(),
) {
    fun textParam(key: String, default: String = ""): String =
        (params[key] as? ActionParam.TextValue)?.value ?: default

    fun intParam(key: String, default: Int = 0): Int =
        (params[key] as? ActionParam.NumberValue)?.value ?: default

    fun floatParam(key: String, default: Float = 0f): Float =
        (params[key] as? ActionParam.FloatValue)?.value ?: default

    fun boolParam(key: String, default: Boolean = false): Boolean =
        (params[key] as? ActionParam.BooleanValue)?.value ?: default

    fun choiceParam(key: String, default: String = ""): String =
        (params[key] as? ActionParam.ChoiceValue)?.value ?: default
}
