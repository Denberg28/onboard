package com.denberg28.onboard.data

import android.content.res.AssetManager
import com.denberg28.onboard.model.DomainTopic
import com.denberg28.onboard.model.KnowledgeBase
import kotlinx.serialization.json.Json

// Data — Knowledge base loading result
// Explicitly models failure so malformed local assets produce a clear recovery state, never a crash.
sealed class KnowledgeLoadResult {
    data class Success(val knowledgeBase: KnowledgeBase) : KnowledgeLoadResult()
    data class Error(val code: String, val message: String, val details: List<String> = emptyList()) : KnowledgeLoadResult()
}

// Data — Authoritative knowledge base integrity validator
// Enforces schema version, unique IDs, prerequisite DAG acyclicity, source provenance,
// and complete coverage of all 14 required drone domains.
object KnowledgeIntegrityValidator {

    const val SUPPORTED_SCHEMA_VERSION = 1
    private val ISO_DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

    fun validate(kb: KnowledgeBase): List<String> {
        val errors = mutableListOf<String>()

        if (kb.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            errors += "Unsupported knowledge base schemaVersion=${kb.schemaVersion}; expected $SUPPORTED_SCHEMA_VERSION."
        }
        if (kb.contentVersion.isBlank()) {
            errors += "Knowledge base contentVersion must not be blank."
        }
        if (!ISO_DATE_REGEX.matches(kb.lastReviewedDate)) {
            errors += "Knowledge base lastReviewedDate '${kb.lastReviewedDate}' must match YYYY-MM-DD."
        }
        if (kb.modules.isEmpty()) {
            errors += "Knowledge base must define at least one learning module."
        }
        if (kb.faqs.isEmpty()) {
            errors += "Knowledge base must define at least one FAQ item."
        }

        val moduleIds = kb.modules.map { it.id }
        val duplicateModuleIds = moduleIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        if (duplicateModuleIds.isNotEmpty()) {
            errors += "Duplicate module IDs: $duplicateModuleIds"
        }
        val moduleIdSet = moduleIds.toSet()

        val orders = kb.modules.map { it.order }
        if (orders.size != orders.toSet().size) {
            errors += "Learning module sequence orders must be unique."
        }

        for (module in kb.modules) {
            if (module.title.isBlank() || module.subtitle.isBlank()) {
                errors += "Module '${module.id}' has blank title or subtitle."
            }
            if (module.estimatedMinutes <= 0) {
                errors += "Module '${module.id}' estimatedMinutes must be positive."
            }
            if (module.topics.isEmpty()) {
                errors += "Module '${module.id}' must declare at least one DomainTopic."
            }
            if (module.sections.isEmpty()) {
                errors += "Module '${module.id}' must contain at least one lesson section."
            }
            if (module.skillTransferChecklist.isEmpty()) {
                errors += "Module '${module.id}' must include at least one skill-transfer checklist item."
            }
            if (module.masteryQuiz.isEmpty()) {
                errors += "Module '${module.id}' must include at least one mastery quiz question."
            }
            if (module.sources.isEmpty()) {
                errors += "Module '${module.id}' must cite at least one authoritative source."
            }
            if (!ISO_DATE_REGEX.matches(module.lastReviewedDate)) {
                errors += "Module '${module.id}' lastReviewedDate '${module.lastReviewedDate}' must match YYYY-MM-DD."
            }

            for (prereq in module.prerequisiteIds) {
                if (prereq !in moduleIdSet) {
                    errors += "Module '${module.id}' references missing prerequisite '$prereq'."
                }
                if (prereq == module.id) {
                    errors += "Module '${module.id}' cannot depend on itself."
                }
            }

            val checklistIds = module.skillTransferChecklist.map { it.id }
            if (checklistIds.size != checklistIds.toSet().size) {
                errors += "Module '${module.id}' has duplicate checklist item IDs."
            }

            for (question in module.masteryQuiz) {
                if (question.options.size < 2) {
                    errors += "Question '${question.id}' in '${module.id}' must have at least 2 options."
                }
                if (question.correctIndex !in question.options.indices) {
                    errors += "Question '${question.id}' in '${module.id}' has out-of-range correctIndex=${question.correctIndex}."
                }
                if (question.explanation.isBlank()) {
                    errors += "Question '${question.id}' in '${module.id}' must include a non-empty explanation."
                }
            }
        }

        // Cycle detection across sequential module prerequisites (DFS 3-color)
        if (hasPrerequisiteCycle(kb)) {
            errors += "Learning module prerequisites contain a cycle."
        }

        val faqIds = kb.faqs.map { it.id }
        val duplicateFaqIds = faqIds.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        if (duplicateFaqIds.isNotEmpty()) {
            errors += "Duplicate FAQ IDs: $duplicateFaqIds"
        }

        for (faq in kb.faqs) {
            if (faq.question.isBlank() || faq.shortAnswer.isBlank() || faq.detailedAnswer.isBlank()) {
                errors += "FAQ '${faq.id}' has blank question, shortAnswer, or detailedAnswer."
            }
            if (faq.topics.isEmpty()) {
                errors += "FAQ '${faq.id}' must declare at least one DomainTopic."
            }
            if (faq.relatedModuleId !in moduleIdSet) {
                errors += "FAQ '${faq.id}' references unknown relatedModuleId '${faq.relatedModuleId}'."
            }
            if (faq.sources.isEmpty()) {
                errors += "FAQ '${faq.id}' must cite at least one authoritative source."
            }
            if (!ISO_DATE_REGEX.matches(faq.lastReviewedDate)) {
                errors += "FAQ '${faq.id}' lastReviewedDate '${faq.lastReviewedDate}' must match YYYY-MM-DD."
            }
        }

        // Domain completeness — verify all 14 required hardware/firmware/club domains are covered
        val coveredModuleTopics = kb.modules.flatMap { it.topics }.toSet()
        val missingModuleTopics = DomainTopic.entries.toSet() - coveredModuleTopics
        if (missingModuleTopics.isNotEmpty()) {
            errors += "Learning modules missing coverage for domains: $missingModuleTopics"
        }

        val coveredFaqTopics = kb.faqs.flatMap { it.topics }.toSet()
        val missingFaqTopics = DomainTopic.entries.toSet() - coveredFaqTopics
        if (missingFaqTopics.isNotEmpty()) {
            errors += "FAQs missing coverage for domains: $missingFaqTopics"
        }

        return errors
    }

