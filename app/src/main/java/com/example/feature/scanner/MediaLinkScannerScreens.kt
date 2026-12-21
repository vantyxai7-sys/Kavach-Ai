package com.example.feature.scanner

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.design.AssessmentCategoryBanner
import com.example.core.design.KavachCard
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.LinkInspectionResult

@Composable
fun ScreenshotIntelligenceScreen(
    selectedUri: Uri?,
    isRunningOcr: Boolean,
    ocrError: String?,
    onSelectUri: (Uri?) -> Unit,
    onRunOcr: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    // Play-Policy compliant Android Photo Picker (requires zero storage permissions)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectUri(uri)
    }

    Scaffold(
        topBar = { KavachTopBar(title = s.screenshotTitle, onBack = onBack, backContentDescription = s.back) }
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
                PrivacyNoticeBanner(text = s.screenshotPrivacyNote)

                if (selectedUri == null) {
                    KavachEmptyState(
                        icon = Icons.Filled.ImageSearch,
                        title = s.screenshotTitle,
                        message = "Pick a screenshot of a suspicious SMS, WhatsApp chat, or payment screen. Text will be read locally on your phone.",
                        actionLabel = s.pickScreenshot,
                        onAction = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("screenshot_picker_empty")
                    )
                } else {
                    KavachCard {
                        Text(text = "Selected Screenshot", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(10.dp))
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Selected screenshot preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(MaterialTheme.shapes.small)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            KavachSecondaryButton(
                                text = s.replaceScreenshot,
                                icon = Icons.Filled.PhotoLibrary,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("screenshot_replace_btn"),
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                            KavachSecondaryButton(
                                text = s.removeScreenshot,
                                icon = Icons.Filled.Delete,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("screenshot_remove_btn"),
                                onClick = { onSelectUri(null) }
                            )
                        }
                    }

                    if (!ocrError.isNullOrBlank()) {
                        Surface(
                            color = semantic.warningContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = ocrError,
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onWarningContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    if (isRunningOcr) {
                        KavachCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = "Reading text on-device with ML Kit OCR...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    KavachPrimaryButton(
                        text = if (isRunningOcr) s.loading else s.runOcr,
                        icon = Icons.Filled.DocumentScanner,
                        enabled = !isRunningOcr,
                        modifier = Modifier.testTag("screenshot_run_ocr_btn"),
                        onClick = onRunOcr
                    )
                }
            }
        }
    }
}

@Composable
fun ScreenshotOcrReviewScreen(
    extractedText: String,
    onTextChange: (String) -> Unit,
    onAnalyseExtracted: () -> Unit,
    onScanAgain: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current

    Scaffold(
        topBar = { KavachTopBar(title = s.ocrReviewTitle, onBack = onBack, backContentDescription = s.back) }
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
                PrivacyNoticeBanner(
                    text = "Review or edit any sensitive personal details (like your own phone number or account number) before running the scam analysis."
                )

                OutlinedTextField(
                    value = extractedText,
                    onValueChange = onTextChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .testTag("ocr_review_input"),
                    label = { Text(s.ocrReviewTitle) },
                    supportingText = { Text("${extractedText.length} characters extracted on-device") }
                )

                KavachPrimaryButton(
                    text = s.analyseExtractedText,
                    icon = Icons.Filled.Shield,
                    enabled = extractedText.isNotBlank(),
                    modifier = Modifier.testTag("ocr_analyse_btn"),
                    onClick = onAnalyseExtracted
                )

                KavachSecondaryButton(
                    text = "Pick Another Screenshot",
                    icon = Icons.Filled.PhotoLibrary,
                    modifier = Modifier.testTag("ocr_scan_again_btn"),
                    onClick = onScanAgain
                )
            }
        }
    }
}

