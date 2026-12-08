# CRM Stage SOP — 90s Loom Sent (`LOOM_SENT`) #16: Offline Sync Check

- **Pipeline Stage**: `LOOM_SENT`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Offline Sync Check** while a prospect is in `LOOM_SENT`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
