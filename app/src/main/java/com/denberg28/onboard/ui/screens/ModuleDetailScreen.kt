package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.ModuleStatus
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.domain.QuizEvaluation
import com.denberg28.onboard.model.LearningModule
import com.denberg28.onboard.model.UserProgress
import com.denberg28.onboard.ui.components.LessonCalloutBox
import com.denberg28.onboard.ui.components.ModuleStatusBadge
import com.denberg28.onboard.ui.components.SafetyLevelBadge
import com.denberg28.onboard.ui.components.SourceProvenanceCard
import com.denberg28.onboard.ui.components.VerifiedDateBadge
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Module detail screen with 3 structured skill-transfer tabs
// Tabs: Learn (verified instruction), Skill Transfer (bench/field checklist), Mastery Check (quiz).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModuleDetailScreen(
    module: LearningModule,
    allModules: List<LearningModule>,
    progress: UserProgress,
    quizSelections: Map<String, Int>,
    quizEvaluation: QuizEvaluation?,
    onBack: () -> Unit,
    onToggleChecklist: (String) -> Unit,
    onSelectQuizAnswer: (String, Int) -> Unit,
    onSubmitQuiz: () -> Unit,
    onRetryQuiz: () -> Unit
) {
    var selectedTabIndex by rememberSaveable(module.id) { mutableIntStateOf(0) }
    val status = OnboardingEngine.getModuleStatus(module, allModules, progress)
    val missingPrereqs = OnboardingEngine.missingPrerequisiteTitles(module, allModules, progress)
    val modProg = progress.moduleProgress[module.id]
    val completedChecklistIds = modProg?.completedChecklistIds.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Step ${module.order}: ${module.title}", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val tabs = listOf(
                "Learn",
                "Skills (${completedChecklistIds.size}/${module.skillTransferChecklist.size})",
                "Quiz"
            )
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> LearnTabContent(
                    module = module,
                    status = status,
                    missingPrereqs = missingPrereqs,
                    onGoToSkills = { selectedTabIndex = 1 }
                )
                1 -> SkillTransferTabContent(
                    module = module,
                    isUnlocked = status != ModuleStatus.LOCKED,
                    missingPrereqs = missingPrereqs,
                    completedIds = completedChecklistIds,
                    onToggle = onToggleChecklist,
                    onGoToQuiz = { selectedTabIndex = 2 }
                )
                2 -> MasteryQuizTabContent(
                    module = module,
                    isUnlocked = status != ModuleStatus.LOCKED,
                    missingPrereqs = missingPrereqs,
                    alreadyPassed = modProg?.quizPassed == true,
                    bestScore = modProg?.bestQuizScorePercent ?: 0,
                    selections = quizSelections,
                    evaluation = quizEvaluation,
                    onSelectAnswer = onSelectQuizAnswer,
                    onSubmit = onSubmitQuiz,
                    onRetry = onRetryQuiz
                )
            }
        }
    }
}

@Composable
private fun LearnTabContent(
    module: LearningModule,
    status: ModuleStatus,
    missingPrereqs: List<String>,
    onGoToSkills: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ModuleStatusBadge(status = status)
                    SafetyLevelBadge(level = module.safetyLevel)
                }
                VerifiedDateBadge(lastReviewedDate = module.lastReviewedDate)
                Text(
                    text = module.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = module.subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (status == ModuleStatus.LOCKED && missingPrereqs.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Read-ahead mode: Complete prerequisites (${missingPrereqs.joinToString(", ")}) before signing off Skills and Mastery Quiz.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Learning Objectives
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Learning Objectives",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    module.learningObjectives.forEach { obj ->
                        Text(
                            text = "• $obj",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        items(module.sections, key = { it.id }) { section ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = section.heading, style = MaterialTheme.typography.titleMedium)
                    Text(text = section.body, style = MaterialTheme.typography.bodyMedium)
                    section.keyPoints.forEach { point ->
                        Text(
                            text = "• $point",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (section.calloutKind != null && section.calloutText != null) {
                        LessonCalloutBox(kind = section.calloutKind, text = section.calloutText)
                    }
                }
            }
        }

        item {
            SourceProvenanceCard(
                lastReviewedDate = module.lastReviewedDate,
                sources = module.sources
            )
        }

        item {
            Button(
                onClick = onGoToSkills,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next: Hands-On Skill Transfer Checklist")
            }
        }
    }
}

