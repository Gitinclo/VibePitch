# CRM Stage SOP — Branded Demo Ready (`DEMO_READY`) #20: Referral Ask Execution

- **Pipeline Stage**: `DEMO_READY`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Referral Ask Execution** while a prospect is in `DEMO_READY`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
