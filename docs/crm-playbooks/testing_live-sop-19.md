# CRM Stage SOP — Client Testing Live (`TESTING_LIVE`) #19: Post-Close Onboarding

- **Pipeline Stage**: `TESTING_LIVE`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Post-Close Onboarding** while a prospect is in `TESTING_LIVE`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
