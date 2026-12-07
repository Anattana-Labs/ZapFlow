package com.shizenworks.zapflow.ui.runner

import android.content.Context
import com.shizenworks.zapflow.data.platform.AndroidRunInteractionHandler
import com.shizenworks.zapflow.data.repository.ShortcutRepository
import com.shizenworks.zapflow.domain.engine.WorkflowEngine
import com.shizenworks.zapflow.domain.engine.WorkflowRunResult
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.StepLog
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RunPromptState {
    data object None : RunPromptState
    data class InputPrompt(
        val prompt: String,
        val defaultValue: String,
        val deferred: CompletableDeferred<String?>,
    ) : RunPromptState

    data class AlertPrompt(
        val title: String,
        val message: String,
        val deferred: CompletableDeferred<Unit>,
    ) : RunPromptState
}

data class RunUiState(
    val shortcut: Shortcut? = null,
    val isRunning: Boolean = false,
    val steps: List<StepLog> = emptyList(),
    val finalOutput: String? = null,
    val errorMessage: String? = null,
    val promptState: RunPromptState = RunPromptState.None,
)

class RunViewModel(
    private val shortcutId: String,
    private val appContext: Context,
    private val repository: ShortcutRepository,
    private val engine: WorkflowEngine,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var runJob: Job? = null

    private val _uiState = MutableStateFlow(RunUiState())
    val uiState: StateFlow<RunUiState> = _uiState.asStateFlow()

    init {
        startRun()
    }

    fun startRun() {
        runJob?.cancel()
        runJob = scope.launch {
            val shortcut = repository.getShortcut(shortcutId)
            if (shortcut == null) {
                _uiState.value = RunUiState(errorMessage = "Shortcut not found")
                return@launch
            }
            _uiState.value = RunUiState(
                shortcut = shortcut,
                isRunning = true,
                steps = emptyList(),
            )

            val interaction = AndroidRunInteractionHandler(
                context = appContext,
                onAskForInput = { prompt, defaultValue ->
                    val deferred = CompletableDeferred<String?>()
                    _uiState.value = _uiState.value.copy(
                        promptState = RunPromptState.InputPrompt(prompt, defaultValue, deferred)
                    )
                    val answer = deferred.await()
                    _uiState.value = _uiState.value.copy(promptState = RunPromptState.None)
                    answer
                },
                onShowAlert = { title, message ->
                    val deferred = CompletableDeferred<Unit>()
                    _uiState.value = _uiState.value.copy(
                        promptState = RunPromptState.AlertPrompt(title, message, deferred)
                    )
                    deferred.await()
                    _uiState.value = _uiState.value.copy(promptState = RunPromptState.None)
                },
            )

            when (val result = engine.run(shortcut, interaction) { updatedSteps ->
                _uiState.value = _uiState.value.copy(steps = updatedSteps)
            }) {
                is WorkflowRunResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isRunning = false,
                        steps = result.steps,
                        finalOutput = result.finalOutput.asText(),
                        errorMessage = null,
                    )
                }

                is WorkflowRunResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isRunning = false,
                        steps = result.steps,
                        errorMessage = result.errorMessage,
                    )
                }
            }
        }
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun cancelRun() {
        runJob?.cancel()
        val currentPrompt = _uiState.value.promptState
        if (currentPrompt is RunPromptState.InputPrompt) currentPrompt.deferred.complete(null)
        if (currentPrompt is RunPromptState.AlertPrompt) currentPrompt.deferred.complete(Unit)
        _uiState.value = _uiState.value.copy(isRunning = false, promptState = RunPromptState.None)
    }
}
