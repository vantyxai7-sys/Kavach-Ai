package com.example.feature.profile

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachListRow
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppThemeMode
import com.example.core.i18n.LocalKavachStrings
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.ScanCheckRecord
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    isAuthenticated: Boolean,
    currentLanguage: AppLanguage,
    currentTheme: AppThemeMode,
    onOpenEditProfile: () -> Unit,
    onOpenActivityHistory: () -> Unit,
    onOpenTrustedContacts: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenPrivacyCentre: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenTermsPrivacy: () -> Unit,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    var showSignOutConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = s.profileTitle, style = MaterialTheme.typography.headlineSmall)
        }

        // User identity card
        item {
            KavachCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.firstOrNull()?.uppercase() ?: "K",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (isAuthenticated) {
                                email ?: "Verified Google Account"
                            } else {
                                "Offline Guest Mode"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = if (isAuthenticated) semantic.trustTeal else semantic.unknown,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isAuthenticated) "Firebase Auth Verified" else "Local Device Only",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAuthenticated) semantic.trustTeal else semantic.unknown
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (isAuthenticated) {
                    KavachSecondaryButton(
                        text = s.editProfileTitle,
                        icon = Icons.Filled.Edit,
                        modifier = Modifier.testTag("profile_edit_btn"),
                        onClick = onOpenEditProfile
                    )
                } else {
                    KavachPrimaryButton(
                        text = s.continueWithGoogle,
                        icon = Icons.Filled.Login,
                        modifier = Modifier.testTag("profile_signin_btn"),
                        onClick = onSignIn
                    )
                }
            }
        }

        // Safety & Account group
        item {
            KavachCard {
                KavachListRow(
                    icon = Icons.Filled.History,
                    title = s.activityHistoryTitle,
                    subtitle = "Privacy-safe scan summaries (no raw messages)",
                    onClick = onOpenActivityHistory,
                    modifier = Modifier.testTag("profile_activity_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Contacts,
                    title = s.trustedContactsTitle,
                    subtitle = "People you trust for second opinions",
                    onClick = onOpenTrustedContacts,
                    modifier = Modifier.testTag("profile_trusted_contacts_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Emergency,
                    title = s.emergencyTitle,
                    subtitle = "India 1930 helpline & cybercrime.gov.in",
                    iconTint = semantic.danger,
                    onClick = onOpenEmergency,
                    modifier = Modifier.testTag("profile_emergency_row")
                )
            }
        }

        // Preferences & Privacy group
        item {
            KavachCard {
                KavachListRow(
                    icon = Icons.Filled.PrivacyTip,
                    title = s.privacyCentreTitle,
                    subtitle = "Consents, data export, and account deletion",
                    iconTint = semantic.trustTeal,
                    onClick = onOpenPrivacyCentre,
                    modifier = Modifier.testTag("profile_privacy_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Notifications,
                    title = s.notificationsTitle,
                    subtitle = "Family alerts & learning reminders",
                    onClick = onOpenNotifications,
                    modifier = Modifier.testTag("profile_notifications_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Language,
                    title = s.languageTitle,
                    subtitle = "${currentLanguage.nativeLabel} (${currentLanguage.englishLabel})",
                    onClick = onOpenLanguage,
                    modifier = Modifier.testTag("profile_language_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.DarkMode,
                    title = s.themeTitle,
                    subtitle = currentTheme.code.replaceFirstChar { it.uppercase() },
                    onClick = onOpenTheme,
                    modifier = Modifier.testTag("profile_theme_row")
                )
            }
        }

        // Help & Legal group
        item {
            KavachCard {
                KavachListRow(
                    icon = Icons.AutoMirrored.Filled.HelpOutline,
                    title = s.helpSupportTitle,
                    onClick = onOpenHelpSupport,
                    modifier = Modifier.testTag("profile_help_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Info,
                    title = s.aboutKavachTitle,
                    onClick = onOpenAbout,
                    modifier = Modifier.testTag("profile_about_row")
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                KavachListRow(
                    icon = Icons.Filled.Description,
                    title = s.termsPrivacyTitle,
                    onClick = onOpenTermsPrivacy,
                    modifier = Modifier.testTag("profile_legal_row")
                )
            }
        }

        if (isAuthenticated) {
            item {
                KavachSecondaryButton(
                    text = s.signOut,
                    icon = Icons.AutoMirrored.Filled.Logout,
                    modifier = Modifier.testTag("profile_signout_btn"),
                    onClick = { showSignOutConfirm = true }
                )
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text(s.signOut) },
            text = { Text("You can continue using offline scam checks in Guest mode or sign back in with Google anytime.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    },
                    modifier = Modifier.testTag("confirm_signout_btn")
                ) { Text(s.signOut) }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
fun EditProfileScreen(
    initialDisplayName: String,
    email: String?,
    isBusy: Boolean,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    var name by remember(initialDisplayName) { mutableStateOf(initialDisplayName) }

    Scaffold(
        topBar = { KavachTopBar(title = s.editProfileTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(80) },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_name_input")
            )
            if (!email.isNullOrBlank()) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Google Account Email (Managed by Google)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            KavachPrimaryButton(
                text = if (isBusy) s.loading else s.save,
                enabled = name.trim().isNotEmpty() && !isBusy,
                modifier = Modifier.testTag("edit_profile_save_btn"),
                onClick = { onSave(name.trim()) }
            )
        }
    }
}

@Composable
fun ActivityHistoryScreen(
    isAuthenticated: Boolean,
    records: List<ScanCheckRecord>,
    isBusy: Boolean,
    onClearHistory: () -> Unit,
    onSignInPrompt: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            KavachTopBar(
                title = s.activityHistoryTitle,
                onBack = onBack,
                backContentDescription = s.back,
                actions = {
                    if (isAuthenticated && records.isNotEmpty()) {
                        TextButton(
                            onClick = { showClearDialog = true },
                            enabled = !isBusy,
                            modifier = Modifier.testTag("clear_history_btn")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = s.clearHistory, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.clear)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("activity_history_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PrivacyNoticeBanner(
                    text = "Only privacy-safe check metadata (assessment category, indicator codes, source type, and timestamp) is saved when enabled. Raw suspicious messages and screenshots are never stored here."
                )
            }

            if (!isAuthenticated) {
                item {
                    KavachEmptyState(
                        icon = Icons.Filled.History,
                        title = s.activityHistoryTitle,
                        message = s.guestModeNotice,
                        actionLabel = s.continueWithGoogle,
                        onAction = onSignInPrompt
                    )
                }
            } else if (records.isEmpty()) {
                item {
                    KavachEmptyState(
                        icon = Icons.Filled.History,
                        title = s.noActivityTitle,
                        message = s.noActivityBody
                    )
                }
            } else {
                items(records, key = { it.checkId }) { record ->
                    val cat = AssessmentCategory.entries.firstOrNull { it.name == record.category }
                        ?: AssessmentCategory.NOT_ENOUGH_TO_ASSESS
                    val catTitle = when (cat) {
                        AssessmentCategory.STRONG_WARNING_SIGNS -> s.catStrongWarningTitle
                        AssessmentCategory.PAUSE_AND_VERIFY -> s.catPauseVerifyTitle
                        AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS -> s.catNoObviousTitle
                        AssessmentCategory.NOT_ENOUGH_TO_ASSESS -> s.catNotEnoughTitle
                    }
                    KavachCard {
                        Text(
                            text = record.title ?: "${record.sourceType} Check",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$catTitle • ${if (record.analysisMode == "LOCAL_AND_AI") "Local + Gemini AI" else "Local Rules"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (record.detectedIndicatorTypes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Indicators: ${record.detectedIndicatorTypes.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val ts = record.createdAt?.toDate()
                        if (ts != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = dateFormatter.format(ts),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(s.clearHistory) },
            text = { Text("Permanently remove all saved activity history records from your Kavach account?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    }
                ) { Text(s.delete) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(s.cancel) }
            }
        )
    }
}
