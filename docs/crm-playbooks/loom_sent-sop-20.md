# CRM Stage SOP — 90s Loom Sent (`LOOM_SENT`) #20: Referral Ask Execution

- **Pipeline Stage**: `LOOM_SENT`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Referral Ask Execution** while a prospect is in `LOOM_SENT`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
