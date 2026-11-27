package com.denberg28.onboard.domain

import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.FaqItem
import com.denberg28.onboard.model.LearningModule
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.MemberStage
import com.denberg28.onboard.model.ModuleProgress
import com.denberg28.onboard.model.UserProgress

// Domain — Sequential module mastery status
enum class ModuleStatus(val label: String) {
    LOCKED("Locked"),
    AVAILABLE("Ready"),
    IN_PROGRESS("In Progress"),
    MASTERED("Mastered")
}

// Domain — Quiz attempt evaluation outcome
data class QuizEvaluation(
    val correctCount: Int,
    val totalCount: Int,
    val scorePercent: Int,
    val passed: Boolean,
    val passThresholdPercent: Int
)

// Domain — Aggregate onboarding readiness snapshot
data class OnboardingSummary(
    val totalModules: Int,
    val masteredModules: Int,
    val coreSafetyTotal: Int,
    val coreSafetyMastered: Int,
    val totalChecklistItems: Int,
    val completedChecklistItems: Int,
    val overallPercent: Int,
    val readyForClubSignOff: Boolean
)

// Domain — Core sequential learning, skill transfer, and targeted Q&A search engine
// Pure deterministic logic with zero Android framework dependencies so every rule is JVM-tested.
object OnboardingEngine {

    // Domain — Mastery threshold
    // Edit MASTERY_PASS_PERCENT (0..100) to tighten or relax quiz mastery gating.
    const val MASTERY_PASS_PERCENT = 80

    // Sequential progression — Determine whether all prerequisite modules are mastered
    fun isModuleUnlocked(
        module: LearningModule,
        allModules: List<LearningModule>,
        progress: UserProgress
    ): Boolean {
        if (module.prerequisiteIds.isEmpty()) return true
        val moduleById = allModules.associateBy { it.id }
        return module.prerequisiteIds.all { prereqId ->
            val prereqModule = moduleById[prereqId] ?: return false
            isModuleMastered(prereqModule, progress)
        }
    }

    // Skill transfer rule — Full mastery requires BOTH passing the quiz AND verifying all hands-on steps
    fun isModuleMastered(module: LearningModule, progress: UserProgress): Boolean {
        val state = progress.moduleProgress[module.id] ?: return false
        val allChecklistVerified = module.skillTransferChecklist.all { item ->
            item.id in state.completedChecklistIds
        }
        return state.quizPassed && allChecklistVerified
    }

    fun getModuleStatus(
        module: LearningModule,
        allModules: List<LearningModule>,
        progress: UserProgress
    ): ModuleStatus {
        if (isModuleMastered(module, progress)) return ModuleStatus.MASTERED
        if (!isModuleUnlocked(module, allModules, progress)) return ModuleStatus.LOCKED
        val state = progress.moduleProgress[module.id]
        val hasActivity = state != null && (
            state.completedChecklistIds.isNotEmpty() || state.bestQuizScorePercent > 0
        )
        return if (hasActivity) ModuleStatus.IN_PROGRESS else ModuleStatus.AVAILABLE
    }

    fun missingPrerequisiteOrders(
        module: LearningModule,
        allModules: List<LearningModule>,
        progress: UserProgress
    ): List<Int> {
        val moduleById = allModules.associateBy { it.id }
        return module.prerequisiteIds.mapNotNull { prereqId ->
            val prereq = moduleById[prereqId] ?: return@mapNotNull null
            if (!isModuleMastered(prereq, progress)) prereq.order else null
        }.sorted()
    }

    // Targeted path filtering — Selected track always includes shared Core Club Path prerequisites
    fun modulesForTrack(
        allModules: List<LearningModule>,
        track: LearningTrack
    ): List<LearningModule> {
        val sorted = allModules.sortedBy { it.order }
        return when (track) {
            LearningTrack.ALL_NEW_MEMBERS -> sorted
            else -> sorted.filter {
                it.track == LearningTrack.ALL_NEW_MEMBERS || it.track == track
            }
        }
    }

    // Sequential guidance — Returns the next unlocked unmastered module in the member's track
    fun nextRecommendedModule(
        allModules: List<LearningModule>,
        progress: UserProgress
    ): LearningModule? {
        val trackModules = modulesForTrack(allModules, progress.selectedTrack)
        return trackModules.firstOrNull { module ->
            val status = getModuleStatus(module, allModules, progress)
            status == ModuleStatus.IN_PROGRESS || status == ModuleStatus.AVAILABLE
        }
    }

