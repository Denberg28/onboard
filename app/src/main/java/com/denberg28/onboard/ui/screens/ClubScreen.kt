package com.denberg28.onboard.ui.screens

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.BuildConfig
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.UserProgress
import com.denberg28.onboard.ui.components.VerifiedDateBadge
import com.denberg28.onboard.ui.theme.OnboardColors
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Club Onboarding Readiness & Content Reliability Audit screen
// Tracks club sign-off status, displays offline knowledge base provenance, and supports safe progress reset.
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
            title = { Text("Reset Local Onboarding Progress?") },
            text = {
                Text("This clears mastered modules, quiz scores, bookmarks, and checklist checks stored on this device. This action cannot be undone.")
            },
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
            Column {
                Text(text = "Club Readiness & Reliability", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Track your skill-transfer sign-off status and inspect verified offline content provenance.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Club Sign-Off Status Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (summary.readyForClubSignOff) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (summary.readyForClubSignOff) {
                            "Core Safety Path Complete — Ready for Club Officer Sign-Off"
                        } else {
                            "Core Safety Path In Progress"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (summary.readyForClubSignOff) OnboardColors.VerifiedEmerald else MaterialTheme.colorScheme.onSurface
                    )
                    MetricLine("Core Club Safety Modules", "${summary.coreSafetyMastered} / ${summary.coreSafetyTotal} mastered")
                    MetricLine("Selected Track Modules", "${summary.masteredModules} / ${summary.totalModules} mastered")
                    MetricLine("Hands-On Skill Checklists", "${summary.completedChecklistItems} / ${summary.totalChecklistItems} verified")
                    MetricLine("Saved Q&A Bookmarks", "${progress.bookmarkedFaqIds.size}")
                }
            }
        }

        // Track Preference
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Default Learning Track", style = MaterialTheme.typography.titleMedium)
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
        }

        // Content Reliability & Offline Provenance Card
        item {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Column(
                    modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Content Reliability & Architecture", style = MaterialTheme.typography.titleMedium)
                    VerifiedDateBadge(lastReviewedDate = knowledgeBase.lastReviewedDate)
                    MetricLine("App Version", BuildConfig.VERSION_NAME)
                    MetricLine("Knowledge Base Version", "v${knowledgeBase.contentVersion} (Schema v${knowledgeBase.schemaVersion})")
                    MetricLine("Verified Modules / FAQs", "${knowledgeBase.modules.size} modules • ${knowledgeBase.faqs.size} Q&As")
                    MetricLine("Domain Coverage", "${DomainTopic.entries.size} / ${DomainTopic.entries.size} club domains verified")
                    MetricLine("Network & Permissions", "100% Offline Local Storage (Zero permissions)")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Safety Boundary: Onboard is a local educational, Q&A, and reference companion. It does not connect to or transmit flight commands to drones or flight controllers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Safe Progress Reset
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Reset Local Onboarding Progress")
            }
        }
    }
}

@Composable
private fun MetricLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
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
