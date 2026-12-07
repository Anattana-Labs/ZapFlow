package com.shizenworks.zapflow.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ShortcutColorToken {
    Blue,
    Indigo,
    Purple,
    Pink,
    Red,
    Orange,
    Yellow,
    Green,
    Teal,
    Slate,
}

@Serializable
data class Shortcut(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconName: String = "bolt.fill",
    val colorToken: ShortcutColorToken = ShortcutColorToken.Blue,
    val actions: List<ActionBlock> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
