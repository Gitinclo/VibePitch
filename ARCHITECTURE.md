# VibePitch Studio — System Architecture (`ARCHITECTURE.md`)

**Package Namespace**: `com.gitinclo.vibepitch`  
**Application ID**: `com.aistudio.vibepitch.kxpqmr`  
**SDK Targets**: `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36` (`Kotlin 2.2.10`, `AGP 9.1.1`, `Compose BOM 2024.09.00`, `Firebase BOM 34.17.0`)

---

## 1. High-Level System Architecture

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose Material 3 UI                         │
│  MainActivity -> VibePitchNavGraph -> AuthScreen / VibePitchApp              │
│  ├─ LiveDemoScreen          ├─ BrandStudioScreen      ├─ ProspectCrmScreen   │
│  ├─ PlaybookAndPitchScreen  ├─ Realme8HardwareHudDialog (90Hz & Play Vitals) │
│  └─ ComplianceDocsDialog (AES-256-GCM Inspector + DeleteMyDataSection)       │
└───────────────────────────────┬──────────────────────────────┬───────────────┘
                                │                              │
                                ▼                              ▼
┌──────────────────────────────────────────┐  ┌────────────────────────────────┐
│          VibePitchViewModel              │  │       HardwareGovernor         │
│  • StateFlows (UiState, Brand, Quote,    │  │  • Dimensity 700 Profiles      │
│    UserDataDeletionUiState)              │  │  • 500ms Ring Buffer Telemetry │
│  • Delegates to:                         │  │  • 90Hz/60Hz Thermal Fallback  │
│    - VibePitchWorkspaceCoordinator       │  │  • PlayMemoryVitalsEvaluator   │
│    - VibePitchStateTransitions           │  │  • DimensityCpuScheduler       │
│    - InputBoundsValidator                │  │    (A55 Pool + UFS Sequential) │
└──────────────┬───────────────────────────┘  └────────────────────────────────┘
               │
       ┌───────┴──────────────────────────────┐
       ▼                                      ▼
┌──────────────────────────────┐  ┌────────────────────────────────────────────┐
│   LocalGuestSessionManager   │  │            VibePitchRepository             │
│  • UFS 2.1 Sequential IO     │  │  • AuthGuardState & DataResult contracts   │
│  • 30-Day Guest Lifecycle    │  │  • Field-level AES-256-GCM PII encryption  │
│  • Full-payload AES-256-GCM  │  │  • Real-time Snapshot Flows                │
│  • clearAllGuestData()       │  │  • migrateGuestDataToCloud()               │
└──────────────┬───────────────┘  │  • deleteAllUserData() (4 subcollections)  │
               │                  └─────────────────────┬──────────────────────┘
               ▼                                        ▼
