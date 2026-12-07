# CornGuard - Development Plan

This is the status view of the plan. The original, detailed sprint plan (tasks per developer) is
[`CornGuard/claude/05_DEVELOPMENT_PLAN.md`](../CornGuard/claude/05_DEVELOPMENT_PLAN.md); the phase
guide is [`13_DEVELOPMENT_PHASE_GUIDE.md`](../CornGuard/claude/13_DEVELOPMENT_PHASE_GUIDE.md).

Status reconciled against the code on **2026-12-07** (`origin/develop` at `fda38fa`), by reading
`CornGuard/android/`, `CornGuard/backend/convex/`, `CornGuard/admin-web/src/`, `docs/` and the git
history.

> **On sprint numbers.** The sprints below are the *original* plan, written when the cloud side
> was Firebase. The backend moved to Convex (D-01), and a large body of work belongs to no sprint.
> **Do not treat any sprint as "the current one" without asking.** [TODO: current sprint or phase.]

## Study timeline (from the manuscript)
- June-July 2026: requirements, interviews, feasibility, SRS
- August-October 2026: dataset collection and system design
- September-November 2026: model training and evaluation
- October-December 2026: Android application development
- November-December 2026: community module development
- December 2026-January 2027: system testing and UAT
- January-February 2027: documentation and completion

Defense dates: [TODO: final defense date and any interim deadlines.]

---

## Sprint 0: Requirements Freeze and Development Setup — Done
* Repository, `develop` branch, Android project, ML pipeline structure. **[Done]**
* Cloud development project. **[Done, then replaced]**: a Firebase dev project first; the
  backend is now Convex (`CornGuard/backend/`).
* Data and model contracts drafted; decision gates D-01 to D-12 listed. **[Done]**

## Sprint 1: Application Foundation, User Profile, Dataset Baseline — Done
* Android shell, Home and navigation (Home, Map, Scan, Feed, History). **[Done]**
* Authentication and profile. **[Done]**: Convex Auth with a 6-digit email code at sign-up.
* Farm data model. **[Done]**: D-03 development decision (Nov 2026): many farms per farmer, one
  owner per farm, a map pin in Bukidnon, private to the owner. GPS-walked boundaries were added
  later, and in December 2026 walked outlines became visible to signed-in farmers
  (`backend/convex/lib/mapPrivacy.ts`).
* Local persistence. **[Done]**: Room (schema versions in `android/app/schemas/`).
* Baseline MobileNetV2 model. **[Done]**

## Sprint 2: Offline Disease Detection, Treatment, Local History — Done
* TFLite disease model in the app. **[Done]**: `cornguard_mobilenetv2_v5` (`docs/ML_V5_FIELD_RETRAINING.md`).
* Camera capture. **[Done]**: in-app CameraX camera with a fixed leaf box and live photo checks;
  the phone's camera app is the fallback.
* Corn gate (reject photos that are not corn). **[Done, beyond the original plan]**
* Diagnosis result, treatment guide, scan history, all offline. **[Done]**
* Android vs Python parity test for the release model. [TODO: status and evidence.]
* Gallery upload. **[Removed]**: scans are camera-only (see `09_ML_MODEL_CONTRACT.md`).
  [TODO: confirm this is the approved final behaviour.]

## Sprint 3: Community Module and Cloud Reporting — Done
* Posts, comments, upvotes, images, location-aware feed. **[Done]**
* Scan-to-report and sharing a scan from a farm. **[Done]**, with an offline share queue.
* Moderation and verification status. **[Done]**, plus farmer reports of posts/comments and an
  append-only verification audit trail.

## Sprint 4: GIS Mapping, Heatmap, Nearby Reports, Notifications — Done with development values
* Map provider. **[Done]**: Leaflet + OpenStreetMap in a WebView (no API key). D-10 is not
  recorded as resolved in `03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`.
* Barangay heat, nearby reports, push notifications (FCM). **[Done]**
* Outbreak rules. **[Done as development values]**: per-barangay baselines, Moderate/Severe
  levels, an admin review of each rise, and alerts to the barangay and its neighbours once an
  admin confirms it. Expert approval pending (D-07).

## Sprint 5: Admin/Moderation, Reference Data, Integration Hardening — Mostly done
* Admin authorization and moderation. **[Done]**
* Admin interface. **[Done]**: a website (`CornGuard/admin-web/`). D-09 said not to build a
  separate web application without approval; the panel suggested exploring web-based monitoring.
  [TODO: record the D-09 decision and who approved it.]
