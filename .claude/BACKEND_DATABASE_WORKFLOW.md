# CornGuard - Backend & Database Development Workflow

How the Convex backend and its database are structured, and the safe way to change them.
First-time setup of a new deployment: [`CornGuard/backend/README.md`](../CornGuard/backend/README.md).
Joining the existing shared deployment: [`CornGuard/backend/CONVEX_SETUP_TEAMMATE.md`](../CornGuard/backend/CONVEX_SETUP_TEAMMATE.md).
Before writing Convex code, read `CornGuard/backend/convex/_generated/ai/guidelines.md`.

---

## 1. System Architecture Overview

```mermaid
graph TD
    subgraph Phone [Android app - works offline]
        Cam[CameraX leaf box] --> Gate[Corn gate TFLite]
        Gate --> Model[Disease model TFLite v5]
        Model --> Room[(Room: history, guides, share queue)]
        Map[Leaflet maps in WebView]
    end

    subgraph Convex [Convex deployment]
        Fn[Queries / mutations / actions]
        DB[(Convex tables)]
        Files[(File storage: photos)]
        Cron[Daily cron 18:00 UTC]
    end

    Admin[Admin website - React + Leaflet]
    FCM[Firebase Cloud Messaging]
    Gmail[Gmail SMTP]

    Room -->|share when online| Fn
    Map -->|map data| Fn
    Admin --> Fn
    Fn <--> DB
    Fn <--> Files
    Cron --> Fn
    Fn -->|push| FCM --> Phone
    Fn -->|sign-up codes, review emails| Gmail
```

---

## 2. Database Schema
Authoritative source: [`backend/convex/schema.ts`](../CornGuard/backend/convex/schema.ts). Convex
has no migrations folder: a schema change is pushed with the functions, and Convex refuses the push
if stored rows don't match. Changing a field that rows already use needs a widen-migrate-narrow
sequence (make it optional, backfill, then tighten).

| Table | What it holds |
|---|---|
| `users` | Convex Auth's users table plus the CornGuard profile (name, barangay, role `farmer`/`admin`, account status, onboarding state). No `name` = signed up, profile not created yet. |
| `farms` | One owner each; pin, barangay, optional GPS-walked boundary and its bounding box, the app's own id, review status when it overlaps another owner's farm. |
| `farmOverlaps` | One row per overlap between a new farm and another owner's farm, until an admin resolves it. |
| `diagnosisRecords` | Shared (opt-in) copies of scans: disease, confidence, model version, photo, location, verification status; flagged when taken away from the farmer's farms or held during a farm review. |
| `barangayDiseaseStats` | Outbreak level per barangay + municipality + disease, with baseline, monitoring status and farm cut-offs. Written by `barangayStats.ts`. |
| `outbreaks` | One row per detected rise (barangay + disease): `pending` / `confirmed` / `rejected` / `expired`, the admin's decision and remarks, why it fired, when farmers were notified. |
| `communityPosts`, `comments`, `postVotes` | Community content and upvotes. |
| `reports` | Farmers flagging a post or comment for admin review. |
| `deviceTokens` | FCM tokens per device. |
| `notifications` | Written only by server code; delivered by `push.sendNotification`. |
| `verificationEvents` | Append-only audit trail of verification changes. Never patched or deleted. |
| `diseaseReferences` | Treatment guides, one per class, with review tier and source. |
| `demoFarmAreas` | Simulated demo farm areas (D-13). Not linked to `users` or `farms`; never read by outbreak counting. |
| `devAuthCodes` | Dev-only: sign-up codes stored instead of emailed when `AUTH_DEV_CODES=1`. |

**Local (phone) database:** Room, `com.cornguard.app.data.local.db.AppDatabase`. Exported schema
versions 1 to 6 live in `CornGuard/android/app/schemas/`; a version bump needs a Room migration.

---

## 3. Rules That Live in Code
Pure, unit-tested modules in `backend/convex/lib/` (no Convex imports), each with a test in
`backend/scripts/*.test.mts`:

| Module | Rule |
|---|---|
| `outbreakRules.ts` | Outbreak levels and baselines (D-07 development values) |
| `outbreakValidation.ts` | Admin review of a detected rise |
| `scanReview.ts` | Which shared scans auto-verify (80%, photo, 14 days) |
| `mapPrivacy.ts` | What the public map shows |
| `profileVisibility.ts` | What a profile shows to other users |
| `farmLimit.ts` | 10 farms per account |
| `farmOverlap.ts` | Boundary overlap check |
| `weeklyReports.ts` | Weekly report buckets (PHT) |

Change a value only in its module, update its test, and update the document that justifies it
(e.g. `docs/OUTBREAK_DETECTION_METHOD.md`, `docs/SCAN_REVIEW_THRESHOLD.md`).

---

## 4. Workflow for a Backend Change
1. Branch from `origin/develop` (`feature/*` or `fix/*`, see [GITHUB_WORKFLOW.md](GITHUB_WORKFLOW.md)).
2. Change `schema.ts` and the functions. Keep the Android client (`data/remote/convex` DTOs) and
   the admin website in step; numbers are `Double` on Android.
3. From `CornGuard/backend/`:
   ```bash
   npm run typecheck     # tsc on convex/
   npm run test:rules    # the lib/ rule tests
   ```
4. Try it against a **local** backend first ([LOCAL_SERVER_SETUP.md](LOCAL_SERVER_SETUP.md)).
   `node scripts/smoke-test.mjs` (about 30 end-to-end checks) creates test data, so run it only
   against a local or personal dev deployment, never the shared one.
5. Pushing to the **shared dev deployment** (`npx convex dev`) replaces everyone's dev backend
   with your copy. Coordinate first: pull, and check nobody has unpushed backend changes.
   [TODO: who pushes backend changes to the shared dev deployment, and when.]
6. Production (`npx convex deploy`) only when the team agrees. [TODO: whether a production
   deployment exists and who may deploy to it.]
7. Update [FUNCTION_CHANGES.md](FUNCTION_CHANGES.md) in the same commit.

## 5. Data Loading and Scripts (`CornGuard/backend/scripts/`)

| Script | What it does | Where it may run |
|---|---|---|
| `seed-map-demo.mjs` | Signs up (or in) `demo@` to `demo5@cornguard.app` (password `demo1234`) and shares demo reports through the real `diagnosisRecords:share`; `--clear` removes them | Local / dev |
| `seed-farm-baselines.mjs` | Common Rust baselines in four barangays for the admin Baselines panel; `--clear` removes them | Dev only |
| `alert-scenarios.mjs` | Drives outbreak levels by hand for phone tests (a rise waits for admin confirmation) | Dev only |
| `smoke-test.mjs` | End-to-end checks; creates test accounts and data | Local or personal dev only |
| `build-barangay-centroids.mjs`, `build-barangay-neighbors.mjs` | Regenerate `lib/barangayCentroids.ts` and `barangayNeighbors.ts` (all 464 Bukidnon barangays) from the bundled boundaries | Developer machine |
| `guides-snapshot.mjs` | `export`: server guides into the app's bundled snapshot (before each release); `import`: snapshot into the server, only for diseases without a guide | `export` anywhere; `import` writes to the deployment |

Demo farm areas (D-13) are loaded with
`npx convex import --table demoFarmAreas --replace ../gis/demo-farm-areas/out/demo-farm-areas.convex.jsonl`.
`--replace` erases the table first: on the shared deployment, ask before running it.

## 6. Backups and Restore
[TODO: how the shared deployment's data is backed up (e.g. `npx convex export`) and who restores it.]
