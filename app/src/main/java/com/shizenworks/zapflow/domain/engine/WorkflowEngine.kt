package com.shizenworks.zapflow.domain.engine

import com.shizenworks.zapflow.domain.actions.ActionExecutionResult
import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.RunContext
import com.shizenworks.zapflow.domain.model.RunInteractionHandler
import com.shizenworks.zapflow.domain.model.Shortcut
import com.shizenworks.zapflow.domain.model.StepLog
import com.shizenworks.zapflow.domain.model.StepStatus
import com.shizenworks.zapflow.domain.model.VariableValue
import com.shizenworks.zapflow.domain.registry.ActionRegistry
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

sealed interface WorkflowRunResult {
    data class Success(
        val finalOutput: VariableValue,
        val steps: List<StepLog>,
    ) : WorkflowRunResult

    data class Failure(
        val errorMessage: String,
        val steps: List<StepLog>,
    ) : WorkflowRunResult
}

class WorkflowEngine(
    private val registry: ActionRegistry,
) {
    suspend fun run(
        shortcut: Shortcut,
        interaction: RunInteractionHandler,
        onStepUpdated: suspend (List<StepLog>) -> Unit = {},
    ): WorkflowRunResult {
        val context = RunContext(
            interaction = interaction,
            onStepUpdated = onStepUpdated,
        )
        return try {
            executeBlocks(shortcut.actions, context, depth = 0)
            WorkflowRunResult.Success(
                finalOutput = context.lastOutput,
                steps = context.stepLogs.toList(),
            )
        } catch (e: WorkflowAbortException) {
            WorkflowRunResult.Failure(
                errorMessage = e.message ?: "Workflow failed",
                steps = context.stepLogs.toList(),
            )
        }
    }

    private suspend fun executeBlocks(
        blocks: List<ActionBlock>,
        context: RunContext,
        depth: Int,
    ) {
        for (block in blocks) {
            currentCoroutineContext().ensureActive()
            val def = registry.definitionFor(block.type)
            val executor = registry.executorFor(block.type)

            context.recordStep(
                StepLog(
                    blockId = block.id,
                    title = def.title,
                    iconName = def.iconName,
                    status = StepStatus.RUNNING,
                    depth = depth,
                )
            )

            when (val result = executor.execute(block, context)) {
                is ActionExecutionResult.Success -> {
                    context.lastOutput = result.output
                    context.recordStep(
                        StepLog(
                            blockId = block.id,
                            title = def.title,
                            iconName = def.iconName,
                            status = StepStatus.COMPLETED,
                            outputPreview = result.output.asText(),
                            depth = depth,
                        )
                    )
                }

                is ActionExecutionResult.Branch -> {
                    context.recordStep(
                        StepLog(
                            blockId = block.id,
                            title = def.title,
                            iconName = def.iconName,
                            status = StepStatus.COMPLETED,
                            outputPreview = result.label,
                            depth = depth,
                        )
                    )
                    executeBlocks(result.blocks, context, depth + 1)
                }

                is ActionExecutionResult.Loop -> {
                    context.recordStep(
                        StepLog(
                            blockId = block.id,
                            title = def.title,
                            iconName = def.iconName,
                            status = StepStatus.COMPLETED,
                            outputPreview = "Repeating ${result.count} times",
                            depth = depth,
                        )
                    )
                    val previousIndex = context.repeatIndex
                    for (i in 1..result.count) {
                        context.repeatIndex = i
                        executeBlocks(result.body, context, depth + 1)
                    }
                    context.repeatIndex = previousIndex
                }

                is ActionExecutionResult.Failure -> {
                    context.recordStep(
                        StepLog(
                            blockId = block.id,
                            title = def.title,
                            iconName = def.iconName,
                            status = StepStatus.FAILED,
                            errorMessage = result.message,
                            depth = depth,
                        )
                    )
                    throw WorkflowAbortException(result.message)
                }
            }
        }
    }

    private class WorkflowAbortException(message: String) : RuntimeException(message)
}
