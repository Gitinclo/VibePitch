# CRM Stage SOP — Closed Won & Handed Over (`CLOSED_WON`) #15: External Form Mapping

- **Pipeline Stage**: `CLOSED_WON`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **External Form Mapping** while a prospect is in `CLOSED_WON`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
