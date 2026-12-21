package com.example.feature.family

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.domain.model.TrustedContact

@Composable
fun TrustedContactsScreen(
    isAuthenticated: Boolean,
    contacts: List<TrustedContact>,
    onSaveContact: (
        contactId: String?,
        name: String,
        relationship: String?,
        contactInfo: String?,
        shareEmergency: Boolean,
        shareScamWarnings: Boolean,
        onDone: (Boolean) -> Unit
    ) -> Unit,
    onDeleteContact: (String) -> Unit,
    onSignInPrompt: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    var editingContact by remember { mutableStateOf<TrustedContact?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { KavachTopBar(title = s.trustedContactsTitle, onBack = onBack, backContentDescription = s.back) },
        floatingActionButton = {
            if (isAuthenticated) {
                FloatingActionButton(
                    onClick = {
                        editingContact = null
                        showEditor = true
                    },
                    modifier = Modifier.testTag("add_trusted_contact_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Trusted Contact")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("trusted_contacts_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PrivacyNoticeBanner(
                    text = "Manually add people you trust for a second opinion before making urgent payments. Kavach never requests access to your device's full contacts list."
                )
            }

            if (!isAuthenticated) {
                item {
                    KavachEmptyState(
                        icon = Icons.Filled.Contacts,
                        title = s.trustedContactsTitle,
                        message = s.guestRequiresAccount,
                        actionLabel = s.continueWithGoogle,
                        onAction = onSignInPrompt
                    )
                }
            } else if (contacts.isEmpty()) {
                item {
                    KavachEmptyState(
                        icon = Icons.Filled.Contacts,
                        title = "No trusted contacts added yet",
                        message = "Add a family member or trusted advisor so you always know who to call for a calm second opinion.",
                        actionLabel = "Add Trusted Contact",
                        onAction = {
                            editingContact = null
                            showEditor = true
                        }
                    )
                }
            } else {
                items(contacts, key = { it.contactId }) { contact ->
                    KavachCard(modifier = Modifier.testTag("trusted_contact_card_${contact.contactId}")) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!contact.relationship.isNullOrBlank()) {
                                    Text(
                                        text = contact.relationship,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (!contact.contactInfo.isNullOrBlank()) {
                                    Text(
                                        text = contact.contactInfo,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = buildString {
                                        append("Emergency check-ins: ${if (contact.shareEmergencyAlerts) "Yes" else "No"}")
                                        append(" • ")
                                        append("Scam warnings: ${if (contact.shareScamWarnings) "Yes" else "No"}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        editingContact = contact
                                        showEditor = true
                                    },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit ${contact.displayName}")
                                }
                                IconButton(
                                    onClick = { onDeleteContact(contact.contactId) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = "Delete ${contact.displayName}",
                                        tint = LocalKavachColors.current.danger
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        TrustedContactDialog(
            initial = editingContact,
            onDismiss = { showEditor = false },
            onSave = { name, rel, info, emergency, warnings ->
                onSaveContact(editingContact?.contactId, name, rel, info, emergency, warnings) { ok ->
                    if (ok) showEditor = false
                }
            }
        )
    }
}

@Composable
private fun TrustedContactDialog(
    initial: TrustedContact?,
    onDismiss: () -> Unit,
    onSave: (String, String?, String?, Boolean, Boolean) -> Unit
) {
    val s = LocalKavachStrings.current
    var name by remember(initial) { mutableStateOf(initial?.displayName.orEmpty()) }
    var relationship by remember(initial) { mutableStateOf(initial?.relationship.orEmpty()) }
    var contactInfo by remember(initial) { mutableStateOf(initial?.contactInfo.orEmpty()) }
    var shareEmergency by remember(initial) { mutableStateOf(initial?.shareEmergencyAlerts ?: true) }
    var shareScamWarnings by remember(initial) { mutableStateOf(initial?.shareScamWarnings ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Trusted Contact" else "Edit Trusted Contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Name *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("trusted_contact_name_input")
                )
                OutlinedTextField(
                    value = relationship,
                    onValueChange = { relationship = it.take(50) },
                    label = { Text("Relationship (e.g., Daughter, Brother)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contactInfo,
                    onValueChange = { contactInfo = it.take(100) },
                    label = { Text("Phone or Email (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Emergency Check-In Contact", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = shareEmergency, onCheckedChange = { shareEmergency = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Share Scam Warnings", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = shareScamWarnings, onCheckedChange = { shareScamWarnings = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("trusted_contact_save_btn"),
                onClick = {
                    onSave(
                        name.trim(),
                        relationship.trim().ifBlank { null },
                        contactInfo.trim().ifBlank { null },
                        shareEmergency,
                        shareScamWarnings
                    )
                }
            ) { Text(s.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
