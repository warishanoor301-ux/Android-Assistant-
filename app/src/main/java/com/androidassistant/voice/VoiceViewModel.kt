package com.androidassistant.voice

import android.app.Application
import android.content.Intent
import android.os.Bundle
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.UUID

enum class RecognitionPhase { IDLE, STARTING, LISTENING, PROCESSING }

data class VoiceState(
    val phase: RecognitionPhase = RecognitionPhase.IDLE,
    val transcript: String = "",
    val isFinal: Boolean = false,
    val resultSequence: Long = 0,
    val message: String = "Tap Start listening when you are ready.",
    val ttsReady: Boolean = false,
    val speaking: Boolean = false,
)

/** A foreground, single-shot speech session. It never starts on its own. */
class VoiceViewModel(application: Application) : AndroidViewModel(application) {
    private val state = MutableStateFlow(VoiceState())
    val uiState: StateFlow<VoiceState> = state.asStateFlow()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var session = 0
    private var utteranceId: String? = null
    private var cleared = false
    private var tts: TextToSpeech? = null

    private val speechListener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit
        override fun onDone(utteranceId: String?) = finishSpeech(utteranceId, false)
        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) = finishSpeech(utteranceId, true)
        override fun onError(utteranceId: String?, errorCode: Int) = finishSpeech(utteranceId, true)
    }

    init {
        // Initialization and callbacks are asynchronous; no speech is produced until the user asks.
        tts = TextToSpeech(application) { status ->
            mainHandler.post {
                if (cleared) return@post
                val engine = tts
                val languageResult = if (status == TextToSpeech.SUCCESS && engine != null) {
                    engine.setLanguage(Locale.getDefault())
                } else TextToSpeech.LANG_NOT_SUPPORTED
                val ready = languageResult != TextToSpeech.LANG_MISSING_DATA &&
                    languageResult != TextToSpeech.LANG_NOT_SUPPORTED && status == TextToSpeech.SUCCESS
                state.update { it.copy(ttsReady = ready) }
                if (ready) engine?.setOnUtteranceProgressListener(speechListener)
            }
        }
    }

    private fun finishSpeech(id: String?, error: Boolean) {
        mainHandler.post {
            if (!cleared && id != null && id == utteranceId) {
                utteranceId = null
                state.update { it.copy(speaking = false, message = if (error) "Could not speak the text." else it.message) }
            }
        }
    }

    /** Caller must check RECORD_AUDIO permission immediately before invoking. */
    fun startListening(onDeviceOnly: Boolean) {
        if (state.value.phase != RecognitionPhase.IDLE) return
        stopSpeaking()
        try {
            if (onDeviceOnly && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || !SpeechRecognizer.isOnDeviceRecognitionAvailable(getApplication()))) {
                state.update { it.copy(message = "On-device speech recognition is unavailable. Type a command or choose the device speech service.") }
                return
            }
            if (!onDeviceOnly && !SpeechRecognizer.isRecognitionAvailable(getApplication())) {
                state.update { it.copy(message = "No speech recognition service is available on this device.") }
                return
            }
        } catch (_: RuntimeException) {
            state.update { it.copy(message = "Could not check speech recognition availability on this device.") }
            return
        }
        val currentSession = ++session
        try {
            val engine = if (onDeviceOnly && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SpeechRecognizer.createOnDeviceSpeechRecognizer(getApplication())
            } else SpeechRecognizer.createSpeechRecognizer(getApplication())
            recognizer = engine
            engine.setRecognitionListener(listenerFor(currentSession))
            state.update { it.copy(phase = RecognitionPhase.STARTING, transcript = "", isFinal = false, message = "Starting microphone…") }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                // A hint; recognizer services may ignore it or apply their own end-of-speech rules.
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000L)
                if (onDeviceOnly) putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            engine.startListening(intent)
        } catch (e: RuntimeException) {
            finishSession(currentSession, "Could not start speech recognition. Check microphone access and try again.")
        }
    }

    private fun listenerFor(id: Int) = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            if (id == session) state.update { it.copy(phase = RecognitionPhase.LISTENING, message = "Listening. Speak now.") }
        }
        override fun onBeginningOfSpeech() = Unit
        override fun onRmsChanged(rmsdB: Float) = Unit
        override fun onBufferReceived(buffer: ByteArray?) = Unit
        override fun onEndOfSpeech() {
            if (id == session) state.update { it.copy(phase = RecognitionPhase.PROCESSING, message = "Processing speech…") }
        }
        override fun onError(error: Int) {
            if (id == session) finishSession(id, recognitionError(error))
        }
        override fun onResults(results: Bundle?) {
            if (id != session) return
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
            state.update { it.copy(transcript = text, isFinal = text.isNotEmpty(), resultSequence = it.resultSequence + 1) }
            finishSession(id, if (text.isEmpty()) "No speech was recognized. Try again." else "Transcript ready. You can read it aloud.")
        }
        override fun onPartialResults(partialResults: Bundle?) {
            if (id != session) return
            val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim()
            if (!text.isNullOrEmpty()) state.update { it.copy(transcript = text, isFinal = false) }
        }
        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    private fun finishSession(id: Int, message: String) {
        if (id != session) return
        // Invalidate any late callback before releasing the engine.
        session++
        recognizer?.destroy()
        recognizer = null
        state.update { it.copy(phase = RecognitionPhase.IDLE, message = message) }
    }

    fun cancelListening() {
        if (state.value.phase == RecognitionPhase.IDLE && recognizer == null) return
        session++
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        state.update { it.copy(phase = RecognitionPhase.IDLE, isFinal = false, message = "Listening stopped.") }
    }

    fun permissionDenied() {
        state.update { it.copy(message = "Microphone access was not granted. You can try again or open app settings.") }
    }

    fun permissionGranted() {
        state.update { it.copy(message = "Microphone access granted. Tap Start listening to begin.") }
    }

    fun speakTranscript() {
        val current = state.value
        if (!current.isFinal) return
        speakText(current.transcript)
    }

    fun speakText(text: String) {
        val current = state.value
        if (!current.ttsReady || text.isBlank() || current.phase != RecognitionPhase.IDLE) return
        stopSpeaking()
        val id = UUID.randomUUID().toString()
        utteranceId = id
        state.update { it.copy(speaking = true) }
        val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        if (result != TextToSpeech.SUCCESS) {
            utteranceId = null
            state.update { it.copy(speaking = false, message = "Could not speak the text.") }
        }
    }

    fun stopSpeaking() {
        utteranceId = null
        tts?.stop()
        state.update { it.copy(speaking = false) }
    }

    fun clearTranscript() {
        if (state.value.phase != RecognitionPhase.IDLE) return
        stopSpeaking()
        state.update { it.copy(transcript = "", isFinal = false, message = "Transcript cleared.") }
    }

    fun stopForBackground() {
        cancelListening()
        stopSpeaking()
    }

    override fun onCleared() {
        cleared = true
        stopForBackground()
        tts?.shutdown()
        tts = null
        super.onCleared()
    }
}

private fun recognitionError(error: Int): String = when (error) {
    SpeechRecognizer.ERROR_AUDIO -> "Microphone audio error. Please try again."
    SpeechRecognizer.ERROR_CLIENT -> "Speech recognition stopped. Please try again."
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone access is required. Check app settings."
    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Speech service network error. Check your connection and try again."
    SpeechRecognizer.ERROR_NO_MATCH -> "No speech was recognized. Try again."
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service is busy. Please try again."
    SpeechRecognizer.ERROR_SERVER -> "Speech service error. Please try again."
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech was heard. Try again."
    else -> "Speech recognition failed (code $error). Please try again."
}
