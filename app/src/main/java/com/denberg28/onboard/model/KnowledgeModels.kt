package com.denberg28.onboard.model

import kotlinx.serialization.Serializable

// Domain — Authoritative topic taxonomy
// Covers all 15 core drone club onboarding domains (hardware, firmware, ops, and CAAP regulations).
// Every entry must have verified learning module and FAQ coverage (enforced by KnowledgeBaseIntegrityTest).
@Serializable
enum class DomainTopic(val displayName: String) {
    ANDROID("Android Field Tools"),
    DRONE("Drone Fundamentals"),
    CAAP_REGULATIONS("CAAP Regulations"),
    DATA("Data & Telemetry"),
    BETAFLIGHT("Betaflight"),
    INAV("INAV"),
    ARDUPILOT("ArduPilot"),
    MISSION_PLANNING("Mission Planning"),
    BATTERY("Battery Safety"),
    FLIGHT_CONTROLLER("Flight Controller"),
    ESC("ESC & Protocols"),
    MOTOR("Motors"),
    PROPELLER("Propellers"),
    FRAME("Frames & Airframe"),
    POWER_MANAGEMENT("Power Management")
}

// Domain — Targeted onboarding tracks
// Allows members to focus on their club flight discipline while preserving shared safety prerequisites.
@Serializable
enum class LearningTrack(val displayName: String, val summary: String) {
    ALL_NEW_MEMBERS(
        displayName = "Core Club Path",
        summary = "Mandatory safety, hardware, power, and telemetry foundations for every member."
    ),
    FPV_BETAFLIGHT(
        displayName = "FPV / Betaflight",
        summary = "Acro, freestyle, and racing multirotors running Betaflight."
    ),
    GPS_INAV(
        displayName = "GPS / INAV",
        summary = "Long-range multirotors and fixed-wing navigation using INAV."
    ),
    AUTONOMOUS_ARDUPILOT(
        displayName = "Autonomous / ArduPilot",
        summary = "Research UAVs, MAVLink ground control, EKF safety, and autonomous missions."
    )
}

// Domain — Member onboarding stage for targeted FAQ filtering
@Serializable
enum class MemberStage(val displayName: String) {
    FIRST_DAY("First Day"),
    BENCH_BUILD("Bench & Build"),
    FIRST_FLIGHT("First Flight"),
    TROUBLESHOOTING("Troubleshooting")
}

// Domain — Content safety criticality
// Controls visual emphasis in lessons and FAQs so safety-critical rules stand out immediately.
@Serializable
enum class SafetyLevel(val label: String) {
    STANDARD("Standard Guidance"),
    CAUTION("Caution — Hardware Risk"),
    CRITICAL("Safety Critical")
}

// Domain — Callout types inside sequential lesson sections
@Serializable
enum class CalloutKind(val label: String) {
    SAFETY("Safety Rule"),
    COMMON_MISTAKE("Common Mistake"),
    FIELD_TIP("Club Field Tip")
}

// Data — Content reliability provenance
// Every module and FAQ cites authoritative sources so club members can verify technical claims.
@Serializable
data class SourceReference(
    val title: String,
    val publisher: String,
    val referenceId: String
)

// Data — Root offline knowledge base schema (app/src/main/assets/knowledge_base.json)
@Serializable
data class KnowledgeBase(
    val schemaVersion: Int,
    val contentVersion: String,
    val lastReviewedDate: String,
    val clubName: String,
    val modules: List<LearningModule>,
    val faqs: List<FaqItem>,
    val fieldChecklists: List<FieldChecklist>
)

// Data — Sequential learning module with prerequisites, skill-transfer checklist, and mastery quiz
@Serializable
data class LearningModule(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val track: LearningTrack,
    val stage: MemberStage,
    val safetyLevel: SafetyLevel,
    val estimatedMinutes: Int,
    val prerequisiteIds: List<String>,
    val topics: List<DomainTopic>,
    val learningObjectives: List<String>,
    val sections: List<LessonSection>,
    val skillTransferChecklist: List<ChecklistItem>,
    val masteryQuiz: List<QuizQuestion>,
    val lastReviewedDate: String,
    val sources: List<SourceReference>
)

@Serializable
data class LessonSection(
    val id: String,
    val heading: String,
    val body: String,
    val keyPoints: List<String>,
    val calloutKind: CalloutKind? = null,
    val calloutText: String? = null
)

@Serializable
data class ChecklistItem(
    val id: String,
    val text: String,
    val verificationHint: String
)

@Serializable
data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

// Data — Targeted Q&A / FAQ entry with reliability metadata and module cross-link
@Serializable
data class FaqItem(
    val id: String,
    val question: String,
    val shortAnswer: String,
    val detailedAnswer: String,
    val commonPitfalls: List<String>,
    val topics: List<DomainTopic>,
    val stage: MemberStage,
    val safetyLevel: SafetyLevel,
    val tags: List<String>,
    val relatedModuleId: String,
    val lastReviewedDate: String,
    val sources: List<SourceReference>
)

// Data — Standalone sequential bench and field safety gate checklists
@Serializable
data class FieldChecklist(
    val id: String,
    val title: String,
    val description: String,
    val safetyLevel: SafetyLevel,
    val items: List<ChecklistItem>
)

// Persistence — Local member onboarding progress (filesDir/onboard_progress.json)
// Versioned schema so future migrations or corruption recovery stay predictable.
@Serializable
data class UserProgress(
    val schemaVersion: Int = CURRENT_PROGRESS_SCHEMA_VERSION,
    val selectedTrack: LearningTrack = LearningTrack.ALL_NEW_MEMBERS,
    val moduleProgress: Map<String, ModuleProgress> = emptyMap(),
    val bookmarkedFaqIds: Set<String> = emptySet(),
    val fieldChecklistChecked: Map<String, Set<String>> = emptyMap()
) {
    companion object {
        const val CURRENT_PROGRESS_SCHEMA_VERSION = 1
    }
}

@Serializable
data class ModuleProgress(
    val completedChecklistIds: Set<String> = emptySet(),
    val bestQuizScorePercent: Int = 0,
    val quizPassed: Boolean = false
)
