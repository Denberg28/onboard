# Project Status Checkpoint (`onboard`)

- **Goal & Scope**: Offline-first Android drone club onboarding, sequential learning, skill transfer, and verified Q&A/FAQ app (`com.denberg28.onboard`) covering all 14 requested hardware, firmware, power, telemetry, and mission-planning domains.
- **Authorization**: Build, verify, package local test-candidate artifacts, and push feature branch to `Denberg28/onboard` (public). Stable public release gated on Gate E on-device Android validation.
- **Repository / Branch**: `Denberg28/onboard` | Branch `feat/onboard-mvp` (initialized from empty remote baseline).
- **Release Tier**: **Test Candidate (`0.1.0-rc.1`)** — ready for controlled on-device validation, NOT yet promoted to stable `0.1.0`.
- **Completed Decisions & Work**:
  - Adopted shared `Denberg28/Agents_md/main/AGENTS.md` v1.4 baseline + `onboard` project rules.
  - Built native Kotlin + Jetpack Compose Material 3 app with zero Android runtime permissions, strict offline JSON schema validation (`KnowledgeIntegrityValidator`), atomic local persistence with corruption backup (`ProgressStore`), pure domain engine (`OnboardingEngine`), and deterministic battery/power calculators (`SafetyCalculators`).
  - Authored verified `app/src/main/assets/knowledge_base.json` (10 sequential modules, 22 targeted Q&As, 2 safety gate checklists, 14/14 domain coverage, authoritative source citations).
  - Configured GitHub Actions CI (`.github/workflows/ci.yml`), manual-edit guide (`docs/CODE_EDIT_GUIDE.md`), architecture spec (`docs/ARCHITECTURE.md`), testing protocol (`docs/TESTING.md`), changelog (`CHANGELOG.md`), and known issues (`docs/KNOWN_ISSUES.md`).
- **Verification Summary**:
  - `./gradlew testDebugUnitTest` — **PASS** (13/13 unit & integrity tests)
  - `./gradlew lintDebug` — **PASS** (0 errors, 7 non-blocking warnings)
  - `./gradlew assembleDebug assembleRelease` — **PASS** (`17M` debug APK, `1.2M` R8-minified unsigned release APK)
- **Blockers**:
  - Gate E on-device Android UI/installation smoke validation is **BLOCKED** in cloud Linux VM (no physical Android phone or KVM emulator attached).
- **Next Executable Step**:
  1. Verify GitHub Actions `Android CI` workflow run on `feat/onboard-mvp`.
  2. Install `onboard-0.1.0-rc.1-debug.apk` on a physical Android device (API 26–35) and execute the 6-step smoke checklist in `docs/TESTING.md` Section 3.
  3. Once Gate E passes and a club release keystore is configured externally, promote to `0.1.0` stable release.
