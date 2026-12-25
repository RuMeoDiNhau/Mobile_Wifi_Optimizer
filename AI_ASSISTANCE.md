# AI Usage and Contribution Statement

This ledger documents AI assistance used during development and Assignment 3 preparation following CO3043 disclosure levels (`L0`: No AI, `L1`: Conceptual & Learning Support, `L2`: Assisted Implementation & Drafting).

| Scope and files | AI tool and level | AI contribution | Team contribution and verification |
| --- | --- | --- | --- |
| Core Android MVP, Figma UI/UX, GitHub Wiki, Behance case study | ChatGPT, Antigravity — L1 | Architecture review, edge-case suggestions, regression test scaffolding | The team designed the Figma prototype, implemented the Android application, fixed lifecycle/Lint issues, added the TCP latency tie-breaker from `P01` observations, and verified all 304 Gradle unit tests. |
| Backend advice & metrics service, Docker, Prometheus, OpenAPI, CI/CD (`backend/`, `swagger.yaml`, `.github/workflows/`, `WloWebService.kt`) | Codex, Antigravity — L2 | Drafted Node.js 24 HTTP service, `WloWebService`, Dockerfile, workflows, and HTTP tests | The team reviewed source code, deployed the public HTTPS backend (`https://wlo-api.onrender.com`), verified green GitHub Actions CI, signed Release APK `v1.1.0`, and verified live endpoints (`/health`, `/v1/advice`, `/metrics`). |
| Landing Page, A0 Poster & LaTeX report (`docs/landing-page/`, `report/`) | Codex, Antigravity — L2 | Assisted with responsive HTML/CSS updates, vector poster script, and HCMUT LaTeX layout | The team reviewed technical content, executed Android 13 (API 33) and physical-device QA (`A01–A10`), captured/redacted real screenshots, and verified all public links. |
| User testing sessions, survey analysis, and field monitoring (`report/evidence/USER_TEST.md`, `survey.csv`) | None — L0 | No AI used to generate user feedback or monitoring data | The team directly conducts testing with >= 5 external participants, compiles anonymized `survey.csv`, collects UTC-window monitoring data, and interprets real results. |