    private fun hasPrerequisiteCycle(kb: KnowledgeBase): Boolean {
        val adj = kb.modules.associate { it.id to it.prerequisiteIds }
        val state = mutableMapOf<String, Int>() // 0 = unvisited, 1 = visiting, 2 = visited

        fun dfs(node: String): Boolean {
            state[node] = 1
            for (next in adj[node].orEmpty()) {
                when (state[next] ?: 0) {
                    1 -> return true
                    0 -> if (next in adj && dfs(next)) return true
                }
            }
            state[node] = 2
            return false
        }

        for (id in adj.keys) {
            if ((state[id] ?: 0) == 0 && dfs(id)) return true
        }
        return false
    }
}

// Data — Offline knowledge repository
// Parses JSON string (usable in both JVM tests and Android) or loads from Android assets.
class KnowledgeRepository(
    private val jsonProvider: () -> String
) {
    private val json = Json {
        ignoreUnknownKeys = false
        isLenient = false
        explicitNulls = false
    }

    fun load(): KnowledgeLoadResult {
        val raw = try {
            jsonProvider()
        } catch (ex: Exception) {
            return KnowledgeLoadResult.Error(
                code = "KB_READ_FAILED",
                message = "Could not read local knowledge base asset.",
                details = listOf(ex.message ?: ex.javaClass.simpleName)
            )
        }

        return parseAndValidate(raw)
    }

    fun parseAndValidate(rawJson: String): KnowledgeLoadResult {
        val parsed = try {
            json.decodeFromString<KnowledgeBase>(rawJson)
        } catch (ex: Exception) {
            return KnowledgeLoadResult.Error(
                code = "KB_PARSE_FAILED",
                message = "Local knowledge base JSON is invalid or does not match schema.",
                details = listOf(ex.message ?: ex.javaClass.simpleName)
            )
        }

        val validationErrors = KnowledgeIntegrityValidator.validate(parsed)
        if (validationErrors.isNotEmpty()) {
            return KnowledgeLoadResult.Error(
                code = "KB_INTEGRITY_FAILED",
                message = "Knowledge base failed reliability validation (${validationErrors.size} issue(s)).",
                details = validationErrors
            )
        }

        val normalized = parsed.copy(
            modules = parsed.modules.sortedBy { it.order }
        )
        return KnowledgeLoadResult.Success(normalized)
    }

    companion object {
        const val ASSET_FILE_NAME = "knowledge_base.json"

        fun fromAssets(assets: AssetManager): KnowledgeRepository =
            KnowledgeRepository {
                assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
    }
}
