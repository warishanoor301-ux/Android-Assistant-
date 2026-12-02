package com.androidassistant.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class ChatTurn(val role: String, val text: String)
data class GeminiState(
    val key: String = "",
    val prompt: String = "",
    val turns: List<ChatTurn> = emptyList(),
    val loading: Boolean = false,
    val error: String = "",
)

/** Temporary key and conversation exist only in memory; no automatic device actions. */
class GeminiViewModel : ViewModel() {
    private val service = createGeminiService()
    private val state = MutableStateFlow(GeminiState())
    val uiState = state.asStateFlow()
    private var request: Job? = null
    private var generation = 0

    fun setKey(value: String) { if (!state.value.loading) state.update { it.copy(key = value, error = "") } }
    fun setPrompt(value: String) { if (!state.value.loading) state.update { it.copy(prompt = value, error = "") } }

    /** Call only after the user has confirmed this specific upload. */
    fun sendAfterConsent() {
        val current = state.value
        val key = current.key.trim()
        val prompt = current.prompt.trim()
        if (current.loading) return
        if (key.isEmpty() || key.length > 512 || key.any { it.isWhitespace() }) {
            state.update { it.copy(error = "Enter a valid API key without spaces.") }; return
        }
        if (prompt.isEmpty() || prompt.length > 4000) {
            state.update { it.copy(error = "Enter a prompt of up to 4,000 characters.") }; return
        }
        val past = current.turns.takeLast(8)
        val contents = (past + ChatTurn("user", prompt)).map { GeminiContent(it.role, listOf(GeminiPart(text = it.text))) }
        val id = ++generation
        state.update { it.copy(loading = true, error = "") }
        request = viewModelScope.launch {
            try {
                val response = service.generate(key, GeminiRequest(contents))
                val text = extractGeminiText(response)
                if (id != generation) return@launch
                if (text == null) {
                    state.update { it.copy(loading = false, error = "Gemini returned no text. The request may have been blocked or limited.") }
                } else {
                    state.update { it.copy(loading = false, prompt = "", turns = (past + ChatTurn("user", prompt) + ChatTurn("model", text)).takeLast(8)) }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                if (id == generation) state.update { it.copy(loading = false, error = safeError(e)) }
            }
        }
    }

    fun cancelRequest() {
        generation++
        request?.cancel()
        request = null
        state.update { it.copy(loading = false) }
    }
    fun clearSession() {
        cancelRequest()
        state.value = GeminiState()
    }
    override fun onCleared() {
        clearSession()
        super.onCleared()
    }
}

private fun safeError(error: Exception): String = when (error) {
    is HttpException -> when (error.code()) {
        400 -> "Gemini rejected the request. Check model availability and your prompt."
        401, 403 -> "Gemini denied access. Check your key, region, model access and project settings."
        429 -> "Gemini quota or rate limit reached. Check your usage and billing settings."
        in 500..599 -> "Gemini is temporarily unavailable. Try again later."
        else -> "Gemini request failed (HTTP ${error.code()})."
    }
    is IOException -> "Could not connect to Gemini. Check your internet connection."
    else -> "Could not complete the Gemini request. Please try again."
}
