package com.shizenworks.zapflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
sealed interface VariableValue {
    @Serializable
    data class TextVal(val value: String) : VariableValue

    @Serializable
    data class NumberVal(val value: Double) : VariableValue

    @Serializable
    data class BoolVal(val value: Boolean) : VariableValue

    @Serializable
    data object EmptyVal : VariableValue

    fun asText(): String = when (this) {
        is TextVal -> value
        is NumberVal -> if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
        is BoolVal -> value.toString()
        EmptyVal -> ""
    }

    fun asDouble(): Double? = when (this) {
        is NumberVal -> value
        is TextVal -> value.toDoubleOrNull()
        is BoolVal -> if (value) 1.0 else 0.0
        EmptyVal -> null
    }

    fun asBoolean(): Boolean = when (this) {
        is BoolVal -> value
        is TextVal -> value.isNotBlank() && !value.equals("false", ignoreCase = true) && value != "0"
        is NumberVal -> value != 0.0
        EmptyVal -> false
    }
}
