# VibePitch Studio

**VibePitch Studio** (`namespace = "com.gitinclo.vibepitch"`, `applicationId = "com.aistudio.vibepitch.kxpqmr"`, `versionName = "1.1.0"`) is a production-hardened Android mobile sales enablement workbench, live white-label pitch studio, interactive quote calculator, pipeline CRM, AES-256-GCM encrypted store, and hardware-governed runtime built with Kotlin (`2.2.10`), Jetpack Compose (`BOM 2024.09.00`), Android Gradle Plugin (`9.1.1`), and Firebase (`BOM 34.17.0`).

---

## 1. Modular Architecture (`com.gitinclo.vibepitch`)

See [`ARCHITECTURE.md`](./ARCHITECTURE.md) for the complete system diagram, data flows, and security boundaries.

- **Entry & Adaptive Shell (`MainActivity.kt`, `ui/navigation/VibePitchNavGraph.kt`, `ui/VibePitchApp.kt`, `ui/VibePitchAppChrome.kt`)**:
  - Single-activity edge-to-edge Jetpack Compose shell with adaptive `NavigationBar` (< 600 dp) / `NavigationRail` (>= 600 dp).
  - Top bar hosts live **Realme 8 5G Hardware Governor & Play Vitals Telemetry (`HardwareTelemetryTopBarBadge`)**, offline/cloud storage sync indicator (`StorageSyncStatusDotChip`), **Docs & Global Compliance Hub**, and Guest/Business Account controls.
- **State, Domain & Validation (`ui/VibePitchViewModel.kt`, `ui/VibePitchUiState.kt`, `ui/VibePitchViewModelDelegates.kt`, `domain/VibePitchWorkspaceCoordinator.kt`, `domain/InputBoundsValidator.kt`)**:
  - Exposes `@Immutable` `StateFlow` snapshots (`UiState`, `ActiveDemoBrandState`, `QuoteCalculatorState`, `UserDataDeletionUiState`).
  - `InputBoundsValidator` enforces client-side bounds (`0–50,000` setup fee, `0–5,000` monthly retainer, `0–100%` deposit) synchronized with `firestore.rules`.
- **AES-256-GCM Authenticated Encryption (`security/Aes256GcmCryptoEngine.kt`)**:
  - API 24+ `AES/GCM/NoPadding` with 256-bit Android Keystore master key (`setRandomizedEncryptionRequired(true)`, automatic 256-bit JVM `SecretKeySpec` test fallback, `PBKDF2WithHmacSHA256` at `120,000` iterations), fresh 96-bit nonces, 128-bit GCM tags, pure-Kotlin RFC 4648 Base64url `ENCv1:` envelopes, and immutable AAD context binding.
  - Transparently encrypts `LocalGuestSessionManager` UFS 2.1 guest storage and sensitive Cloud Firestore PII fields (`FirestorePiiFieldCodec.kt`).
- **Hardened Auth, Repository & In-App Delete My Data (`auth/AuthGuardState.kt`, `auth/GoogleAuthManager.kt`, `data/repository/VibePitchRepository.kt`, `data/repository/UserDataDeletionReport.kt`, `data/local/LocalGuestSessionManager.kt`)**:
  - Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) with explicit `NoCredentialException` handling; zero anonymous authentication.
  - Explicit `AuthGuardState` (`Authenticated`, `GuestMode`, `Unauthenticated`), PII-redacted Firestore error logging (`FirestoreErrorHandler.kt`), and `Result`/`DataResult` error contracts.
  - `deleteAllUserData(userId)` permanently deletes all owner-scoped documents across `businessProfile`, `prospects`, `leads`, and `playbook` using zero-trust owner-filtered queries and batched deletes.
