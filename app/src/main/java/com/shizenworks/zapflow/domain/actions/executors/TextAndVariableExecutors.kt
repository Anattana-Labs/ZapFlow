package com.shizenworks.zapflow.domain.actions.executors

import com.shizenworks.zapflow.domain.actions.ActionExecutionResult
import com.shizenworks.zapflow.domain.actions.ActionExecutor
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.RunContext
import com.shizenworks.zapflow.domain.model.VariableValue
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

class TextExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val raw = block.textParam("text")
        val resolved = context.interpolate(raw)
        return ActionExecutionResult.Success(VariableValue.TextVal(resolved))
    }
}

class AskForInputExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val prompt = context.interpolate(block.textParam("prompt", "Enter value"))
        val defaultVal = context.interpolate(block.textParam("defaultValue"))
        val answer = context.interaction.askForInput(prompt, defaultVal)
            ?: return ActionExecutionResult.Failure("Input cancelled by user")
        return ActionExecutionResult.Success(VariableValue.TextVal(answer))
    }
}

class SetVariableExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val name = block.textParam("name").trim()
        if (name.isEmpty()) {
            return ActionExecutionResult.Failure("Variable name cannot be empty")
        }
        val explicitValue = block.textParam("value")
        val valueToStore = if (explicitValue.isNotEmpty()) {
            VariableValue.TextVal(context.interpolate(explicitValue))
        } else {
            context.lastOutput
        }
        context.variables[name] = valueToStore
        return ActionExecutionResult.Success(valueToStore)
    }
}

class GetVariableExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val name = block.textParam("name").trim()
        if (name.isEmpty()) {
            return ActionExecutionResult.Failure("Variable name cannot be empty")
        }
        val value = context.variables[name] ?: VariableValue.EmptyVal
        return ActionExecutionResult.Success(value)
    }
}

class GetCurrentDateExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val format = block.choiceParam("format", "Medium")
        val now = LocalDateTime.now()
        val formatted = when (format) {
            "Short" -> now.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
            "ISO" -> now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            else -> now.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM))
        }
        return ActionExecutionResult.Success(VariableValue.TextVal(formatted))
    }
}
