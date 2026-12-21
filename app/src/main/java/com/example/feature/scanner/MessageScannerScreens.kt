package com.example.feature.scanner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.AssessmentCategoryBanner
import com.example.core.design.KavachCard
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachListRow
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.OfflineStatusBanner
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalKavachStrings
import com.example.core.security.PrivacyRedactor
import com.example.core.util.SafeIntentLauncher
import com.example.core.voice.rememberKavachTts
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.DetectedIndicator
import com.example.domain.model.IndicatorSeverity
import com.example.domain.model.MessageAssessment

private val SampleMessages = listOf(
    "Fake KYC SMS" to "URGENT: Your bank account will be blocked today at 6 PM. Update PAN KYC immediately at http://sbi-kyc-update.xyz and share the OTP sent to your mobile.",
    "UPI Collect Trick" to "I have sent Rs 4,500 cashback refund to your account. Approve the UPI collect request and enter your UPI PIN right now to receive money.",
    "Digital Arrest Scam" to "Cyber Crime Police notice: Illegal parcel linked to your Aadhaar. You are under digital arrest. Stay on WhatsApp video call, do not tell family, and transfer Rs 50,000 for verification.",
    "Benign Reminder" to "Hi beta, please bring milk and vegetables on your way home tonight. Dinner is ready at 8 PM."
)

