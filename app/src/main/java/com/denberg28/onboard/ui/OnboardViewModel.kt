package com.denberg28.onboard.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.denberg28.onboard.data.KnowledgeLoadResult
import com.denberg28.onboard.data.KnowledgeRepository
import com.denberg28.onboard.data.ProgressLoadResult
import com.denberg28.onboard.data.ProgressStore
import com.denberg28.onboard.domain.AirframeConfig
import com.denberg28.onboard.domain.BatteryChemistry
import com.denberg28.onboard.domain.MissionProfile
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.domain.OperationIntent
import com.denberg28.onboard.domain.QuizEvaluation
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.MemberStage
import com.denberg28.onboard.model.ModuleProgress
import com.denberg28.onboard.model.UserProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// UI — Primary top-level destinations
enum class MainTab(val label: String) {
    PATH("Path"),
    QA("Q&A"),
    TOOLS("Tools"),
    CLUB("Club")
}

// UI — Active detail overlay route (kept flat and predictable for reliable back navigation)
sealed class DetailRoute {
    data object None : DetailRoute()
    data class ModuleDetail(val moduleId: String) : DetailRoute()
    data class FaqDetail(val faqId: String) : DetailRoute()
}

// UI — Single immutable UI state owned exclusively by OnboardViewModel
data class OnboardUiState(
    val knowledgeBase: KnowledgeBase? = null,
    val fatalLoadError: KnowledgeLoadResult.Error? = null,
    val progress: UserProgress = UserProgress(),
    val noticeMessage: String? = null,
    val activeTab: MainTab = MainTab.PATH,
    val detailRoute: DetailRoute = DetailRoute.None,
    // Q&A search and filter state
    val qaQuery: String = "",
    val qaTopicFilter: DomainTopic? = null,
    val qaStageFilter: MemberStage? = null,
    val qaBookmarkedOnly: Boolean = false,
    // Active quiz session state keyed by moduleId
    val quizSelections: Map<String, Map<String, Int>> = emptyMap(),
    val quizEvaluations: Map<String, QuizEvaluation> = emptyMap(),
    // Tools — Battery & Power calculator inputs
    val selectedChemistry: BatteryChemistry = BatteryChemistry.LIPO,
    val selectedCellCount: Int = 6,
    val capacityMahInput: String = "1300",
    val cRatingInput: String = "100",
    val estimatedDrawAmpsInput: String = "35",
    // Tools — Drone Build Sizer & MTOW inputs
    val sizerAirframe: AirframeConfig = AirframeConfig.QUAD,
    val sizerMission: MissionProfile = MissionProfile.GPS_CINEMA,
    val sizerOperation: OperationIntent = OperationIntent.RECREATIONAL,
    val sizerAirframeGramsInput: String = "420",
    val sizerBatteryGramsInput: String = "220",
    val sizerPayloadGramsInput: String = "140",
    val sizerThrustPerMotorGramsInput: String = "1100"
)

