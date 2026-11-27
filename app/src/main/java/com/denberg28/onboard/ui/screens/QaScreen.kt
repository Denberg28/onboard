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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.FaqItem
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningModule
import com.denberg28.onboard.model.MemberStage
import com.denberg28.onboard.ui.OnboardUiState
import com.denberg28.onboard.ui.components.SafetyLevelBadge
import com.denberg28.onboard.ui.components.SourceProvenanceCard
import com.denberg28.onboard.ui.components.VerifiedDateBadge
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Targeted Offline Q&A & FAQ screen
// Supports instant keyword search, domain topic filtering, member stage filtering, and bookmarks.
@Composable
fun QaScreen(
    knowledgeBase: KnowledgeBase,
    state: OnboardUiState,
    onQueryChange: (String) -> Unit,
    onSelectTopic: (DomainTopic?) -> Unit,
    onSelectStage: (MemberStage?) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenFaq: (String) -> Unit
) {
    val results = OnboardingEngine.searchFaqs(
        faqs = knowledgeBase.faqs,
        query = state.qaQuery,
        topicFilter = state.qaTopicFilter,
        stageFilter = state.qaStageFilter,
        bookmarkedOnly = state.qaBookmarkedOnly,
        bookmarkedIds = state.progress.bookmarkedFaqIds
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = OnboardSpacing.ScreenHorizontalPadding,
            vertical = OnboardSpacing.ScreenVerticalPadding
        ),
        verticalArrangement = Arrangement.spacedBy(OnboardSpacing.ItemGap)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Drone Club Q&A / FAQ",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Verified offline answers across hardware, power, Betaflight, INAV, ArduPilot, and missions.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = state.qaQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Search e.g. 'wont arm', 'storage voltage', 'uart', 'agl'") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.qaQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    }
                )
            }
        }

        // Stage & Bookmark filters
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.qaBookmarkedOnly,
                        onClick = onToggleBookmarkedOnly,
                        label = { Text("Saved (${state.progress.bookmarkedFaqIds.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = state.qaStageFilter == null,
                        onClick = { onSelectStage(null) },
                        label = { Text("All Stages") }
                    )
                }
                items(MemberStage.entries) { stage ->
                    FilterChip(
                        selected = state.qaStageFilter == stage,
                        onClick = {
                            onSelectStage(if (state.qaStageFilter == stage) null else stage)
                        },
                        label = { Text(stage.displayName) }
                    )
                }
            }
        }

        // Domain topic filters (all 14 drone/club topics)
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.qaTopicFilter == null,
                        onClick = { onSelectTopic(null) },
                        label = { Text("All Topics") }
                    )
                }
                items(DomainTopic.entries) { topic ->
                    FilterChip(
                        selected = state.qaTopicFilter == topic,
                        onClick = {
                            onSelectTopic(if (state.qaTopicFilter == topic) null else topic)
                        },
                        label = { Text(topic.displayName) }
                    )
                }
            }
        }

        item {
            Text(
                text = "${results.size} verified answer(s)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (results.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)) {
                        Text(
                            text = "No matching Q&A entries",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try broader keywords (for example 'battery', 'flip', 'compass', 'dshot') or clear topic/stage filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { faq ->
                val isBookmarked = faq.id in state.progress.bookmarkedFaqIds
                FaqSummaryCard(
                    faq = faq,
                    isBookmarked = isBookmarked,
                    onToggleBookmark = { onToggleBookmark(faq.id) },
                    onClick = { onOpenFaq(faq.id) }
                )
            }
        }
    }
}

@Composable
private fun FaqSummaryCard(
    faq: FaqItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Save FAQ"
                    )
                }
            }

            Text(
                text = faq.shortAnswer,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SafetyLevelBadge(level = faq.safetyLevel)
                Text(
                    text = faq.stage.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

// UI — Detailed Q&A answer view with pitfalls, verified provenance, and direct module jump
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqDetailScreen(
    faq: FaqItem,
    relatedModule: LearningModule?,
    isBookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenRelatedModule: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Verified Q&A") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) "Remove bookmark" else "Save FAQ"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(OnboardSpacing.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(OnboardSpacing.SectionGap)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SafetyLevelBadge(level = faq.safetyLevel)
                        VerifiedDateBadge(lastReviewedDate = faq.lastReviewedDate)
                    }
                    Text(text = faq.question, style = MaterialTheme.typography.headlineSmall)
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Direct Answer",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = faq.shortAnswer,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(text = "Engineering Explanation", style = MaterialTheme.typography.titleMedium)
                        Text(text = faq.detailedAnswer, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (faq.commonPitfalls.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "Common Pitfalls to Avoid", style = MaterialTheme.typography.titleMedium)
                            faq.commonPitfalls.forEach { pitfall ->
                                Text(
                                    text = "• $pitfall",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                SourceProvenanceCard(
                    lastReviewedDate = faq.lastReviewedDate,
                    sources = faq.sources
                )
            }

            if (relatedModule != null) {
                item {
                    Button(
                        onClick = { onOpenRelatedModule(relatedModule.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Study Step ${relatedModule.order}: ${relatedModule.title}")
                    }
                }
            }
        }
    }
}
