# CornGuard - Git Workflow

Repository: `https://github.com/dannibravo/CornGuard` (owner: Panes). The original, longer workflow
is [`CornGuard/claude/11_OFFICIAL_GITHUB_WORKFLOW.md`](../CornGuard/claude/11_OFFICIAL_GITHUB_WORKFLOW.md);
where the two differ, this file records the current practice.

## Branches
- **`main`:** stable release/demo branch. It has not moved since 2026-09-06 (`b1f78d2`) and still
  holds the old Firebase line. Never commit to it directly.
- **`develop`:** the integration branch and the base for all work. Since 2026-11-22 it carries the
  Convex system (it was `develop-v2`; the old Firebase `develop` survives only as a local backup
  branch, `backup/develop-firebase-line`, on Fabio's machine).
- **Work branches**, from `origin/develop`, named after the task, not the person:
  - `feature/<slug>`, e.g. `feature/leaf-camera-guide`, `feature/map-heat-farms-redesign`
  - `fix/<slug>`, e.g. `fix/farm-upload-error`
  - `test/<slug>`, e.g. `test/offline-scan`
- **Documents only:** a change that touches only Markdown is committed **straight onto `develop`**,
  with no branch (team rule, 2026-12-07). Branch only when the work changes code. Older docs went
  through `docs/*` branches; don't create new ones.

## Phase 1 — Before Coding
1. Update and branch from the remote `develop`:
   ```bash
   git fetch origin
   git checkout -b feature/<slug> origin/develop
   ```
2. A local `develop` may be stale (on 2026-12-07 one was 37 ahead / 85 behind). Check before using it:
   ```bash
   git rev-list --left-right --count origin/develop...develop
   ```

## Phase 2 — During Development
- Work only on your branch. Small commits with a prefix: `feat:`, `fix:`, `test:`, `docs:`,
  `refactor:`, `build:`, `chore:` (a scope is common: `feat(scan): ...`, `fix(map): ...`).
- Commit messages carry the developer's authorship only: no AI co-author or "Generated with"
  lines.
- If `develop` moves, merge it into your branch:
  ```bash
  git fetch origin
  git merge origin/develop
  ```

## Phase 3 — Before Pushing
- [ ] Android builds (`./gradlew assembleDebug`) and relevant tests pass.
- [ ] Backend: `npm run typecheck` and `npm run test:rules` pass (if `backend/` changed).
- [ ] The offline scan still works with the network off (if the change touches the app's shared code).
- [ ] No secrets: `local.properties`, `.env*`, service-account JSON, keystores, APKs.
- [ ] No local-only files (`.git/info/exclude`: `HANDOFF_UI_REDESIGN.md`, `HANDOFF_TESTING.md`, `.local-test/`, `mockup/`, root `android/` and `ml/`).
- [ ] Contracts updated if a data or model shape changed (`CornGuard/claude/08`, `09`).
- [ ] No decision gate silently resolved in code.
- [ ] [.claude/FUNCTION_CHANGES.md](FUNCTION_CHANGES.md) updated in the same commit.

## Phase 4 — Push and Pull Request
```bash
git push -u origin feature/<slug>
```
If Claude's shell can't push (no GitHub credentials), hand the command to the developer.

PR template (from `11_OFFICIAL_GITHUB_WORKFLOW.md`):
```
Title: <short, module-focused>

Completed:
- ...

Contract changes:
- ... (or None)

Tested:
- devices/emulators, online/offline, test cases

Screenshots / evidence:
- ...

Known issues:
- ...

Decision gates affected:
- D-xx (or None)
```

## Phase 5 — Code Review
- At least one other developer reviews. Nobody is the only reviewer of their own PR.
- Owner review for shared contracts: model input/output (Acenas + Ligue), backend schema/security
  (Panes + the consuming developer), outbreak logic (Panes + the expert-approval record).
  [TODO: confirm reviewers now that roles have changed.]

> **Practice note (2026-12-07).** On `develop`, 25 merges are local `Merge branch ...` commits and
> 5 are GitHub `Merge pull request` merges, so most work has been merged locally and pushed rather
> than through a reviewed PR. The documented process is unchanged; this note keeps the history
> from reading as a violation of it. [TODO: decide whether PRs are required or this practice is
> the rule, and write it here.]

## Phase 6 — Merge & Cleanup
- Merge into `develop` once approved; delete the branch afterwards.
- Remote branches whose tips are **not** merged into `origin/develop` as of 2026-12-07:
  `docs/scan-review-threshold`, `feature/admin-walked-farms`, `feature/demo-outside-bukidnon`,
  `feature/farm-boundary-gps-scan`, `feature/gis-demo-farm-areas`, `feature/leaf-camera-guide`,
  `feature/map-farm-outline`, `feature/scan-review-threshold`, `fix/farm-boundary-gps-signal`,
  `fix/farm-upload-error`. Some of their work reached `develop` through other branches.
  [TODO: merge or delete each.]

## Phase 7 — Releases
- **Debug APKs** are published as GitHub Releases, not committed. Bump `versionCode` and
  `versionName` in `CornGuard/android/app/build.gradle.kts` in a `chore: release vX.Y.Z` commit,
  build with `./gradlew assembleDebug`, then publish tag `vX.Y.Z-debug` with
  `CornGuard-X.Y.Z-debug.apk` attached (steps in `CornGuard/README.md`). Latest: `v0.2.8.4-debug`.
- Before a release, refresh the bundled treatment guides: `node scripts/guides-snapshot.mjs export`.
- **`develop` → `main`** only when the team agrees `develop` is release-ready (e.g. the final
  defense build), through a PR with all developers approving, then a tag.
  [TODO: when the first `develop` → `main` release happens.]

## Setup Note (one-time)
Branch protection for `main` and `develop` is set in GitHub → Settings → Branches by the repository
owner. [TODO: current protection settings.]