@Composable
private fun SkillTransferTabContent(
    module: LearningModule,
    isUnlocked: Boolean,
    missingPrereqs: List<String>,
    completedIds: Set<String>,
    onToggle: (String) -> Unit,
    onGoToQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.ItemGap)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Hands-On Skill Transfer Verification",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Check off each physical bench or field task after demonstrating it safely. Full module mastery requires completing all checklist items AND passing the Mastery Quiz.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isUnlocked && missingPrereqs.isNotEmpty()) {
                    Text(
                        text = "Locked until prerequisites are mastered: ${missingPrereqs.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        items(module.skillTransferChecklist, key = { it.id }) { item ->
            val checked = item.id in completedIds
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isUnlocked) { onToggle(item.id) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        enabled = isUnlocked,
                        onCheckedChange = { onToggle(item.id) }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = item.text, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "How to verify: ${item.verificationHint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onGoToQuiz,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Next: Take Mastery Check Quiz")
            }
        }
    }
}

@Composable
private fun MasteryQuizTabContent(
    module: LearningModule,
    isUnlocked: Boolean,
    missingPrereqs: List<String>,
    alreadyPassed: Boolean,
    bestScore: Int,
    selections: Map<String, Int>,
    evaluation: QuizEvaluation?,
    onSelectAnswer: (String, Int) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mastery Verification Quiz",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Pass requirement: >= ${OnboardingEngine.MASTERY_PASS_PERCENT}% • Best recorded score: $bestScore%" +
                        if (alreadyPassed) " (Passed)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (alreadyPassed) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!isUnlocked && missingPrereqs.isNotEmpty()) {
                    Text(
                        text = "Locked until prerequisites are mastered: ${missingPrereqs.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        if (evaluation != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (evaluation.passed) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (evaluation.passed) {
                                "Passed! ${evaluation.correctCount}/${evaluation.totalCount} (${evaluation.scorePercent}%)"
                            } else {
                                "Score: ${evaluation.correctCount}/${evaluation.totalCount} (${evaluation.scorePercent}%) — Need >= ${evaluation.passThresholdPercent}%"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (evaluation.passed) {
                                "Review explanations below and ensure all Hands-On Skills are checked to unlock the next sequential module."
                            } else {
                                "Review the technical explanations below and retry once ready."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        items(module.masteryQuiz, key = { it.id }) { question ->
            val selectedIdx = selections[question.id]
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = question.prompt, style = MaterialTheme.typography.titleSmall)

                    question.options.forEachIndexed { idx, optionText ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = isUnlocked && evaluation == null) {
                                    onSelectAnswer(question.id, idx)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedIdx == idx,
                                enabled = isUnlocked && evaluation == null,
                                onClick = { onSelectAnswer(question.id, idx) }
                            )
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(start = 6.dp)
                            )
                        }
                    }

                    if (evaluation != null) {
                        val isCorrect = selectedIdx == question.correctIndex
                        Text(
                            text = if (isCorrect) "Correct" else "Expected: ${question.options[question.correctIndex]}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCorrect) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            if (evaluation == null) {
                val allAnswered = module.masteryQuiz.all { it.id in selections }
                Button(
                    onClick = onSubmit,
                    enabled = isUnlocked && allAnswered,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (allAnswered) "Submit Mastery Check" else "Answer All Questions to Submit")
                }
            } else {
                OutlinedButton(
                    onClick = onRetry,
                    enabled = isUnlocked,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retake Quiz")
                }
            }
        }
    }
}