- **Hardware Governor & Play Feb 2027 RAM/ROM Vitals (`performance/HardwareGovernor.kt`, `performance/RealmeHardwareOptimizer.kt`, `performance/PlayMemoryVitalsEvaluator.kt`, `ui/features/performance/Realme8HardwareHudDialog.kt`, `ui/features/performance/PlayVitalsHudCard.kt`)**:
  - Manages MediaTek Dimensity 700 performance profiles (`HIGH_THROUGHPUT_90HZ`, `BALANCED_ADAPTIVE`, `THERMAL_SAVER_60HZ`), 500 ms-throttled 64-sample ring buffer frame telemetry, and automatic/manual 90Hz (`11.1ms`) to 60Hz (`16.6ms`) thermal fallback.
  - `PlayMemoryVitalsEvaluator` scores runtime foreground RAM, 0 MB retained background bitmap compliance, and local ROM/cache footprint against Google Play Feb 2027 4 GB / 6 GB / 8 GB+ RAM tiers and provides non-blocking cache compaction (`clearAppCacheSafely`).
- **Compliance & Self-Service Data Safety (`ui/features/compliance/ComplianceDocsDialog.kt`, `ui/features/compliance/DeleteMyDataSection.kt`)**:
  - Interactive **AES-256-GCM AEAD & AAD Inspector** (live nonce rotation + AAD tamper rejection simulation).
  - **Data Safety & Delete My Data** flow allowing granular confirmed deletion of Local Encrypted Guest Storage, Cloud Firestore Account Data, and optional post-deletion sign-out.
- **Release Packaging & Hygiene (`app/build.gradle.kts`, `app/proguard-rules.pro`, `AndroidManifest.xml`)**:
  - `compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`, `android:allowBackup="false"` with explicit `backup_rules.xml` & `data_extraction_rules.xml` exclusions, R8 minification + resource shrinking, 16 KB uncompressed native library packaging (`jniLibs.useLegacyPackaging = false`), and release stripping of `Log.v/d/i`.

---

## 2. Core Functional Capabilities

1. **7 Turnkey Vertical Niches (`NicheKey`) across 3 Revenue Streams (`RevenueStreamMode`)**:
   - Local Business: `HOME_TRADES`, `SALON_AND_CLEANERS`, `DENTAL_AND_TUTORS`, `AUTO_DETAILING`, `BOUTIQUE_FITNESS`
   - Freelance Micro-Tools: `ECOMMERCE_SHOPIFY`
   - Broken AI Prototype Remediation: `SAAS_AI_REMEDIATION`
2. **Interactive Quote & Scope Guardrail Engine**: Real-time setup/retainer/deposit math plus external Stripe Payment Links & managed Google OAuth offloading boundaries.
3. **6-Part Pitch Script Generator (`PitchScriptGenerator`)**: Tailored IG/FB DM, Upwork/Rescue proposal, Cold Email, 90s Loom teleprompter, Scope & Security agreement, and Referral ask.
4. **100 Vibe Coding Agent Guardrails Explorer (`VibeCodingGuardrailsCatalog`)**: Searchable in-app catalog with 1-tap system prompt export (`CLAUDE.md`, `.cursorrules`, `.windsurfrules`).
5. **30-Day Guest-to-Cloud Lifecycle**: Days 1–19 local encrypted Guest Mode, Days 20–30 dismissible upgrade milestone, Day 31+ upgrade gate with `migrateGuestDataToCloud`.

---

## 3. Automated Verification Suites (56 Total Tests)

