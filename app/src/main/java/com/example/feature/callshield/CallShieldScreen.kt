package com.example.feature.callshield

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.design.AssessmentCategoryBanner
import com.example.core.design.KavachCard
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalKavachStrings
import com.example.core.util.SafeIntentLauncher
import com.example.core.voice.PanicListenState
import com.example.core.voice.PanicVoiceListener
import com.example.core.voice.rememberKavachTts
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.CallShieldQuestion
import com.example.domain.usecase.PanicPhraseDetector
import com.example.domain.usecase.PanicPhraseMatch

@Composable
fun CallShieldScreen(
    questions: List<CallShieldQuestion>,
    answers: Map<String, Boolean>,
    category: AssessmentCategory,
    onAnswer: (String, Boolean) -> Unit,
    onReset: () -> Unit,
    onOpenEmergency: () -> Unit,
    onBack: () -> Unit,
    language: AppLanguage = AppLanguage.ENGLISH,
    customPanicPhrase: String = "",
    onSaveCustomPanicPhrase: (String) -> Unit = {},
    onOpenEmergencyVoice: () -> Unit = onOpenEmergency
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val tts = rememberKavachTts()

    val latestCustomPhrase by rememberUpdatedState(customPanicPhrase)
    val latestLanguage by rememberUpdatedState(language)

    var listenState by remember { mutableStateOf<PanicListenState>(PanicListenState.Idle) }
    var lastHeardText by remember { mutableStateOf("") }
    var panicMatch by remember { mutableStateOf<PanicPhraseMatch?>(null) }
    var showPanicDialog by remember { mutableStateOf(false) }
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }

    var showCustomPhraseEditor by remember { mutableStateOf(false) }
    var customInput by remember(customPanicPhrase) { mutableStateOf(customPanicPhrase) }
    var customError by remember { mutableStateOf<String?>(null) }
    val savedCustomPhrases = remember(customPanicPhrase) {
        PanicPhraseDetector.parseCustomPhrases(customPanicPhrase)
    }

    val listenerHolder = remember { arrayOfNulls<PanicVoiceListener>(1) }
    val panicListener = remember(context) {
        PanicVoiceListener(
            context = context,
            onTranscript = { transcript, _ ->
                lastHeardText = transcript
                if (panicMatch == null) {
                    val detected = PanicPhraseDetector.detect(
                        transcript = transcript,
                        customPhrasesRaw = latestCustomPhrase
                    )
                    if (detected != null) {
                        listenerHolder[0]?.stop()
                        panicMatch = detected
                        showPanicDialog = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        tts.speak(
                            "Emergency Call Shield activated. You can hang up safely, dial 1930, or open Emergency Voice Assistant.",
                            latestLanguage
                        )
                    }
                }
            },
            onStateChanged = { newState ->
                listenState = newState
            }
        ).also { listenerHolder[0] = it }
    }

    DisposableEffect(panicListener) {
        onDispose {
            panicListener.release()
            tts.stop()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = null
            lastHeardText = ""
            panicMatch = null
            panicListener.start(latestLanguage)
        } else {
            permissionDeniedMessage =
                "Microphone permission denied. You can still use the checklist below or tap Emergency 1930."
        }
    }

    fun handleToggleListening() {
        if (listenState is PanicListenState.Listening) {
            panicListener.stop()
            return
        }
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            permissionDeniedMessage = null
            lastHeardText = ""
            panicMatch = null
            panicListener.start(latestLanguage)
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val effectiveCategory = if (panicMatch != null) AssessmentCategory.STRONG_WARNING_SIGNS else category
    val (bannerTitle, bannerSubtitle) = if (panicMatch != null) {
        "Emergency Call Shield Activated" to
            "Heard \"${panicMatch?.matchedPhrase}\". Hang up calmly right now, do not share OTPs or PINs, and use Emergency Voice or dial 1930."
    } else {
        when (category) {
            AssessmentCategory.STRONG_WARNING_SIGNS ->
                s.catStrongWarningTitle to "Hang up calmly right now. Do not share OTPs, install apps, or transfer money. Call a trusted family member or verify via official numbers."
            AssessmentCategory.PAUSE_AND_VERIFY ->
                s.catPauseVerifyTitle to "At least one high-risk warning sign was reported. End the call and independently verify using an official app or trusted family contact."
            AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS ->
                s.catNoObviousTitle to "None of these common red flags were marked 'Yes'. Still never share sensitive details with an unexpected caller."
            AssessmentCategory.NOT_ENOUGH_TO_ASSESS ->
                "Answer the Checklist Below" to "Tap Yes or No for each question based on what the caller is asking you to do."
        }
    }

    if (showPanicDialog && panicMatch != null) {
        val activeMatch = panicMatch!!
        PanicActivatedDialog(
            match = activeMatch,
            onOpenEmergencyVoice = {
                panicListener.stop()
                tts.stop()
                showPanicDialog = false
                onOpenEmergencyVoice()
            },
            onDial1930 = {
                panicListener.stop()
                tts.stop()
                showPanicDialog = false
                SafeIntentLauncher.openDialer(context, "1930")
            },
            onDismiss = {
                showPanicDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            KavachTopBar(
                title = s.callShieldTitle,
                onBack = {
                    panicListener.stop()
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
                .testTag("call_shield_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest capability limitation notice
            item {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = s.callShieldLimitation,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Foreground-only Voice Panic Phrase Shield
            item {
                CallShieldPanicCard(
                    listenState = listenState,
                    panicMatch = panicMatch,
                    lastHeardText = lastHeardText,
                    permissionDeniedMessage = permissionDeniedMessage,
                    customPhrasesSaved = savedCustomPhrases,
                    showCustomPhraseEditor = showCustomPhraseEditor,
                    customInput = customInput,
                    customError = customError,
                    onToggleListening = ::handleToggleListening,
                    onToggleEditor = { showCustomPhraseEditor = !showCustomPhraseEditor },
                    onCustomInputChange = {
                        customInput = it
                        customError = null
                    },
                    onSaveCustomPhrase = {
                        val validation = PanicPhraseDetector.validateCustomInput(customInput)
                        if (validation != null) {
                            customError = validation
                        } else {
                            val cleaned = PanicPhraseDetector.parseCustomPhrases(customInput).joinToString(", ")
                            onSaveCustomPanicPhrase(cleaned)
                            customInput = cleaned
                            customError = null
                            showCustomPhraseEditor = false
                        }
                    },
                    onClearCustomPhrase = {
                        customInput = ""
                        customError = null
                        onSaveCustomPanicPhrase("")
                    },
                    onDismissPanicState = {
                        panicMatch = null
                        showPanicDialog = false
                    }
                )
            }

            item {
                AssessmentCategoryBanner(
                    category = effectiveCategory,
                    title = bannerTitle,
                    subtitle = bannerSubtitle,
                    modifier = Modifier.testTag("call_shield_result_banner")
                )
            }

            itemsIndexed(questions, key = { _, q -> q.id }) { index, question ->
                val current = answers[question.id]
                KavachCard(
                    borderColor = when (current) {
                        true -> semantic.danger.copy(alpha = 0.45f)
                        false -> semantic.trustTeal.copy(alpha = 0.35f)
                        null -> semantic.border
                    }
                ) {
                    Text(
                        text = "${index + 1}. ${question.question}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = question.whyItMatters,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAnswer(question.id, true) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("call_q_${question.id}_yes"),
                            colors = if (current == true) {
                                ButtonDefaults.buttonColors(
                                    containerColor = semantic.danger,
                                    contentColor = MaterialTheme.colorScheme.onError
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Text(s.callShieldYes)
                        }
                        OutlinedButton(
                            onClick = { onAnswer(question.id, false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("call_q_${question.id}_no"),
                            colors = if (current == false) {
                                ButtonDefaults.buttonColors(
                                    containerColor = semantic.trustTeal,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                )
                            } else {
                                ButtonDefaults.outlinedButtonColors()
                            }
                        ) {
                            Text(s.callShieldNo)
                        }
                    }
                }
            }

            item {
                KavachCard {
                    Text(text = "Calm Call Safety Reminders", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• It is always okay to hang up politely and verify later.\n• Never stay on a secret video call with anyone claiming to be police or court staff.\n• Speak to a family member before making any urgent payment.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KavachSecondaryButton(
                        text = s.callShieldReset,
                        icon = Icons.Filled.Refresh,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("call_shield_reset_btn"),
                        onClick = {
                            panicListener.stop()
                            tts.stop()
                            panicMatch = null
                            showPanicDialog = false
                            lastHeardText = ""
                            onReset()
                        }
                    )
                    KavachPrimaryButton(
                        text = "Emergency 1930",
                        icon = Icons.Filled.Emergency,
                        containerColor = semantic.danger,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("call_shield_emergency_btn"),
                        onClick = {
                            panicListener.stop()
                            tts.stop()
                            onOpenEmergency()
                        }
                    )
                }
            }
        }
    }
}

