package com.shizenworks.zapflow.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shortcuts")
data class ShortcutEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconName: String,
    val colorToken: String,
    val actionsJson: String,
    val createdAt: Long,
    val updatedAt: Long,
)
