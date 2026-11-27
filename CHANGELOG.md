# Changelog

All notable changes to **Onboard** are documented in this file. This project follows Semantic Versioning.

## [0.1.0-rc.1] - 2026-11-27 (Test Candidate)

### Added
- Native Android (Kotlin + Jetpack Compose + Material 3) offline-first drone club onboarding application (`com.denberg28.onboard`).
- **Sequential Onboarding Path**: 10 ordered modules across 4 tracks (`Core Club Path`, `FPV / Betaflight`, `GPS / INAV`, `Autonomous / ArduPilot`) with prerequisite DAG gating, hands-on skill-transfer checklists, and >=80% scenario mastery quizzes.
- **Verified Offline Q&A / FAQ**: 22 deeply practical Q&As with instant keyword search, 14-domain topic filters, member stage filters, bookmarks, safety criticality badges, authoritative source provenance, and direct links to related modules.
- **Bench & Field Tools**: Resettable sequential **Bench Power-Up Gate** and **Pre-Flight Field Gate** checklists, 1S–6S **LiPo / LiHV / Li-Ion Voltage Reference Calculator**, and conservative **Power & Current Headroom Estimator**.
- **Club Readiness & Reliability Audit**: Sign-off status summary, knowledge-base provenance audit card, zero-permission offline privacy design, and confirmed progress reset.
- **Reliability & Integrity Safeguards**: Atomic local JSON persistence (`filesDir/onboard_progress.json`) with automatic `.corrupt.bak` corruption recovery, plus JVM unit tests validating `knowledge_base.json` integrity and 14-domain coverage.
- **Reproducible CI**: GitHub Actions workflow running unit tests, Android Lint, debug/unsigned-release APK builds, and SHA-256 checksums.

### Limitations
- On-device Android UI/installation smoke validation (Gate E) is **BLOCKED** in the cloud Linux build environment (no physical Android device attached); therefore this version is labeled a **Test Candidate (`-rc.1`)**, not a stable release.
- Release APK (`app-release-unsigned.apk`) is unsigned until a club release keystore is configured externally.
