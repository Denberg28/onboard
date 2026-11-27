# Changelog

All notable changes to **Onboard** are documented in this file. This project follows Semantic Versioning.

## [0.1.0-rc.3] - 2026-11-27 (CAAP Regulations, Build Sizer & Aerospace Palette Test Candidate)

### Added
- **CAAP PCAR Part 11 & Vital Flight Operations** (`knowledge_base.json` v0.2.0):
  - Added new authoritative domain `CAAP_REGULATIONS` (**15 verified domains** total).
  - Added mandatory Core Step 2 module **CAAP Regulations & Vital Flight Operations** (`mod-02-caap-regulations`, 11 sequential modules total): 7 kg MTOW cutoff, 400 ft (122 m) AGL ceiling, 10 km airport ARP buffer, 30 m people separation, daylight/VMC/VLOS, commercial vs non-commercial certification (Registration, RPA Controller Certificate, ROC), LGU/privacy rules (RA 10173, RA 9995), headwind planning, manned-aircraft right-of-way, and Vortex Ring State (VRS) recovery.
  - Added 5 targeted Q&As (`faq-23`–`faq-27`, **27 verified FAQs** total) covering CAAP registration/permits, hard limits, LGU/privacy rules, MTOW/TWR sizing, and wind/VRS emergencies.
- **Drone Build Sizer & MTOW / CAAP Compliance Tool (`Tools -> Sizer`)**:
  - New deterministic [`BuildSizer`](app/src/main/java/com/denberg28/onboard/domain/BuildSizer.kt) domain engine and 4th Tools tab computing **MTOW (g / kg)**, **Total Max Thrust**, **Thrust-to-Weight Ratio (TWR)**, **Hover Thrust %**, **Payload Share %**, **Payload Margin to Mission Target**, **Frame/Motor Class Hint**, and live **CAAP PCAR Part 11 Classification** (`Small RPA <= 7 kg` vs `Large RPA > 7 kg` vs `Commercial Permit Required`).
  - Added 5 unit tests in `BuildSizerTest` (18 JVM tests total).

### Changed
- **Professional Aerospace / Avionics UI Color Palette** (`Theme.kt` & Launcher Icon):
  - Upgraded to Deep Aviation Navy (`#0F3D6E`), Avionics Teal (`#0E7490` / `#2DD4BF`), Cool Alabaster outdoor-legible light surfaces (`#F4F6F9`), and Cockpit Slate dark surfaces (`#090E1A` / `#111827`) with WCAG AA semantic status tokens.
- **Sanitization**: Fixed Compose `ModifierParameter` ordering in `SafetyLevelBadge` (zero code-level Android Lint warnings).

## [0.1.0-rc.2] - 2026-11-27 (Minimalist UI Test Candidate)

### Changed
- **Minimalist UI & Reduced Instructional Text**:
  - Streamlined `PathScreen` into clean step-numbered hairline cards (`01`–`10`), compact single-line metadata, concise lock hints (`Requires Step N`), and a single-focus Continue card.
  - Streamlined `ModuleDetailScreen` (`Learn`, `Skills`, `Quiz`) by removing redundant instructional preambles, using left-accented callout bars (`SAFETY`, `WATCH OUT`, `TIP`), and making source citations cleanly collapsible while preserving 100% provenance.
  - Streamlined `QaScreen` & `FaqDetailScreen` with uncluttered search, collapsible stage filter toggle, 2-line answer previews, and badges reserved for `Caution`/`Safety Critical` items.
  - Reorganized `FieldToolsScreen` (bottom tab renamed `Tools`) into a 3-tab bench/field utility (`Gates` · `Battery` · `Power`) for instant zero-scroll access.
  - Streamlined `ClubScreen` into a compact 4-stat readiness summary and clean key-value reliability info card.
- **Sanitization & Hygiene**:
  - Deduplicated prerequisite step resolution into `OnboardingEngine.missingPrerequisiteOrders`.
  - Added `res/xml/backup_rules.xml` (`android:fullBackupContent`) alongside `data_extraction_rules.xml`, eliminating the `DataExtractionRules` Android Lint warning.
  - Updated `.github/workflows/ci.yml` to extract `versionName` dynamically from `app/build.gradle.kts` and use `actions/setup-java@v5`.

## [0.1.0-rc.1] - 2026-11-27 (Initial MVP Test Candidate)

### Added
- Native Android (Kotlin + Jetpack Compose + Material 3) offline-first drone club onboarding application (`com.denberg28.onboard`).
- **Sequential Onboarding Path**: 10 ordered modules across 4 tracks (`Core Club Path`, `FPV / Betaflight`, `GPS / INAV`, `Autonomous / ArduPilot`) with prerequisite DAG gating, hands-on skill-transfer checklists, and >=80% scenario mastery quizzes.
- **Verified Offline Q&A / FAQ**: 22 Q&As with instant offline search, 14-domain topic filters, member stage filters, bookmarks, safety badges, source provenance, and direct module links.
- **Bench & Field Tools**: Resettable sequential **Bench Power-Up Gate** and **Pre-Flight Field Gate** checklists, 1S–6S **LiPo / LiHV / Li-Ion Voltage Reference Calculator**, and conservative **Power & Current Headroom Estimator**.
- **Reliability & CI**: Atomic local JSON persistence (`filesDir/onboard_progress.json`) with `.corrupt.bak` corruption recovery, 13 JVM unit/integrity tests, Android Lint, and GitHub Actions CI.

### Limitations
- On-device Android UI/installation smoke validation (Gate E) is **BLOCKED** in the cloud Linux build environment (no physical Android device attached); labeled as a **Test Candidate (`-rc.2`)**, not a stable release.
- Release APK (`app-release-unsigned.apk`) is unsigned until a club release keystore is configured externally.
