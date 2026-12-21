package com.example.feature.privacy

import com.example.core.util.SafeIntentLauncher
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachListRow
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings

@Composable
fun PrivacyCentreScreen(
    isAuthenticated: Boolean,
    consentSaveScanMetadata: Boolean,
    consentCloudAiAnalysis: Boolean,
    onUpdateConsents: (saveMetadata: Boolean, allowCloudAi: Boolean) -> Unit,
    onOpenDataExport: () -> Unit,
    onOpenDeleteAccount: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    Scaffold(
        topBar = { KavachTopBar(title = s.privacyCentreTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("privacy_centre_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PrivacyNoticeBanner(
                    text = "Kavach is built on privacy-by-default: raw SMS/WhatsApp text and screenshots are analysed locally on your device and never uploaded or stored in Firestore by default."
                )
            }

            item {
                KavachCard {
                    Text(text = "What Kavach Stores & Why", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Account Profile: Name, email, language, and theme to sync your preferences.\n" +
                            "• Scan Metadata (Optional): Risk category, indicator codes, and timestamp only—never raw message text or screenshot images.\n" +
                            "• Family Circle: Strictly consent-based memberships and manually shared alerts.\n" +
                            "• Gemini AI Explanations: Only triggered when you explicitly tap 'Explain With Gemini AI' and confirm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                KavachCard {
                    Text(text = "Your Consent Controls", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Save Privacy-Safe Check History", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Store risk category & indicator codes (no raw text) in your Activity History", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = consentSaveScanMetadata,
                            onCheckedChange = { onUpdateConsents(it, consentCloudAiAnalysis) },
                            modifier = Modifier.testTag("consent_save_metadata_switch")
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Allow Optional Gemini AI Explanations", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Kavach will still show an explicit consent confirmation before sending any text to Gemini", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = consentCloudAiAnalysis,
                            onCheckedChange = { onUpdateConsents(consentSaveScanMetadata, it) },
                            modifier = Modifier.testTag("consent_cloud_ai_switch")
                        )
                    }
                }
            }

            item {
                KavachCard {
                    KavachListRow(
                        icon = Icons.Filled.Download,
                        title = s.dataExportTitle,
                        subtitle = if (isAuthenticated) "Generate a JSON copy of your cloud account data" else "Requires signing in with Google",
                        onClick = onOpenDataExport,
                        modifier = Modifier.testTag("privacy_data_export_row")
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                    KavachListRow(
                        icon = Icons.Filled.DeleteForever,
                        title = s.deleteAccountTitle,
                        subtitle = "Permanently delete your Kavach account and cloud data",
                        iconTint = semantic.danger,
                        onClick = onOpenDeleteAccount,
                        modifier = Modifier.testTag("privacy_delete_account_row")
                    )
                }
            }
        }
    }
}

@Composable
fun DataExportScreen(
    isAuthenticated: Boolean,
    isBusy: Boolean,
    exportedJson: String?,
    onGenerateExport: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val context = LocalContext.current

    Scaffold(
        topBar = { KavachTopBar(title = s.dataExportTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("data_export_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrivacyNoticeBanner(
                text = "Generate a portable JSON export of your profile, check metadata history, trusted contacts, learning progress, and family memberships stored in Firestore."
            )

            KavachPrimaryButton(
                text = if (isBusy) s.loading else "Generate Real JSON Export",
                icon = Icons.Filled.Download,
                enabled = isAuthenticated && !isBusy,
                modifier = Modifier.testTag("generate_export_btn"),
                onClick = onGenerateExport
            )

            if (!isAuthenticated) {
                Text(
                    text = "Sign in with Google first to export cloud-stored account records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!exportedJson.isNullOrBlank()) {
                KavachSecondaryButton(
                    text = "Share / Save Exported JSON",
                    icon = Icons.Filled.Share,
                    modifier = Modifier.testTag("share_export_btn"),
                    onClick = {
                        SafeIntentLauncher.sharePlainText(
                            context = context,
                            title = "Kavach Account Data Export",
                            text = exportedJson,
                            mimeType = "application/json"
                        )
                    }
                )
                KavachCard {
                    Text("Export Preview", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = exportedJson.take(4000),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun DeleteAccountScreen(
    isAuthenticated: Boolean,
    isBusy: Boolean,
    errorMessage: String?,
    onConfirmDelete: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    var understoodChecked by remember { mutableStateOf(false) }
    var confirmationText by remember { mutableStateOf("") }

    Scaffold(
        topBar = { KavachTopBar(title = s.deleteAccountTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("delete_account_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = semantic.dangerContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Permanent Account Deletion",
                        style = MaterialTheme.typography.titleMedium,
                        color = semantic.onDangerContainer,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This action removes your Kavach profile, saved check metadata, trusted contacts, learning progress, single-member family circles, local preferences, and Firebase Authentication account. This cannot be undone.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            KavachCard {
                Text(
                    text = "Honest Cloud Architecture Note",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Client-side deletion removes all user-owned documents and your Firebase Auth account (recent Google Sign-In may be required by Firebase security). If you are the admin of a multi-member Family Circle, transfer or remove members first—or deploy a server-side Cloud Function for automated cascade cleanup before public Play Store launch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(color = semantic.warningContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                    Text(errorMessage, color = semantic.onWarningContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                }
            }

            if (isAuthenticated) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = understoodChecked,
                        onCheckedChange = { understoodChecked = it },
                        modifier = Modifier.testTag("delete_account_checkbox")
                    )
                    Text(
                        text = "I understand my Kavach data and account will be permanently deleted.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                OutlinedTextField(
                    value = confirmationText,
                    onValueChange = { confirmationText = it },
                    label = { Text("Type DELETE to confirm") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_confirm_input")
                )

                KavachPrimaryButton(
                    text = if (isBusy) s.loading else "Permanently Delete My Account",
                    icon = Icons.Filled.DeleteForever,
                    containerColor = semantic.danger,
                    enabled = understoodChecked && confirmationText.trim().equals("DELETE", ignoreCase = true) && !isBusy,
                    modifier = Modifier.testTag("delete_account_submit_btn"),
                    onClick = onConfirmDelete
                )
            } else {
                Text(
                    text = "You are currently in offline Guest Mode. No cloud account exists to delete.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
