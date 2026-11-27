package com.denberg28.onboard.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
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
import com.denberg28.onboard.ui.components.subtleBorder
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Minimalist Offline Q&A & FAQ screen
// Prominent search, single primary topic strip, optional collapsible stage filter, and clean answer cards.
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
    var showStageFilters by rememberSaveable { mutableStateOf(false) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Q&A", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${results.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Clean search bar with optional stage filter toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = state.qaQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    placeholder = { Text("Search Betaflight, LiPo, UART, AGL...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.qaQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    }
                )
                IconButton(onClick = { showStageFilters = !showStageFilters }) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Stage filters",
                        tint = if (showStageFilters || state.qaStageFilter != null) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }

        // Primary topic & saved strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.qaTopicFilter == null && !state.qaBookmarkedOnly,
                        onClick = {
                            onSelectTopic(null)
                            if (state.qaBookmarkedOnly) onToggleBookmarkedOnly()
                        },
                        label = { Text("All") }
                    )
                }
                item {
                    FilterChip(
                        selected = state.qaBookmarkedOnly,
                        onClick = onToggleBookmarkedOnly,
                        label = { Text("Saved (${state.progress.bookmarkedFaqIds.size})") }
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

        // Expandable stage filter row (shown on demand or when active)
        if (showStageFilters || state.qaStageFilter != null) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.qaStageFilter == null,
                            onClick = { onSelectStage(null) },
                            label = { Text("Any Stage") }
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
        }

        if (results.isEmpty()) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Text(
                        text = "No matching answers. Try a broader keyword or clear filters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)
                    )
                }
            }
        } else {
            items(results, key = { it.id }) { faq ->
                FaqSummaryCard(
                    faq = faq,
                    isBookmarked = faq.id in state.progress.bookmarkedFaqIds,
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
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
        border = subtleBorder()
    ) {
        Column(
            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.titleSmall,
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SafetyLevelBadge(level = faq.safetyLevel)
                Text(
                    text = faq.stage.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// UI — Minimalist Q&A Detail screen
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
                title = { Text("Q&A", style = MaterialTheme.typography.titleMedium) },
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
                    SafetyLevelBadge(level = faq.safetyLevel)
                    Text(text = faq.question, style = MaterialTheme.typography.headlineSmall)
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius)
                ) {
                    Text(
                        text = faq.shortAnswer,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)
                    )
                }
            }

            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                    border = subtleBorder()
                ) {
                    Text(
                        text = faq.detailedAnswer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(OnboardSpacing.CardInnerPadding)
                    )
                }
            }

            if (faq.commonPitfalls.isNotEmpty()) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(OnboardSpacing.CardCornerRadius),
                        border = subtleBorder()
                    ) {
                        Column(
                            modifier = Modifier.padding(OnboardSpacing.CardInnerPadding),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "Avoid", style = MaterialTheme.typography.titleSmall)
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
                        Text("Step ${relatedModule.order} · ${relatedModule.title}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