// State — Explicit ViewModel owning UI state transitions and local persistence side effects
class OnboardViewModel(
    private val knowledgeRepository: KnowledgeRepository,
    private val progressStore: ProgressStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardUiState())
    val uiState: StateFlow<OnboardUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    fun loadInitialData() {
        when (val kbResult = knowledgeRepository.load()) {
            is KnowledgeLoadResult.Error -> {
                _uiState.update {
                    it.copy(
                        knowledgeBase = null,
                        fatalLoadError = kbResult
                    )
                }
            }
            is KnowledgeLoadResult.Success -> {
                val (loadedProgress, recoveryNotice) = when (val progResult = progressStore.load()) {
                    is ProgressLoadResult.Loaded -> progResult.progress to null
                    is ProgressLoadResult.RecoveredFromCorruption ->
                        progResult.progress to progResult.reason
                }
                _uiState.update {
                    it.copy(
                        knowledgeBase = kbResult.knowledgeBase,
                        fatalLoadError = null,
                        progress = loadedProgress,
                        noticeMessage = recoveryNotice
                    )
                }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, detailRoute = DetailRoute.None) }
    }

    fun openModule(moduleId: String) {
        _uiState.update { it.copy(detailRoute = DetailRoute.ModuleDetail(moduleId)) }
    }

    fun openFaq(faqId: String) {
        _uiState.update { it.copy(detailRoute = DetailRoute.FaqDetail(faqId)) }
    }

    fun closeDetail() {
        _uiState.update { it.copy(detailRoute = DetailRoute.None) }
    }

    fun dismissNotice() {
        _uiState.update { it.copy(noticeMessage = null) }
    }

    fun selectTrack(track: LearningTrack) {
        updateAndPersistProgress { it.copy(selectedTrack = track) }
    }

    // Skill transfer — Toggle a hands-on verification item inside a module
    fun toggleModuleChecklistItem(moduleId: String, itemId: String) {
        updateAndPersistProgress { current ->
            val modProg = current.moduleProgress[moduleId] ?: ModuleProgress()
            val updatedItems = if (itemId in modProg.completedChecklistIds) {
                modProg.completedChecklistIds - itemId
            } else {
                modProg.completedChecklistIds + itemId
            }
            val updatedMap = current.moduleProgress + (moduleId to modProg.copy(completedChecklistIds = updatedItems))
            current.copy(moduleProgress = updatedMap)
        }
    }

    // Mastery quiz — Record radio-button selection for a question
    fun selectQuizAnswer(moduleId: String, questionId: String, optionIndex: Int) {
        _uiState.update { state ->
            val currentForModule = state.quizSelections[moduleId].orEmpty()
            val updatedForModule = currentForModule + (questionId to optionIndex)
            state.copy(
                quizSelections = state.quizSelections + (moduleId to updatedForModule),
                quizEvaluations = state.quizEvaluations - moduleId
            )
        }
    }

    fun submitModuleQuiz(moduleId: String) {
        val state = _uiState.value
        val module = state.knowledgeBase?.modules?.firstOrNull { it.id == moduleId } ?: return
        val answers = state.quizSelections[moduleId].orEmpty()
        val evaluation = OnboardingEngine.evaluateQuiz(module, answers)

        _uiState.update {
            it.copy(quizEvaluations = it.quizEvaluations + (moduleId to evaluation))
        }

        updateAndPersistProgress { current ->
            val existing = current.moduleProgress[moduleId]
            val updatedMod = OnboardingEngine.recordQuizAttempt(existing, evaluation)
            current.copy(moduleProgress = current.moduleProgress + (moduleId to updatedMod))
        }
    }

    fun resetQuizAttempt(moduleId: String) {
        _uiState.update {
            it.copy(
                quizSelections = it.quizSelections - moduleId,
                quizEvaluations = it.quizEvaluations - moduleId
            )
        }
    }

    // Q&A Search & Filtering
    fun updateQaQuery(query: String) {
        _uiState.update { it.copy(qaQuery = query) }
    }

    fun selectQaTopic(topic: DomainTopic?) {
        _uiState.update { it.copy(qaTopicFilter = topic) }
    }

    fun selectQaStage(stage: MemberStage?) {
        _uiState.update { it.copy(qaStageFilter = stage) }
    }

    fun toggleQaBookmarkedOnly() {
        _uiState.update { it.copy(qaBookmarkedOnly = !it.qaBookmarkedOnly) }
    }

    fun toggleFaqBookmark(faqId: String) {
        updateAndPersistProgress { current ->
            val updated = if (faqId in current.bookmarkedFaqIds) {
                current.bookmarkedFaqIds - faqId
            } else {
                current.bookmarkedFaqIds + faqId
            }
            current.copy(bookmarkedFaqIds = updated)
        }
    }

    // Field Tools — Interactive Bench & Pre-Flight checklists
    fun toggleFieldChecklistItem(checklistId: String, itemId: String) {
        updateAndPersistProgress { current ->
            val checked = current.fieldChecklistChecked[checklistId].orEmpty()
            val updated = if (itemId in checked) checked - itemId else checked + itemId
            current.copy(fieldChecklistChecked = current.fieldChecklistChecked + (checklistId to updated))
        }
    }

    fun resetFieldChecklist(checklistId: String) {
        updateAndPersistProgress { current ->
            current.copy(fieldChecklistChecked = current.fieldChecklistChecked - checklistId)
        }
    }

    // Field Tools — Battery & Power calculators
    fun selectBatteryChemistry(chemistry: BatteryChemistry) {
        _uiState.update { it.copy(selectedChemistry = chemistry) }
    }

    fun selectCellCount(cells: Int) {
        _uiState.update { it.copy(selectedCellCount = cells) }
    }

    fun updateCapacityInput(value: String) {
        _uiState.update { it.copy(capacityMahInput = value.filter { ch -> ch.isDigit() }.take(5)) }
    }

    fun updateCRatingInput(value: String) {
        _uiState.update { it.copy(cRatingInput = value.filter { ch -> ch.isDigit() }.take(3)) }
    }

    fun updateEstimatedDrawInput(value: String) {
        val sanitized = value.filter { ch -> ch.isDigit() || ch == '.' }.take(6)
        _uiState.update { it.copy(estimatedDrawAmpsInput = sanitized) }
    }

    // Tools — Drone Build Sizer & MTOW inputs
    fun selectSizerAirframe(airframe: AirframeConfig) {
        _uiState.update { it.copy(sizerAirframe = airframe) }
    }

    fun selectSizerMission(mission: MissionProfile) {
        _uiState.update { it.copy(sizerMission = mission) }
    }

    fun selectSizerOperation(operation: OperationIntent) {
        _uiState.update { it.copy(sizerOperation = operation) }
    }

    fun updateSizerAirframeGrams(value: String) {
        _uiState.update { it.copy(sizerAirframeGramsInput = value.filter { ch -> ch.isDigit() }.take(5)) }
    }

    fun updateSizerBatteryGrams(value: String) {
        _uiState.update { it.copy(sizerBatteryGramsInput = value.filter { ch -> ch.isDigit() }.take(5)) }
    }

    fun updateSizerPayloadGrams(value: String) {
        _uiState.update { it.copy(sizerPayloadGramsInput = value.filter { ch -> ch.isDigit() }.take(5)) }
    }

    fun updateSizerThrustPerMotor(value: String) {
        _uiState.update { it.copy(sizerThrustPerMotorGramsInput = value.filter { ch -> ch.isDigit() }.take(5)) }
    }

    // Club Profile — Explicit safe progress reset
    fun resetAllProgress() {
        progressStore.reset()
            .onSuccess { clean ->
                _uiState.update {
                    it.copy(
                        progress = clean,
                        quizSelections = emptyMap(),
                        quizEvaluations = emptyMap(),
                        noticeMessage = "Local onboarding progress has been reset."
                    )
                }
            }
            .onFailure { err ->
                _uiState.update {
                    it.copy(noticeMessage = "Failed to reset progress: ${err.message ?: "storage error"}")
                }
            }
    }

    private fun updateAndPersistProgress(transform: (UserProgress) -> UserProgress) {
        val updated = transform(_uiState.value.progress)
        _uiState.update { it.copy(progress = updated) }
        progressStore.save(updated).onFailure { err ->
            _uiState.update {
                it.copy(noticeMessage = "Progress updated in memory, but local save failed: ${err.message ?: "I/O error"}")
            }
        }
    }

    companion object {
        fun factory(
            knowledgeRepository: KnowledgeRepository,
            progressStore: ProgressStore
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OnboardViewModel(knowledgeRepository, progressStore) as T
            }
        }
    }
}
