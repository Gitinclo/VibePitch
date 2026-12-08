# CRM Stage SOP — Audited Lead (`AUDITED`) #02: Gap Note Standardization

- **Pipeline Stage**: `AUDITED`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Gap Note Standardization** while a prospect is in `AUDITED`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
