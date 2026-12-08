# CRM Stage SOP — Branded Demo Ready (`DEMO_READY`) #06: Deposit Split Verification

- **Pipeline Stage**: `DEMO_READY`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Deposit Split Verification** while a prospect is in `DEMO_READY`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
