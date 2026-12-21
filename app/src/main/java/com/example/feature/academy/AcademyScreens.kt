package com.example.feature.academy

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.design.KavachCard
import com.example.core.design.KavachEmptyState
import com.example.core.design.KavachMidnight
import com.example.core.design.KavachNavy
import com.example.core.design.KavachPrimaryButton
import com.example.core.design.KavachTopBar
import com.example.core.design.LocalKavachColors
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalKavachStrings
import com.example.core.voice.rememberKavachTts
import com.example.domain.model.AcademyModule
import com.example.domain.usecase.AcademyCatalog

@Composable
fun AcademyScreen(
    completedModuleIds: Set<String>,
    onOpenModule: (String) -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val modules = AcademyCatalog.modules
    val completedCount = modules.count { completedModuleIds.contains(it.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("academy_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = KavachNavy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(listOf(KavachMidnight, KavachNavy, Color(0xFF1E3A8A))))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = Color(0xFF93C5FD))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.academyTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = s.academySubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "$completedCount of ${modules.size} modules ${s.completedLabel.lowercase()}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF93C5FD)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (completedCount.toFloat() / modules.size.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = Color(0xFF3B82F6),
                            trackColor = Color(0xFF1E293B)
                        )
                    }
                }
            }
        }

        items(modules, key = { it.id }) { module ->
            val isCompleted = completedModuleIds.contains(module.id)
            KavachCard(
                onClick = { onOpenModule(module.id) },
                borderColor = if (isCompleted) semantic.trustTeal.copy(alpha = 0.45f) else semantic.border,
                modifier = Modifier.testTag("academy_module_${module.number}")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCompleted) semantic.trustTealContainer
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = s.completedLabel,
                                tint = semantic.trustTeal
                            )
                        } else {
                            Text(
                                text = module.number.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = module.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = module.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${module.readMinutes} min read • ${if (isCompleted) s.completedLabel else s.startLesson}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCompleted) semantic.trustTeal else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LearningModuleScreen(
    moduleId: String,
    isCompleted: Boolean,
    language: AppLanguage = AppLanguage.ENGLISH,
    onTakeKnowledgeCheck: (String) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val tts = rememberKavachTts()
    val module: AcademyModule? = AcademyCatalog.findById(moduleId)

    Scaffold(
        topBar = {
            KavachTopBar(
                title = module?.title ?: s.academyTitle,
                onBack = { tts.stop(); onBack() },
                backContentDescription = s.back
            )
        }
    ) { innerPadding ->
        if (module == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                KavachEmptyState(
                    icon = Icons.Filled.MenuBook,
                    title = "Module not found",
                    message = "Return to the Academy to choose a safety lesson."
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("learning_module_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Module ${module.number} of ${AcademyCatalog.modules.size} • ${module.readMinutes} min",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (isCompleted) {
                    Text(
                        text = s.completedLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = semantic.trustTeal
                    )
                }
            }

            KavachCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Key Takeaway", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    TextButton(
                        onClick = {
                            if (tts.isSpeaking) {
                                tts.stop()
                            } else {
                                val text = buildString {
                                    append("${module.title}. ")
                                    append("${module.shortLesson}. ")
                                    append("${module.simpleExplanation}. ")
                                    append("Safe actions: ")
                                    module.safeActions.forEach { append("$it. ") }
                                }
                                tts.speak(text, language)
                            }
                        },
                        modifier = Modifier.testTag("academy_module_listen_btn")
                    ) {
                        Icon(
                            imageVector = if (tts.isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (tts.isSpeaking) "Stop reading" else "Read lesson aloud",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (tts.isSpeaking) "Stop" else "Listen")
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = module.shortLesson, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = module.simpleExplanation, style = MaterialTheme.typography.bodyMedium)
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = semantic.warningContainer,
                border = BorderStroke(1.dp, semantic.warning.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = semantic.onWarningContainer)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Real-World Example",
                            style = MaterialTheme.typography.titleSmall,
                            color = semantic.onWarningContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = module.exampleScam, style = MaterialTheme.typography.bodyMedium)
                }
            }

            KavachCard {
                Text(text = "Warning Signs to Watch For", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                module.warningSigns.forEach { sign ->
                    Text(text = "• $sign", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
            }

            KavachCard {
                Text(text = "Safe Actions", style = MaterialTheme.typography.titleSmall, color = semantic.trustTeal)
                Spacer(modifier = Modifier.height(6.dp))
                module.safeActions.forEach { action ->
                    Text(text = "• $action", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
            }

            KavachPrimaryButton(
                text = s.takeKnowledgeCheck,
                icon = Icons.Filled.Quiz,
                modifier = Modifier.testTag("start_knowledge_check_btn"),
                onClick = { onTakeKnowledgeCheck(module.id) }
            )
        }
    }
}

@Composable
fun KnowledgeCheckScreen(
    moduleId: String,
    onCompleted: (moduleId: String, scorePercent: Int) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalKavachStrings.current
    val semantic = LocalKavachColors.current
    val module = AcademyCatalog.findById(moduleId)

    Scaffold(
        topBar = { KavachTopBar(title = "Mini Knowledge Check", onBack = onBack, backContentDescription = s.back) }
    ) { innerPadding ->
        if (module == null || module.quiz.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                KavachEmptyState(
                    icon = Icons.Filled.Quiz,
                    title = "Quiz unavailable",
                    message = "Return to the module list to continue learning."
                )
            }
            return@Scaffold
        }

        val question = module.quiz.first()
        var selectedIndex by remember { mutableIntStateOf(-1) }
        var submitted by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("knowledge_check_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = module.title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(text = question.prompt, style = MaterialTheme.typography.titleLarge)

            question.options.forEachIndexed { idx, optionText ->
                val isSelected = selectedIndex == idx
                val borderColor = when {
                    submitted && idx == question.correctIndex -> semantic.trustTeal
                    submitted && isSelected && idx != question.correctIndex -> semantic.danger
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> semantic.border
                }
                KavachCard(
                    borderColor = borderColor,
                    onClick = if (!submitted) { { selectedIndex = idx } } else null,
                    modifier = Modifier.testTag("quiz_option_$idx")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = if (!submitted) { { selectedIndex = idx } } else null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = optionText, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            if (submitted) {
                val isCorrect = selectedIndex == question.correctIndex
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isCorrect) semantic.reassuranceContainer else semantic.warningContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isCorrect) "Well spotted!" else "Good learning moment",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) semantic.onReassuranceContainer else semantic.onWarningContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = question.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                KavachPrimaryButton(
                    text = "Done & Return to Academy",
                    modifier = Modifier.testTag("quiz_finish_btn"),
                    onClick = onBack
                )
            } else {
                KavachPrimaryButton(
                    text = "Check Answer",
                    enabled = selectedIndex >= 0,
                    modifier = Modifier.testTag("quiz_submit_btn"),
                    onClick = {
                        submitted = true
                        val score = if (selectedIndex == question.correctIndex) 100 else 50
                        onCompleted(module.id, score)
                    }
                )
            }
        }
    }
}
