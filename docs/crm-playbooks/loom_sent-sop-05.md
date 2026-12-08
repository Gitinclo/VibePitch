# CRM Stage SOP — 90s Loom Sent (`LOOM_SENT`) #05: Pricing Anchor Check

- **Pipeline Stage**: `LOOM_SENT`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Pricing Anchor Check** while a prospect is in `LOOM_SENT`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
