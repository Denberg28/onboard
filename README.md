# Onboard — Drone Club Onboarding, Q&A & FAQ (Android)

**Onboard** is a 100% offline-first Android application for onboarding new drone club members through a **sequential, targeted, verified learning path**, an **instant searchable Q&A/FAQ library**, and **bench/field skill-transfer tools**.

## Core Capabilities

- **Sequential Onboarding Path (`Path`)**: 10 ordered modules with explicit prerequisite gating across 4 targeted tracks (`Core Club Path`, `FPV / Betaflight`, `GPS / INAV`, `Autonomous / ArduPilot`). Full module mastery requires BOTH passing the scenario-based Mastery Quiz (`>= 80%`) AND verifying every hands-on bench/field Skill Transfer checklist item.
- **Verified Offline Q&A / FAQ (`Q&A`)**: Instant local keyword search with domain topic filters (all 14 drone domains), member stage filters (`First Day`, `Bench & Build`, `First Flight`, `Troubleshooting`), bookmarks, safety badges, source provenance citations, and direct jumps to related modules.
- **Bench & Field Tools (`Field Tools`)**: Resettable sequential safety gates (**Bench Power-Up Gate** and **Pre-Flight Field Gate**), deterministic **LiPo / LiHV / Li-Ion Pack Voltage Reference Calculator** (1S–6S), and conservative **Power & Current Headroom Estimator** (80% C-rating derating + 20% capacity reserve).
- **Club Readiness & Reliability Audit (`Club`)**: Tracks Core Club Safety sign-off status, exposes content provenance (`contentVersion`, `schemaVersion`, `lastReviewedDate`), declares zero Android runtime permissions, and supports confirmed progress reset.

### Domain Coverage (14 Verified Topics)
`Android Field Tools` · `Drone Fundamentals` · `Data & Telemetry` · `Betaflight` · `INAV` · `ArduPilot` · `Mission Planning` · `Battery Safety` · `Flight Controller` · `ESC & Protocols` · `Motors` · `Propellers` · `Frames & Airframe` · `Power Management`

## Requirements & Build Commands

- **Toolchain**: JDK 21 (bytecode target JVM 17), Android SDK `compileSdk = 35`, `minSdk = 26`, Gradle Wrapper `8.8`
- **Package ID**: `com.denberg28.onboard` (debug suffix `.debug`)

```bash
# 1. Run JVM unit tests + knowledge_base.json integrity & 14-domain coverage validator
./gradlew testDebugUnitTest

# 2. Run Android Lint static analysis
./gradlew lintDebug

# 3. Build Debug APK (installable directly for test candidate validation)
./gradlew assembleDebug

# 4. Build Minified Unsigned Release APK (sign externally with club release keystore)
./gradlew assembleRelease
```

## Installation, Upgrade & Rollback

- **Install Test Candidate (Debug APK)**:
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- **Upgrade**: Preserve `applicationId` (`com.denberg28.onboard`) and release signing key across upgrades. Local progress (`filesDir/onboard_progress.json`) uses versioned schema checks with automatic corruption backup (`.corrupt.bak`) and clean recovery.
- **Rollback**: Uninstall the candidate package (`adb uninstall com.denberg28.onboard.debug` or `com.denberg28.onboard`) and install the previous verified APK artifact. Because `allowBackup="false"`, uninstalling removes local device progress.

## Documentation

- [Architecture, Spec & Failure/Recovery](docs/ARCHITECTURE.md)
- [Manual Code & Content Edit Guide](docs/CODE_EDIT_GUIDE.md)
- [QA Gates, Verification Evidence & Device Smoke Procedure](docs/TESTING.md)
- [Known Issues & Limitations](docs/KNOWN_ISSUES.md)
- [Changelog](CHANGELOG.md)
- [Repository Engineering Rules](AGENTS.md)
