package com.example.core.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.core.i18n.AppLanguage
import java.util.Locale
import java.util.UUID

/**
 * Lifecycle-safe on-device Text-to-Speech helper supporting English (India), Hindi, and Marathi.
 */
@Stable
class KavachTtsController(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready by mutableStateOf(false)

    var isSpeaking by mutableStateOf(false)
        private set

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    tts?.setSpeechRate(0.92f) // Slightly slower, calmer cadence for clarity & seniors
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isSpeaking = true
                        }

                        override fun onDone(utteranceId: String?) {
                            isSpeaking = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isSpeaking = false
                        }
                    })
                }
            }
        } catch (_: Exception) {
            ready = false
        }
    }

    fun speak(text: String, language: AppLanguage) {
        val engine = tts ?: return
        if (!ready || text.isBlank()) return
        val locale = when (language) {
            AppLanguage.ENGLISH -> Locale("en", "IN")
            AppLanguage.HINDI -> Locale("hi", "IN")
            AppLanguage.MARATHI -> Locale("mr", "IN")
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale("en", "IN"))
        }
        val cleanText = text.replace("•", ". ").replace("→", " then ").take(3_500)
        isSpeaking = true
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Safe ignore
        }
        isSpeaking = false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
            // Safe ignore
        }
        tts = null
        ready = false
        isSpeaking = false
    }
}

@Composable
fun rememberKavachTts(): KavachTtsController {
    val context = LocalContext.current
    val controller = remember(context) { KavachTtsController(context) }
    DisposableEffect(controller) {
        onDispose { controller.release() }
    }
    return controller
}

fun speechLocaleTagFor(language: AppLanguage): String = when (language) {
    AppLanguage.ENGLISH -> "en-IN"
    AppLanguage.HINDI -> "hi-IN"
    AppLanguage.MARATHI -> "mr-IN"
}
