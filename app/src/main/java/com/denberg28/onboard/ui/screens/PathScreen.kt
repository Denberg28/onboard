package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.ModuleStatus
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningModule
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.UserProgress
import com.denberg28.onboard.ui.components.ModuleStatusBadge
import com.denberg28.onboard.ui.components.SafetyLevelBadge
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Sequential Onboarding Path screen
// Keeps visual hierarchy crisp: progress header, single continue CTA, track chips, and clean step cards.
@Composable
fun PathScreen(
    knowledgeBase: KnowledgeBase,
    progress: UserProgress,
    onSelectTrack: (LearningTrack) -> Unit,
    onOpenModule: (String) -> Unit
) {
    val summary = OnboardingEngine.summarizeReadiness(knowledgeBase.modules, progress)
    val trackModules = OnboardingEngine.modulesForTrack(knowledgeBase.modules, progress.selectedTrack)
    val nextModule = OnboardingEngine.nextRecommendedModule(knowledgeBase.modules, progress)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = OnboardSpacing.ScreenHorizontalPadding,
            vertical = OnboardSpacing.ScreenVerticalPadding
        ),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        // Minimal header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Onboard",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${summary.masteredModules}/${summary.totalModules} mastered",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Focused Next-Step card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = progress.selectedTrack.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${summary.overallPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    LinearProgressIndicator(
                        progress = { summary.overallPercent / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (nextModule != null) {
                        Button(
                            onClick = { onOpenModule(nextModule.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Step ${nextModule.order} · ${nextModule.title}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Track filter chips (no extra label needed)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearningTrack.entries) { track ->
                    FilterChip(
                        selected = progress.selectedTrack == track,
                        onClick = { onSelectTrack(track) },
                        label = { Text(track.displayName) }
                    )
                }
            }
        }

        // Sequential step cards
        items(trackModules, key = { it.id }) { module ->
            val status = OnboardingEngine.getModuleStatus(module, knowledgeBase.modules, progress)
            val missingPrereqNumbers = OnboardingEngine.missingPrerequisiteOrders(module, knowledgeBase.modules, progress)
            val modProg = progress.moduleProgress[module.id]
            val checklistDone = module.skillTransferChecklist.count {
                it.id in (modProg?.completedChecklistIds.orEmpty())
            }

            ModuleStepCard(
                module = module,
                status = status,
                missingPrereqNumbers = missingPrereqNumbers,
                checklistDone = checklistDone,
                bestScore = modProg?.bestQuizScorePercent ?: 0,
                onClick = { onOpenModule(module.id) }
            )
        }
    }
}

@Composable
private fun ModuleStepCard(
    module: LearningModule,
    status: ModuleStatus,
    missingPrereqNumbers: List<Int>,
    checklistDone: Int,
    bestScore: Int,
    onClick: () -> Unit
) {
    val locked = status == ModuleStatus.LOCKED
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
        border = subtleBorder(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = if (locked) 0.7f else 1f)
        )
    ) {
        Row(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Compact step number circle
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(
                        if (locked) MaterialTheme.colorScheme.surfaceVariant
                        else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = module.order.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    ModuleStatusBadge(status = status)
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${module.estimatedMinutes}m · $checklistDone/${module.skillTransferChecklist.size} skills · $bestScore%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SafetyLevelBadge(level = module.safetyLevel)
                }

                if (locked && missingPrereqNumbers.isNotEmpty()) {
                    Text(
                        text = "Requires Step ${missingPrereqNumbers.joinToString(", ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
