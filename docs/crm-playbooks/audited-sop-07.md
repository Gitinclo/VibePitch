# CRM Stage SOP — Audited Lead (`AUDITED`) #07: Demo Load & Pre-Flight

- **Pipeline Stage**: `AUDITED`
- **Screen**: `ProspectCrmScreen` + `VibePitchWorkspaceCoordinator`

## Tactical Procedure
Execute **Demo Load & Pre-Flight** while a prospect is in `AUDITED`. All stage transitions persist via `VibePitchRepository.updateProspect` (online authenticated) or AES-256-GCM encrypted `LocalGuestSessionManager` (Guest Mode / offline fallback).
