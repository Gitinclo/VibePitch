# CRM Stage SOP — Closed Won & Handed Over (`CLOSED_WON`) #05: Pricing Anchor Check

- **Pipeline Stage**: `CLOSED_WON`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Pricing Anchor Check** while a prospect is in `CLOSED_WON`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
