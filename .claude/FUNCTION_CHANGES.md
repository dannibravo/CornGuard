# CornGuard — Function & Model Changelog

This file tracks granular, function-level modifications made in the codebase, documenting what was
changed and why for each file update. Every commit destined for push adds an entry here in the same
commit (see [CLAUDE.md](CLAUDE.md), "Changelog Requirement").

Work before 2026-12-07 is not back-filled here: see `git log origin/develop`, the GitHub Releases
(`vX.Y.Z-debug`), and the documents in `docs/`.

## Entry format

```
## [YYYY-MM-DD] - <short title>

<Area: Android / backend / admin web / ML / GIS / docs. Note schema or contract changes, or "none".>

**Why:** <the problem or request, and who asked>

### 1. File: `<path>`
* `<function or class>`: <what changed>

**Unchanged:** <anything a reader might assume changed but did not>
```

Newest entry first.

---

## [2026-12-07] - `.claude/` context folder for Claude and the team

Docs only; no application code, schema, API or model change.

**Why:** Requested by Fabio: give CornGuard the same `.claude/` context format as AgriSureGIS, filled
with CornGuard's existing data, with `[TODO: ...]` placeholders for what the team will supply.
Reconciled against the code on `origin/develop` at `fda38fa`.

### 1. Files: `.claude/*.md` (new)
* `CLAUDE.md`: entry point for Claude in this repository: reading order, source priority, team at a
  glance, current status, core rules, git / Convex deployment / local execution rules, changelog
  requirement, required process before writing code.
* `PROJECT_CONTEXT.md`, `MASTER_DEVELOPMENT_CONTEXT.md`, `DEVELOPMENT_PLAN.md`: what CornGuard is,
  the current architecture and rules, and per-sprint status.
* `API_CONTRACT.md`: every public Convex function by module, with its access guard.
* `BACKEND_DATABASE_WORKFLOW.md`, `ENV_GUIDE.md`, `LOCAL_SERVER_SETUP.md`, `GIS_SETUP.md`: backend
  tables and workflow, configuration, local setup, GIS data.
* `GITHUB_WORKFLOW.md`, `TEAM.md`, `TEAM_RESPONSIBILITIES.md`: current git practice and the team.
* `Initial Documentations.md`: the study as proposed and the proposal-defense panel's comments.
* `FUNCTION_CHANGES.md`: this changelog.

**Unchanged:** `CornGuard/claude/` (the original development pack) stays as it is; `.claude/` points
to it for the decision gates and the data, ML and testing contracts. Records found out of date
while writing these files (listed under "Known gaps" in `CLAUDE.md`) were not edited.
