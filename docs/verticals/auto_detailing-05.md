# Auto Detailing & Ceramic Coating — Operational Playbook #05: Brand Color Swatch Psychology

- **NicheKey**: `AUTO_DETAILING`
- **Reference Pricing Anchor**: $250 setup / $35 mo (bounded by `InputBoundsValidator`: setup `0–50,000`, retainer `0–5,000`, deposit `0–100%`)

## Execution Blueprint
Configure `AUTO_DETAILING` inside **Brand Studio** and present the live interactive estimator in **Live Demo** (`Presentation Mode`). Focus on **Brand Color Swatch Psychology** so the local decision-maker immediately sees measurable booking and deposit lift without custom backend risk.

## Guardrails
- Offload card checkout to external Stripe Payment Links.
- Capture demo leads locally (AES-256-GCM UFS storage in Guest Mode) or sync to owner-isolated `/users/{uid}/leads` in Cloud Firestore.
