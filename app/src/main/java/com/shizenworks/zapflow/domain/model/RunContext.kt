package com.shizenworks.zapflow.domain.model

enum class StepStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    SKIPPED,
    FAILED,
}

data class StepLog(
    val blockId: String,
    val title: String,
    val iconName: String,
    val status: StepStatus,
    val outputPreview: String = "",
    val errorMessage: String? = null,
    val depth: Int = 0,
)

interface RunInteractionHandler {
    suspend fun askForInput(prompt: String, defaultValue: String): String?
    suspend fun showAlert(title: String, message: String)
    suspend fun showNotification(title: String, body: String): Boolean
    suspend fun openUrl(url: String): Boolean
    suspend fun openApp(packageName: String): Boolean
    suspend fun copyToClipboard(text: String)
    suspend fun setVolume(normalizedLevel: Float): Boolean
    suspend fun toggleFlashlight(enabled: Boolean): Boolean
    suspend fun shareText(text: String): Boolean
}

class RunContext(
    val interaction: RunInteractionHandler,
    val onStepUpdated: suspend (List<StepLog>) -> Unit = {},
) {
    val variables: MutableMap<String, VariableValue> = mutableMapOf()
    var lastOutput: VariableValue = VariableValue.EmptyVal
    var repeatIndex: Int? = null
    val stepLogs: MutableList<StepLog> = mutableListOf()

    /**
     * Replaces `{prev}`, `{index}`, and `{varName}` magic-variable placeholders.
     */
    fun interpolate(template: String): String {
        if (!template.contains('{')) return template
        var result = template.replace("{prev}", lastOutput.asText())
        repeatIndex?.let { idx ->
            result = result.replace("{index}", idx.toString())
        }
        for ((name, value) in variables) {
            result = result.replace("{$name}", value.asText())
        }
        return result
    }

    suspend fun recordStep(log: StepLog) {
        val existingIdx = stepLogs.indexOfFirst { it.blockId == log.blockId && it.depth == log.depth && it.status == StepStatus.RUNNING }
        if (existingIdx >= 0 && log.status != StepStatus.RUNNING) {
            stepLogs[existingIdx] = log
        } else {
            stepLogs.add(log)
        }
        onStepUpdated(stepLogs.toList())
    }
}
