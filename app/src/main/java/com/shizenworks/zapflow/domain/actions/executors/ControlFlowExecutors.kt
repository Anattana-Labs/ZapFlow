package com.shizenworks.zapflow.domain.actions.executors

import com.shizenworks.zapflow.domain.actions.ActionExecutionResult
import com.shizenworks.zapflow.domain.actions.ActionExecutor
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.RunContext
import com.shizenworks.zapflow.domain.model.VariableValue
import kotlinx.coroutines.delay

class IfOtherwiseExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val inputSource = block.textParam("input")
        val left = if (inputSource.isNotBlank()) context.interpolate(inputSource) else context.lastOutput.asText()
        val condition = block.choiceParam("condition", "Equals")
        val right = context.interpolate(block.textParam("value"))

        val matched = when (condition) {
            "Equals" -> left.equals(right, ignoreCase = true)
            "Contains" -> left.contains(right, ignoreCase = true)
            "Greater Than" -> {
                val lNum = left.toDoubleOrNull()
                val rNum = right.toDoubleOrNull()
                lNum != null && rNum != null && lNum > rNum
            }
            "Is Empty" -> left.isBlank()
            "Is Not Empty" -> left.isNotBlank()
            else -> false
        }

        return if (matched) {
            ActionExecutionResult.Branch(block.children, "If ($condition) -> True")
        } else {
            ActionExecutionResult.Branch(block.elseChildren, "Otherwise")
        }
    }
}

class RepeatExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val count = block.intParam("count", 1).coerceIn(0, 100)
        return ActionExecutionResult.Loop(count, block.children)
    }
}

class WaitExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val seconds = block.intParam("seconds", 1).coerceIn(0, 300)
        delay(seconds * 1000L)
        return ActionExecutionResult.Success(context.lastOutput)
    }
}

class ShowAlertExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val title = context.interpolate(block.textParam("title", "ZapFlow"))
        val messageRaw = block.textParam("message")
        val message = if (messageRaw.isNotBlank()) context.interpolate(messageRaw) else context.lastOutput.asText()
        context.interaction.showAlert(title, message)
        return ActionExecutionResult.Success(VariableValue.TextVal(message))
    }
}
