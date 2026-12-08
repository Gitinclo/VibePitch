# Security & Cryptography Specification #043: AAD Context Binding & Cross-Tenant Tamper Prevention

- **Module**: `com.gitinclo.vibepitch.security.Aes256GcmCryptoEngine` / `firestore.rules` / `VibePitchRepository`
- **Verification**: `Aes256GcmEncryptionTest`, `VibePitchRepositoryRuleTest`, `firestore.test.js`

## Control Objective
Document and enforce security requirement #043 within **AAD Context Binding & Cross-Tenant Tamper Prevention**. Ciphertexts use `ENCv1:` Base64url envelopes (`12-byte SecureRandom nonce || ciphertext || 16-byte GCM tag`) bound via `cipher.updateAAD()` to immutable owner/collection context (`users/{uid}/{collection}` or `guest_prefs:local_guest_user:{key}`).

## Enforcement Check
- Reject mismatched AAD with `AEADBadTagException` before releasing plaintext.
- Restrict Firestore read/write/delete operations to authenticated `request.auth.uid == userId` with `existing().userId == request.auth.uid`.
