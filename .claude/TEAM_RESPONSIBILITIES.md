# CornGuard - Team Responsibilities

Reconciled with [CLAUDE.md](CLAUDE.md) and [TEAM.md](TEAM.md) on **2026-12-07**. The original
version, with per-sprint example branches, is
[`CornGuard/claude/07_TEAM_RESPONSIBILITIES_AND_FEATURE_BRANCHES.md`](../CornGuard/claude/07_TEAM_RESPONSIBILITIES_AND_FEATURE_BRANCHES.md).

## Roles & Areas of Ownership

| Area | Original owner (plan) | Current owner |
|---|---|---|
| Android app: structure, UI, navigation, camera, local data, TFLite client, release builds | Ligue | [TODO] |
| Backend (Convex): schema, auth, functions, storage, push, security | Panes | [TODO] |
| Shared Convex deployment (dev / prod), its settings and data | Panes | [TODO: Acenas per the Dec 2026 handoff?] |
| Community, GIS data, heatmap and outbreak logic | Panes | [TODO] |
| Admin website (`CornGuard/admin-web/`) | not in the plan | [TODO] |
| ML: dataset, training, evaluation, TFLite export, model contract | Acenas | [TODO] |
| Field validation and expert evidence (D-12) | Acenas | [TODO] |
| Decision gates and study documents | all | [TODO] |
| Testing guide and UAT | all | [TODO] |
| GitHub Releases (debug APKs) | Ligue (release builds) | [TODO] |

## Branch naming
Branches are named after the task, not the person (`feature/<slug>`, `fix/<slug>`, `test/<slug>`),
from `origin/develop`. Markdown-only changes go straight onto `develop`. Details:
[GITHUB_WORKFLOW.md](GITHUB_WORKFLOW.md).

## Review Ownership (from the original plan)
A PR that changes a shared contract needs review from the affected owner:
- Model input/output → the ML owner and the Android owner
- Backend schema/security → the backend owner and the consuming developer
- Android navigation/shared UI → the Android owner
- GIS/report metadata → the backend owner and the Android owner
- Outbreak logic → the backend owner, plus the expert-approval record (D-07)
- Release/integration → everyone

No developer is the only reviewer of their own PR.

## Review and Merging Workflow
- Any change to `backend/convex/schema.ts`, the access rules or the outbreak rules is proposed to
  the backend owner first. [TODO: confirm who.]
- Pushing backend code to the shared Convex dev deployment is coordinated with the team first
  (`npx convex dev` replaces everyone's dev backend).
- Code reaches `develop` through a reviewed branch; `main` only receives `develop` at a release
  point. See the practice note in [GITHUB_WORKFLOW.md](GITHUB_WORKFLOW.md), Phase 5.
