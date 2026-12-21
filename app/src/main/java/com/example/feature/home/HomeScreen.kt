package com.example.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachElectricBlue
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachLogoMark
import com.example.core.design.KavachMidnight
import com.example.core.design.KavachNavy
import com.example.core.design.KavachPrimaryBlue
import com.example.core.design.LocalKavachColors
import com.example.core.design.OfflineStatusBanner
import com.example.core.i18n.LocalKavachStrings
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.FamilyCircle
import com.example.domain.model.ScanCheckRecord
import com.example.domain.usecase.AcademyCatalog
import java.util.Calendar

@Composable
fun HomeScreen(
    displayName: String,
    isAuthenticated: Boolean,
    isOnline: Boolean,
    recentChecks: List<ScanCheckRecord>,
    families: List<FamilyCircle>,
    completedModulesCount: Int,
    onCheckMessage: () -> Unit,
    onCheckLink: () -> Unit,
    onScreenshotCheck: () -> Unit,
    onCallShield: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenAcademy: () -> Unit,
    onOpenEmergency: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignInPrompt: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val dailyTip = AcademyCatalog.dailySafetyTips[dayOfYear % AcademyCatalog.dailySafetyTips.size]
    val totalModules = AcademyCatalog.modules.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Kavach greeting + profile avatar + notifications
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    KavachLogoMark(size = 38.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = s.greetingPrefix,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_notifications_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = s.notificationsTitle
                        )
                    }
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable(onClick = onOpenProfile)
                            .testTag("home_profile_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = displayName.firstOrNull()?.uppercase() ?: "K",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Offline notice if disconnected
        if (!isOnline) {
            item {
                OfflineStatusBanner(message = s.offlineBanner)
            }
        }

        // Primary Hero Action Card: Check a Message
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable(onClick = onCheckMessage)
                    .testTag("home_check_message_card"),
                shape = MaterialTheme.shapes.large,
                color = KavachNavy
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                listOf(KavachMidnight, KavachNavy, Color(0xFF1E3A8A))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(KavachPrimaryBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MarkChatRead,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.tagline,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF93C5FD)
                                )
                                Text(
                                    text = s.checkMessageAction,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = s.checkMessageSub,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = KavachElectricBlue
                        ) {
                            Text(
                                text = s.analyseMessage,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Secondary Actions Row: Check Link, Screenshot, Call Shield
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickToolTile(
                    icon = Icons.Filled.Link,
                    label = s.checkLinkAction,
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = onCheckLink,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_check_link_btn")
                )
                QuickToolTile(
                    icon = Icons.Filled.ImageSearch,
                    label = s.screenshotCheckAction,
                    tint = semantic.trustTeal,
                    onClick = onScreenshotCheck,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_screenshot_btn")
                )
                QuickToolTile(
                    icon = Icons.Filled.Call,
                    label = s.callShieldAction,
                    tint = semantic.warning,
                    onClick = onCallShield,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_call_shield_btn")
                )
            }
        }

        // Emergency Help Shortcut (1930)
        item {
            KavachCard(
                containerColor = semantic.dangerContainer.copy(alpha = 0.7f),
                borderColor = semantic.danger.copy(alpha = 0.35f),
                onClick = onOpenEmergency,
                modifier = Modifier.testTag("home_emergency_card")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(semantic.danger.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Emergency,
                            contentDescription = null,
                            tint = semantic.onDangerContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.emergencyShortcutTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = semantic.onDangerContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = s.emergencyShortcutSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Daily Digital-Safety Tip
        item {
            KavachCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Lightbulb,
                        contentDescription = null,
                        tint = semantic.trustTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = s.dailyTipTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = semantic.trustTeal
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = dailyTip,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Family Circle Status + Learning Progress Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KavachCard(
                    onClick = if (isAuthenticated) onOpenFamily else onSignInPrompt,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_family_status_card")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = s.familyStatusTitle, style = MaterialTheme.typography.titleSmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            !isAuthenticated -> s.signInRequired
                            families.isEmpty() -> "No circle yet"
                            else -> "${families.first().name} (${families.first().memberUids.size})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                KavachCard(
                    onClick = onOpenAcademy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_academy_progress_card")
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = semantic.trustTeal
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = s.learningProgressTitle,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$completedModulesCount / $totalModules ${s.completedLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (completedModulesCount.toFloat() / totalModules.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Recent Security Activity (real metadata only — honest empty state when none exists)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = s.recentActivityTitle, style = MaterialTheme.typography.titleMedium)
                if (isAuthenticated && recentChecks.isNotEmpty()) {
                    TextButton(onClick = onOpenActivity) {
                        Text(s.viewAll)
                    }
                }
            }
        }

        if (!isAuthenticated) {
            item {
                KavachEmptyState(
                    icon = Icons.Filled.History,
                    title = s.noActivityTitle,
                    message = s.guestModeNotice,
                    actionLabel = s.continueWithGoogle,
                    onAction = onSignInPrompt
                )
            }
        } else if (recentChecks.isEmpty()) {
            item {
                KavachEmptyState(
                    icon = Icons.Filled.History,
                    title = s.noActivityTitle,
                    message = s.noActivityBody,
                    actionLabel = s.checkMessageAction,
                    onAction = onCheckMessage
                )
            }
        } else {
            items(recentChecks.take(3).size) { index ->
                val check = recentChecks[index]
                val cat = AssessmentCategory.entries.firstOrNull { it.name == check.category }
                    ?: AssessmentCategory.NOT_ENOUGH_TO_ASSESS
                val catLabel = when (cat) {
                    AssessmentCategory.STRONG_WARNING_SIGNS -> s.catStrongWarningTitle
                    AssessmentCategory.PAUSE_AND_VERIFY -> s.catPauseVerifyTitle
                    AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS -> s.catNoObviousTitle
                    AssessmentCategory.NOT_ENOUGH_TO_ASSESS -> s.catNotEnoughTitle
                }
                KavachCard(onClick = onOpenActivity) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = check.title ?: "${check.sourceType} Check",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$catLabel • ${check.detectedIndicatorTypes.size} indicator(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (check.analysisMode == "LOCAL_AND_AI") "AI + Local" else "Local",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickToolTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KavachCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
