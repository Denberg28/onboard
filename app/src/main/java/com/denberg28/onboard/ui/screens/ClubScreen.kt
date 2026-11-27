package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.BuildConfig
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.UserProgress
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Club Readiness & Reliability screen
@Composable
fun ClubScreen(
    knowledgeBase: KnowledgeBase,
    progress: UserProgress,
    onSelectTrack: (LearningTrack) -> Unit,
    onResetProgress: () -> Unit
) {
    val summary = OnboardingEngine.summarizeReadiness(knowledgeBase.modules, progress)
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Local Progress?") },
            text = { Text("Clears mastered modules, quiz scores, bookmarks, and checklists on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetProgress()
                    }
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = OnboardSpacing.ScreenHorizontalPadding,
            vertical = OnboardSpacing.ScreenVerticalPadding
        ),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
    ) {
        item {
            Text(text = "Club", style = MaterialTheme.typography.headlineSmall)
        }

        // Compact Sign-Off Readiness card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (summary.readyForClubSignOff) "Ready for Club Sign-Off" else "Core Safety In Progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (summary.readyForClubSignOff) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatColumn("Core", "${summary.coreSafetyMastered}/${summary.coreSafetyTotal}")
                        StatColumn("Track", "${summary.masteredModules}/${summary.totalModules}")
                        StatColumn("Skills", "${summary.completedChecklistItems}/${summary.totalChecklistItems}")
                        StatColumn("Saved", "${progress.bookmarkedFaqIds.size}")
                    }
                }
            }
        }

        // Default Track selector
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

        // Clean Offline Reliability & Provenance summary
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                border = subtleBorder()
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricLine("App", BuildConfig.VERSION_NAME)
                    HorizontalDivider()
                    MetricLine("Knowledge Base", "v${knowledgeBase.contentVersion} · ${knowledgeBase.lastReviewedDate}")
                    HorizontalDivider()
                    MetricLine("Coverage", "${knowledgeBase.modules.size} steps · ${knowledgeBase.faqs.size} Q&As · ${DomainTopic.entries.size} topics")
                    HorizontalDivider()
                    MetricLine("Privacy", "100% Offline · 0 Permissions")
                }
            }
        }

        item {
            Text(
                text = "Reference only — does not connect to or command drones.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { showResetDialog = true }) {
                    Text("Reset Progress", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}
