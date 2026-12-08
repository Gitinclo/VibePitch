# Changelog

All notable changes to **VibePitch Studio** (`com.gitinclo.vibepitch`) are documented in this file.

## [1.1.0] - 2026-12-08

### Security & Audit Hardening
- **Full Seven-Pillar Repository Audit (`AUDIT_REPORT.md`)**:
  - Replaced API 26+ `java.util.Base64` in `Aes256GcmCryptoEngine` with a pure-Kotlin RFC 4648 URL-safe Base64 codec (eliminating all 5 `NewApi` Android Lint errors on `minSdk = 24`), enabled Keystore `setRandomizedEncryptionRequired(true)`, and raised `PBKDF2_ITERATIONS` to `120,000`.
  - Redacted plaintext email addresses from `FirestoreErrorHandler` `Log.e` diagnostic payloads.
  - Hardened `AndroidManifest.xml` (`android:allowBackup="false"`, removed redundant `MainActivity` label) and populated explicit `backup_rules.xml` and `data_extraction_rules.xml` exclusions for encrypted local preferences, databases, and app files.
  - Added explicit `NoCredentialException` handling in `GoogleAuthManager` and converted all `LocalGuestSessionManager` SharedPreferences writes to AndroidX KTX `prefs.edit { ... }`.
  - Cleared `InlinedApi`, `ObsoleteSdkInt`, and API 34 `TRIM_MEMORY_RUNNING_*` deprecation warnings across `HardwareGovernor` and `VibePitchApp`, and removed unused starter `res/values/colors.xml`.
  - Modularized all production Kotlin files to `<= 500` lines by extracting `FirestorePiiFieldCodec.kt`, `VibePitchAppChrome.kt`, and `PlayVitalsHudCard.kt` (48 Kotlin files, 0 over 500 lines).
  - Added least-privilege GitHub Actions CI workflow (`.github/workflows/android-ci.yml`) running `:app:lintDebug`, `:app:compileReleaseKotlin`, Firebase Auth/Firestore emulator tests (`firestore.test.js` + `:app:testDebugUnitTest`), and `:app:assembleDebug`.
  - Unified all 17 remaining inline `Color(0x...)` literals outside `ui/theme/` into semantic theme tokens (`Color.kt`), enforced `48dp` minimum touch targets across custom clickable badges, swatches, and cards, and eliminated all remaining `[UnusedResources]` lint warnings in `strings.xml` (`0` errors, `0` code/resource warnings).
  - Audited all **1,077** Markdown documentation files (`0` empty docs, `0` broken relative links), synchronized `ACCOUNT.md` and `ARCHITECTURE.md` with `GoogleAuthManager` and in-app Delete My Data, and expanded automated verification to **56 passing tests** (`VibePitchEndToEndFlowsTest.kt`).

### Added
- **Google Play Feb 2027 RAM & ROM Vitals Hardening**:
  - Added `PlayMemoryVitalsEvaluator` scoring foreground RAM, 0 MB retained background bitmap compliance, and local ROM/cache usage across 4 GB, 6 GB, and 8 GB+ RAM device tiers (`COMPLIANT`, `WATCH`, `ACTION_REQUIRED`).
  - Integrated live Play Feb 2027 Vitals card, status badge, advisory readout, and non-blocking ephemeral cache compaction (`clearAppCacheSafely`) into `HardwareGovernor` and `Realme8HardwareHudDialog`.
  - Enabled 16 KB uncompressed native library packaging (`packaging.jniLibs.useLegacyPackaging = false`) in `app/build.gradle.kts` and release `Log.v/d/i` stripping in `app/proguard-rules.pro`.
- **In-App Data Safety & Delete My Data**:
  - Added `UserDataDeletionReport` and authenticated owner-scoped `VibePitchRepository.deleteAllUserData(userId)` erasing all user-owned documents across `businessProfile`, `prospects`, `leads`, and `playbook`.
  - Added `UserDataDeletionUiState` and `VibePitchViewModel.executeDeleteMyData(...)` with honest offline and Guest Mode guardrails.
  - Added `DeleteMyDataSection` (Data Safety inventory + guarded two-step confirmation dialog with Local/Cloud/Sign-Out options) inside `ComplianceDocsDialog` (`DELETE DATA` and `PRIVACY` tabs).
- **AES-256-GCM Authenticated Encryption (AEAD)**:
  - Added `Aes256GcmCryptoEngine` with 256-bit Android Keystore master key (+ JVM fallback), 96-bit `SecureRandom` nonces, 128-bit GCM tags, and AAD context binding across `LocalGuestSessionManager` and `VibePitchRepository`, plus the interactive Compliance Hub AES-256-GCM Inspector.
- **Hardware Governor (`HardwareGovernor`)**:
  - Added `HardwareGovernor` managing MediaTek Dimensity 700 performance profiles (`HIGH_THROUGHPUT_90HZ`, `BALANCED_ADAPTIVE`, `THERMAL_SAVER_60HZ`), 500 ms-throttled 64-sample ring-buffer frame telemetry, and 90Hz/60Hz thermal fallback toggling.
- **Extended Knowledge Base & Root Documentation**:
  - Completed the **1,065-file** VibePitch Markdown knowledge base under `docs/` (`docs/INDEX.md` + 9 domain libraries).
  - Created `ARCHITECTURE.md` and `CHANGELOG.md`, and synchronized `README.md` with verified live code and automated test counts.
- **Automated Verification**:
  - Added `PlayVitalsAndDeleteDataTest` (5 tests), `Aes256GcmEncryptionTest` (5 tests), and emulator-verified `deleteAllUserData` coverage in `VibePitchRepositoryRuleTest` (49 total automated tests across Tier 1 and Tier 2).

### Removed
- Purged all temporary/unrelated uploaded files and sensitive personal documents from `public/assets/aistudio/`, restoring a clean single-project VibePitch Studio workspace.

## [1.0.0] - 2026-10-10

### Added
- Initial VibePitch Studio release under `com.gitinclo.vibepitch` featuring 7 turnkey vertical niches across 3 revenue streams, interactive Quote & Deposit Calculator, 6-part Pitch Script Generator, 30-day Guest-to-Cloud lifecycle with Jetpack `CredentialManager` Google Sign-In, zero-trust `firestore.rules`, offline storage sync indicator, 100 Vibe Coding Guardrails Explorer, and Realme 8 5G hardware optimizations.
