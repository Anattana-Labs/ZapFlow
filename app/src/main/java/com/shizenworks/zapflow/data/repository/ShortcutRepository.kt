package com.shizenworks.zapflow.data.repository

import com.shizenworks.zapflow.data.local.ShortcutDao
import com.shizenworks.zapflow.data.local.ShortcutEntity
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.ActionParam
import com.shizenworks.zapflow.domain.model.ActionType
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.ShortcutColorToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.UUID

class ShortcutRepository(
    private val dao: ShortcutDao,
    private val json: Json = Json { ignoreUnknownKeys = true; encodeDefaults = true },
) {
    fun observeShortcuts(): Flow<List<Shortcut>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun getShortcut(id: String): Shortcut? = dao.getById(id)?.toDomain()

    suspend fun saveShortcut(shortcut: Shortcut) {
        val updated = shortcut.copy(updatedAt = System.currentTimeMillis())
        dao.upsert(updated.toEntity())
    }

    suspend fun duplicateShortcut(shortcut: Shortcut): Shortcut {
        val now = System.currentTimeMillis()
        val copy = shortcut.copy(
            id = UUID.randomUUID().toString(),
            name = "${shortcut.name} Copy",
            createdAt = now,
            updatedAt = now,
        )
        dao.upsert(copy.toEntity())
        return copy
    }

    suspend fun deleteShortcut(id: String) {
        dao.deleteById(id)
    }

    suspend fun seedStarterShortcutsIfEmpty() {
        if (dao.count() > 0) return
        val now = System.currentTimeMillis()
        val starters = listOf(
            Shortcut(
                name = "Morning Briefing",
                iconName = "sun.max",
                colorToken = ShortcutColorToken.Orange,
                actions = listOf(
                    ActionBlock(
                        type = ActionType.GET_CURRENT_DATE,
                        params = mapOf("format" to ActionParam.ChoiceValue("Medium")),
                    ),
                    ActionBlock(
                        type = ActionType.TEXT,
                        params = mapOf("text" to ActionParam.TextValue("Good morning! Today is {prev}.")),
                    ),
                    ActionBlock(
                        type = ActionType.SHOW_ALERT,
                        params = mapOf(
                            "title" to ActionParam.TextValue("Morning Briefing"),
                            "message" to ActionParam.TextValue("{prev}"),
                        ),
                    ),
                ),
                createdAt = now - 3000,
                updatedAt = now - 3000,
            ),
            Shortcut(
                name = "Quick Note",
                iconName = "doc.on.clipboard",
                colorToken = ShortcutColorToken.Green,
                actions = listOf(
                    ActionBlock(
                        type = ActionType.ASK_FOR_INPUT,
                        params = mapOf(
                            "prompt" to ActionParam.TextValue("What do you want to copy?"),
                            "defaultValue" to ActionParam.TextValue(""),
                        ),
                    ),
                    ActionBlock(
                        type = ActionType.COPY_TO_CLIPBOARD,
                        params = mapOf("text" to ActionParam.TextValue("{prev}")),
                    ),
                ),
                createdAt = now - 2000,
                updatedAt = now - 2000,
            ),
            Shortcut(
                name = "Focus Volume",
                iconName = "speaker.wave.2",
                colorToken = ShortcutColorToken.Indigo,
                actions = listOf(
                    ActionBlock(
                        type = ActionType.SET_VOLUME,
                        params = mapOf("level" to ActionParam.FloatValue(0.25f)),
                    ),
                    ActionBlock(
                        type = ActionType.SHOW_NOTIFICATION,
                        params = mapOf(
                            "title" to ActionParam.TextValue("Focus Mode"),
                            "body" to ActionParam.TextValue("Media volume set to 25%."),
                        ),
                    ),
                ),
                createdAt = now - 1000,
                updatedAt = now - 1000,
            ),
            Shortcut(
                name = "Share Timestamp",
                iconName = "square.and.arrow.up",
                colorToken = ShortcutColorToken.Blue,
                actions = listOf(
                    ActionBlock(
                        type = ActionType.GET_CURRENT_DATE,
                        params = mapOf("format" to ActionParam.ChoiceValue("ISO")),
                    ),
                    ActionBlock(
                        type = ActionType.SHARE_TEXT,
                        params = mapOf("text" to ActionParam.TextValue("Timestamp: {prev}")),
                    ),
                ),
                createdAt = now,
                updatedAt = now,
            ),
        )
        dao.upsertAll(starters.map { it.toEntity() })
    }

    private fun Shortcut.toEntity(): ShortcutEntity = ShortcutEntity(
        id = id,
        name = name,
        iconName = iconName,
        colorToken = colorToken.name,
        actionsJson = json.encodeToString(actions),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun ShortcutEntity.toDomain(): Shortcut = Shortcut(
        id = id,
        name = name,
        iconName = iconName,
        colorToken = runCatching { ShortcutColorToken.valueOf(colorToken) }.getOrDefault(ShortcutColorToken.Blue),
        actions = runCatching { json.decodeFromString<List<ActionBlock>>(actionsJson) }.getOrDefault(emptyList()),
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
