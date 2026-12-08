# CRM Stage SOP — Audited Lead (`AUDITED`) #14: Stripe Link Confirmation

- **Pipeline Stage**: `AUDITED`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Stripe Link Confirmation** while a prospect is in `AUDITED`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
