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

## [2026-12-07] - Any farmer can post in the Community; tips are not disease reports (D-14)

Backend, admin web, Android, docs. No schema change; no field renamed. `admin:listPosts` rows gain
`general: boolean`; `posts:nearbyReports` no longer returns posts without a disease tag.

**Why:** Requested by Fabio: let a farmer post freely (for example tips), not only disease reports,
without being a Verified Farmer. Decided with Cristian as D-14
(`CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`), from
`docs/COMMUNITY_OPEN_POSTING.md`, moved from the root handoff (parts A and B; no badge).

### 1. File: `CornGuard/backend/convex/lib/farmerVerification.ts`
* `FARMER_VERIFICATION_RULES.communityRequiresVerification` (new, `false`): one switch for whether
  posting and commenting need a Verified Farmer.
* `canPostInCommunity` (new): true unless the switch is on and the account doesn't act as verified.
* `isGeneralPost` (new): a post with a blank disease tag is a general post.
* Header comment updated.

### 2. File: `CornGuard/backend/convex/posts.ts`
* `requireVerifiedFarmer` renamed `requireCommunityAccess`, now uses `canPostInCommunity`; used by
  `create` and `addComment`.
* `create`: a general post logs no "posted" verification event.
* `nearbyReports`: leaves out general posts.

### 3. File: `CornGuard/backend/convex/admin.ts`
* `setPostVerification`: refuses general posts.
* `stats.postsUnverified`: counts disease-tagged posts only.
* `listPosts`: returns `general`.

### 4. File: `CornGuard/backend/scripts/farmer-verification.test.mts`
* Tests for `canPostInCommunity` (open and strict rules) and `isGeneralPost`.

### 5. File: `CornGuard/admin-web/src/pages/ModerationPage.tsx`
* Posts tab: a general post shows "General post" / "general" badges and only Hide, Remove or
  Restore (no Verify, Reject or verification history). Intro note explains general posts.

### 6. Files: `CornGuard/android/.../ui/verification/VerificationStatusFragment.kt`, `res/values/strings.xml`
* Pending: "Post and comment in the community" is now "Available", not "After verification".
* Verified: removed the "Post and comment in the community" unlocked row (`status_unlocked_community`
  deleted).
* `status_unverified_intro` and `status_rejected_note` no longer say posting needs verification.

### 7. Docs
* D-14 recorded; handoff moved to `docs/COMMUNITY_OPEN_POSTING.md` with its answers; `.claude/API_CONTRACT.md` and `.claude/PROJECT_CONTEXT.md` updated.

**Unchanged:** outbreak counting (posts never count, D-08); disease-tagged posts are reviewed as
before; suspended accounts still cannot post or comment; map privacy; the app's Create Post sheet.
**Deploy:** the server enforces posting, so a developer must push `posts.ts`/`admin.ts` to the shared
Convex deployment with `npx convex dev` (after pulling) for this to take effect.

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