@Composable
fun DigitalTrustScannerScreen(
    urlInput: String,
    onUrlChange: (String) -> Unit,
    onInspect: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val clipboard = LocalClipboardManager.current

    Scaffold(
        topBar = { KavachTopBar(title = s.linkScannerTitle, onBack = onBack, backContentDescription = s.back) }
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
                PrivacyNoticeBanner(
                    text = "Safe inspection: Kavach inspects link structure locally without ever opening or loading the webpage."
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = onUrlChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("link_scanner_input"),
                    label = { Text(s.linkInputLabel) },
                    placeholder = { Text("https://example-link.com/verify") },
                    singleLine = false,
                    maxLines = 4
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
                            .testTag("link_paste_btn"),
                        onClick = {
                            val pasted = clipboard.getText()?.text.orEmpty()
                            if (pasted.isNotBlank()) onUrlChange(pasted)
                        }
                    )
                    KavachSecondaryButton(
                        text = s.clear,
                        icon = Icons.Filled.Clear,
                        enabled = urlInput.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("link_clear_btn"),
                        onClick = { onUrlChange("") }
                    )
                }

                KavachPrimaryButton(
                    text = s.scanLink,
                    icon = Icons.Filled.Link,
                    enabled = urlInput.isNotBlank(),
                    modifier = Modifier.testTag("link_inspect_btn"),
                    onClick = onInspect
                )

                KavachCard {
                    Text(text = "What Kavach Checks Offline", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Main registrable domain vs misleading subdomains\n• Shortened URL services hiding the destination\n• Raw IP address links & insecure HTTP\n• Lookalike bank/UPI/government brand keywords\n• Suspicious top-level domains & @ redirection characters",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s.linkNoLiveReputationNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = LocalKavachColors.current.warning
                    )
                }
            }
        }
    }
}

@Composable
fun LinkAnalysisResultScreen(
    result: LinkInspectionResult?,
    onInspectAnother: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    Scaffold(
        topBar = { KavachTopBar(title = s.linkResultTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        if (result == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                KavachEmptyState(
                    icon = Icons.Filled.Link,
                    title = s.catNotEnoughTitle,
                    message = s.catNotEnoughDesc,
                    actionLabel = s.scanLink,
                    onAction = onInspectAnother
                )
            }
            return@Scaffold
        }

        val (catTitle, catDesc) = when (result.category) {
            AssessmentCategory.STRONG_WARNING_SIGNS -> s.catStrongWarningTitle to s.catStrongWarningDesc
            AssessmentCategory.PAUSE_AND_VERIFY -> s.catPauseVerifyTitle to s.catPauseVerifyDesc
            AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS -> s.catNoObviousTitle to s.catNoObviousDesc
            AssessmentCategory.NOT_ENOUGH_TO_ASSESS -> s.catNotEnoughTitle to s.catNotEnoughDesc
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("link_result_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AssessmentCategoryBanner(
                    category = result.category,
                    title = catTitle,
                    subtitle = catDesc
                )
            }

            item {
                KavachCard {
                    Text(text = "URL Structure Breakdown", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (result.usesHttps) Icons.Filled.Lock else Icons.Filled.LockOpen,
                            contentDescription = if (result.usesHttps) "HTTPS" else "Not HTTPS",
                            tint = if (result.usesHttps) semantic.trustTeal else semantic.danger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (result.usesHttps) "Protocol: HTTPS" else "Protocol: ${result.scheme.uppercase()} (Not encrypted)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Main Domain: ${result.registrableDomain.ifBlank { "Unavailable" }}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Full Host: ${result.host.ifBlank { "Unavailable" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (result.subdomains.isNotEmpty()) {
                        Text(
                            text = "Subdomains: ${result.subdomains.joinToString(".")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (result.indicators.isNotEmpty()) {
                item {
                    Text(text = "Detected Structural Indicators", style = MaterialTheme.typography.titleMedium)
                }
                items(result.indicators, key = { it.type.name }) { indicator ->
                    IndicatorDnaCard(indicator = indicator)
                }
            }

            item {
                KavachCard {
                    Text(text = s.whatToVerifyLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    result.verifySteps.forEach { step ->
                        Text(text = "• $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = s.whatToAvoidLabel, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    result.avoidSteps.forEach { step ->
                        Text(text = "• $step", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }

            item {
                PrivacyNoticeBanner(text = result.liveReputationNotice)
            }

            item {
                KavachSecondaryButton(
                    text = "Inspect Another Link",
                    onClick = onInspectAnother,
                    modifier = Modifier.testTag("link_inspect_another_btn")
                )
            }
        }
    }
}
