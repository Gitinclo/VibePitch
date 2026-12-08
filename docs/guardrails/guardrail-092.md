# Vibe Coding Guardrail #092

- **Category**: X. Self-Verification & Loop Prevention
- **Applies To**: VibePitch Studio (`com.gitinclo.vibepitch`)
- **Verification**: Enforced via code review, automated Gradle tests, and `VibeCodingGuardrailsCatalog`.

## Rule Specification
Maintain strict engineering discipline for Guardrail #092 under **Self-Verification & Loop Prevention**. All edits affecting `VibePitchViewModel`, `VibePitchRepository`, `HardwareGovernor`, `PlayMemoryVitalsEvaluator`, and `Aes256GcmCryptoEngine` must preserve backward-compatible contracts, enforce explicit `Result`/`UiState` handling, and keep module boundaries crisp.

## Compliance Checklist
- [ ] Verified against `app/src/main/java/com/gitinclo/vibepitch/`
- [ ] No hardcoded secrets, mock fallbacks, or weakened Firestore rules
- [ ] Covered by automated tests (`gradle :app:testDebugUnitTest` / `node --test firestore.test.js`)
