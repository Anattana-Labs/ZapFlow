package com.shizenworks.zapflow.domain.actions

import com.shizenworks.zapflow.domain.model.ActionBlock
import com.shizenworks.zapflow.domain.model.RunContext
import com.shizenworks.zapflow.domain.model.VariableValue

sealed interface ActionExecutionResult {
    data class Success(val output: VariableValue) : ActionExecutionResult
    data class Branch(val blocks: List<ActionBlock>, val label: String) : ActionExecutionResult
    data class Loop(val count: Int, val body: List<ActionBlock>) : ActionExecutionResult
    data class Failure(val message: String) : ActionExecutionResult
}

interface ActionExecutor {
    suspend fun execute(block: ActionBlock, context: RunContext): ActionExecutionResult
}
