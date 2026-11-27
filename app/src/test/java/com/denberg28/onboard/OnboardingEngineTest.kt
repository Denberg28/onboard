package com.denberg28.onboard

import com.denberg28.onboard.data.KnowledgeLoadResult
import com.denberg28.onboard.data.KnowledgeRepository
import com.denberg28.onboard.domain.ModuleStatus
import com.denberg28.onboard.domain.OnboardingEngine
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.KnowledgeBase
import com.denberg28.onboard.model.LearningTrack
import com.denberg28.onboard.model.MemberStage
import com.denberg28.onboard.model.ModuleProgress
import com.denberg28.onboard.model.UserProgress
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Tests — Sequential progression, skill-transfer mastery gating, and targeted Q&A search
class OnboardingEngineTest {

    private lateinit var kb: KnowledgeBase

    @Before
    fun setUp() {
        val file = listOf(
            File("src/main/assets/knowledge_base.json"),
            File("app/src/main/assets/knowledge_base.json")
        ).first { it.exists() }
        val result = KnowledgeRepository { file.readText(Charsets.UTF_8) }.load()
        kb = (result as KnowledgeLoadResult.Success).knowledgeBase
    }

    @Test
    fun sequentialGating_locksDependentModulesUntilBothQuizAndSkillsAreMastered() {
        val mod1 = kb.modules.first { it.id == "mod-01-club-safety-foundations" }
        val mod2 = kb.modules.first { it.id == "mod-02-caap-regulations" }

        val fresh = UserProgress()
        assertEquals(ModuleStatus.AVAILABLE, OnboardingEngine.getModuleStatus(mod1, kb.modules, fresh))
        assertEquals(ModuleStatus.LOCKED, OnboardingEngine.getModuleStatus(mod2, kb.modules, fresh))
        assertEquals(listOf(1), OnboardingEngine.missingPrerequisiteOrders(mod2, kb.modules, fresh))

        // Passing quiz alone without hands-on checklist verification keeps mod1 IN_PROGRESS and mod2 LOCKED
        val quizOnlyProgress = fresh.copy(
            moduleProgress = mapOf(
                mod1.id to ModuleProgress(bestQuizScorePercent = 100, quizPassed = true)
            )
        )
        assertFalse(OnboardingEngine.isModuleMastered(mod1, quizOnlyProgress))
        assertEquals(ModuleStatus.IN_PROGRESS, OnboardingEngine.getModuleStatus(mod1, kb.modules, quizOnlyProgress))
        assertEquals(ModuleStatus.LOCKED, OnboardingEngine.getModuleStatus(mod2, kb.modules, quizOnlyProgress))

        // Completing both quiz AND all hands-on skill checklist items masters mod1 and unlocks mod2
        val masteredMod1 = quizOnlyProgress.copy(
            moduleProgress = mapOf(
                mod1.id to ModuleProgress(
                    completedChecklistIds = mod1.skillTransferChecklist.map { it.id }.toSet(),
                    bestQuizScorePercent = 100,
                    quizPassed = true
                )
            )
        )
        assertTrue(OnboardingEngine.isModuleMastered(mod1, masteredMod1))
        assertEquals(ModuleStatus.MASTERED, OnboardingEngine.getModuleStatus(mod1, kb.modules, masteredMod1))
        assertEquals(ModuleStatus.AVAILABLE, OnboardingEngine.getModuleStatus(mod2, kb.modules, masteredMod1))
        assertEquals(mod2.id, OnboardingEngine.nextRecommendedModule(kb.modules, masteredMod1)?.id)
    }

    @Test
    fun quizEvaluation_enforces80PercentMasteryThreshold() {
        val mod1 = kb.modules.first()
        val allCorrect = mod1.masteryQuiz.associate { it.id to it.correctIndex }
        val perfectEval = OnboardingEngine.evaluateQuiz(mod1, allCorrect)
        assertEquals(100, perfectEval.scorePercent)
        assertTrue(perfectEval.passed)

        val oneWrong = mod1.masteryQuiz.mapIndexed { idx, q ->
            q.id to if (idx == 0) (q.correctIndex + 1) % q.options.size else q.correctIndex
        }.toMap()
        val failEval = OnboardingEngine.evaluateQuiz(mod1, oneWrong)
        assertFalse("2/3 (66%) must not pass 80% threshold", failEval.passed)
    }

    @Test
    fun trackFiltering_includesCoreSafetyPrerequisitesPlusSelectedDiscipline() {
        val fpvModules = OnboardingEngine.modulesForTrack(kb.modules, LearningTrack.FPV_BETAFLIGHT)
        assertTrue(fpvModules.any { it.id == "mod-01-club-safety-foundations" })
        assertTrue(fpvModules.any { it.id == "mod-07-betaflight-setup" })
        assertFalse(fpvModules.any { it.id == "mod-09-ardupilot-architecture" })

        val arduModules = OnboardingEngine.modulesForTrack(kb.modules, LearningTrack.AUTONOMOUS_ARDUPILOT)
        assertTrue(arduModules.any { it.id == "mod-09-ardupilot-architecture" })
        assertTrue(arduModules.any { it.id == "mod-10-mission-planning-ops" })
        assertFalse(arduModules.any { it.id == "mod-07-betaflight-setup" })
    }

    @Test
    fun targetedFaqSearch_ranksRelevantClubQueriesAccurately() {
        val armingResults = OnboardingEngine.searchFaqs(kb.faqs, "betaflight wont arm")
        assertNotNull(armingResults.firstOrNull())
        assertEquals("faq-14-betaflight-wont-arm", armingResults.first().id)

        val storageResults = OnboardingEngine.searchFaqs(kb.faqs, "lipo storage voltage")
        assertEquals("faq-03-lipo-storage-voltage", storageResults.first().id)

        val inavResults = OnboardingEngine.searchFaqs(kb.faqs, "toilet bowl compass")
        assertEquals("faq-17-inav-toilet-bowl", inavResults.first().id)

        val altitudeResults = OnboardingEngine.searchFaqs(
            faqs = kb.faqs,
            query = "amsl",
            topicFilter = DomainTopic.MISSION_PLANNING,
            stageFilter = MemberStage.FIRST_FLIGHT
        )
        assertEquals("faq-19-altitude-frames", altitudeResults.first().id)

        val caapResults = OnboardingEngine.searchFaqs(
            faqs = kb.faqs,
            query = "caap 7kg registration",
            topicFilter = DomainTopic.CAAP_REGULATIONS
        )
        assertEquals("faq-23-caap-7kg-registration", caapResults.first().id)
    }
}
