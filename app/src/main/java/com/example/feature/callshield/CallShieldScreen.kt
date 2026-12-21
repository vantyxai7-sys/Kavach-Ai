package com.example.feature.callshield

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.AssessmentCategoryBanner
import com.example.core.design.KavachCard
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachSecondaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.i18n.LocalKavachStrings
import com.example.domain.model.AssessmentCategory
import com.example.domain.model.CallShieldQuestion

@Composable
fun CallShieldScreen(
    questions: List<CallShieldQuestion>,
    answers: Map<String, Boolean>,
    category: AssessmentCategory,
    onAnswer: (String, Boolean) -> Unit,
    onReset: () -> Unit,
    onOpenEmergency: () -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current

    val (bannerTitle, bannerSubtitle) = when (category) {
        AssessmentCategory.STRONG_WARNING_SIGNS ->
            s.catStrongWarningTitle to "Hang up calmly right now. Do not share OTPs, install apps, or transfer money. Call a trusted family member or verify via official numbers."
        AssessmentCategory.PAUSE_AND_VERIFY ->
            s.catPauseVerifyTitle to "At least one high-risk warning sign was reported. End the call and independently verify using an official app or trusted family contact."
        AssessmentCategory.NO_OBVIOUS_WARNING_SIGNS ->
            s.catNoObviousTitle to "None of these common red flags were marked 'Yes'. Still never share sensitive details with an unexpected caller."
        AssessmentCategory.NOT_ENOUGH_TO_ASSESS ->
            "Answer the Checklist Below" to "Tap Yes or No for each question based on what the caller is asking you to do."
    }

    Scaffold(
        topBar = { KavachTopBar(title = s.callShieldTitle, onBack = onBack, backContentDescription = s.back) }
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

            item {
                AssessmentCategoryBanner(
                    category = category,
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
                        onClick = onReset
                    )
                    KavachPrimaryButton(
                        text = "Emergency 1930",
                        icon = Icons.Filled.Emergency,
                        containerColor = semantic.danger,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("call_shield_emergency_btn"),
                        onClick = onOpenEmergency
                    )
                }
            }
        }
    }
}
