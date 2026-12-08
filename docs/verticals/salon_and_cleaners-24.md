# Salons, Spas & Local Cleaners — Operational Playbook #24: Mobile 90Hz Presentation Polish

- **NicheKey**: `SALON_AND_CLEANERS`
- **Reference Pricing Anchor**: $200 setup / $30 mo (bounded by `InputBoundsValidator`: setup `0–50,000`, retainer `0–5,000`, deposit `0–100%`)

## Execution Blueprint
Configure `SALON_AND_CLEANERS` inside **Brand Studio** and present the live interactive estimator in **Live Demo** (`Presentation Mode`). Focus on **Mobile 90Hz Presentation Polish** so the local decision-maker immediately sees measurable booking and deposit lift without custom backend risk.

## Guardrails
- Offload card checkout to external Stripe Payment Links.
- Capture demo leads locally (AES-256-GCM UFS storage in Guest Mode) or sync to owner-isolated `/users/{uid}/leads` in Cloud Firestore.
