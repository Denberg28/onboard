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
import androidx.compose.material3.OutlinedCard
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
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Module Detail screen (Learn · Skills · Quiz)
// Reduces instructional preamble while keeping complete verified content, checklists, and mastery checks.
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
    val missingPrereqSteps = OnboardingEngine.missingPrerequisiteOrders(module, allModules, progress)
    val modProg = progress.moduleProgress[module.id]
    val completedChecklistIds = modProg?.completedChecklistIds.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Step ${module.order}", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    BoxStatusAction(status = status)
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
                "Skills ${completedChecklistIds.size}/${module.skillTransferChecklist.size}",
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
                    isLocked = status == ModuleStatus.LOCKED,
                    missingPrereqSteps = missingPrereqSteps,
                    onGoToSkills = { selectedTabIndex = 1 }
                )
                1 -> SkillTransferTabContent(
                    module = module,
                    isUnlocked = status != ModuleStatus.LOCKED,
                    missingPrereqSteps = missingPrereqSteps,
                    completedIds = completedChecklistIds,
                    onToggle = onToggleChecklist,
                    onGoToQuiz = { selectedTabIndex = 2 }
                )
                2 -> MasteryQuizTabContent(
                    module = module,
                    isUnlocked = status != ModuleStatus.LOCKED,
                    missingPrereqSteps = missingPrereqSteps,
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
private fun BoxStatusAction(status: ModuleStatus) {
    Row(modifier = Modifier.padding(end = 12.dp)) {
        ModuleStatusBadge(status = status)
    }
}

@Composable
private fun LearnTabContent(
    module: LearningModule,
    isLocked: Boolean,
    missingPrereqSteps: List<Int>,
    onGoToSkills: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = module.title, style = MaterialTheme.typography.headlineSmall)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${module.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SafetyLevelBadge(level = module.safetyLevel)
                }
                if (isLocked && missingPrereqSteps.isNotEmpty()) {
                    Text(
                        text = "Preview only · Complete Step ${missingPrereqSteps.joinToString(", ")} to unlock sign-off",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        items(module.sections, key = { it.id }) { section ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                border = subtleBorder()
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
                Text("Skills Checklist")
            }
        }
    }
}

@Composable
private fun SkillTransferTabContent(
    module: LearningModule,
    isUnlocked: Boolean,
    missingPrereqSteps: List<Int>,
    completedIds: Set<String>,
    onToggle: (String) -> Unit,
    onGoToQuiz: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.ItemGap)
    ) {
        if (!isUnlocked && missingPrereqSteps.isNotEmpty()) {
            item {
                Text(
                    text = "Locked · Complete Step ${missingPrereqSteps.joinToString(", ")} first",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        items(module.skillTransferChecklist, key = { it.id }) { item ->
            val checked = item.id in completedIds
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = isUnlocked) { onToggle(item.id) },
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                border = subtleBorder()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = checked,
                        enabled = isUnlocked,
                        onCheckedChange = { onToggle(item.id) }
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = item.text, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = item.verificationHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onGoToQuiz,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Mastery Quiz")
            }
        }
    }
}

@Composable
private fun MasteryQuizTabContent(
    module: LearningModule,
    isUnlocked: Boolean,
    missingPrereqSteps: List<Int>,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pass ≥ ${OnboardingEngine.MASTERY_PASS_PERCENT}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (alreadyPassed) "Passed · Best $bestScore%" else "Best $bestScore%",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (alreadyPassed) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isUnlocked && missingPrereqSteps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Locked · Complete Step ${missingPrereqSteps.joinToString(", ")} first",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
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
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius)
                ) {
                    Text(
                        text = if (evaluation.passed) {
                            "Passed · ${evaluation.correctCount}/${evaluation.totalCount} (${evaluation.scorePercent}%)"
                        } else {
                            "${evaluation.correctCount}/${evaluation.totalCount} (${evaluation.scorePercent}%) · Need ≥ ${evaluation.passThresholdPercent}%"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)
                    )
                }
            }
        }

        items(module.masteryQuiz, key = { it.id }) { question ->
            val selectedIdx = selections[question.id]
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                border = subtleBorder()
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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
                            text = if (isCorrect) "Correct" else "Answer: ${question.options[question.correctIndex]}",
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
                    Text("Submit")
                }
            } else {
                OutlinedButton(
                    onClick = onRetry,
                    enabled = isUnlocked,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retake")
                }
            }
        }
    }
}
