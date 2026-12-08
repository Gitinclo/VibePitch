# CRM Stage SOP — Audited Lead (`AUDITED`) #17: Encrypted PII Audit

- **Pipeline Stage**: `AUDITED`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Encrypted PII Audit** while a prospect is in `AUDITED`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
