package com.denberg28.onboard.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.denberg28.onboard.data.KnowledgeLoadResult
import com.denberg28.onboard.ui.components.NoticeBanner
import com.denberg28.onboard.ui.screens.ClubScreen
import com.denberg28.onboard.ui.screens.FaqDetailScreen
import com.denberg28.onboard.ui.screens.FieldToolsScreen
import com.denberg28.onboard.ui.screens.ModuleDetailScreen
import com.denberg28.onboard.ui.screens.PathScreen
import com.denberg28.onboard.ui.screens.QaScreen
import com.denberg28.onboard.ui.theme.OnboardSpacing

// UI — Root application shell
// Coordinates primary navigation bar, detail routes, system back button, and fatal/recovery states.
@Composable
fun OnboardApp(viewModel: OnboardViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.detailRoute != DetailRoute.None) {
        viewModel.closeDetail()
    }

    val fatalError = state.fatalLoadError
    val kb = state.knowledgeBase

    if (fatalError != null || kb == null) {
        KnowledgeBaseRecoveryScreen(
            error = fatalError ?: KnowledgeLoadResult.Error(
                code = "KB_UNAVAILABLE",
                message = "Local knowledge base did not initialize."
            ),
            onRetry = viewModel::loadInitialData
        )
        return
    }

    when (val route = state.detailRoute) {
        is DetailRoute.ModuleDetail -> {
            val module = kb.modules.firstOrNull { it.id == route.moduleId }
            if (module == null) {
                viewModel.closeDetail()
            } else {
                ModuleDetailScreen(
                    module = module,
                    allModules = kb.modules,
                    progress = state.progress,
                    quizSelections = state.quizSelections[module.id].orEmpty(),
                    quizEvaluation = state.quizEvaluations[module.id],
                    onBack = viewModel::closeDetail,
                    onToggleChecklist = { itemId -> viewModel.toggleModuleChecklistItem(module.id, itemId) },
                    onSelectQuizAnswer = { qId, idx -> viewModel.selectQuizAnswer(module.id, qId, idx) },
                    onSubmitQuiz = { viewModel.submitModuleQuiz(module.id) },
                    onRetryQuiz = { viewModel.resetQuizAttempt(module.id) }
                )
            }
        }
        is DetailRoute.FaqDetail -> {
            val faq = kb.faqs.firstOrNull { it.id == route.faqId }
            if (faq == null) {
                viewModel.closeDetail()
            } else {
                val relatedModule = kb.modules.firstOrNull { it.id == faq.relatedModuleId }
                FaqDetailScreen(
                    faq = faq,
                    relatedModule = relatedModule,
                    isBookmarked = faq.id in state.progress.bookmarkedFaqIds,
                    onBack = viewModel::closeDetail,
                    onToggleBookmark = { viewModel.toggleFaqBookmark(faq.id) },
                    onOpenRelatedModule = { modId -> viewModel.openModule(modId) }
                )
            }
        }
        DetailRoute.None -> {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val icon = when (tab) {
                                MainTab.PATH -> Icons.Default.Route
                                MainTab.QA -> Icons.Default.QuestionAnswer
                                MainTab.TOOLS -> Icons.Default.Build
                                MainTab.CLUB -> Icons.Default.Groups
                            }
                            NavigationBarItem(
                                selected = state.activeTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { Icon(imageVector = icon, contentDescription = tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val notice = state.noticeMessage
                    if (notice != null) {
                        NoticeBanner(message = notice, onDismiss = viewModel::dismissNotice)
                    }

                    when (state.activeTab) {
                        MainTab.PATH -> PathScreen(
                            knowledgeBase = kb,
                            progress = state.progress,
                            onSelectTrack = viewModel::selectTrack,
                            onOpenModule = viewModel::openModule
                        )
                        MainTab.QA -> QaScreen(
                            knowledgeBase = kb,
                            state = state,
                            onQueryChange = viewModel::updateQaQuery,
                            onSelectTopic = viewModel::selectQaTopic,
                            onSelectStage = viewModel::selectQaStage,
                            onToggleBookmarkedOnly = viewModel::toggleQaBookmarkedOnly,
                            onToggleBookmark = viewModel::toggleFaqBookmark,
                            onOpenFaq = viewModel::openFaq
                        )
                        MainTab.TOOLS -> FieldToolsScreen(
                            checklists = kb.fieldChecklists,
                            state = state,
                            onToggleChecklistItem = viewModel::toggleFieldChecklistItem,
                            onResetChecklist = viewModel::resetFieldChecklist,
                            onSelectChemistry = viewModel::selectBatteryChemistry,
                            onSelectCellCount = viewModel::selectCellCount,
                            onCapacityChange = viewModel::updateCapacityInput,
                            onCRatingChange = viewModel::updateCRatingInput,
                            onDrawChange = viewModel::updateEstimatedDrawInput,
                            onSelectAirframe = viewModel::selectSizerAirframe,
                            onSelectMission = viewModel::selectSizerMission,
                            onSelectOperation = viewModel::selectSizerOperation,
                            onAirframeGramsChange = viewModel::updateSizerAirframeGrams,
                            onBatteryGramsChange = viewModel::updateSizerBatteryGrams,
                            onPayloadGramsChange = viewModel::updateSizerPayloadGrams,
                            onThrustPerMotorChange = viewModel::updateSizerThrustPerMotor
                        )
                        MainTab.CLUB -> ClubScreen(
                            knowledgeBase = kb,
                            progress = state.progress,
                            onSelectTrack = viewModel::selectTrack,
                            onResetProgress = viewModel::resetAllProgress
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KnowledgeBaseRecoveryScreen(
    error: KnowledgeLoadResult.Error,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(OnboardSpacing.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Knowledge Base Integrity Error",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "[${error.code}] ${error.message}",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (error.details.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            error.details.take(4).forEach { detail ->
                Text(
                    text = "• $detail",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry Local Load")
        }
    }
}
