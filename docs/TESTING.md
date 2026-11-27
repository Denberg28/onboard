# Testing, QA Gates & Verification Evidence

## 1. Declared QA Gates

| Gate | Scope | Required Command / Procedure | Applicability |
| --- | --- | --- | --- |
| **Gate A — Source / Build** | Gradle build, Kotlin compilation, Android Lint static analysis, no secrets committed | `./gradlew lintDebug assembleDebug assembleRelease` | Required |
| **Gate B — Behavior & Content Reliability** | Sequential prerequisite gating, mastery threshold (`>=80%`), skill-transfer requirement, Q&A search ranking, calculator bounds, `knowledge_base.json` schema/DAG/provenance/14-domain coverage | `./gradlew testDebugUnitTest` | Required |
| **Gate C — Regression & Persistence** | Atomic local progress round-trip, corrupt JSON backup/recovery, schema mismatch recovery, safe reset | `./gradlew testDebugUnitTest` (`ProgressStoreTest`, `OnboardingEngineTest`) | Required |
| **Gate D — Integration** | Asset loading through `KnowledgeRepository`, ViewModel wiring, ProGuard/R8 release shrinking with Kotlinx Serialization models | `./gradlew assembleRelease` + unit tests | Required |
| **Gate E — Hardware / Device Validation** | Physical propulsion/RF HIL is **N/A** (app does not command drones). **On-device Android smoke test** (install, dark/light UI, rotation, process death persistence, offline airplane mode) is **Required** before Stable Release. | Runnable ADB procedure in Section 3 below | On-Device Required; Propulsion HIL N/A |
| **Gate F — Delivery** | Versioned APK artifacts + SHA-256 checksums + changelog + install/rollback docs | Packaging & SHA-256 verification | Required |

## 2. Critical Regression Suite

- `KnowledgeBaseIntegrityTest`: Verifies shipped `knowledge_base.json` parses strictly, contains zero integrity errors, covers all 14 `DomainTopic` entries in both modules and FAQs, has strictly ordered modules, and detects cyclic prerequisites & malformed JSON.
- `OnboardingEngineTest`: Verifies sequential prerequisite locking, dual mastery rule (quiz pass + hands-on checklist), 80% threshold enforcement, discipline track filtering, and ranked offline FAQ lookup.
- `SafetyCalculatorsTest`: Verifies exact 6S LiPo voltage limits (`25.20V` full / `23.10V` storage / `21.00V` land / `18.00V` damage), invalid cell bounds rejection, and 80%-derated power budget classification.
- `ProgressStoreTest`: Verifies atomic JSON persistence round-trip, corrupt file backup (`.corrupt.bak`) + non-crashing recovery, and reset.

## 3. Runnable On-Device Android Smoke Procedure (Gate E)

Because no physical Android device or KVM emulator is attached in the cloud build VM, run this checklist on a real Android device (API 26–35) before promoting `0.1.0-rc.1` to `0.1.0` stable:

1. **Install Candidate APK**:
   ```bash
   adb install -r dist/onboard-0.1.0-rc.1-<commit>-debug.apk
   ```
2. **Offline Mode Verification**: Enable Airplane Mode on the device. Launch **Onboard**. Confirm all 10 modules, 22 FAQs, checklists, and calculators load instantaneously with zero permission prompts.
3. **Sequential Skill-Transfer Flow**:
   - Confirm Step 1 is `Ready` and Step 2 is `Locked`.
   - Open Step 1 -> verify `Learn` content & source citations -> check all 3 items in `Skills` -> pass `Quiz` (`3/3 = 100%`).
   - Return to `Path` -> confirm Step 1 is `Mastered` and Step 2 (`Frame, Motors & Propellers`) and Step 3 (`LiPo & Li-Ion Battery Mastery`) are now `Ready`.
4. **Q&A Search & Module Cross-Link**:
   - Open `Q&A` tab -> search `"wont arm"` -> confirm Betaflight Arming Disable Flags ranks #1 -> tap bookmark -> open detail -> tap `"Study Step 7..."` and verify navigation to Module 7.
5. **Field Tools & Calculators**:
   - Open `Field Tools` -> check off Bench Power-Up Gate items -> verify `6S LiPo` displays `25.2 V` full / `23.1 V` storage / `21.0 V` land -> enter `1300 mAh / 100 C / 120 A` and verify `OVERLOAD` warning.
6. **Lifecycle, Rotation & Persistence**:
   - Rotate screen to landscape and back; switch system Dark/Light theme and verify text contrast.
   - Force-stop the app (`adb shell am force-stop com.denberg28.onboard.debug`), relaunch, and verify mastered modules, bookmarks, and checklist states persisted cleanly.

## 4. Recorded Verification Evidence (`0.1.0-rc.1`)

- **Date / Environment**: 2026-11-27 | Ubuntu 24.04 Linux x86_64 | OpenJDK 21.0.13 | Gradle Wrapper 8.8 | AGP 8.6.1 | Kotlin 2.0.21 | Android SDK 35 (`compileSdk=35`, `targetSdk=35`, `minSdk=26`)

| Gate | Status | Evidence Label | Command / Observed Result |
| --- | --- | --- | --- |
| **Gate A — Source / Build** | **PASS** | build verified | `./gradlew lintDebug assembleDebug assembleRelease` -> `BUILD SUCCESSFUL`; `lintDebug`: 0 errors, 7 non-blocking advisory warnings (5 pinned Gradle deps, 1 targetSdk 35 vs 36, 1 legacy backup advisory); secret scan clean. |
| **Gate B — Behavior & Content Reliability** | **PASS** | simulator/JVM tested | `./gradlew testDebugUnitTest` -> **13/13 tests passed** (`KnowledgeBaseIntegrityTest` 3/3, `OnboardingEngineTest` 4/4, `SafetyCalculatorsTest` 3/3, `ProgressStoreTest` 3/3); verified all 10 modules, 22 FAQs, 2 field checklists, acyclic DAG, provenance dates/sources, and 14/14 domain coverage. |
| **Gate C — Regression & Persistence** | **PASS** | simulator/JVM tested | `ProgressStoreTest` 3/3 verified atomic JSON save/load round-trip, corrupt file `.corrupt.bak` recovery, and reset. |
| **Gate D — Integration** | **PASS** | build verified | R8 release minification + resource shrinking (`:app:minifyReleaseWithR8`, `:app:shrinkReleaseRes`) succeeded with Kotlinx Serialization keep rules (`app-release-unsigned.apk` = 1.2 MB). |
| **Gate E — Hardware / Device Validation** | **BLOCKED** (Device) / **N/A** (Propulsion HIL) | not tested | Propulsion/RF HIL is **N/A** (app does not control physical drones). On-device Android smoke test is **BLOCKED** (`adb devices` = empty in cloud VM). Blocks promotion to stable `0.1.0`; permits `0.1.0-rc.1` test candidate. |
| **Gate F — Delivery** | **PASS** (Test Candidate) | build verified | Packaged `dist/onboard-0.1.0-rc.1-debug.apk` (17 MB, SHA-256 `0decc07376ffd060b72455cc2c838d2e071d48a6178581c1a62acaf7f7691b0f`) and `dist/onboard-0.1.0-rc.1-release-unsigned.apk` (1.2 MB, SHA-256 `c119570e731b649c987c7d9032ecc2868cc9bb089c4b1b5184b4eb56167e5561`). |
