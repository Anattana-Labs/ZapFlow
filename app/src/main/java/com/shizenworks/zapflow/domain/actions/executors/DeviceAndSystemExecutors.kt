package com.shizenworks.zapflow.domain.actions.executors

import com.shizenworks.zapflow.domain.actions.ActionExecutionResult
import com.shizenworks.zapflow.domain.actions.ActionExecutor
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.RunContext
import com.shizenworks.zapflow.domain.model.VariableValue
import kotlin.math.roundToInt

class ShowNotificationExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val title = context.interpolate(block.textParam("title", "ZapFlow"))
        val bodyRaw = block.textParam("body")
        val body = if (bodyRaw.isNotBlank()) context.interpolate(bodyRaw) else context.lastOutput.asText()
        val posted = context.interaction.showNotification(title, body)
        return if (posted) {
            ActionExecutionResult.Success(VariableValue.TextVal(body))
        } else {
            ActionExecutionResult.Failure("Notification permission not granted or failed")
        }
    }
}

class OpenUrlExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val raw = context.interpolate(block.textParam("url")).trim()
        val target = raw.ifBlank { context.lastOutput.asText().trim() }
        if (target.isEmpty()) return ActionExecutionResult.Failure("URL is empty")
        val normalized = if (target.startsWith("http://") || target.startsWith("https://")) {
            target
        } else {
            "https://$target"
        }
        val opened = context.interaction.openUrl(normalized)
        return if (opened) {
            ActionExecutionResult.Success(VariableValue.TextVal(normalized))
        } else {
            ActionExecutionResult.Failure("Could not open URL: $normalized")
        }
    }
}

class OpenAppExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val pkg = context.interpolate(block.textParam("packageName")).trim()
        if (pkg.isEmpty()) return ActionExecutionResult.Failure("App package name is empty")
        val launched = context.interaction.openApp(pkg)
        return if (launched) {
            ActionExecutionResult.Success(VariableValue.TextVal(pkg))
        } else {
            ActionExecutionResult.Failure("App not installed or cannot launch: $pkg")
        }
    }
}

class CopyToClipboardExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val raw = block.textParam("text")
        val text = if (raw.isNotBlank()) context.interpolate(raw) else context.lastOutput.asText()
        context.interaction.copyToClipboard(text)
        return ActionExecutionResult.Success(VariableValue.TextVal(text))
    }
}

class SetVolumeExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val level = block.floatParam("level", 0.5f).coerceIn(0f, 1f)
        val ok = context.interaction.setVolume(level)
        val pct = (level * 100).roundToInt()
        return if (ok) {
            ActionExecutionResult.Success(VariableValue.TextVal("Volume $pct%"))
        } else {
            ActionExecutionResult.Failure("Unable to adjust media volume")
        }
    }
}

class ToggleFlashlightExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val enabled = block.boolParam("enabled", true)
        val ok = context.interaction.toggleFlashlight(enabled)
        return if (ok) {
            ActionExecutionResult.Success(VariableValue.BoolVal(enabled))
        } else {
            ActionExecutionResult.Failure("Flashlight unavailable on this device")
        }
    }
}

class ShareTextExecutor : ActionExecutor {
    override suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult {
        val raw = block.textParam("text")
        val text = if (raw.isNotBlank()) context.interpolate(raw) else context.lastOutput.asText()
        if (text.isEmpty()) return ActionExecutionResult.Failure("Nothing to share")
        val ok = context.interaction.shareText(text)
        return if (ok) {
            ActionExecutionResult.Success(VariableValue.TextVal(text))
        } else {
            ActionExecutionResult.Failure("No app available to share text")
        }
    }
}
