package com.shizenworks.zapflow

import com.shizenworks.zapflow.domain.engine.WorkflowEngine
import com.shizenworks.zapflow.domain.engine.WorkflowRunResult
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.ActionParam
import com.shizenworks.zapflow.domain.model.ActionType
import com.shizenworks.zapflow.domain.model.RunInteractionHandler
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkflowEngineTest {
    private val registry = ActionRegistry()
    private val engine = WorkflowEngine(registry)

    private val fakeInteraction = object : RunInteractionHandler {
        override suspend fun askForInput(prompt: String, defaultValue: String): String = "Alice"
        override suspend fun showAlert(title: String, message: String) {}
        override suspend fun showNotification(title: String, body: String): Boolean = true
        override suspend fun openUrl(url: String): Boolean = true
        override suspend fun openApp(packageName: String): Boolean = true
        override suspend fun copyToClipboard(text: String) {}
        override suspend fun setVolume(normalizedLevel: Float): Boolean = true
        override suspend fun toggleFlashlight(enabled: Boolean): Boolean = true
        override suspend fun shareText(text: String): Boolean = true
    }

    @Test
    fun magicVariablesAndSetGetVariableWork() = runTest {
        val shortcut = Shortcut(
            name = "Greeting",
            actions = listOf(
                ActionBlock(
                    type = ActionType.ASK_FOR_INPUT,
                    params = mapOf("prompt" to ActionParam.TextValue("Name?")),
                ),
                ActionBlock(
                    type = ActionType.SET_VARIABLE,
                    params = mapOf("name" to ActionParam.TextValue("userName")),
                ),
                ActionBlock(
                    type = ActionType.TEXT,
                    params = mapOf("text" to ActionParam.TextValue("Hello, {userName}!")),
                ),
            ),
        )

        val result = engine.run(shortcut, fakeInteraction)
        assertTrue(result is WorkflowRunResult.Success)
        assertEquals("Hello, Alice!", (result as WorkflowRunResult.Success).finalOutput.asText())
    }

    @Test
    fun ifOtherwiseExecutesMatchingBranch() = runTest {
        val shortcut = Shortcut(
            name = "Branching",
            actions = listOf(
                ActionBlock(
                    type = ActionType.TEXT,
                    params = mapOf("text" to ActionParam.TextValue("42")),
                ),
                ActionBlock(
                    type = ActionType.IF_OTHERWISE,
                    params = mapOf(
                        "condition" to ActionParam.ChoiceValue("Greater Than"),
                        "value" to ActionParam.TextValue("10"),
                    ),
                    children = listOf(
                        ActionBlock(
                            type = ActionType.TEXT,
                            params = mapOf("text" to ActionParam.TextValue("Big")),
                        )
                    ),
                    elseChildren = listOf(
                        ActionBlock(
                            type = ActionType.TEXT,
                            params = mapOf("text" to ActionParam.TextValue("Small")),
                        )
                    ),
                ),
            ),
        )

        val result = engine.run(shortcut, fakeInteraction)
        assertTrue(result is WorkflowRunResult.Success)
        assertEquals("Big", (result as WorkflowRunResult.Success).finalOutput.asText())
    }

    @Test
    fun repeatLoopSupportsIndexInterpolation() = runTest {
        val shortcut = Shortcut(
            name = "Loop",
            actions = listOf(
                ActionBlock(
                    type = ActionType.REPEAT,
                    params = mapOf("count" to ActionParam.NumberValue(3)),
                    children = listOf(
                        ActionBlock(
                            type = ActionType.TEXT,
                            params = mapOf("text" to ActionParam.TextValue("Step {index}")),
                        )
                    ),
                )
            ),
        )

        val result = engine.run(shortcut, fakeInteraction)
        assertTrue(result is WorkflowRunResult.Success)
        assertEquals("Step 3", (result as WorkflowRunResult.Success).finalOutput.asText())
    }

    @Test
    fun emptyVariableNameReturnsFailure() = runTest {
        val shortcut = Shortcut(
            name = "Broken",
            actions = listOf(
                ActionBlock(
                    type = ActionType.SET_VARIABLE,
                    params = mapOf("name" to ActionParam.TextValue("")),
                )
            ),
        )

        val result = engine.run(shortcut, fakeInteraction)
        assertTrue(result is WorkflowRunResult.Failure)
    }
}