- **CI/CD Workflow (`.github/workflows/android-ci.yml`)**: Runs Android Lint (`:app:lintDebug`), release Kotlin compilation (`:app:compileReleaseKotlin`), live Firebase Auth + Firestore emulator suites (`node --test firestore.test.js` + `./gradlew :app:testDebugUnitTest`), and debug APK assembly on every push and pull request with least-privilege `contents: read` permissions.
- **Tier 1 — Firestore Security Rules (`firestore.test.js`, 6 tests)**: Validates zero-trust default-deny, owner isolation across all 4 collections, all 7 `NicheKey` values, shadow/out-of-bounds write rejection, and cross-user access denial.
- **Tier 2 — Kotlin Unit, Robolectric, Compose & Emulator Suite (`app/src/test/java/com/gitinclo/vibepitch/`, 50 tests)**:
  - `PitchAndPlaybookValidationTest.kt` (9 tests) — Niche catalogs, quote math, 35 script combinations, pipeline stages, bounds validator, 100 guardrails catalog.
  - `AuthAndGuestUpgradeTest.kt` (6 tests) — 30-day Guest lifecycle, guest-to-business migration, offline fallback routing, Compose sync/guardrails UI.
  - `VibePitchRepositoryTest.kt` (5 tests) — `AuthGuardState`, `DataResult`, safe empty flows, unauthenticated write guards.
  - `VibePitchRepositoryRuleTest.kt` (7 tests) — Emulator-verified business profile, prospects, leads, cross-user denial, unauthenticated denial, and owner-scoped `deleteAllUserData` across all 4 collections.
  - `RealmeHardwareOptimizationTest.kt` (6 tests) — Dimensity A55/UFS thread pinning, `HardwareGovernor` profiles & 90Hz/60Hz thermal fallback, 500 ms ring buffer telemetry, non-blocking cache trim, HUD Compose UI.
  - `Aes256GcmEncryptionTest.kt` (8 tests) — 96-bit nonce uniqueness, AAD tamper `AEADBadTagException`, API 24+ Base64url round-trip & malformed input rejection, PBKDF2 120k floor & key derivation, Firestore error log PII redaction, encrypted `LocalGuestSessionManager` storage at rest, Compliance Hub AES-256-GCM Inspector UI.
  - `PlayVitalsAndDeleteDataTest.kt` (5 tests) — Play Feb 2027 4GB/6GB/8GB RAM/ROM/Bitmap threshold scoring, cache compaction, ViewModel local/cloud deletion & Guest guard, Delete My Data Compose confirmation dialog, Play Vitals HUD card.
  - `VibePitchEndToEndFlowsTest.kt` (4 tests) — End-to-end ViewModel quote/booking/receipt lifecycle, Brand Studio -> Guest CRM save/stage/delete flow, `LiveDemoScreen` Compose interaction, and 48dp minimum touch-target assertions on badges and brand swatches.

---

## 4. Build & Test Commands

```bash
# 1. Run Tier 1 Firestore Security Rules + Tier 2 Full Kotlin/Robolectric/Emulator Suite (56 Tests)
firebase emulators:exec --only auth,firestore "node --test firestore.test.js && ./gradlew :app:testDebugUnitTest"

# 2. Run Non-Emulator JVM/Robolectric Test Suites Directly
./gradlew :app:testDebugUnitTest \
  --tests "com.gitinclo.vibepitch.PitchAndPlaybookValidationTest" \
  --tests "com.gitinclo.vibepitch.AuthAndGuestUpgradeTest" \
  --tests "com.gitinclo.vibepitch.VibePitchRepositoryTest" \
  --tests "com.gitinclo.vibepitch.RealmeHardwareOptimizationTest" \
  --tests "com.gitinclo.vibepitch.Aes256GcmEncryptionTest" \
  --tests "com.gitinclo.vibepitch.PlayVitalsAndDeleteDataTest" \
  --tests "com.gitinclo.vibepitch.VibePitchEndToEndFlowsTest"

# 3. Run Android Lint & Release Kotlin Check
./gradlew :app:lintDebug :app:compileReleaseKotlin

# 4. Assemble Debug APK
./gradlew :app:assembleDebug
```

---

## 5. Documentation & Extended Knowledge Base (`docs/`)

- Root Governance & Engineering Docs: [`AUDIT_REPORT.md`](./AUDIT_REPORT.md), [`ARCHITECTURE.md`](./ARCHITECTURE.md), [`CHANGELOG.md`](./CHANGELOG.md), [`SECURITY.md`](./SECURITY.md), [`PRIVACY.md`](./PRIVACY.md), [`TERMS_AND_CONDITIONS.md`](./TERMS_AND_CONDITIONS.md), [`ACCOUNT.md`](./ACCOUNT.md), [`CONTRIBUTING.md`](./CONTRIBUTING.md), [`CODE_OF_CONDUCT.md`](./CODE_OF_CONDUCT.md), [`ROADMAP.md`](./ROADMAP.md), [`GUARDRAILS.md`](./GUARDRAILS.md).
- Extended VibePitch Knowledge Base: [`docs/INDEX.md`](./docs/INDEX.md) — **1,065 structured Markdown guides** across 9 domain libraries (excluded from APK assets for zero runtime/APK size impact).