* Treatment guide editing (published to the app, kept offline). **[Done]**
* Release-candidate model, device benchmark, model card. [TODO: status.]

## Sprint 6: System Testing, Field Validation, UAT, Bug Fixing — In progress
* Testing guide for every feature. **[Done]**: `docs/TESTING_GUIDE.md`.
* Backend rule tests (`npm run test:rules`), Android unit and instrumented tests, GIS generator tests. **[Exist]**
* Phone tests of the scan pipeline. **[Partly]**: `docs/ML_V5_PHONE_TEST.md`.
* Farmer UAT (target 30 respondents). [TODO: status.]
* IT expert evaluation (at least 3). [TODO: status.]
* Agricultural expert validation of disease results (D-12). [TODO: validators and status.]
* Expert approval of outbreak values (D-07). [TODO: expert and status.]

## Sprint 7: Release, Documentation, Handover — Not started
* Debug APKs are published as GitHub Releases (latest `v0.2.8.4-debug`). A signed release build is
  not made yet. [TODO: release plan.]
* `main` has not moved since 2026-09-06 (`b1f78d2`, the old Firebase line). `develop` has never
  been merged into it since the move to Convex.
* Final paper, technical appendix, demo accounts and defense demo. [TODO: status.]

---

## Beyond the original plan — shipped, unplanned

| Area | What exists |
|---|---|
| **Admin website** | Dashboard, Outbreaks, Outbreak Review, Review (scans, posts, comments), Farm overlaps, Treatment Guides, Users, Outbreak Map with baselines panel and satellite view. `CornGuard/admin-web/`. |
| **Email verification** | 6-digit code at sign-up over Gmail SMTP; dev-only switches for test accounts. `backend/convex/emailOtp.ts`. |
| **Outbreak baselines** | Each barangay compared with its own 12-week history, borrowing from neighbours when data is thin; data-poor clusters shown to admins. `backend/convex/lib/outbreakRules.ts`, `barangayStats.ts`. |
| **Outbreak review and alerts** | A rise opens a pending review; an admin confirms (farmers alerted once) or rejects with a reason; review emails to admins. `outbreakAlerts.ts`, `lib/outbreakValidation.ts`, `docs/OUTBREAK_ALERT_TRIGGER.md`. |
| **Scan review at 80%** | Auto-verify rule and the reason a scan waits for an admin. `lib/scanReview.ts`, `docs/SCAN_REVIEW_THRESHOLD.md`. |
| **Farm boundaries and overlaps** | GPS-walked boundaries; overlaps with another owner's farm held for admin review. `lib/farmOverlap.ts`, `farmOverlaps.ts`. |
| **Demo farm areas (D-13)** | 1,736 simulated areas in 446 barangays, a Farms view and impact circles. `CornGuard/gis/demo-farm-areas/`, `docs/DEMO_FARM_AREA_METHOD.md`. |
| **Corn gate and leaf box** | A second model that rejects non-corn photos; live photo-quality checks. `09_ML_MODEL_CONTRACT.md`. |
| **Verification audit trail** | Append-only `verificationEvents`. |
| **Weekly reports** | Admin weekly chart and CSV. `lib/weeklyReports.ts`. |
| **Onboarding tutorial** | First sign-in tutorial (screenshots in `android/tools/tutorial/`). |

## Proposed, not built
- When an outbreak is declared and when it is over: [`OUTBREAK_THRESHOLD_AND_DURATION.md`](../OUTBREAK_THRESHOLD_AND_DURATION.md).
- Referring confirmed outbreaks to the Municipal Agriculture Office: [`OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md`](../OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md).
- Multi-leaf diagnosis (Part B): [`docs/MULTI_PHOTO_LEAF_CAPTURE_PLAN.md`](../docs/MULTI_PHOTO_LEAF_CAPTURE_PLAN.md).
- [TODO: any other planned features.]

## Known gaps
- **D-07 outbreak values and the 80% review cut-off** are development values awaiting expert approval.
- **Decision gates still open or unrecorded:** D-02 (technician role), D-04 (normalization frozen
  in the app's assets but not marked frozen), D-05 (dataset split), D-09 (admin platform), D-10
  (map provider), D-12 (expert validation). "Approved by" is blank for D-13.
- **Password reset** isn't available; it needs an email provider in `backend/convex/auth.ts`.
- **Bisaya translation** needs a translator. **Large-text setting** not built.
- **Healthy-leaf misreads** on whole-plant photos (`docs/ML_V5_PHONE_TEST.md`).
- **Unmerged remote branches** (see `GITHUB_WORKFLOW.md`).
