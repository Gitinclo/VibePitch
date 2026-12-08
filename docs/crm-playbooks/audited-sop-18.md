# CRM Stage SOP — Audited Lead (`AUDITED`) #18: Stage Advancement Trigger

- **Pipeline Stage**: `AUDITED`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Stage Advancement Trigger** while a prospect is in `AUDITED`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
