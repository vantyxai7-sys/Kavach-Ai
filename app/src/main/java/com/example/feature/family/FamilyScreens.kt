package com.example.feature.family

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachListRow
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.design.PrivacyNoticeBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.core.util.SafeIntentLauncher
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.FamilyAlert
import com.example.domain.model.FamilyCircle
import com.example.domain.model.FamilyInvitation
import com.example.domain.model.FamilyMember

@Composable
fun FamilyCircleScreen(
    currentUserId: String?,
    families: List<FamilyCircle>,
    selectedFamilyId: String?,
    members: List<FamilyMember>,
    alerts: List<FamilyAlert>,
    errorMessage: String?,
    statusMessage: String?,
    isBusy: Boolean,
    onSelectFamily: (FamilyCircle) -> Unit,
    onUpdateMyPermissions: (FamilyCircle, Boolean, Boolean) -> Unit,
    onPostAlert: (FamilyCircle, String, String, () -> Unit) -> Unit,
    onOpenCreateFamily: () -> Unit,
    onOpenInvitations: () -> Unit,
    onOpenMemberDetails: (String, String) -> Unit,
    onOpenTrustedContacts: () -> Unit,
    onSignInPrompt: () -> Unit,
    onDismissMessages: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    if (currentUserId.isNullOrBlank()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PrivacyNoticeBanner(text = s.familyPrivacyBanner)
                KavachEmptyState(
                    icon = Icons.Filled.Groups,
                    title = s.familyTitle,
                    message = s.guestRequiresAccount,
                    actionLabel = s.continueWithGoogle,
                    onAction = onSignInPrompt,
                    modifier = Modifier.testTag("family_guest_signin_card")
                )
            }
        }
        return
    }

    val activeFamily = families.firstOrNull { it.familyId == selectedFamilyId } ?: families.firstOrNull()
    LaunchedEffect(activeFamily?.familyId, members.isEmpty()) {
        if (activeFamily != null && (activeFamily.familyId != selectedFamilyId || members.isEmpty())) {
            onSelectFamily(activeFamily)
        }
    }

    val myMemberRecord = members.firstOrNull { it.uid == currentUserId }
    var showShareAlertDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("family_circle_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(text = s.familyTitle, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(6.dp))
            PrivacyNoticeBanner(text = s.familyPrivacyBanner)
        }

        if (!errorMessage.isNullOrBlank()) {
            item {
                Surface(
                    color = semantic.dangerContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = errorMessage,
                            color = semantic.onDangerContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissMessages) { Text("OK") }
                    }
                }
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            item {
                Surface(
                    color = semantic.reassuranceContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusMessage,
                            color = semantic.onReassuranceContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissMessages) { Text("OK") }
                    }
                }
            }
        }

        // Action shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KavachSecondaryButton(
                    text = s.familyInvitationsTitle,
                    icon = Icons.Filled.Mail,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("family_invitations_btn"),
                    onClick = onOpenInvitations
                )
                KavachSecondaryButton(
                    text = s.trustedContactsTitle,
                    icon = Icons.Filled.Contacts,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("family_trusted_contacts_btn"),
                    onClick = onOpenTrustedContacts
                )
            }
        }

        if (families.isEmpty()) {
            item {
                KavachEmptyState(
                    icon = Icons.Filled.Groups,
                    title = "Create or Join a Family Circle",
                    message = "Start a private circle for your family or accept an invitation code from a family admin.",
                    actionLabel = s.createFamilyTitle,
                    onAction = onOpenCreateFamily,
                    modifier = Modifier.testTag("family_empty_create_card")
                )
            }
        } else {
            if (families.size > 1) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        families.forEach { fam ->
                            FilterChip(
                                selected = fam.familyId == activeFamily?.familyId,
                                onClick = { onSelectFamily(fam) },
                                label = { Text(fam.name) }
                            )
                        }
                    }
                }
            }

            if (activeFamily != null) {
                item {
                    KavachCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = activeFamily.name, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "${activeFamily.memberUids.size} active member(s)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = onOpenCreateFamily,
                                modifier = Modifier.testTag("family_new_circle_btn")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New")
                            }
                        }
                    }
                }

                // My own consent controls (per-member self-controlled)
                if (myMemberRecord != null) {
                    item {
                        KavachCard {
                            Text(text = "Your Sharing Consent", style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Only you can turn these switches on or off. Private message checks are never shared automatically.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Share Safety Alerts", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("Allow posting manual scam alerts to this circle", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = myMemberRecord.shareAlertsEnabled,
                                    enabled = !isBusy,
                                    onCheckedChange = { enabled ->
                                        onUpdateMyPermissions(activeFamily, enabled, myMemberRecord.shareEmergencyStatus)
                                    },
                                    modifier = Modifier.testTag("family_consent_alerts_switch")
                                )
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Share Emergency Status", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    Text("Show family that you welcome check-ins during urgent scam events", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = myMemberRecord.shareEmergencyStatus,
                                    enabled = !isBusy,
                                    onCheckedChange = { enabled ->
                                        onUpdateMyPermissions(activeFamily, myMemberRecord.shareAlertsEnabled, enabled)
                                    },
                                    modifier = Modifier.testTag("family_consent_emergency_switch")
                                )
                            }
                            if (myMemberRecord.shareAlertsEnabled) {
                                Spacer(modifier = Modifier.height(12.dp))
                                KavachPrimaryButton(
                                    text = "Share a Safety Alert With Family",
                                    icon = Icons.Filled.Campaign,
                                    modifier = Modifier.testTag("family_post_alert_btn"),
                                    onClick = { showShareAlertDialog = true }
                                )
                            }
                        }
                    }
                }

                // Members list
                item {
                    Text(text = "Members", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    KavachCard {
                        if (members.isEmpty()) {
                            Text(
                                text = "Loading members...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            members.forEachIndexed { idx, member ->
                                if (idx > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                val roleLabel = if (member.role == "ADMIN") "Admin" else "Member"
                                val consentLabel = if (member.shareAlertsEnabled) "Alerts ON" else "Alerts OFF"
                                KavachListRow(
                                    icon = Icons.Filled.Person,
                                    title = if (member.uid == currentUserId) "${member.displayName} (You)" else member.displayName,
                                    subtitle = "$roleLabel • $consentLabel",
                                    onClick = { onOpenMemberDetails(activeFamily.familyId, member.uid) },
                                    modifier = Modifier.testTag("family_member_row_${member.uid}")
                                )
                            }
                        }
                    }
                }

                // Shared Family Alerts feed
                item {
                    Text(text = "Shared Safety Alerts", style = MaterialTheme.typography.titleMedium)
                }
                if (alerts.isEmpty()) {
                    item {
                        KavachEmptyState(
                            icon = Icons.Filled.Campaign,
                            title = "No shared family alerts yet",
                            message = "When a consenting member manually posts a warning to help the family stay aware, it appears here."
                        )
                    }
                } else {
                    items(alerts, key = { it.alertId }) { alert ->
                        KavachCard {
                            Text(
                                text = "${alert.authorName} • ${alert.category.replace('_', ' ')}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = alert.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showShareAlertDialog && activeFamily != null) {
        var alertSummary by remember { mutableStateOf("") }
        var selectedCategory by remember { mutableStateOf(AssessmentCategory.PAUSE_AND_VERIFY.name) }
        AlertDialog(
            onDismissRequest = { showShareAlertDialog = false },
            title = { Text("Share Safety Alert") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Write a short, privacy-safe warning (never paste OTPs, bank account numbers, or passwords).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCategory == AssessmentCategory.PAUSE_AND_VERIFY.name,
                            onClick = { selectedCategory = AssessmentCategory.PAUSE_AND_VERIFY.name },
                            label = { Text("Pause & Verify") }
                        )
                        FilterChip(
                            selected = selectedCategory == AssessmentCategory.STRONG_WARNING_SIGNS.name,
                            onClick = { selectedCategory = AssessmentCategory.STRONG_WARNING_SIGNS.name },
                            label = { Text("Strong Warning") }
                        )
                    }
                    OutlinedTextField(
                        value = alertSummary,
                        onValueChange = { alertSummary = it.take(280) },
                        label = { Text("Alert Summary") },
                        placeholder = { Text("e.g., Received a fake electricity-bill disconnect SMS today — please ignore similar messages.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = alertSummary.isNotBlank() && !isBusy,
                    onClick = {
                        onPostAlert(activeFamily, selectedCategory, alertSummary) {
                            showShareAlertDialog = false
                        }
                    }
                ) {
                    Text("Share Alert")
                }
            },
            dismissButton = {
                TextButton(onClick = { showShareAlertDialog = false }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
fun CreateFamilyScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onCreate: (String) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    var familyName by remember { mutableStateOf("") }

    Scaffold(
        topBar = { KavachTopBar(title = s.createFamilyTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                PrivacyNoticeBanner(text = s.familyPrivacyBanner)

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = LocalKavachColors.current.dangerContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = LocalKavachColors.current.onDangerContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = familyName,
                    onValueChange = { familyName = it.take(80) },
                    label = { Text("Family Circle Name") },
                    placeholder = { Text("e.g., Sharma Family") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_family_name_input")
                )

                KavachPrimaryButton(
                    text = if (isBusy) s.loading else s.createFamilyTitle,
                    icon = Icons.Filled.GroupAdd,
                    enabled = familyName.trim().isNotEmpty() && !isBusy,
                    modifier = Modifier.testTag("create_family_submit_btn"),
                    onClick = { onCreate(familyName.trim()) }
                )
            }
        }
    }
}

@Composable
fun FamilyInvitationsScreen(
    currentUserId: String?,
    activeFamily: FamilyCircle?,
    sentInvitations: List<FamilyInvitation>,
    latestInviteCode: String?,
    lookedUpInvitation: FamilyInvitation?,
    isBusy: Boolean,
    errorMessage: String?,
    statusMessage: String?,
    onSendInvitation: (FamilyCircle, String) -> Unit,
    onLookupCode: (String) -> Unit,
    onAcceptInvitation: (FamilyInvitation) -> Unit,
    onDeclineInvitation: (FamilyInvitation) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val context = LocalContext.current
    val semantic = LocalKavachColors.current
    var inviteeEmail by remember { mutableStateOf("") }
    var joinCode by remember { mutableStateOf("") }
    val isAdmin = activeFamily != null && currentUserId != null && activeFamily.adminUids.contains(currentUserId)

    Scaffold(
        topBar = { KavachTopBar(title = s.familyInvitationsTitle, onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("family_invitations_screen"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(color = semantic.dangerContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(errorMessage, color = semantic.onDangerContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }
            if (!statusMessage.isNullOrBlank()) {
                item {
                    Surface(color = semantic.reassuranceContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(statusMessage, color = semantic.onReassuranceContainer, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // Section 1: Join a Family Circle via Invite Code
            item {
                KavachCard {
                    Text(text = "Join With an Invite Code", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Enter the Invite Code shared by your family admin. Your signed-in Google email must match the invited email for consent verification.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = { joinCode = it.trim() },
                        label = { Text("Invite Code (familyId.invitationId)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("invite_code_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    KavachPrimaryButton(
                        text = if (isBusy) s.loading else "Look Up Invitation",
                        enabled = (joinCode.contains(".") || joinCode.contains(":")) && !isBusy,
                        modifier = Modifier.testTag("lookup_invite_btn"),
                        onClick = { onLookupCode(joinCode) }
                    )
                }
            }

            if (lookedUpInvitation != null) {
                item {
                    KavachCard(borderColor = MaterialTheme.colorScheme.primary) {
                        Text(text = "Invitation Found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Family: ${lookedUpInvitation.familyName}", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Invited by: ${lookedUpInvitation.invitedByName}", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Status: ${lookedUpInvitation.status}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KavachPrimaryButton(
                                text = s.accept,
                                enabled = !isBusy && lookedUpInvitation.status == "PENDING",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("accept_invite_btn"),
                                onClick = { onAcceptInvitation(lookedUpInvitation) }
                            )
                            KavachSecondaryButton(
                                text = s.decline,
                                enabled = !isBusy && lookedUpInvitation.status == "PENDING",
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("decline_invite_btn"),
                                onClick = { onDeclineInvitation(lookedUpInvitation) }
                            )
                        }
                    }
                }
            }

            // Section 2: Admin Send Invitation
            if (isAdmin && activeFamily != null) {
                item {
                    KavachCard {
                        Text(text = "Invite a Member to ${activeFamily.name}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Enter their Google account email address, then share the generated Invite Code with them so they can review and accept.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = inviteeEmail,
                            onValueChange = { inviteeEmail = it.trim() },
                            label = { Text("Family Member Email") },
                            placeholder = { Text("member@gmail.com") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("invitee_email_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        KavachPrimaryButton(
                            text = if (isBusy) s.loading else "Create Verified Invitation",
                            icon = Icons.Filled.GroupAdd,
                            enabled = inviteeEmail.contains("@") && !isBusy,
                            modifier = Modifier.testTag("send_invite_btn"),
                            onClick = { onSendInvitation(activeFamily, inviteeEmail) }
                        )

                        if (!latestInviteCode.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Shareable Invite Code", style = MaterialTheme.typography.labelSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(latestInviteCode, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        KavachSecondaryButton(
                                            text = "Copy Code",
                                            icon = Icons.Filled.ContentCopy,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("copy_invite_code_btn"),
                                            onClick = {
                                                SafeIntentLauncher.copyToClipboard(context, "Kavach Invite Code", latestInviteCode)
                                                Toast.makeText(context, "Invite code copied.", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        KavachSecondaryButton(
                                            text = "Share Code",
                                            icon = Icons.Filled.Share,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("share_invite_code_btn"),
                                            onClick = {
                                                SafeIntentLauncher.sharePlainText(
                                                    context,
                                                    "Share Kavach Invite Code",
                                                    "You're invited to join '${activeFamily.name}' on Kavach — Family Scam Shield. Open Family → Invitations and paste this Invite Code:\n$latestInviteCode"
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (sentInvitations.isNotEmpty()) {
                item { Text("Sent Invitations", style = MaterialTheme.typography.titleMedium) }
                items(sentInvitations, key = { it.invitationId }) { inv ->
                    KavachCard {
                        Text(text = inv.inviteeEmail, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Status: ${inv.status} • Code: ${inv.familyId}.${inv.invitationId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FamilyMemberDetailsScreen(
    currentUserId: String?,
    family: FamilyCircle?,
    member: FamilyMember?,
    isBusy: Boolean,
    onRemoveMember: (FamilyCircle, String) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    var confirmRemove by remember { mutableStateOf(false) }

    val canRemove = family != null && member != null && currentUserId != null &&
        family.adminUids.contains(currentUserId) && member.uid != currentUserId

    Scaffold(
        topBar = { KavachTopBar(title = "Family Member Details", onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (member == null || family == null) {
                KavachEmptyState(
                    icon = Icons.Filled.Person,
                    title = "Member unavailable",
                    message = "This member record could not be loaded."
                )
            } else {
                KavachCard {
                    Text(text = member.displayName, style = MaterialTheme.typography.headlineSmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Role: ${member.role}", style = MaterialTheme.typography.bodyMedium)
                    Text(text = "Status: ${member.membershipStatus}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Share Safety Alerts: ${if (member.shareAlertsEnabled) "Enabled by member" else "Off (default)"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Share Emergency Status: ${if (member.shareEmergencyStatus) "Enabled by member" else "Off (default)"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                PrivacyNoticeBanner(
                    text = "Each family member controls their own sharing permissions. Admins cannot enable sharing on another person's behalf or read another person's private scan history."
                )

                if (canRemove) {
                    KavachPrimaryButton(
                        text = if (isBusy) s.loading else "Remove Member From Circle",
                        icon = Icons.Filled.Delete,
                        containerColor = semantic.danger,
                        enabled = !isBusy,
                        modifier = Modifier.testTag("remove_family_member_btn"),
                        onClick = { confirmRemove = true }
                    )
                }
            }
        }
    }

    if (confirmRemove && family != null && member != null) {
        AlertDialog(
            onDismissRequest = { confirmRemove = false },
            title = { Text("Remove ${member.displayName}?") },
            text = { Text("They will be removed from '${family.name}' and will no longer receive shared alerts from this circle.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmRemove = false
                        onRemoveMember(family, member.uid)
                    }
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemove = false }) { Text(s.cancel) }
            }
        )
    }
}
