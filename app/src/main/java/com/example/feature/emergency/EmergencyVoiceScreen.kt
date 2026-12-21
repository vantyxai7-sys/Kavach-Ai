package com.example.feature.emergency

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.design.KavachCard
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalKavachStrings
import com.example.core.util.SafeIntentLauncher
import com.example.core.voice.rememberKavachTts
import com.example.core.voice.speechLocaleTagFor
import com.example.data.firebase.EmergencyAiGuidance
import com.example.data.firebase.ScamAiExplainer
import com.example.domain.usecase.FraudIncidentReport
import com.example.domain.usecase.IncidentReportBuilder
import kotlinx.coroutines.launch

@Composable
fun EmergencyVoiceScreen(
    language: AppLanguage,
    isOnline: Boolean,
    consentCloudAi: Boolean,
    aiExplainer: ScamAiExplainer,
    onEnableCloudAiConsent: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tts = rememberKavachTts()

    var incidentText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    var report by remember { mutableStateOf<FraudIncidentReport?>(null) }
    var aiGuidance by remember { mutableStateOf<EmergencyAiGuidance?>(null) }
    var aiLoading by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var showDialConfirmation by remember { mutableStateOf(false) }

    val recognizerAvailable = remember(context) {
        SpeechRecognizer.isRecognitionAvailable(context)
    }

    val speechRecognizer = remember(context, recognizerAvailable) {
        if (recognizerAvailable) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                voiceStatus = "Listening calmly… speak what happened."
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                isListening = false
                voiceStatus = "Processing your voice…"
            }

            override fun onError(error: Int) {
                isListening = false
                voiceStatus = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Could not hear clearly. Please try again or type below."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the microphone whenever ready or type below."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is off. You can type your incident below."
                    else -> "Voice input stopped. You can retry or type directly below."
                }
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (spoken.isNotBlank()) {
                    incidentText = if (incidentText.isBlank()) spoken else "$incidentText $spoken"
                    report = IncidentReportBuilder.build(incidentText)
                    voiceStatus = "Captured! Your offline action plan and 1930 script are ready below."
                } else {
                    voiceStatus = "No words captured. You can type directly below."
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    voiceStatus = "Heard: \"$partial\""
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startListeningInternal() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            voiceStatus = "Voice recognition is unavailable on this device. Please type what happened below."
            return
        }
        tts.stop()
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocaleTagFor(language))
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching {
            recognizer.startListening(intent)
        }.onFailure {
            isListening = false
            voiceStatus = "Could not start microphone. Please type what happened below."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startListeningInternal()
        } else {
            voiceStatus = "Microphone access was declined. You can still type your incident below to get your 1930 script."
        }
    }

    val onMicTap: () -> Unit = {
        if (isListening) {
            runCatching { speechRecognizer?.stopListening() }
            isListening = false
            voiceStatus = "Stopped listening."
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                startListeningInternal()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    Scaffold(
        topBar = {
            KavachTopBar(
                title = "Emergency Voice Assistant",
                onBack = {
                    tts.stop()
                    onBack()
                },
                backContentDescription = s.back
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("emergency_voice_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = semantic.dangerContainer,
                    border = BorderStroke(1.dp, semantic.danger.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Stay Calm — Speak or Type What Happened",
                            style = MaterialTheme.typography.titleMedium,
                            color = semantic.onDangerContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kavach prepares an instant offline first-minute action plan, an evidence checklist, and a ready-to-read script for calling India's 1930 helpline. Audio is processed only when you tap the microphone.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        KavachPrimaryButton(
                            text = if (isListening) "Stop Listening" else "Speak Incident (Voice)",
                            icon = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                            containerColor = if (isListening) MaterialTheme.colorScheme.secondary else semantic.danger,
                            modifier = Modifier.testTag("emergency_voice_mic_btn"),
                            onClick = onMicTap
                        )
                        if (!recognizerAvailable) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.MicOff,
                                    contentDescription = null,
                                    tint = semantic.onDangerContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Speech service unavailable here — please type below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.onDangerContainer
                                )
                            }
                        }
                        if (!voiceStatus.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = voiceStatus.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = semantic.onDangerContainer
                            )
                        }
                    }
                }
            }

            // Quick panic-free scenario chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Or tap a quick scenario:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val quickScenarios = listOf(
                            "UPI Debit Fraud" to "Someone sent a UPI link and ₹5,000 was debited from my account.",
                            "Shared OTP" to "A caller pretending to be bank staff tricked me into sharing my OTP.",
                            "Digital Arrest" to "A WhatsApp video caller claiming to be cyber police threatened digital arrest.",
                            "APK / AnyDesk" to "I installed an APK / AnyDesk app from a message about electricity bill."
                        )
                        quickScenarios.forEach { (chipLabel, sampleText) ->
                            AssistChip(
                                onClick = {
                                    incidentText = sampleText
                                    report = IncidentReportBuilder.build(sampleText)
                                    aiGuidance = null
                                    aiError = null
                                },
                                label = { Text(chipLabel) },
                                modifier = Modifier.testTag("emergency_chip_${chipLabel.lowercase().replace(" ", "_").replace("/", "")}")
                            )
                        }
                    }
                }
            }

            item {
                KavachCard {
                    OutlinedTextField(
                        value = incidentText,
                        onValueChange = { incidentText = it },
                        label = { Text("Describe what happened (optional details: amount, UPI ID, caller number)") },
                        placeholder = { Text("Example: ₹8,500 was debited after I scanned a QR code sent on WhatsApp…") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emergency_voice_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    KavachPrimaryButton(
                        text = "Build Action Card & 1930 Script",
                        icon = Icons.Filled.Checklist,
                        enabled = incidentText.trim().length >= 5,
                        modifier = Modifier.testTag("emergency_build_report_btn"),
                        onClick = {
                            report = IncidentReportBuilder.build(incidentText)
                            aiError = null
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KavachSecondaryButton(
                        text = "Call 1930 Directly",
                        icon = Icons.Filled.Call,
                        modifier = Modifier.testTag("emergency_voice_dial_1930_btn"),
                        onClick = { showDialConfirmation = true }
                    )
                }
            }

            val currentReport = report
            if (currentReport != null) {
                item {
                    KavachCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = currentReport.suspectedType,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            TextButton(
                                onClick = {
                                    if (tts.isSpeaking) {
                                        tts.stop()
                                    } else {
                                        val speakPayload = buildString {
                                            append("Suspected category: ${currentReport.suspectedType}. ")
                                            append("Immediate steps. ")
                                            currentReport.immediateSteps.forEachIndexed { idx, step ->
                                                append("Step ${idx + 1}: $step ")
                                            }
                                            append("When you call 1930, say: ${currentReport.callScriptFor1930}")
                                        }
                                        tts.speak(speakPayload, language)
                                    }
                                },
                                modifier = Modifier.testTag("emergency_voice_listen_btn")
                            ) {
                                Icon(
                                    imageVector = if (tts.isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = if (tts.isSpeaking) "Stop reading" else "Read steps aloud",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (tts.isSpeaking) "Stop" else "Listen")
                            }
                        }

                        if (currentReport.detectedAmounts.isNotEmpty() ||
                            currentReport.detectedPhones.isNotEmpty() ||
                            currentReport.detectedUpiHandles.isNotEmpty()
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = semantic.warningContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (currentReport.detectedAmounts.isNotEmpty()) {
                                        Text("Amounts noted: ${currentReport.detectedAmounts.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (currentReport.detectedPhones.isNotEmpty()) {
                                        Text("Numbers noted: ${currentReport.detectedPhones.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (currentReport.detectedUpiHandles.isNotEmpty()) {
                                        Text("UPI IDs noted: ${currentReport.detectedUpiHandles.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("First-Minute Steps", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        currentReport.immediateSteps.forEachIndexed { idx, step ->
                            Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Ready-to-Read 1930 Call Script", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "\"${currentReport.callScriptFor1930}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Evidence Checklist", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        currentReport.evidenceChecklist.forEach { itemText ->
                            Text("☐ $itemText", style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            KavachSecondaryButton(
                                text = "Copy Script",
                                icon = Icons.Filled.ContentCopy,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("emergency_copy_script_btn"),
                                onClick = {
                                    SafeIntentLauncher.copyToClipboard(context, "1930 Call Script", currentReport.callScriptFor1930)
                                    Toast.makeText(context, "1930 script copied.", Toast.LENGTH_SHORT).show()
                                }
                            )
                            KavachPrimaryButton(
                                text = "Share Draft",
                                icon = Icons.Filled.Share,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("emergency_share_draft_btn"),
                                onClick = {
                                    SafeIntentLauncher.sharePlainText(
                                        context,
                                        "Kavach Cyber Fraud Incident Draft",
                                        currentReport.toShareableText()
                                    )
                                }
                            )
                        }
                    }
                }

                // Optional Gemini AI tailored guidance (consent-gated)
                item {
                    KavachCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Optional AI Tailored Action Plan", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (!consentCloudAi) {
                            Text(
                                text = "Cloud AI is off by default for privacy. Your offline action card above works with zero internet. Turn on optional Cloud AI guidance only if you want Gemini to tailor steps in your chosen language.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            KavachSecondaryButton(
                                text = "Allow Optional Cloud AI & Generate",
                                icon = Icons.Filled.AutoAwesome,
                                enabled = isOnline && !aiLoading,
                                modifier = Modifier.testTag("emergency_enable_ai_btn"),
                                onClick = {
                                    onEnableCloudAiConsent()
                                    aiLoading = true
                                    aiError = null
                                    scope.launch {
                                        val res = aiExplainer.generateEmergencyGuidance(incidentText, language)
                                        aiLoading = false
                                        res.fold(
                                            onSuccess = { aiGuidance = it },
                                            onFailure = { aiError = it.localizedMessage }
                                        )
                                    }
                                }
                            )
                        } else {
                            KavachSecondaryButton(
                                text = if (aiLoading) "Preparing guidance…" else "Generate Tailored AI Guidance",
                                icon = Icons.Filled.AutoAwesome,
                                enabled = isOnline && !aiLoading && incidentText.trim().length >= 10,
                                modifier = Modifier.testTag("emergency_generate_ai_btn"),
                                onClick = {
                                    aiLoading = true
                                    aiError = null
                                    scope.launch {
                                        val res = aiExplainer.generateEmergencyGuidance(incidentText, language)
                                        aiLoading = false
                                        res.fold(
                                            onSuccess = { aiGuidance = it },
                                            onFailure = { aiError = it.localizedMessage }
                                        )
                                    }
                                }
                            )
                        }

                        if (!isOnline) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "You are offline — your instant offline action plan & 1930 script remain ready.",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onWarningContainer
                            )
                        }

                        if (aiLoading) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Preparing calm tailored steps…", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        if (!aiError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.danger
                            )
                        }

                        val guidance = aiGuidance
                        if (guidance != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(guidance.calmSummary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            guidance.immediateActions.forEachIndexed { idx, step ->
                                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                            }
                            if (guidance.callScript.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Suggested Script: \"${guidance.callScript}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Model: ${guidance.modelUsed} • Informational guidance only",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                PrivacyNoticeBanner(text = s.emergencyDisclaimer)
            }
        }
    }

    if (showDialConfirmation) {
        AlertDialog(
            onDismissRequest = { showDialConfirmation = false },
            title = { Text(s.callConfirmTitle) },
            text = { Text(s.callConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDialConfirmation = false
                        SafeIntentLauncher.openDialer(context, "1930")
                    },
                    modifier = Modifier.testTag("voice_confirm_dial_1930_btn")
                ) {
                    Text("Open Dialer (1930)")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialConfirmation = false },
                    modifier = Modifier.testTag("voice_cancel_dial_1930_btn")
                ) {
                    Text(s.cancel)
                }
            }
        )
    }
}
