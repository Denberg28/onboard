# Project Status Checkpoint (`onboard`)

- **Goal & Scope**: Minimalist, 100% offline-first Android drone club onboarding, sequential learning, skill transfer, and verified Q&A/FAQ app (`com.denberg28.onboard`) covering all 14 drone/firmware/mission domains.
- **Authorization**: Minimalist UI refinement, sanitization, push branch, build release candidate, and publish clearly labeled prerelease test candidate (`v0.1.0-rc.2`). Stable `v0.1.0` gated on Gate E on-device validation.
- **Repository / Branch**: `Denberg28/onboard` | Branch `feat/onboard-mvp`
- **Release Tier**: **Prerelease Test Candidate (`v0.1.0-rc.2`)** — ready for controlled on-device validation.
- **Completed Decisions & Work**:
  - Streamlined all 5 screens (`Path`, `ModuleDetail`, `Q&A`, `Tools`, `Club`) with hairline-bordered minimalist cards, reduced instructional prose, collapsible source provenance, left-accented callout bars, and 3-tab `Tools` (`Gates` · `Battery` · `Power`).
  - Deduplicated prerequisite step resolution in `OnboardingEngine.missingPrerequisiteOrders`, added `res/xml/backup_rules.xml`, dynamic `versionName` packaging in CI, and bumped version to `0.1.0-rc.2` (`versionCode = 2`).
- **Verification Summary (`0.1.0-rc.2`)**:
  - `./gradlew testDebugUnitTest` — **PASS** (13/13 unit & integrity tests)
  - `./gradlew lintDebug` — **PASS** (0 errors, 7 non-blocking warnings)
  - `./gradlew assembleDebug assembleRelease` — **PASS** (`17M` debug APK, `1.2M` R8-minified unsigned release APK)
- **Blockers**:
  - Gate E on-device Android smoke validation is **BLOCKED** in cloud Linux VM (`adb devices` empty).
- **Next Executable Step**:
  1. Download `onboard-0.1.0-rc.2-debug.apk` from the `v0.1.0-rc.2` GitHub Prerelease (or CI artifacts).
  2. Install on a physical Android device (API 26–35) and execute the 6-step smoke checklist in `docs/TESTING.md` Section 3.
  3. Sign release APK with external club keystore and promote to stable `v0.1.0`.
