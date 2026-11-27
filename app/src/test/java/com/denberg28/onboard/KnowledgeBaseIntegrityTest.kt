package com.denberg28.onboard

import com.denberg28.onboard.data.KnowledgeIntegrityValidator
import com.denberg28.onboard.data.KnowledgeLoadResult
import com.denberg28.onboard.data.KnowledgeRepository
import com.denberg28.onboard.model.DomainTopic
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests — Content accuracy, schema integrity, and 14-domain coverage
// Runs directly against the shipped app/src/main/assets/knowledge_base.json asset.
class KnowledgeBaseIntegrityTest {

    private fun locateAssetFile(): File {
        val candidates = listOf(
            File("src/main/assets/knowledge_base.json"),
            File("app/src/main/assets/knowledge_base.json")
        )
        return candidates.firstOrNull { it.exists() }
            ?: error("Could not locate knowledge_base.json from working dir: ${File(".").absolutePath}")
    }

    @Test
    fun shippedKnowledgeBase_passesAllIntegrityAndDomainCoverageChecks() {
        val assetFile = locateAssetFile()
        val repo = KnowledgeRepository { assetFile.readText(Charsets.UTF_8) }

        val result = repo.load()
        assertTrue(
            "Expected Success but got: $result",
            result is KnowledgeLoadResult.Success
        )

        val kb = (result as KnowledgeLoadResult.Success).knowledgeBase
        assertEquals(11, kb.modules.size)
        assertTrue("Expected at least 25 verified FAQs", kb.faqs.size >= 25)
        assertTrue("Expected at least 2 field safety checklists", kb.fieldChecklists.size >= 2)

        // Verify all 15 required domains (incl. CAAP Regulations) appear in both modules and FAQs
        val moduleTopics = kb.modules.flatMap { it.topics }.toSet()
        val faqTopics = kb.faqs.flatMap { it.topics }.toSet()
        assertEquals(DomainTopic.entries.toSet(), moduleTopics)
        assertEquals(DomainTopic.entries.toSet(), faqTopics)

        // Verify strict ascending order 1..N
        assertEquals((1..kb.modules.size).toList(), kb.modules.map { it.order })
    }

    @Test
    fun malformedJson_returnsTypedParseErrorInsteadOfThrowing() {
        val repo = KnowledgeRepository { "{ invalid json" }
        val result = repo.load()

        assertTrue(result is KnowledgeLoadResult.Error)
        val error = result as KnowledgeLoadResult.Error
        assertEquals("KB_PARSE_FAILED", error.code)
    }

    @Test
    fun cyclicPrerequisites_areDetectedAndRejected() {
        val assetFile = locateAssetFile()
        val validRepo = KnowledgeRepository { assetFile.readText(Charsets.UTF_8) }
        val kb = (validRepo.load() as KnowledgeLoadResult.Success).knowledgeBase

        // Inject cycle: module 1 depends on module 2 (which already depends on module 1)
        val cyclicModules = kb.modules.map { mod ->
            if (mod.id == "mod-01-club-safety-foundations") {
                mod.copy(prerequisiteIds = listOf("mod-02-frame-motors-props"))
            } else {
                mod
            }
        }
        val errors = KnowledgeIntegrityValidator.validate(kb.copy(modules = cyclicModules))
        assertTrue(
            "Expected prerequisite cycle error, got: $errors",
            errors.any { it.contains("cycle", ignoreCase = true) }
        )
    }
}
