# Privacy & Data Safety Brief #114: ISO/IEC 27701 Aligned Jurisdiction Profile #114

- **Standard Baseline**: ISO/IEC 27701 + Google Play Data Safety Policy
- **In-App Controls**: `ComplianceDocsDialog` (`PRIVACY` & `DELETE DATA` tabs) + `DeleteMyDataSection`

## VibePitch Studio Controls
1. **Data Minimization**: Stores only user-authored B2B agency profile, prospect pipeline, captured demo leads, and 14-day playbook checklist.
2. **Encryption at Rest**: Local Guest Mode UFS 2.1 preferences and Cloud Firestore PII fields are encrypted with AES-256-GCM AEAD (`Aes256GcmCryptoEngine`) with 96-bit nonces and AAD context binding.
3. **Right to Erasure**: Users can permanently wipe Local Encrypted Guest Storage and/or all four Cloud Firestore subcollections (`businessProfile`, `prospects`, `leads`, `playbook`) directly in-app via **Delete My Data**.
