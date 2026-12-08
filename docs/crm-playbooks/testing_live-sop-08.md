# CRM Stage SOP — Client Testing Live (`TESTING_LIVE`) #08: Presentation Mode Handoff

- **Pipeline Stage**: `TESTING_LIVE`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Presentation Mode Handoff** while a prospect is in `TESTING_LIVE`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
