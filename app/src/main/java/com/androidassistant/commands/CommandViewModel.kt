package com.androidassistant.commands

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CommandState(val input: String = "", val result: CommandResult? = null)

/** No history or command text is persisted. */
class CommandViewModel(application: Application) : AndroidViewModel(application) {
    private val executor = CommandExecutor(CommandRouter(), AndroidDeviceInfo(application))
    private val state = MutableStateFlow(CommandState())
    val uiState: StateFlow<CommandState> = state.asStateFlow()

    fun setInput(input: String) {
        state.update { it.copy(input = input, result = null) }
    }

    fun execute() {
        val result = executor.execute(state.value.input)
        state.update { it.copy(result = result) }
    }

    fun clear() { state.value = CommandState() }
}