    // Mastery quiz evaluation — Deterministic percentage score and pass check
    fun evaluateQuiz(
        module: LearningModule,
        selectedAnswers: Map<String, Int>
    ): QuizEvaluation {
        val total = module.masteryQuiz.size
        if (total == 0) {
            return QuizEvaluation(0, 0, 100, true, MASTERY_PASS_PERCENT)
        }
        val correct = module.masteryQuiz.count { question ->
            selectedAnswers[question.id] == question.correctIndex
        }
        val scorePercent = (correct * 100) / total
        return QuizEvaluation(
            correctCount = correct,
            totalCount = total,
            scorePercent = scorePercent,
            passed = scorePercent >= MASTERY_PASS_PERCENT,
            passThresholdPercent = MASTERY_PASS_PERCENT
        )
    }

    fun recordQuizAttempt(
        current: ModuleProgress?,
        evaluation: QuizEvaluation
    ): ModuleProgress {
        val base = current ?: ModuleProgress()
        return base.copy(
            bestQuizScorePercent = maxOf(base.bestQuizScorePercent, evaluation.scorePercent),
            quizPassed = base.quizPassed || evaluation.passed
        )
    }

    fun summarizeReadiness(
        allModules: List<LearningModule>,
        progress: UserProgress
    ): OnboardingSummary {
        val scoped = modulesForTrack(allModules, progress.selectedTrack)
        val mastered = scoped.count { isModuleMastered(it, progress) }

        val coreModules = allModules.filter { it.track == LearningTrack.ALL_NEW_MEMBERS }
        val coreMastered = coreModules.count { isModuleMastered(it, progress) }

        val totalChecklist = scoped.sumOf { it.skillTransferChecklist.size }
        val completedChecklist = scoped.sumOf { module ->
            val doneIds = progress.moduleProgress[module.id]?.completedChecklistIds.orEmpty()
            module.skillTransferChecklist.count { it.id in doneIds }
        }

        val overallPercent = if (scoped.isEmpty()) 0 else (mastered * 100) / scoped.size
        val readyForSignOff = coreModules.isNotEmpty() && coreMastered == coreModules.size

        return OnboardingSummary(
            totalModules = scoped.size,
            masteredModules = mastered,
            coreSafetyTotal = coreModules.size,
            coreSafetyMastered = coreMastered,
            totalChecklistItems = totalChecklist,
            completedChecklistItems = completedChecklist,
            overallPercent = overallPercent,
            readyForClubSignOff = readyForSignOff
        )
    }

    // Targeted Q&A search — Ranks offline FAQs by question, tag, topic, and answer token matches
    fun searchFaqs(
        faqs: List<FaqItem>,
        query: String,
        topicFilter: DomainTopic? = null,
        stageFilter: MemberStage? = null,
        bookmarkedOnly: Boolean = false,
        bookmarkedIds: Set<String> = emptySet()
    ): List<FaqItem> {
        val filtered = faqs.filter { faq ->
            val matchesTopic = topicFilter == null || topicFilter in faq.topics
            val matchesStage = stageFilter == null || faq.stage == stageFilter
            val matchesBookmark = !bookmarkedOnly || faq.id in bookmarkedIds
            matchesTopic && matchesStage && matchesBookmark
        }

        val tokens = query
            .trim()
            .lowercase()
            .split(Regex("""[\s,/+-]+"""))
            .filter { it.length >= 2 }

        if (tokens.isEmpty()) return filtered

        return filtered
            .mapNotNull { faq ->
                val score = scoreFaqMatch(faq, tokens, query.trim().lowercase())
                if (score > 0) faq to score else null
            }
            .sortedWith(
                compareByDescending<Pair<FaqItem, Int>> { it.second }
                    .thenBy { it.first.id }
            )
            .map { it.first }
    }

    private fun scoreFaqMatch(faq: FaqItem, tokens: List<String>, fullQuery: String): Int {
        val qLower = faq.question.lowercase()
        val shortLower = faq.shortAnswer.lowercase()
        val detailLower = faq.detailedAnswer.lowercase()
        val tagsLower = faq.tags.map { it.lowercase() }
        val topicsLower = faq.topics.map { it.displayName.lowercase() }

        var score = 0
        if (fullQuery.length >= 3 && qLower.contains(fullQuery)) {
            score += 30
        }

        var matchedTokenCount = 0
        for (token in tokens) {
            var tokenMatched = false
            if (qLower.contains(token)) {
                score += 12
                tokenMatched = true
            }
            if (tagsLower.any { it.contains(token) }) {
                score += 10
                tokenMatched = true
            }
            if (topicsLower.any { it.contains(token) }) {
                score += 8
                tokenMatched = true
            }
            if (shortLower.contains(token)) {
                score += 6
                tokenMatched = true
            }
            if (detailLower.contains(token)) {
                score += 3
                tokenMatched = true
            }
            if (tokenMatched) matchedTokenCount++
        }

        // Require all tokens to match for multi-word precision when <= 3 words, or at least half otherwise
        val requiredMatches = if (tokens.size <= 2) tokens.size else (tokens.size + 1) / 2
        return if (matchedTokenCount >= requiredMatches) score else 0
    }
}
