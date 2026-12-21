package com.example.feature.callshield

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.LocalKavachColors
import com.example.core.voice.PanicListenState
import com.example.domain.usecase.PanicPhraseDetector
import com.example.domain.usecase.PanicPhraseMatch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CallShieldPanicCard(
    listenState: PanicListenState,
    panicMatch: PanicPhraseMatch?,
    lastHeardText: String,
    permissionDeniedMessage: String?,
    customPhrasesSaved: List<String>,
    showCustomPhraseEditor: Boolean,
    customInput: String,
    customError: String?,
    onToggleListening: () -> Unit,
    onToggleEditor: () -> Unit,
    onCustomInputChange: (String) -> Unit,
    onSaveCustomPhrase: () -> Unit,
    onClearCustomPhrase: () -> Unit,
    onDismissPanicState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKavachColors.current
    val isListening = listenState is PanicListenState.Listening
    val sampleDefaultChips = listOf("kavach help", "help me", "scam call", "bachao", "बचाओ", "मदत करा")

    val borderColor = when {
        panicMatch != null -> semantic.danger
        isListening -> MaterialTheme.colorScheme.primary
        else -> semantic.border
    }

    KavachCard(
        modifier = modifier.testTag("call_shield_panic_card"),
        borderColor = borderColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = when {
                        panicMatch != null -> semantic.danger.copy(alpha = 0.14f)
                        isListening -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                panicMatch != null -> Icons.Filled.Warning
                                isListening -> Icons.Filled.Mic
                                else -> Icons.Filled.MicOff
                            },
                            contentDescription = null,
                            tint = when {
                                panicMatch != null -> semantic.danger
                                isListening -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Voice Panic Phrase Shield",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Foreground-only • Listens only while this screen is open • No audio saved",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Live status indicator
        PanicStatusStrip(
            listenState = listenState,
            panicMatch = panicMatch,
            lastHeardText = lastHeardText,
            permissionDeniedMessage = permissionDeniedMessage,
            modifier = Modifier.testTag("call_shield_panic_status")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Primary Start/Stop Voice Listening button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isListening) {
                Button(
                    onClick = onToggleListening,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.danger,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("call_shield_panic_listen_btn")
                ) {
                    Icon(imageVector = Icons.Filled.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Stop Listening")
                }
            } else {
                KavachPrimaryButton(
                    text = if (panicMatch != null) "Listen Again" else "Start Voice Listening",
                    icon = Icons.Filled.Mic,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_shield_panic_listen_btn"),
                    onClick = onToggleListening
                )
            }
        }

        if (panicMatch != null) {
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(
                onClick = onDismissPanicState,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("call_shield_panic_clear_alert_btn")
            ) {
                Icon(imageVector = Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear Emergency Banner")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active trigger phrase chips
        Text(
            text = "Active panic phrases",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            customPhrasesSaved.forEach { custom ->
                PhraseChip(label = "Custom: \"$custom\"", isCustom = true)
            }
            sampleDefaultChips.forEach { phrase ->
                PhraseChip(label = phrase, isCustom = false)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Collapsible Custom Safe Phrase editor
        TextButton(
            onClick = onToggleEditor,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("call_shield_custom_phrase_toggle")
        ) {
            Icon(imageVector = Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (customPhrasesSaved.isEmpty()) {
                    "Set Custom Safe Phrase"
                } else {
                    "Edit Custom Safe Phrase (${customPhrasesSaved.size})"
                },
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (showCustomPhraseEditor) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                contentDescription = null
            )
        }

        AnimatedVisibility(visible = showCustomPhraseEditor) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = onCustomInputChange,
                    label = { Text("Discreet safe word or phrase") },
                    placeholder = { Text("e.g. blue lotus, check later") },
                    supportingText = {
                        Text(
                            text = customError
                                ?: "Use commas to save up to 5 phrases (min ${PanicPhraseDetector.MIN_CUSTOM_PHRASE_LENGTH} chars each)."
                        )
                    },
                    isError = customError != null,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("call_shield_custom_phrase_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onClearCustomPhrase,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("call_shield_clear_phrase_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Clear")
                    }
                    Button(
                        onClick = onSaveCustomPhrase,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("call_shield_save_phrase_btn")
                    ) {
                        Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Phrase")
                    }
                }
            }
        }
    }
}

@Composable
private fun PanicStatusStrip(
    listenState: PanicListenState,
    panicMatch: PanicPhraseMatch?,
    lastHeardText: String,
    permissionDeniedMessage: String?,
    modifier: Modifier = Modifier
) {
    val semantic = LocalKavachColors.current

    val (bgColor, strokeColor, textColor, message) = when {
        panicMatch != null -> Quad(
            semantic.danger.copy(alpha = 0.12f),
            semantic.danger.copy(alpha = 0.45f),
            semantic.danger,
            "Panic phrase detected: \"${panicMatch.matchedPhrase}\""
        )
        permissionDeniedMessage != null -> Quad(
            semantic.warning.copy(alpha = 0.12f),
            semantic.warning.copy(alpha = 0.4f),
            semantic.warning,
            permissionDeniedMessage
        )
        listenState is PanicListenState.Listening -> Quad(
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
            MaterialTheme.colorScheme.primary,
            if (lastHeardText.isNotBlank()) "Listening live • Heard: \"$lastHeardText\""
            else "Listening live for a panic phrase… Say \"kavach help\" or your custom phrase."
        )
        listenState is PanicListenState.Unavailable -> Quad(
            semantic.warning.copy(alpha = 0.12f),
            semantic.warning.copy(alpha = 0.4f),
            semantic.warning,
            "Speech recognition is unavailable on this device. Use the checklist or Emergency 1930 below."
        )
        listenState is PanicListenState.Error -> Quad(
            semantic.warning.copy(alpha = 0.12f),
            semantic.warning.copy(alpha = 0.4f),
            semantic.warning,
            listenState.message
        )
        else -> Quad(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            semantic.border,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Mic is off. Tap Start Voice Listening when you want hands-free panic phrase detection."
        )
    }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = bgColor,
        border = BorderStroke(1.dp, strokeColor),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (listenState is PanicListenState.Listening && panicMatch == null) {
                ListeningPulseDot(color = semantic.danger)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = textColor,
                fontWeight = if (panicMatch != null || listenState is PanicListenState.Listening) {
                    FontWeight.Medium
                } else {
                    FontWeight.Normal
                }
            )
        }
    }
}

@Composable
private fun ListeningPulseDot(color: androidx.compose.ui.graphics.Color) {
    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(animation = tween(750), repeatMode = RepeatMode.Reverse),
        label = "pulseAlpha"
    )
    Box(
        modifier = Modifier
            .size(10.dp)
            .alpha(pulseAlpha)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
private fun PhraseChip(label: String, isCustom: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (isCustom) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isCustom) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                LocalKavachColors.current.border
            }
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isCustom) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PanicActivatedDialog(
    match: PanicPhraseMatch,
    onOpenEmergencyVoice: () -> Unit,
    onDial1930: () -> Unit,
    onDismiss: () -> Unit
) {
    val semantic = LocalKavachColors.current
    val phraseSource = if (match.isCustomPhrase) "custom safe phrase" else "emergency phrase"

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("panic_activated_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = semantic.danger
            )
        },
        title = {
            Text(
                text = "Emergency Call Shield Activated",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kavach heard your $phraseSource \"${match.matchedPhrase}\" and stopped the microphone.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "You can hang up safely right now. Do not share OTPs, UPI PINs, or screen-sharing access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpenEmergencyVoice,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("panic_open_voice_btn")
                ) {
                    Icon(imageVector = Icons.Filled.RecordVoiceOver, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Emergency Voice")
                }
                Button(
                    onClick = onDial1930,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = semantic.danger,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("panic_dial_1930_btn")
                ) {
                    Icon(imageVector = Icons.Filled.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Dialer (1930)")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("panic_keep_checklist_btn")
            ) {
                Text("Keep Checklist Open")
            }
        }
    )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
