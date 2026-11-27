# Onboard Architecture & Specification

## 1. Scope, Assumptions & Baseline

- **Repository**: `Denberg28/onboard` (public, initialized from empty repository baseline; note user prompt contained a minor owner duplication typo `Denberg28/Denberg28/onboard`, resolved to mounted repo `Denberg28/onboard`).
- **Platform**: Native Android (Kotlin + Jetpack Compose + Material 3), `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`.
- **Storage**: 100% local offline-first. Zero internet, Bluetooth, USB, or location permissions declared in `AndroidManifest.xml`.
- **Assumptions (reversible defaults)**:
  - Package ID: `com.denberg28.onboard` (debug builds append `.debug` so candidates install alongside release builds).
  - Semantic versioning starting at `0.1.0-rc.1` (`versionCode = 1`).
  - Mastery quiz passing threshold set at `>= 80%` (`OnboardingEngine.MASTERY_PASS_PERCENT`), combined with 100% completion of each module's hands-on skill-transfer checklist to earn `MASTERED` status.

## 2. User Flow & MVP Boundaries

### Primary User Flow
1. **Select Target Track** (`Path` tab): New member starts on `Core Club Path` or focuses on `FPV / Betaflight`, `GPS / INAV`, or `Autonomous / ArduPilot` (all tracks retain shared Core safety prerequisites).
2. **Sequential Learning & Skill Transfer** (`ModuleDetailScreen`):
   - **Learn**: Verified instruction, safety/mistake/tip callouts, and authoritative source citations.
   - **Skills**: Hands-on bench/field checklist items verified in person.
   - **Quiz**: Scenario-based mastery quiz (`>= 80%` required) with per-question explanations.
   - Completing both unlocks dependent sequential modules.
3. **Targeted Q&A / FAQ** (`Q&A` tab → `FaqDetailScreen`): Instant offline search + stage/topic/bookmark filters → direct answer, engineering rationale, common pitfalls, verified sources, and one-tap jump into the related sequential module.
4. **Bench & Field Execution** (`Field Tools` tab): Interactive **Bench Power-Up Gate** and **Pre-Flight Field Gate** checklists + deterministic **Battery Voltage Reference** (1S–6S) + **Power & Current Headroom Estimator**.
5. **Club Readiness Audit** (`Club` tab): Officer sign-off summary, knowledge-base provenance version/date, and confirmed progress reset.

### MVP Non-Goals
- No cloud backend, user accounts, analytics, or telemetry uploads.
- No direct MAVLink, MSP, Bluetooth, USB OTG, or RF control connection to physical flight controllers or drones.
- No speculative frameworks (no Hilt/Dagger, Room, Retrofit, or multi-module boilerplate).

## 3. Module Responsibilities & State Ownership

| Layer | File(s) | Responsibility & Side Effects |
| --- | --- | --- |
| Models | `model/KnowledgeModels.kt` | Pure immutable `@Serializable` schemas for `KnowledgeBase` and `UserProgress`. |
| Content Repository | `data/KnowledgeRepository.kt` | Loads `assets/knowledge_base.json`, parses strictly (`ignoreUnknownKeys = false`), and runs `KnowledgeIntegrityValidator` (schema version, unique IDs, prerequisite DAG acyclicity, source provenance, 14-domain coverage). |
| Local Persistence | `data/ProgressStore.kt` | Atomic write (`*.tmp` + `Files.move`) to `filesDir/onboard_progress.json`, version check, and automatic `.corrupt.bak` recovery on malformed files. |
| Domain Engine | `domain/OnboardingEngine.kt` | Pure deterministic prerequisite gating, mastery grading, readiness summary, and weighted offline FAQ search. Zero Android dependencies. |
| Safety Calculators | `domain/SafetyCalculators.kt` | Single authoritative definition of `BatteryChemistry` per-cell limits and conservative 80%-derated power budget math. Pure & bounded. |
| UI State | `ui/OnboardViewModel.kt` | Single owner of `StateFlow<OnboardUiState>`; coordinates domain calls and `ProgressStore` side effects. |
| UI Theme & Screens | `ui/theme/Theme.kt`, `ui/OnboardApp.kt`, `ui/screens/*.kt` | Material 3 Light/Dark UI rendering immutable `OnboardUiState`. |

## 4. Failure & Recovery Behavior

- **Malformed or missing `knowledge_base.json`**: `KnowledgeRepository.load()` returns `KnowledgeLoadResult.Error` with diagnostic error code (`KB_READ_FAILED`, `KB_PARSE_FAILED`, `KB_INTEGRITY_FAILED`). `OnboardApp` renders `KnowledgeBaseRecoveryScreen` with retry button (never crashes).
- **Missing `onboard_progress.json`**: Treated as fresh member state (`UserProgress()`).
- **Corrupted or incompatible-schema `onboard_progress.json`**: Backed up to `onboard_progress.json.corrupt.bak`, safely reset to defaults, and surfaced via a non-blocking `NoticeBanner`.
- **Storage write failure**: UI state remains responsive; non-blocking warning notice explains the I/O failure.
- **Invalid calculator inputs**: Out-of-bounds cell counts (`<1` or `>6`) or power parameters return `null` and show clear inline bounds guidance.

## 5. Physical Control & Hardware Safety Boundary

`Onboard` is strictly an offline educational, onboarding, Q&A, and reference Android application. It declares **zero** network, USB, Bluetooth, or radio permissions and **never** commands, arms, or communicates with physical flight controllers, ESCs, motors, or transmitters. Therefore, physical actuator authority, RF watchdogs, and propulsion HIL (AGENTS.md Sections 6–7) are **N/A** at runtime. On-device Android installation, lifecycle, and visual/UI smoke testing remain required before promoting a test candidate (`-rc.N`) to a stable release.

## 6. Knowledge Base JSON Schema (`app/src/main/assets/knowledge_base.json`)

JSON does not support inline comments; structural rules are enforced automatically by `KnowledgeIntegrityValidator` and `KnowledgeBaseIntegrityTest`:
- `schemaVersion`: Must equal `1`.
- `lastReviewedDate`: ISO `YYYY-MM-DD` on root, every module, and every FAQ.
- `modules`: Unique `id` and `order`, acyclic `prerequisiteIds`, non-empty `sections`, `skillTransferChecklist`, `masteryQuiz` (valid `correctIndex` + non-empty `explanation`), and `sources`.
- `faqs`: Unique `id`, valid `relatedModuleId`, non-empty `sources`, `topics`, and `stage`.
- Domain completeness: Every `DomainTopic` (all 14) must appear in at least one module AND at least one FAQ.
