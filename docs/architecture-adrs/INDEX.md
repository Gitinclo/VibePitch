# Architecture Decision Records (75 ADRs)

Chronological engineering decisions shaping VibePitch Studio (`com.gitinclo.vibepitch`).

| ADR | Title | Status |
|---|---|---|
| ADR-001 | [Refactor Package Namespace from com.example to com.gitinclo.vibepitch](./adr-001.md) | Accepted |
| ADR-002 | [Preserve Firebase applicationId Compatibility Across Namespace Migration](./adr-002.md) | Accepted |
| ADR-003 | [Adopt Explicit AuthGuardState Sealed Hierarchy Over Throwing requireUserId()](./adr-003.md) | Accepted |
| ADR-004 | [Standardize Repository Failures with DataResult<T> and UnauthenticatedSessionException](./adr-004.md) | Accepted |
| ADR-005 | [Decompose Monolithic MainActivity into Thin Edge-to-Edge Shell](./adr-005.md) | Accepted |
| ADR-006 | [Extract Session Routing into VibePitchNavGraph](./adr-006.md) | Accepted |
| ADR-007 | [Split God-ViewModel into VibePitchViewModel, Delegates, and WorkspaceCoordinator](./adr-007.md) | Accepted |
| ADR-008 | [Centralize Client-Server Bounds Validation in InputBoundsValidator](./adr-008.md) | Accepted |
| ADR-009 | [Synchronize Firestore Security Rules Bounds with Client Validators](./adr-009.md) | Accepted |
| ADR-010 | [Adopt Jetpack CredentialManager Google Sign-In Without Anonymous Auth Fallbacks](./adr-010.md) | Accepted |
| ADR-011 | [Implement 30-Day Local Guest Mode with Day 20 Soft Prompt and Day 31 Upgrade Gate](./adr-011.md) | Accepted |
| ADR-012 | [Guarantee Idempotent Guest-to-Cloud Migration via migrateGuestDataToCloud](./adr-012.md) | Accepted |
| ADR-013 | [Implement Offline-First Local Storage Fallback with Live Status Dot Chip](./adr-013.md) | Accepted |
| ADR-014 | [Enforce Adaptive NavigationBar and NavigationRail via BoxWithConstraints](./adr-014.md) | Accepted |
| ADR-015 | [Use Material Design 3 ColorScheme and Typography Tokens Without Hardcoded Hex](./adr-015.md) | Accepted |
| ADR-016 | [Mark All UI and Domain Snapshot Models @Immutable for Compose Skipping](./adr-016.md) | Accepted |
| ADR-017 | [Apply Stable Keys and ContentTypes to LazyColumn Lists](./adr-017.md) | Accepted |
| ADR-018 | [Prevent Infinite LaunchedEffect Loops with Primitive State Keys](./adr-018.md) | Accepted |
| ADR-019 | [Clean Up NetworkConnectivityObserver Callbacks in awaitClose](./adr-019.md) | Accepted |
| ADR-020 | [Disable Form Submission Buttons During In-Flight Coroutine Requests](./adr-020.md) | Accepted |
| ADR-021 | [Protect Flow Collectors with CancellationException-Safe Catch Boundaries](./adr-021.md) | Accepted |
| ADR-022 | [Unwrap Nested FirebaseFirestoreException Causes in Error Handlers](./adr-022.md) | Accepted |
| ADR-023 | [Standardize Structured FirestoreErrorContext JSON Diagnostics](./adr-023.md) | Accepted |
| ADR-024 | [Bind Named Firestore Database ID via R.string.firestore_database_id](./adr-024.md) | Accepted |
| ADR-025 | [Enforce Single-Database Declaration in firebase.json for Emulator Accuracy](./adr-025.md) | Accepted |
| ADR-026 | [Adopt Two-Tier Firestore Testing: Node.js Rules Tests Before Robolectric Suite](./adr-026.md) | Accepted |
| ADR-027 | [Use LooperMode.INSTRUMENTATION_TEST in FirestoreEmulatorTestBase](./adr-027.md) | Accepted |
| ADR-028 | [Configure Gradle Test Task failFast and 2-Minute Timeout](./adr-028.md) | Accepted |
| ADR-029 | [Route Robolectric Maven Dependencies via Google Maven Central Mirror](./adr-029.md) | Accepted |
| ADR-030 | [Enable R8 Minification and Resource Shrinking for Release Builds](./adr-030.md) | Accepted |
| ADR-031 | [Maintain Custom ProGuard Keep Rules for Firestore Data Models](./adr-031.md) | Accepted |
| ADR-032 | [Designate Realme 8 5G (Dimensity 700 / 4GB RAM) as Hardware Baseline](./adr-032.md) | Accepted |
| ADR-033 | [Implement DimensityCpuScheduler 6-Thread Cortex-A55 Background Pool](./adr-033.md) | Accepted |
| ADR-034 | [Isolate UFS 2.1 SharedPreferences I/O on Single-Thread Sequential Dispatcher](./adr-034.md) | Accepted |
| ADR-035 | [Introduce Central HardwareGovernor for Dimensity 700 Performance Profiles](./adr-035.md) | Accepted |
| ADR-036 | [Pair preferredDisplayModeId and preferredRefreshRate for Realme UI 4.0](./adr-036.md) | Accepted |
| ADR-037 | [Sample Choreographer Frames into 64-Entry Zero-Allocation Ring Buffer](./adr-037.md) | Accepted |
| ADR-038 | [Throttle HardwareTelemetryState Compose Emissions to 500ms Cadence](./adr-038.md) | Accepted |
| ADR-039 | [Bind PowerManager Thermal Listener for Automatic 60Hz Thermal Fallback](./adr-039.md) | Accepted |
| ADR-040 | [Implement Manual 90Hz/60Hz Thermal Fallback Toggle in Hardware HUD](./adr-040.md) | Accepted |
| ADR-041 | [Use Single-Pass Flat Vector Canvas Gauges for Mali-G57 MC2 Fill-Rate](./adr-041.md) | Accepted |
| ADR-042 | [Keep 720p Fill-Rate Saver Non-Destructive to 1080x2400 Compose Density](./adr-042.md) | Accepted |
| ADR-043 | [Implement Non-Blocking ComponentCallbacks2 onTrimMemory Cache Eviction](./adr-043.md) | Accepted |
| ADR-044 | [Prohibit Synchronous System.gc() Calls on the Main Render Thread](./adr-044.md) | Accepted |
| ADR-045 | [Preserve Backward Compatibility via RealmeHardwareOptimizer Subclassing HardwareGovernor](./adr-045.md) | Accepted |
| ADR-046 | [Adopt AES-256-GCM (AES/GCM/NoPadding) as Application AEAD Standard](./adr-046.md) | Accepted |
| ADR-047 | [Enforce Fresh 96-Bit SecureRandom Nonce on Every Encryption Call](./adr-047.md) | Accepted |
| ADR-048 | [Enforce 128-Bit GCM Authentication Tag Verification Before Plaintext Release](./adr-048.md) | Accepted |
| ADR-049 | [Bind Immutable Owner/Collection AAD Context via cipher.updateAAD()](./adr-049.md) | Accepted |
| ADR-050 | [Standardize Self-Describing ENCv1: URL-Safe Base64 Payload Envelopes](./adr-050.md) | Accepted |
| ADR-051 | [Provision 256-Bit Master Key via AndroidKeyStore Hardware TEE](./adr-051.md) | Accepted |
| ADR-052 | [Provide Automatic 256-Bit JVM SecretKeySpec Fallback for Robolectric Tests](./adr-052.md) | Accepted |
| ADR-053 | [Include PBKDF2WithHmacSHA256 Passphrase Key Derivation Utility](./adr-053.md) | Accepted |
| ADR-054 | [Encrypt All LocalGuestSessionManager JSON Payloads at Rest on UFS 2.1](./adr-054.md) | Accepted |
| ADR-055 | [Encrypt Sensitive Firestore PII Fields While Preserving Queryable Metadata](./adr-055.md) | Accepted |
| ADR-056 | [Support Transparent Legacy Plaintext Reads for Zero-Downtime Encryption Rollout](./adr-056.md) | Accepted |
| ADR-057 | [Expand Firestore Rule String Max Bounds for ENCv1 Base64url Ciphertext](./adr-057.md) | Accepted |
| ADR-058 | [Surface Live AES-256-GCM Nonce Rotation and AAD Tamper Inspector in Compliance Hub](./adr-058.md) | Accepted |
| ADR-059 | [Offload Payment Collection Strictly to External Stripe Payment Links](./adr-059.md) | Accepted |
| ADR-060 | [Offload Sensitive Client Intake Forms to External Zero-Trust Forms](./adr-060.md) | Accepted |
| ADR-061 | [Embed 100 Vibe Coding Agent Guardrails Explorer and Prompt Exporter In-App](./adr-061.md) | Accepted |
| ADR-062 | [Organize 7 Turnkey Verticals Across 3 Revenue Streams in NicheCatalog](./adr-062.md) | Accepted |
| ADR-063 | [Memoize PitchScriptGenerator Outputs with Explicit Cache Eviction Hooks](./adr-063.md) | Accepted |
| ADR-064 | [Validate All 35 NicheKey x OfferArchetype Combinations Automatically](./adr-064.md) | Accepted |
| ADR-065 | [Enforce BackHandler Discipline for Presentation Mode and Tab Navigation](./adr-065.md) | Accepted |
| ADR-066 | [Apply WindowInsets.safeDrawing Across Edge-to-Edge Scaffolds](./adr-066.md) | Accepted |
| ADR-067 | [Guarantee 48dp Minimum Touch Targets and Semantics Content Descriptions](./adr-067.md) | Accepted |
| ADR-068 | [Assign snake_case Modifier.testTag Identifiers to All Interactive Controls](./adr-068.md) | Accepted |
| ADR-069 | [Centralize User-Facing Copy and App Name Synchronization Across Strings and Metadata](./adr-069.md) | Accepted |
| ADR-070 | [Exclude Ephemeral Firebase Debug Logs and Local Secrets in .gitignore](./adr-070.md) | Accepted |
| ADR-071 | [Document Global 150+ Country Privacy Alignment in PRIVACY.md](./adr-071.md) | Accepted |
| ADR-072 | [Maintain In-App ComplianceDocsDialog Synchronized with Root Governance Docs](./adr-072.md) | Accepted |
| ADR-073 | [Run Mechanical Auth Grep Gate Against app/src/main Before Release](./adr-073.md) | Accepted |
| ADR-074 | [Keep Root Documentation Minimal While Scaling Deep Knowledge Under docs/](./adr-074.md) | Accepted |
| ADR-075 | [Enforce Zero-Placeholder Complete File Implementations Across All Modules](./adr-075.md) | Accepted |
