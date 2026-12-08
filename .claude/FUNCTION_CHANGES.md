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

## [2026-12-08] - "Take photo anyway" when the corn gate misses a real leaf; plainer farm-sharing text (D-18)

Android, docs. Room schema v6 → v7: `diagnosis_records.cornUnsure` (INTEGER NOT NULL DEFAULT 0).
`capture_config.json` adds `manual_capture_after_checks` (15, development value). No backend or
model change.

**Why:** the panel's revision list, B1-8 (real corn leaves are sometimes not detected) and B1-5
(make "Add a farm to share" easy to understand). Decision D-18 by Fabio Joseph Tugonon, 2026-12-08.

### 1. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/scan/LeafQuality.kt`
* `CaptureConfig.manualCaptureAfterChecks`: new required value (1–300).
* `ManualCaptureOffer` (new): true after N live checks in a row with no corn leaf; stays true until `reset`.

### 2. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/scan/ScanFragment.kt`
* `renderCameraStatus` / `showManualCapture`: show the note and the "Take photo anyway" button.
* `takeLivePhoto(manual)` / `onLivePhoto(..., manual)`: a manual photo the gate rejects is kept and analysed with `cornUnsure = true`; an automatic one is still dropped.
* `analyze` / `onDetectionSuccess`: pass `cornUnsure` to the saved record and to the guest preview.

### 3. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/result/ResultBottomSheet.kt`
* `bind`: "Not sure this is a corn leaf" notice and retake button for a `cornUnsure` scan.
* `renderShareState`, `renderFarmChoice`, `needsFarm`, `shareToCommunity`: no share or upload for a `cornUnsure` scan.
* `newPreview(..., cornUnsure)`: guest result shows the same notice.

### 4. Files: `DiagnosisRecordEntity.kt`, `AppDatabase.kt`, `schemas/.../7.json`, `ShareQueue.kt`, `LeafCameraController.kt`
* `cornUnsure` column; `MIGRATION_6_7`; `ShareQueue.drainWhileOnline` skips `cornUnsure` scans; `CaptureConfigLoader` reads `manual_capture_after_checks`.

### 5. Files: `fragment_scan.xml`, `strings.xml`, `capture_config.json`
* `scanCameraManualNote`, `scanCameraManualButton`; new strings `scan_camera_manual*`, `result_corn_unsure_*`, `result_saved_corn_unsure`.
* B1-5: shorter `scan_need_farm_message`, `result_farm_hint`, `result_share_location_farm`, `result_share_location_phone`, `farm_privacy_note` (same facts, plainer words).

### 6. Tests and docs
* `ManualCaptureOfferTest` (new, 4 tests); `LeafQualityTest` config updated. `testDebugUnitTest`: 195 tests, 0 failures.
* D-18 in `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`; note in `09_ML_MODEL_CONTRACT.md`; rows 4 and 5 in `.claude/Initial Documentations.md`.

**Unchanged:** the corn gate model, its 0.5 threshold and the two-view check; automatic capture (corn only); the camera-app fallback; the backend.

---

## [2026-12-08] - Panel revisions: farm-coloured map, alerts by distance, alert opens the reports (D-15, D-16, D-17)

Android, backend, docs. Schema change: `notifications.outbreakId` (optional). Contract: new query
`alertFocus:forOutbreak`; `users:communityFarms` adds `reports`; `notifications:mine` and the push
data add `outbreakId` / `outbreak_id`. Older app builds ignore the new fields.

**Why:** the panel's revision list (recorded in `.claude/Initial Documentations.md`), items 1, 2, 3,
4, 7, 8, 9 and 17. Decisions by Fabio Joseph Tugonon, 2026-12-08.

### 1. File: `CornGuard/backend/convex/lib/alertDistance.ts` (new) and `scripts/alert-distance.test.mts` (new)
* `ALERT_DISTANCE_KM` (2 km NLB / GLS, 5 km rust), `distanceToFarmM`, `chooseRecipients`, `distanceText`: who is alerted, pure and unit-tested (13 tests, in `npm run test:rules`).

### 2. File: `CornGuard/backend/convex/outbreakAlerts.ts`
* `outbreakSources`: the verified report points behind an outbreak (7 days, counted farmers only, no seeds).
* `recipientsFor`: farms within the alert distance; farmers with no located farm keep the barangay + neighbours rule.
* `sendOutbreak`: per-recipient message naming the distance and farm; stores `outbreakId`.

### 3. File: `CornGuard/backend/convex/alertFocus.ts` (new)
* `forOutbreak`: confirmed outbreak, signed-in users only: barangay, level, report points, latest report with photo URL, confidence, reporter's profile name, farm name.

### 4. Files: `schema.ts`, `push.ts`, `notifications.ts`, `users.ts`, `lib/mapPrivacy.ts`, `devAccounts.ts`, `scripts/alert-scenarios.mjs`
* `notifications.outbreakId`; push data `outbreak_id`; `mine` returns it.
* `communityFarms`: each walked farm lists its verified disease reports (4 weeks) per disease.
* `mapPrivacy.ts`: comment records the D-17 widening.
* `prepareDemoFarmers` (CLI only, demo@ .. demo6@cornguard.app) and `alert-scenarios.mjs farms`: defense demo farms at 0, 0.8, 1.6, 3.5 and 8 km.

### 5. Android
* `assets/map/outbreak-map.html`: `otherFarmStatus`, rewritten `otherFarmPopupHtml`, farm fills follow the disease pills; `window.focusOutbreak` (reports, pulsing latest, card with photo).
* `ui/map/OutbreakFocus.kt` (new); `MapFragment.applyOutbreakFocus`, `observeOutbreakFocus`, `communityFarmsJson` sends `reports`.
* `MainActivity` (`EXTRA_OUTBREAK_ID`), `CornGuardMessagingService`, `NotificationsFragment.open`, `AppNotification`, `InboxNotificationDto`, `ConvexNotificationRepository`, `CommunityFarm` / `CommunityFarmReport`, `CommunityFarmDto` / `FarmReportDto`, `GisRepository.getAlertFocusJson`.
* `strings.xml`: channel descriptions, Share consent (photo), "Record my farm" and its hint, onboarding map text, `map_outbreak_focus_unavailable`.

### 6. Docs
* Decision gates D-15, D-16, D-17; `docs/OUTBREAK_DETECTION_METHOD.md` §2.2 (three numbers), §2.3 (baseline example), §2.4 (why weekly), §2.5 (alert distance); `docs/OUTBREAK_ALERT_TRIGGER.md` §8; `.claude/PROJECT_CONTEXT.md`, `API_CONTRACT.md`, `08_DATA_AND_INTEGRATION_CONTRACT.md`; panel list in `.claude/Initial Documentations.md`.

**Unchanged:** the outbreak level rule (D-07, per barangay); admin confirmation before any alert; pin-only farms stay private; the offline scan.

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
