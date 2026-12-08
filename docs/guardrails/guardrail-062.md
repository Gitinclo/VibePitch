# Vibe Coding Guardrail #062

- **Category**: VII. Firestore & Local Persistence Safety
- **Applies To**: VibePitch Studio (`com.gitinclo.vibepitch`)
- **Verification**: Enforced via code review, automated Gradle tests, and `VibeCodingGuardrailsCatalog`.

## Rule Specification
Maintain strict engineering discipline for Guardrail #062 under **Firestore & Local Persistence Safety**. All edits affecting `VibePitchViewModel`, `VibePitchRepository`, `HardwareGovernor`, `PlayMemoryVitalsEvaluator`, and `Aes256GcmCryptoEngine` must preserve backward-compatible contracts, enforce explicit `Result`/`UiState` handling, and keep module boundaries crisp.

## Compliance Checklist
- [ ] Verified against `app/src/main/java/com/gitinclo/vibepitch/`
- [ ] No hardcoded secrets, mock fallbacks, or weakened Firestore rules
- [ ] Covered by automated tests (`gradle :app:testDebugUnitTest` / `node --test firestore.test.js`)
