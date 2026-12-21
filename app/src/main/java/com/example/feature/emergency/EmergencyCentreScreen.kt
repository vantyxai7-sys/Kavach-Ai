package com.example.feature.emergency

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.core.util.SafeIntentLauncher
import com.example.domain.usecase.BankHelplineDirectory

private data class PendingDialRequest(val label: String, val number: String)

@Composable
fun EmergencyCentreScreen(
    onOpenEmergencyVoice: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val context = LocalContext.current
    var pendingDial by remember { mutableStateOf<PendingDialRequest?>(null) }
    var bankQuery by remember { mutableStateOf("") }

    val filteredBanks = remember(bankQuery) {
        BankHelplineDirectory.filter(bankQuery)
    }

    Scaffold(
        topBar = { KavachTopBar(title = s.emergencyTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("emergency_centre_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Prominent Helpline Card (India 1930)
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = semantic.dangerContainer,
                    border = BorderStroke(1.5.dp, semantic.danger.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Emergency, contentDescription = null, tint = semantic.onDangerContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.helplineNumberLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = semantic.onDangerContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1930",
                            style = MaterialTheme.typography.displaySmall,
                            color = semantic.onDangerContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Report unauthorized bank, UPI, or card transactions as quickly as possible. Calling immediately helps banks and authorities freeze suspicious flows sooner.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        KavachPrimaryButton(
                            text = s.call1930Action,
                            icon = Icons.Filled.Call,
                            containerColor = semantic.danger,
                            modifier = Modifier.testTag("emergency_dial_1930_btn"),
                            onClick = { pendingDial = PendingDialRequest("National Cyber Crime Helpline", "1930") }
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        KavachSecondaryButton(
                            text = s.openCyberPortal,
                            icon = Icons.Filled.OpenInBrowser,
                            modifier = Modifier.testTag("emergency_open_portal_btn"),
                            onClick = {
                                SafeIntentLauncher.openHttpsUrl(context, "https://cybercrime.gov.in/")
                            }
                        )
                    }
                }
            }

            // Emergency Voice Assistant CTA Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Emergency Voice Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Speak or type what happened to get an instant offline incident draft, evidence checklist, read-aloud calm steps, and a 1930 call script.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        KavachPrimaryButton(
                            text = "Open Emergency Voice Assistant",
                            icon = Icons.Filled.Mic,
                            modifier = Modifier.testTag("emergency_open_voice_btn"),
                            onClick = onOpenEmergencyVoice
                        )
                    }
                }
            }

            // Immediate Calm First-Minute Steps
            item {
                KavachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "If You Suspect a Financial Scam Right Now", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "1. Stop all communication immediately—do not send 'one more verification transfer'.\n" +
                            "2. Call your bank's official helpline (printed on your debit/credit card or inside the official app) to freeze your card or UPI.\n" +
                            "3. Call 1930 and file a complaint on cybercrime.gov.in with transaction IDs, UPI IDs, dates, and screenshots.\n" +
                            "4. Inform a trusted family member—acting quickly matters far more than embarrassment.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Searchable Offline Bank Fraud Helplines Directory
            item {
                KavachCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline Bank Fraud Helplines",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = BankHelplineDirectory.LAST_VERIFIED_NOTE,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = bankQuery,
                        onValueChange = { bankQuery = it },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        placeholder = { Text("Search bank name or number (e.g., SBI, HDFC)…") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("emergency_bank_search_input")
                    )
                }
            }

            items(filteredBanks, key = { it.id }) { bank ->
                KavachCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bank.bankName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = buildString {
                                    append(bank.helplineNumber)
                                    if (!bank.secondaryNumber.isNullOrBlank()) {
                                        append(" • ${bank.secondaryNumber}")
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bank.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { pendingDial = PendingDialRequest(bank.bankName, bank.helplineNumber) },
                            modifier = Modifier.testTag("dial_bank_${bank.id}")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Dial")
                        }
                        TextButton(
                            onClick = { SafeIntentLauncher.openHttpsUrl(context, bank.officialWebsite) },
                            modifier = Modifier.testTag("web_bank_${bank.id}")
                        ) {
                            Icon(Icons.Filled.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Official Site")
                        }
                    }
                }
            }

            item {
                KavachCard {
                    Text(text = "If Your Account or Phone May Be Compromised", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Uninstall any unfamiliar .apk or remote-access apps (such as AnyDesk/TeamViewer) immediately.\n" +
                            "• Turn on Airplane Mode temporarily if you suspect live remote control.\n" +
                            "• Change your banking, UPI, and Google passwords from a separate clean device.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                KavachCard {
                    Text(text = "Evidence to Keep for Reporting", style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "• Bank/UPI UTR or transaction reference numbers\n" +
                            "• Date, time, and exact amount of each transaction\n" +
                            "• Scammer phone numbers, UPI IDs, bank account numbers, and chat screenshots",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            item {
                PrivacyNoticeBanner(text = s.emergencyDisclaimer)
            }
        }
    }

    val dialReq = pendingDial
    if (dialReq != null) {
        AlertDialog(
            onDismissRequest = { pendingDial = null },
            title = { Text("Open dialer for ${dialReq.label}?") },
            text = {
                Text(
                    "Kavach will open your phone dialer pre-filled with ${dialReq.number}. " +
                        "You decide whether to place the call. Always confirm bank numbers on the back of your card."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val number = dialReq.number
                        pendingDial = null
                        SafeIntentLauncher.openDialer(context, number)
                    },
                    modifier = Modifier.testTag("confirm_dial_1930_btn")
                ) {
                    Text("Open Dialer (${dialReq.number})")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDial = null },
                    modifier = Modifier.testTag("cancel_dial_1930_btn")
                ) {
                    Text(s.cancel)
                }
            }
        )
    }
}
