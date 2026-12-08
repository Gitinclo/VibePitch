# Dental Clinics & Private Tutors — Operational Playbook #24: Mobile 90Hz Presentation Polish

- **NicheKey**: `DENTAL_AND_TUTORS`
- **Reference Pricing Anchor**: $300 setup / $45 mo (bounded by `InputBoundsValidator`: setup `0–50,000`, retainer `0–5,000`, deposit `0–100%`)

## Execution Blueprint
Configure `DENTAL_AND_TUTORS` inside **Brand Studio** and present the live interactive estimator in **Live Demo** (`Presentation Mode`). Focus on **Mobile 90Hz Presentation Polish** so the local decision-maker immediately sees measurable booking and deposit lift without custom backend risk.

## Guardrails
- Offload card checkout to external Stripe Payment Links.
- Capture demo leads locally (AES-256-GCM UFS storage in Guest Mode) or sync to owner-isolated `/users/{uid}/leads` in Cloud Firestore.
