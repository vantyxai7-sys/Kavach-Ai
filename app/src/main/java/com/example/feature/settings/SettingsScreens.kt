package com.example.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.core.design.KavachCard
import com.example.core.design.KavachLogoMark
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppThemeMode
import com.example.core.i18n.LocalKavachStrings

@Composable
fun NotificationsScreen(
    notifyFamilyInvites: Boolean,
    notifyFamilyAlerts: Boolean,
    notifyLearningReminders: Boolean,
    notifyProductUpdates: Boolean,
    onUpdatePrefs: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val context = LocalContext.current
    var permissionGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
    }

    Scaffold(
        topBar = { KavachTopBar(title = s.notificationsTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("notifications_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissionGranted) {
                item {
                    KavachCard {
                        Text("Android Notification Permission", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Grant notification permission so Kavach can deliver local reminders and future push alerts once configured.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        KavachSecondaryButton(
                            text = "Allow Notifications",
                            modifier = Modifier.testTag("request_notifications_perm_btn"),
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        )
                    }
                }
            }

            item {
                KavachCard {
                    NotificationToggleRow(
                        title = "Family Invitations",
                        subtitle = "Know when a family member sends an invitation",
                        checked = notifyFamilyInvites,
                        testTag = "notif_family_invites",
                        onCheckedChange = {
                            onUpdatePrefs(it, notifyFamilyAlerts, notifyLearningReminders, notifyProductUpdates)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    NotificationToggleRow(
                        title = "Consent-Approved Family Alerts",
                        subtitle = "Manual safety alerts posted inside your Family Circle",
                        checked = notifyFamilyAlerts,
                        testTag = "notif_family_alerts",
                        onCheckedChange = {
                            onUpdatePrefs(notifyFamilyInvites, it, notifyLearningReminders, notifyProductUpdates)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    NotificationToggleRow(
                        title = "Human Firewall Academy Reminders",
                        subtitle = "Gentle reminders to complete short safety lessons",
                        checked = notifyLearningReminders,
                        testTag = "notif_learning",
                        onCheckedChange = {
                            onUpdatePrefs(notifyFamilyInvites, notifyFamilyAlerts, it, notifyProductUpdates)
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    NotificationToggleRow(
                        title = "Safety & Product Updates",
                        subtitle = "Important Kavach security improvements",
                        checked = notifyProductUpdates,
                        testTag = "notif_product",
                        onCheckedChange = {
                            onUpdatePrefs(notifyFamilyInvites, notifyFamilyAlerts, notifyLearningReminders, it)
                        }
                    )
                }
            }

            item {
                PrivacyNoticeBanner(
                    text = "Your preferences are persisted in DataStore and synced to Firestore when signed in. Real-time remote push notifications require enabling Firebase Cloud Messaging (FCM) + a Cloud Function sender in the Firebase Console."
                )
            }
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
fun LanguageSettingsScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    Scaffold(
        topBar = { KavachTopBar(title = s.languageTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .testTag("language_settings_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                KavachCard(
                    onClick = { onSelectLanguage(lang) },
                    modifier = Modifier.testTag("language_option_${lang.code}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = lang == currentLanguage,
                            onClick = { onSelectLanguage(lang) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = lang.nativeLabel, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = lang.englishLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeSettingsScreen(
    currentTheme: AppThemeMode,
    simpleModeEnabled: Boolean = false,
    onToggleSimpleMode: (Boolean) -> Unit = {},
    onSelectTheme: (AppThemeMode) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val options = listOf(
        Triple(AppThemeMode.SYSTEM, "System Default", "Follows your Android light/dark display setting"),
        Triple(AppThemeMode.LIGHT, "Light Mode", "High-contrast crisp daylight surface (#F8FAFC / #FFFFFF)"),
        Triple(AppThemeMode.DARK, "Dark Mode", "Calm midnight security surfaces (#0B1220 / #0F172A)")
    )

    Scaffold(
        topBar = { KavachTopBar(title = s.themeTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("theme_settings_screen"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            options.forEach { (mode, title, subtitle) ->
                KavachCard(
                    onClick = { onSelectTheme(mode) },
                    modifier = Modifier.testTag("theme_option_${mode.code}")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = mode == currentTheme,
                            onClick = { onSelectTheme(mode) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            KavachCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Simple Mode (Larger Text)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enlarges text across Kavach by 18% for effortless reading by parents and seniors.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = simpleModeEnabled,
                        onCheckedChange = onToggleSimpleMode,
                        modifier = Modifier.testTag("simple_mode_switch")
                    )
                }
            }
        }
    }
}

@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
    val s = LocalKavachStrings.current
    Scaffold(
        topBar = { KavachTopBar(title = s.helpSupportTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            KavachCard {
                Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Text("Does Kavach read my private SMS or calls automatically?", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "No. Kavach never reads your SMS inbox, intercepts phone calls, records audio, or monitors your microphone. You choose exactly what text, link, or screenshot to inspect.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("If Kavach says 'No obvious warning signs', is a message 100% safe?", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "No automated tool can guarantee a message or link is safe. Always verify urgent financial or account requests directly through official apps or known phone numbers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text("Can my family see every message I check?", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Never. Private scan history is strictly private to your account. Family alerts are shared only when you explicitly turn on alert sharing and manually post a summary.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            KavachCard {
                Text("Support Contact (Owner Placeholder)", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Before Google Play submission, replace the placeholder below with your verified developer support email and website:\n• Support Email: [OWNER_SUPPORT_EMAIL]\n• Support Website: [OWNER_SUPPORT_URL]",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AboutKavachScreen(onBack: () -> Unit) {
    val s = LocalKavachStrings.current
    Scaffold(
        topBar = { KavachTopBar(title = s.aboutKavachTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            KavachLogoMark(size = 76.dp)
            Text(text = s.fullName, style = MaterialTheme.typography.headlineSmall)
            Text(text = s.tagline, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            KavachCard {
                Text("Our Mission", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Kavach is designed as a calm, human-centered digital safety companion for Indian families and everyday smartphone users. By helping people pause, understand warning patterns, and verify safely with trusted family members, Kavach strengthens the Human Firewall.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            KavachCard {
                Text("Core Safeguards", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Offline-first deterministic message & URL inspection\n• On-device ML Kit OCR for screenshots\n• Consent-gated Gemini explanations via Firebase AI Logic + App Check\n• Zero-trust Firestore security rules & consent-based Family Circle",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun LegalTermsPrivacyScreen(onBack: () -> Unit) {
    val s = LocalKavachStrings.current
    Scaffold(
        topBar = { KavachTopBar(title = s.termsPrivacyTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            KavachCard {
                Text("Privacy Policy Summary", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "1. Local Processing First: Message analysis, link structure inspection, and screenshot OCR run locally on your device.\n" +
                        "2. No Raw Message Storage: Suspicious messages, OTPs, and screenshots are not stored in Cloud Firestore by default.\n" +
                        "3. Explicit AI Consent: Text is sent to Gemini (via Firebase AI Logic) only when you explicitly request an AI explanation and confirm.\n" +
                        "4. Family Consent: Family Circle membership requires invitation acceptance. Each member independently controls their alert-sharing toggles.\n" +
                        "5. Data Export & Deletion: You can export your account data as JSON or delete your account directly from Privacy Centre.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            KavachCard {
                Text("Terms of Service & Safety Disclaimer", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Educational & Decision-Support Tool: Kavach highlights potential scam indicators to help you pause and verify. It cannot guarantee that any message, link, caller, or sender is authentic or safe.\n" +
                        "• Not Law Enforcement or Legal Advice: Kavach provides links to India's 1930 helpline and cybercrime.gov.in for convenience only and cannot guarantee recovery of lost funds.\n" +
                        "• Pre-Release Owner Placeholders: Publish hosted policies before Google Play submission at [OWNER_PRIVACY_POLICY_URL] and [OWNER_TERMS_URL], and register a web account-deletion page at [OWNER_ACCOUNT_DELETION_URL].",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
