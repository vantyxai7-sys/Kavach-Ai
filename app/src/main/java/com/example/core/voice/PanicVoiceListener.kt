package com.example.core.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.runtime.Stable
import com.example.core.i18n.AppLanguage

sealed interface PanicListenState {
    data object Idle : PanicListenState
    data object Listening : PanicListenState
    data class Error(val message: String) : PanicListenState
    data object Unavailable : PanicListenState
}

/**
 * Foreground-only continuous SpeechRecognizer controller for voice-activated panic phrase detection.
 * Runs ONLY while the user keeps Call Shield open and explicitly taps Start. Stops automatically
 * on phrase match, Stop tap, or screen disposal. Never records, saves, or uploads audio files.
 */
@Stable
class PanicVoiceListener(
    context: Context,
    private val onTranscript: (transcript: String, isFinal: Boolean) -> Unit,
    private val onStateChanged: (PanicListenState) -> Unit
) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var isActiveSession = false
    private var currentLanguage: AppLanguage = AppLanguage.ENGLISH
    private var restartRunnable: Runnable? = null

    val isAvailable: Boolean = SpeechRecognizer.isRecognitionAvailable(appContext)

    fun start(language: AppLanguage) {
        if (!isAvailable) {
            onStateChanged(PanicListenState.Unavailable)
            return
        }
        currentLanguage = language
        isActiveSession = true
        ensureRecognizer()
        beginListeningOnce()
    }

    fun stop() {
        isActiveSession = false
        cancelPendingRestart()
        mainHandler.post {
            runCatching { recognizer?.stopListening() }
            runCatching { recognizer?.cancel() }
            onStateChanged(PanicListenState.Idle)
        }
    }

    fun release() {
        isActiveSession = false
        cancelPendingRestart()
        mainHandler.post {
            runCatching { recognizer?.destroy() }
            recognizer = null
        }
    }

    private fun ensureRecognizer() {
        if (recognizer != null) return
        recognizer = SpeechRecognizer.createSpeechRecognizer(appContext).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    if (isActiveSession) {
                        onStateChanged(PanicListenState.Listening)
                    }
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}

                override fun onPartialResults(partialResults: Bundle?) {
                    if (!isActiveSession) return
                    val spoken = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (spoken.isNotBlank()) {
                        onTranscript(spoken, false)
                    }
                }

                override fun onResults(results: Bundle?) {
                    if (!isActiveSession) return
                    val spoken = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        ?.trim()
                        .orEmpty()
                    if (spoken.isNotBlank()) {
                        onTranscript(spoken, true)
                    }
                    // If still active (no panic phrase matched yet), continue foreground listening
                    if (isActiveSession) {
                        scheduleRestart(delayMs = 250L)
                    }
                }

                override fun onError(error: Int) {
                    if (!isActiveSession) return
                    when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH,
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> {
                            scheduleRestart(delayMs = 300L)
                        }
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                            scheduleRestart(delayMs = 700L)
                        }
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                            isActiveSession = false
                            onStateChanged(
                                PanicListenState.Error(
                                    "Microphone permission is required for voice panic phrase detection."
                                )
                            )
                        }
                        SpeechRecognizer.ERROR_NETWORK,
                        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> {
                            isActiveSession = false
                            onStateChanged(
                                PanicListenState.Error(
                                    "Speech service needs connectivity or an offline voice pack on this device."
                                )
                            )
                        }
                        else -> {
                            isActiveSession = false
                            onStateChanged(
                                PanicListenState.Error(
                                    "Voice listening paused. Tap Start Listening to try again."
                                )
                            )
                        }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
    }

    private fun beginListeningOnce() {
        val sr = recognizer ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocaleTagFor(currentLanguage))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        }
        mainHandler.post {
            if (!isActiveSession) return@post
            onStateChanged(PanicListenState.Listening)
            runCatching { sr.startListening(intent) }
                .onFailure {
                    isActiveSession = false
                    onStateChanged(
                        PanicListenState.Error(
                            "Could not start microphone listener. You can still use the checklist or Emergency 1930."
                        )
                    )
                }
        }
    }

    private fun scheduleRestart(delayMs: Long) {
        cancelPendingRestart()
        val task = Runnable {
            if (isActiveSession) {
                beginListeningOnce()
            }
        }
        restartRunnable = task
        mainHandler.postDelayed(task, delayMs)
    }

    private fun cancelPendingRestart() {
        restartRunnable?.let { mainHandler.removeCallbacks(it) }
        restartRunnable = null
    }
}
