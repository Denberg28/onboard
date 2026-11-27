# Project Status Checkpoint (`onboard`)

- **Goal & Scope**: Minimalist, 100% offline-first Android drone club onboarding, sequential learning, CAAP PCAR Part 11 regulatory reference, MTOW Build Sizer, and verified Q&A/FAQ app (`com.denberg28.onboard`) covering all 15 domains.
- **Authorization**: Incorporate CAAP regulations & vital operational knowledge, add MTOW/Build Sizer tool, upgrade to professional aerospace UI palette, sanitize, push, and publish clearly labeled prerelease test candidate (`v0.1.0-rc.3`).
- **Repository / Branch**: `Denberg28/onboard` | Branch `feat/onboard-mvp`
- **Release Tier**: **Prerelease Test Candidate (`v0.1.0-rc.3`)** — ready for controlled on-device validation.
- **Completed Decisions & Work**:
  - Added `CAAP_REGULATIONS` domain (15 total), mandatory Core Step 2 module `mod-02-caap-regulations` (11 total), and 5 targeted FAQs `faq-23`–`faq-27` (27 total) covering CAAP 7 kg / 400 ft / 10 km / 30 m rules, commercial permits, LGU/privacy (RA 10173 & RA 9995), MTOW/TWR, headwind planning, and VRS recovery.
  - Added deterministic `BuildSizer` domain engine and `Tools -> Sizer` tab computing MTOW, total thrust, TWR, hover thrust %, payload margin, frame class hint, and live CAAP classification.
  - Upgraded `Theme.kt` and vector launcher icon to Deep Aviation Navy & Avionics Teal palette (Light & Dark WCAG AA) and fixed Compose `ModifierParameter` ordering (zero code lint warnings).
- **Verification Summary (`0.1.0-rc.3`)**:
  - `./gradlew testDebugUnitTest` — **PASS** (18/18 unit & integrity tests)
  - `./gradlew lintDebug` — **PASS** (0 errors, 0 code/resource/Compose warnings)
  - `./gradlew assembleDebug assembleRelease` — **PASS** (`17M` debug APK, `1.3M` R8-minified unsigned release APK)
- **Blockers**:
  - Gate E on-device Android smoke validation is **BLOCKED** in cloud Linux VM (`adb devices` empty).
- **Next Executable Step**:
  1. Download `onboard-0.1.0-rc.3-<sha>-debug.apk` from the `v0.1.0-rc.3` GitHub Prerelease.
  2. Install on a physical Android device (API 26–35) and execute the smoke checklist in `docs/TESTING.md` Section 3 (including the new Step 2 CAAP module and `Tools -> Sizer` tab).
  3. Sign release APK with external club keystore and promote to stable `v0.1.0`.
