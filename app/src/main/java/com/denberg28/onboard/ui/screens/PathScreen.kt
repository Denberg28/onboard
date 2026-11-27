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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.ModuleStatus
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningModule
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.UserProgress
import com.denberg28.onboard.ui.components.ModuleStatusBadge
import com.denberg28.onboard.ui.components.SafetyLevelBadge
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Sequential Onboarding Path screen
// Displays targeted track selection, overall skill-transfer progress, next recommended step,
// and the ordered prerequisite-gated module list.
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
        item {
            Column {
                Text(
                    text = "Onboard",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${knowledgeBase.clubName} • Offline Verified v${knowledgeBase.contentVersion}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // UI — Onboarding readiness summary card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)) {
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
                            text = "${summary.masteredModules}/${summary.totalModules} Mastered",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = progress.selectedTrack.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { summary.overallPercent / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hands-on skills verified: ${summary.completedChecklistItems}/${summary.totalChecklistItems}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (nextModule != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenModule(nextModule.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continue Step ${nextModule.order}: ${nextModule.title}")
                        }
                    }
                }
            }
        }

        // UI — Target discipline selector chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Target Learning Track",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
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
        }

        item {
            Text(
                text = "Sequential Modules",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(trackModules, key = { it.id }) { module ->
            val status = OnboardingEngine.getModuleStatus(module, knowledgeBase.modules, progress)
            val missingPrereqs = OnboardingEngine.missingPrerequisiteTitles(module, knowledgeBase.modules, progress)
            val modProg = progress.moduleProgress[module.id]
            val checklistDone = module.skillTransferChecklist.count {
                it.id in (modProg?.completedChecklistIds.orEmpty())
            }

            ModuleSequenceCard(
                module = module,
                status = status,
                missingPrereqs = missingPrereqs,
                checklistDone = checklistDone,
                bestScore = modProg?.bestQuizScorePercent ?: 0,
                onClick = { onOpenModule(module.id) }
            )
        }
    }
}

@Composable
private fun ModuleSequenceCard(
    module: LearningModule,
    status: ModuleStatus,
    missingPrereqs: List<String>,
    checklistDone: Int,
    bestScore: Int,
    onClick: () -> Unit
) {
    val cardAlpha = if (status == ModuleStatus.LOCKED) 0.72f else 1f
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = cardAlpha)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Step ${module.order} • ${module.estimatedMinutes} min",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                ModuleStatusBadge(status = status)
            }

            Text(
                text = module.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = module.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SafetyLevelBadge(level = module.safetyLevel)
                Text(
                    text = "Skills $checklistDone/${module.skillTransferChecklist.size} • Quiz $bestScore%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (status == ModuleStatus.LOCKED && missingPrereqs.isNotEmpty()) {
                Text(
                    text = "Complete first to unlock mastery: ${missingPrereqs.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