@Composable
fun ScannerHubScreen(
    isOnline: Boolean,
    onOpenMessageChecker: () -> Unit,
    onOpenScreenshotIntelligence: () -> Unit,
    onOpenDigitalTrustScanner: () -> Unit,
    onOpenCallShield: () -> Unit,
    onOpenEmergency: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("scanner_hub_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = s.scannerHubTitle, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = s.philosophy,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (!isOnline) {
            item { OfflineStatusBanner(message = s.offlineBanner) }
        }

        item {
            KavachCard {
                KavachListRow(
                    icon = Icons.Filled.MarkChatRead,
                    title = s.messageCheckerTitle,
                    subtitle = s.checkMessageSub,
                    onClick = onOpenMessageChecker,
                    modifier = Modifier.testTag("scan_hub_message_checker")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                KavachListRow(
                    icon = Icons.Filled.ImageSearch,
                    title = s.screenshotTitle,
                    subtitle = "Extract text on-device with ML Kit OCR and inspect warning signs",
                    iconTint = semantic.trustTeal,
                    onClick = onOpenScreenshotIntelligence,
                    modifier = Modifier.testTag("scan_hub_screenshot")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                KavachListRow(
                    icon = Icons.Filled.Link,
                    title = s.linkScannerTitle,
                    subtitle = "Inspect domains, subdomains, shorteners, and HTTPS safely",
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenDigitalTrustScanner,
                    modifier = Modifier.testTag("scan_hub_link_scanner")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                KavachListRow(
                    icon = Icons.Filled.Call,
                    title = s.callShieldTitle,
                    subtitle = "6-question calm checklist for suspicious or pressuring phone calls",
                    iconTint = semantic.warning,
                    onClick = onOpenCallShield,
                    modifier = Modifier.testTag("scan_hub_call_shield")
                )
            }
        }

        item {
            PrivacyNoticeBanner(
                text = "Local-first privacy: All checks run on your device first. Gemini AI explanations require your explicit consent every time, and raw suspicious messages are never stored in Firestore."
            )
        }

        item {
            KavachCard(
                containerColor = semantic.dangerContainer.copy(alpha = 0.65f),
                borderColor = semantic.danger.copy(alpha = 0.35f),
                onClick = onOpenEmergency,
                modifier = Modifier.testTag("scan_hub_emergency_card")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Emergency,
                        contentDescription = null,
                        tint = semantic.onDangerContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.emergencyShortcutTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = semantic.onDangerContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.emergencyShortcutSub,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessageCheckerScreen(
    messageInput: String,
    isOnline: Boolean,
    onInputChange: (String) -> Unit,
    onClear: () -> Unit,
    onAnalyze: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val clipboard = LocalClipboardManager.current

    Scaffold(
        topBar = { KavachTopBar(title = s.messageCheckerTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isOnline) {
                    OfflineStatusBanner(message = s.offlineBanner)
                }

                PrivacyNoticeBanner(
                    text = "Offline deterministic check runs immediately on your device. Raw message content is not uploaded or saved to the cloud."
                )

                OutlinedTextField(
                    value = messageInput,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .testTag("message_checker_input"),
                    label = { Text(s.messageCheckerTitle) },
                    placeholder = { Text(s.messageInputPlaceholder) },
                    supportingText = { Text("${messageInput.length} / 8000") }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KavachSecondaryButton(
                        text = s.paste,
                        icon = Icons.Filled.ContentPaste,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_paste_btn"),
                        onClick = {
                            val pasted = clipboard.getText()?.text.orEmpty()
                            if (pasted.isNotBlank()) onInputChange(pasted)
                        }
                    )
                    KavachSecondaryButton(
                        text = s.clear,
                        icon = Icons.Filled.Clear,
                        enabled = messageInput.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("message_clear_btn"),
                        onClick = onClear
                    )
                }

                KavachPrimaryButton(
                    text = s.analyseMessage,
                    icon = Icons.Filled.Shield,
                    enabled = messageInput.isNotBlank(),
                    modifier = Modifier.testTag("message_analyse_btn"),
                    onClick = onAnalyze
                )

                KavachCard {
                    Text(text = s.trySample, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Test how Kavach breaks down common scam patterns offline:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SampleMessages.forEachIndexed { idx, (label, sampleText) ->
                            AssistChip(
                                onClick = { onInputChange(sampleText) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("sample_chip_$idx")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalysisResultScreen(
    assessment: MessageAssessment?,
    aiState: AiExplainUiState,
    isOnline: Boolean,
    aiConsentDefaultOn: Boolean,
    language: AppLanguage = AppLanguage.ENGLISH,
    sourceText: String = "",
    onRequestAiExplanation: () -> Unit,
    onOpenScamDna: () -> Unit,
    onOpenEmergency: () -> Unit,
    onCheckAnother: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val context = LocalContext.current
    val tts = rememberKavachTts()
    var showAiConsentDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { KavachTopBar(title = s.analysisResultTitle, onBack = { tts.stop(); onBack() }, backContentDescription = s.back) }
    ) { innerPadding ->
        if (assessment == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                KavachEmptyState(
                    icon = Icons.Filled.Shield,
                    title = s.catNotEnoughTitle,
                    message = s.catNotEnoughDesc,
                    actionLabel = s.checkMessageAction,
                    onAction = onCheckAnother
                )
            }
            return@Scaffold
        }

        val (catTitle, catDesc) = when (assessment.category) {
            AssessmentCategory.STRONG_WARNING_SIGNS -> s.catStrongWarningTitle to s.catStrongWarningDesc
            AssessmentCategory.PAUSE_AND_VERIFY -> s.catPauseVerifyTitle to s.catPauseVerifyDesc
            AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS -> s.catNoObviousTitle to s.catNoObviousDesc
            AssessmentCategory.NOT_ENOUGH_TO_ASSESS -> s.catNotEnoughTitle to s.catNotEnoughDesc
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("analysis_result_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AssessmentCategoryBanner(
                    category = assessment.category,
                    title = catTitle,
                    subtitle = assessment.aiExplanation?.shortExplanation ?: catDesc,
                    modifier = Modifier.testTag("assessment_category_banner")
                )
            }

            // Analysis source badge
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = if (assessment.aiExplanation != null) s.localAndAiBadge else s.localAnalysisBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = "${assessment.indicators.size} indicator(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Summary + Scam DNA + TTS Listen + Privacy-Safe Share
            item {
                KavachCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Plain-Language Summary", style = MaterialTheme.typography.titleSmall)
                        TextButton(
                            onClick = {
                                if (tts.isSpeaking) {
                                    tts.stop()
                                } else {
                                    val spoken = buildString {
                                        append("$catTitle. ")
                                        append(assessment.aiExplanation?.shortExplanation ?: assessment.summary)
                                        append(" What to verify: ")
                                        assessment.verifySteps.take(2).forEach { append("$it. ") }
                                    }
                                    tts.speak(spoken, language)
                                }
                            },
                            modifier = Modifier.testTag("analysis_listen_btn")
                        ) {
                            Icon(
                                imageVector = if (tts.isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (tts.isSpeaking) "Stop reading" else "Read result aloud",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (tts.isSpeaking) "Stop" else "Listen")
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = assessment.summary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    KavachPrimaryButton(
                        text = s.viewScamDna,
                        icon = Icons.Filled.Biotech,
                        modifier = Modifier.testTag("open_scam_dna_btn"),
                        onClick = onOpenScamDna
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KavachSecondaryButton(
                        text = "Share Redacted Summary With Family",
                        icon = Icons.Filled.Share,
                        modifier = Modifier.testTag("share_redacted_summary_btn"),
                        onClick = {
                            val redactedSnippet = PrivacyRedactor.redactSensitiveInfo(sourceText.take(240))
                            val payload = buildString {
                                appendLine("Kavach Second Opinion Request")
                                appendLine("Assessment: $catTitle")
                                appendLine("Summary: ${assessment.aiExplanation?.shortExplanation ?: assessment.summary}")
                                if (assessment.indicators.isNotEmpty()) {
                                    appendLine("Warning Signs: ${assessment.indicators.joinToString { it.title }}")
                                }
                                if (redactedSnippet.isNotBlank()) {
                                    appendLine("Redacted excerpt (OTPs/cards/numbers hidden):")
                                    appendLine(redactedSnippet)
                                }
                                appendLine("Please help me double-check this before I take any action.")
                            }
                            SafeIntentLauncher.sharePlainText(
                                context,
                                "Ask Family for Second Opinion",
                                payload
                            )
                        }
                    )
                }
            }

            // Gemini AI Explainer Section (Explicit User Consent + Firebase AI Logic)
            item {
                KavachCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gemini AI Plain-Language Explainer",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (aiState) {
                        AiExplainUiState.Idle -> {
                            Text(
                                text = if (isOnline) {
                                    "Optionally request a calm, plain-language explanation powered by Gemini via Firebase AI Logic. Your consent is requested before sending text."
                                } else {
                                    "You are offline. Your on-device local assessment above is complete. Reconnect to optionally request a Gemini AI explanation."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            KavachSecondaryButton(
                                text = s.askAiExplanation,
                                icon = Icons.Filled.AutoAwesome,
                                enabled = isOnline,
                                modifier = Modifier.testTag("request_ai_explanation_btn"),
                                onClick = { showAiConsentDialog = true }
                            )
                        }
                        AiExplainUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Generating calm Gemini explanation...",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        is AiExplainUiState.Error -> {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onWarningContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            KavachSecondaryButton(
                                text = s.retry,
                                enabled = isOnline,
                                onClick = { showAiConsentDialog = true }
                            )
                        }
                        is AiExplainUiState.Success -> {
                            val ai = aiState.explanation
                            Text(
                                text = ai.shortExplanation,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = ai.confidenceDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (ai.detectedIndicators.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                ai.detectedIndicators.forEach { item ->
                                    Text(
                                        text = "• ${item.indicator}: ${item.explanation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ai.limitations,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // What to Verify
            item {
                KavachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = semantic.trustTeal
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = s.whatToVerifyLabel, style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val steps = assessment.aiExplanation?.recommendedVerificationSteps?.ifEmpty { null }
                        ?: assessment.verifySteps
                    steps.forEach { step ->
                        Text(
                            text = "• $step",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }

            // What to Avoid
            item {
                KavachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DoNotDisturbOn,
                            contentDescription = null,
                            tint = semantic.danger
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = s.whatToAvoidLabel, style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val avoid = assessment.aiExplanation?.thingsToAvoid?.ifEmpty { null }
                        ?: assessment.avoidSteps
                    avoid.forEach { step ->
                        Text(
                            text = "• $step",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }

            // Honest Non-Guarantee Disclaimer + Emergency Link
            item {
                PrivacyNoticeBanner(text = s.noGuaranteeDisclaimer)
            }

            if (assessment.category == AssessmentCategory.STRONG_WARNING_SIGNS) {
                item {
                    KavachSecondaryButton(
                        text = s.emergencyShortcutTitle,
                        icon = Icons.Filled.Emergency,
                        onClick = onOpenEmergency,
                        modifier = Modifier.testTag("result_emergency_btn")
                    )
                }
            }
        }
    }

    if (showAiConsentDialog) {
        AlertDialog(
            onDismissRequest = { showAiConsentDialog = false },
            title = { Text(s.aiConsentTitle) },
            text = {
                Text(
                    text = if (aiConsentDefaultOn) {
                        "${s.aiConsentBody}\n\n(Your Privacy Centre preference allows AI explanations, and Kavach still asks before each submission.)"
                    } else {
                        s.aiConsentBody
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAiConsentDialog = false
                        onRequestAiExplanation()
                    },
                    modifier = Modifier.testTag("ai_consent_confirm")
                ) {
                    Text(s.aiConsentAgree)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAiConsentDialog = false }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
fun ScamDnaScreen(
    assessment: MessageAssessment?,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    Scaffold(
        topBar = { KavachTopBar(title = s.scamDnaTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        val indicators = assessment?.indicators.orEmpty()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("scam_dna_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(text = s.scamDnaSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            if (indicators.isEmpty()) {
                item {
                    KavachEmptyState(
                        icon = Icons.Filled.Security,
                        title = s.catNoObviousTitle,
                        message = "No specific deterministic scam indicators matched in this check. Remember that absence of indicators does not prove legitimacy—always verify unexpected requests independently."
                    )
                }
            } else {
                items(indicators, key = { it.type.name }) { indicator ->
                    IndicatorDnaCard(indicator = indicator)
                }
            }

            item {
                PrivacyNoticeBanner(text = s.noGuaranteeDisclaimer)
            }
        }
    }
}

@Composable
fun IndicatorDnaCard(
    indicator: DetectedIndicator,
    modifier: Modifier = Modifier
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val (badgeBg, badgeFg, severityLabel) = when (indicator.severity) {
        IndicatorSeverity.HIGH -> Triple(semantic.dangerContainer, semantic.onDangerContainer, "High Priority")
        IndicatorSeverity.MEDIUM -> Triple(semantic.warningContainer, semantic.onWarningContainer, "Medium Priority")
        IndicatorSeverity.LOW -> Triple(semantic.unknownContainer, semantic.onUnknownContainer, "Low Priority")
    }

    KavachCard(
        modifier = modifier.testTag("indicator_card_${indicator.type.code}"),
        borderColor = badgeFg.copy(alpha = 0.30f)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = severityLabel,
                        tint = badgeFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = indicator.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = badgeBg,
                border = BorderStroke(1.dp, badgeFg.copy(alpha = 0.25f))
            ) {
                Text(
                    text = severityLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (!indicator.matchedExcerpt.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = s.matchedTextLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "“${indicator.matchedExcerpt}”",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${s.whySuspiciousLabel}: ${indicator.whySuspicious}",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${s.whatToVerifyLabel}: ${indicator.verifyStep}",
            style = MaterialTheme.typography.bodySmall,
            color = semantic.trustTeal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${s.whatToAvoidLabel}: ${indicator.avoidStep}",
            style = MaterialTheme.typography.bodySmall,
            color = semantic.danger
        )
    }
}