┌──────────────────────────────┐  ┌────────────────────────────────────────────┐
│    Aes256GcmCryptoEngine     │  │    Firebase Auth + Cloud Firestore         │
│  • 256-bit Android Keystore  │  │  • Google Sign-In via CredentialManager    │
│    (+ JVM test fallback)     │  │  • Zero-Trust firestore.rules (/users/{u}) │
│  • 96-bit SecureRandom Nonce │  │  • businessProfile, prospects, leads,      │
│  • 128-bit GCM Tag + AAD     │  │    playbook                                │
└──────────────────────────────┘  └────────────────────────────────────────────┘
```

---

## 2. Package Ownership Map (`app/src/main/java/com/gitinclo/vibepitch/`)

| Package | Primary Classes | Responsibility |
|---|---|---|
| `auth/` | `AuthGuardState.kt`, `GoogleAuthManager.kt` | Explicit auth state sealed hierarchy, `DataResult`, Google Sign-In via Jetpack `CredentialManager` (with `NoCredentialException` handling) |
| `data/local/` | `LocalGuestSessionManager.kt`, `GuestSessionJsonCodec.kt` | Encrypted UFS 2.1 guest persistence (AndroidX KTX `prefs.edit`), 30-day lifecycle calculator, local data wipe |
| `data/model/` | `VibePitchModels.kt`, `NicheCatalog.kt` | `@Immutable` domain models (`BusinessAccountProfile`, `ProspectProfile`, `CapturedLead`, `PlaybookTask`) & 7-vertical catalog |
| `data/remote/` | `FirebaseEnvValidator.kt`, `FirestoreErrorHandler.kt`, `NetworkConnectivityObserver.kt` | Runtime Firebase validation, PII-redacted structured Firestore error logging, live connectivity flow |
| `data/repository/` | `VibePitchRepository.kt`, `FirestorePiiFieldCodec.kt`, `UserDataDeletionReport.kt` | Owner-scoped Firestore CRUD, extracted field-level AES-256-GCM PII codec, guest migration, full account deletion |
| `domain/` | `VibePitchWorkspaceCoordinator.kt`, `InputBoundsValidator.kt`, `PitchScriptGenerator.kt`, `QuotePricingCalculator.kt`, `VibeCodingGuardrailsCatalog.kt` | Pure domain orchestration, schema bounds validation, 6-part pitch scripts, quote math, 100 guardrails |
| `performance/` | `HardwareGovernor.kt`, `RealmeHardwareOptimizer.kt`, `PlayMemoryVitalsEvaluator.kt` | Dimensity 700 profile control, 500 ms ring-buffer frame telemetry, 90Hz/60Hz thermal fallback, Play Feb 2027 RAM/ROM Vitals & cache compaction |
| `security/` | `Aes256GcmCryptoEngine.kt` | API 24+ `AES/GCM/NoPadding` AEAD engine (`ENCv1:` pure-Kotlin Base64url envelope, 96-bit nonce, Keystore randomized IV, 128-bit tag, AAD context binding, PBKDF2-HMAC-SHA256 120k iterations) |
| `ui/` | `VibePitchApp.kt`, `VibePitchAppChrome.kt`, `VibePitchViewModel.kt`, `VibePitchUiState.kt`, `VibePitchViewModelDelegates.kt`, `navigation/`, `theme/`, `features/` (`PlayVitalsHudCard.kt`, etc.) | Adaptive Compose UI, extracted app chrome & Play Vitals card, Compliance & Delete My Data modals, Hardware Governor HUD, Live Demo, Brand Studio, CRM, Playbook |

---

## 3. Data Privacy, Encryption & Erasure Boundaries

1. **AES-256-GCM AEAD Context Binding**:
   - Local guest preferences bind AAD `guest_prefs:local_guest_user:{prefKey}`.
   - Cloud Firestore PII fields bind AAD `users/{uid}/{collectionName}` (`businessProfile`, `prospects`, `leads`), rejecting cross-tenant or tampered ciphertexts via `AEADBadTagException` before plaintext release.
2. **Zero-Trust Firestore Schema (`firestore.rules`)**:
   - Default-deny root (`match /{document=**} { allow read, write: if false; }`).
   - All four user subcollections require `request.auth.uid == userId` and `existing().userId == request.auth.uid` on read/list/delete, plus strict `hasAll`/`hasOnly` schema and bounds checks on create/update.
3. **Self-Service Delete My Data**:
   - Local erasure clears `LocalGuestSessionManager` encrypted SharedPreferences, resets domain caches, and restores clean defaults.
   - Cloud erasure executes authenticated owner-filtered queries (`whereEqualTo("userId", uid)`) and chunked write batches (`<= 400` ops) across `businessProfile`, `prospects`, `leads`, and `playbook`, reporting exact deleted counts and honoring optional post-deletion sign-out.

---

## 4. Google Play Feb 2027 Vitals & Release Packaging

- **RAM & ROM Policy Tiers (`PlayMemoryVitalsEvaluator`)**:
  - `4 GB Baseline`: 180 MB FG RAM cap, 90 MB BG cap, 0 MB retained BG bitmaps, 25 MB local ROM cap.
  - `6 GB Mid-Tier`: 250 MB FG RAM cap, 120 MB BG cap, 0 MB retained BG bitmaps, 35 MB local ROM cap.
  - `8 GB+ High-Tier`: 350 MB FG RAM cap, 150 MB BG cap, 0 MB retained BG bitmaps, 50 MB local ROM cap.
- **Release Hardening**: `isMinifyEnabled = true`, `isShrinkResources = true`, `android:allowBackup="false"` with explicit `backup_rules.xml` & `data_extraction_rules.xml` exclusions, `packaging.jniLibs.useLegacyPackaging = false` (16 KB page alignment), and ProGuard `-assumenosideeffects` stripping of `android.util.Log.v/d/i`.
