# CORNGUARD — SOURCE ALIGNMENT AND DECISION GATES

This file prevents developers from silently resolving conflicts in the capstone manuscript or panel minutes. Every item below must be either confirmed before the dependent feature begins or implemented in a way that remains configurable until a formal decision is made.

## D-01 — Cloud Database Choice

### Source conflict
The community implementation says **Firebase Realtime Database or Firestore**. The software stack also lists **Firebase Firestore / Realtime Database**. The database-schema narrative refers to a relational cloud database, which conflicts with Firebase's NoSQL approach.

### Development rule
Do not mix multiple cloud databases unless explicitly approved.

### Required decision
Choose one cloud datastore before Sprint 3:

- Firestore, or
- Realtime Database.

### Allowed work before decision
Developers may define logical entities, DTO/data classes, repository interfaces, security requirements, and local mocks without binding to one Firebase database implementation.

### Development-only provisioning note (2026-09-09)
A Firestore database was provisioned in the `cornguard-dev` Firebase project (Sprint 0,
`feature/firebase-setup`) so the drafted `firebase/security/firestore.rules` could actually be
deployed and validated rather than remain an untested draft. `firebase/security/storage.rules`
was not deployed (Cloud Storage requires the Blaze billing plan, deferred to Sprint 3).

This is **not** the required D-01 decision. It is a reversible, dev-only choice, approved by
Panes, to unblock rules testing. Production still requires a formal team decision — Firestore
vs. Realtime Database — before Sprint 3, per the Required decision above. If the team ultimately
chooses Realtime Database, the `cornguard-dev` Firestore instance is disposable and the schema/
security-matrix work in `firebase/` does not need to change, since it was written implementation-
agnostic per the Allowed work rule.

### Sprint 3 continuation note (2026-09-21)
Ligue and Acenas are unavailable to participate in the formal D-01 decision this file requires
before Sprint 3 work begins. Rather than block all Sprint 3 Panes work indefinitely, development
continued against Firestore — it is already the live, tested `cornguard-dev` database, and it is
what the manuscript's own architecture diagram (Figure 6) already depicts. **This is explicitly
not the required three-person team decision** — it is a pragmatic, transparently-recorded
continuation by Panes alone, made because the alternative was stalling all community-module work
indefinitely. The Required decision above is still open. If Ligue or Acenas object once available,
or the team later picks Realtime Database, the Sprint 3 Firestore-specific code (community
repository, indexes) needs rework — the schema and security matrix themselves do not, for the same
reason given in the note above.

### Resolved
D-01 is closed: the project moved from Firestore to **Convex** (database, auth, file storage, and
server functions in one), not Realtime Database — superseding both options this file originally
posed. Reason on record: Firebase's free (Spark) plan lacks the image storage and server
functions the app needs, and Convex's repository-interface-first approach meant the switch didn't
require rewriting the interfaces defined under "Allowed work before decision" above. Firebase
Cloud Messaging is kept, for push delivery only. See `backend/README.md` (the Convex backend and
what it replaces, file by file) and `android/README.md`'s own D-01 note. The Firestore-specific
history above is kept for context; it no longer describes the current backend.

---

## D-02 — Agricultural Technician Role

### Source conflict
The architecture and use-case sections list Farmer and System Administrator. The community implementation introduces an optional Agricultural Technician who can verify posts and provide expert replies. The ERD narrative also references farmers and technicians communicating.

### Development rule
Do not expose a technician role in production authentication or UI until the role is formally approved and its permissions are defined.

### Required decision
Confirm whether Agricultural Technician is:

- a full system role,
- an admin subtype,
- a verified community badge/permission, or
- removed from MVP.

### Recommended data preparation
Keep role/verification fields extensible so the role can be added without destructive migration.

---

## D-03 — Farm Entity and Farm Ownership

### Source conflict
The manuscript repeatedly says diagnosis history is per-farm, but the displayed ERD does not clearly contain a dedicated FARM entity. The panel explicitly required farm information, farm-owner association, farm location, and multiple diagnosis records per farm.

### Development rule
The cloud/local data contract must reserve a Farm structure. Do not finalize database rules until cardinality is approved.

### Required decision
Confirm:

- Can one farmer own multiple farms?
- Can one farm have multiple registered users?
- Is farm location one point, a barangay/municipality label, or a mapped boundary?
- Which farm fields are required at registration?

### Provisional safe design
Use IDs rather than embedding all farm information into User or DiagnosisRecord. This keeps the schema compatible with either one-to-one or one-to-many ownership after approval.

### Development decision (Nov 2026, instructor's suggestion)
- One farmer can own **many** farms; each farm has **one** owner (no shared farms).
- A farm's location is a **map pin** plus the Bukidnon barangay it falls in (resolved from the bundled boundaries). Farms outside Bukidnon can't be saved.
- Farms are **private**: only the owner can list them or see their pins. A farm's location leaves the owner only with a scan they choose to share from it.
- A shared scan can be filed at one of the farmer's farms (its barangay and pin); otherwise under the farmer's Settings barangay. Outbreak counting stays one per farmer per barangay.
- Required at creation: a name and a pin inside Bukidnon.

---

## D-04 — Model Input Normalization

### Source conflict
The data-preprocessing section states MobileNetV2 preprocessing scales pixels to **[-1, 1]**. A later algorithm section describes normalization to **[0, 1]**.

### Development rule
The Android app must never guess preprocessing.

### Required decision
Acenas must publish the exact preprocessing contract used by the final exported `.tflite` model. Ligue must implement that exact contract and validate against a Python reference inference.

### Merge gate
No final TFLite integration PR may merge until model preprocessing is frozen and documented in `09_ML_MODEL_CONTRACT.md` or its project-local equivalent.

### Pragmatic solo-context continuation (ml/ training pipeline)
`ml/config.py` defaults `NORMALIZATION_MODE` to `[-1, 1]` MobileNetV2 preprocessing
(`tf.keras.applications.mobilenet_v2.preprocess_input`) so the training pipeline is real,
runnable code rather than blocked indefinitely on this gate. **This is not Acenas's frozen
decision** — it is a solo-context default, same treatment as the D-01/D-10 continuations
elsewhere in this file. No trained model has been produced with it; nothing on the Android side
implements final preprocessing yet (`PlaceholderCornLeafClassifier` still throws unconditionally,
per the merge gate above). Whoever runs the first real training run intended for evaluation must
revisit this value first.

---

## D-05 — Dataset Split

### Source conflict
The dataset section specifies 70% training / 15% validation / 15% testing. The testing section later says the held-out test set will comprise a minimum of 20% of the total dataset.

### Development rule
Do not claim final model evaluation compliance until this is harmonized.

### Required decision
Adviser/research team must approve the final split.

### Documentation requirement
The final report must record:

- exact number of images per split,
- per-class counts,
- random seed,
- whether local Bukidnon images are included in each split,
- whether augmentation is training-only.

### Pragmatic solo-context continuation (ml/ training pipeline)
`ml/config.py` defaults `TRAIN_SPLIT`/`VAL_SPLIT`/`TEST_SPLIT` to 70/15/15 so
`prepare_dataset.py` can produce a real stratified manifest rather than being blocked on this
gate. **This is not the adviser/research team's approved split** — same treatment as the D-01/D-10
continuations elsewhere in this file. No dataset manifest or trained model has actually been
produced with it (`ml/data/raw/` is empty). Whoever runs the first real training run intended for
evaluation must get the split approved first, per the Required decision above.

---

## D-06 — Inference Response-Time Requirement

### Source conflict
One section says classification result must appear within **3 seconds** on a mid-range Android device. Detailed NFR-01 says **less than 2.0 seconds**.

### Engineering rule
Target <2.0 seconds for the development acceptance gate because it satisfies both stated limits.

### Measurement rule
Measure end-to-end time from prepared input submission to result rendering, and separately log raw model inference time.

---

## D-07 — Outbreak Definition and Alert Thresholds

### Source gap
The study requires heatmaps and severe-outbreak notifications, but no approved numerical outbreak threshold is defined. The panel explicitly required expert-backed outbreak parameters, safeguards against false alarms, confidence thresholds, repeated detections/reports, and validation before public alerts.

### Development rule
Do not hardcode a production outbreak threshold.

### Required expert decision
Agricultural experts/adviser must approve parameters such as:

- minimum model confidence for a report to contribute to outbreak aggregation,
- minimum number of independent reports/detections,
- time window,
- geographic radius or administrative area,
- verification requirement,
- severity levels,
- suppression/cooldown behavior for repeated alerts.

### Development approach
Implement a configurable rule structure and use clearly marked development-only values for testing.

### Expert review (2026-12-08)
- **Reviewer:** Regner T. Pinohon, Agricultural Technologist, Municipal Agriculture Office of
  Manolo Fortich. Signed review form dated 8 December 2026.
- **Result:** **approved with recommended changes, not yet applied** (reported this way by decision
  of Fabio Joseph Tugonon, 2026-12-14).
- **Approved as set:**
  - the 7-day current period
  - automatic verification at 80% confidence (photo, at most 14 days old), as a step toward
    preliminary monitoring only
- **Change recommended, with no replacement values:**
  - baseline
  - warm-up
  - Moderate and Severe levels
  - confidence weights
  - alert distance (D-16)
  - review periods
- **Status:** the values stay development values. Details: `docs/OUTBREAK_DETECTION_METHOD.md`.

### Expert follow-up (2026-12-17, awaiting signature)
- **Reviewer:** the same. Answers received online; the form is to be signed on 18 December 2026.
- **Moderate:** change to 3 farms from **3 different farmers** (was 2), at 2 times the usual.
- **Severe:** agreed as set (5 farms, 3 farmers, 3 times the usual).
- **Basis:** field experience and MAO practice. The MAO has no formal number for an outbreak.
- **Applied:** `minModerateFarmers` is 3 in the code (2026-12-17), not yet deployed.
- **Open:** file the signed form, then replace "awaiting signature" here and in
  `docs/OUTBREAK_DETECTION_METHOD.md`. The yearly rise at the start of the rainy season is not
  handled. The other recommended changes still have no replacement values.

---

## D-08 — Community Content Verification

### Source conflict
The limitation section says there is no automated fact-checking or expert moderation, while the community-role section gives Agricultural Technicians the ability to mark posts verified. The panel also required validation procedures before disease reports are publicly displayed or used for alerts.

### Development rule
Separate **community post visibility** from **outbreak verification**.

Until role/validation rules are approved:

- Posts may be displayed as user-generated reports with an `unverified` status.
- Unverified posts must not be treated as confirmed outbreaks.
- Production outbreak alerts must remain disabled or require approved validation criteria.

---

## D-09 — Administrator Platform

### Source gap
The system includes an Administrator but does not clearly fix the administrator interface as Android, web, or Firebase console/backend tooling. The panel only says web-based monitoring should be explored as a possibility.

### Development rule
Do not create a separate web application unless approved.

### Work that may proceed
Implement administrator authorization, moderation data structures, security rules, and backend operations independently from a final admin UI platform.

---

## D-10 — GIS/Map SDK Provider

### Source gap
GIS mapping and heatmaps are required, but the manuscript does not clearly specify a map SDK/provider.

### Development rule
Do not commit provider-specific architecture until the team selects one based on Android compatibility, cost, offline/low-connectivity behavior, heatmap support, key restrictions, and academic/project constraints.

### Sprint 4 continuation note (2026-09-21)
Same circumstance as the D-01 continuation note above: Ligue and Acenas are unavailable, and the
Map screen's rendering is blocked without a provider pick. **This is a pragmatic solo lean, not
the required team decision**, and unlike D-01 it does not even bind any code yet — only the GIS
*data* layer (nearby-report queries, heatmap aggregation) is built this sprint, and that layer is
already provider-agnostic per `firebase/gis/gis-service-interface.md` (no map-SDK types). The
actual rendering/map-SDK dependency stays undone.

If a pick becomes necessary later (e.g. for Ligue's Map screen before the team formally decides):
**osmdroid (OpenStreetMap)** is the pragmatic lean over Google Maps Platform or Mapbox, specifically
because it needs no billing account / API key at all — Google Maps Platform requires a GCP billing
account the same way Blaze does for Storage/Functions (already a repeated blocker this sprint), and
Mapbox's free tier still requires an account + token. osmdroid also supports offline tile caching,
which fits the project's own "offline/low-connectivity behavior" criterion better for
Bukidnon field conditions. Its tradeoff: no official heatmap overlay library as polished as Google's
`android-maps-utils`, so a heatmap layer would need a community library or custom overlay — a cost
worth paying to avoid another billing-account wall. This is Ligue's call to make or override when
he reaches the Map screen (Sprint 4/5, `feature/map-ui`), not something this note locks in.

---

## D-11 — Public Diagnosis Record vs Local-Only Scan

### Source gap
The study requires local diagnosis history and cloud/community disease monitoring, but not every private scan is explicitly required to be uploaded.

### Development rule
Default local scans to private/local history. Upload/share only when the approved workflow requires it or the farmer explicitly shares a report. This avoids turning every test scan into a public outbreak signal.

---

## D-12 — Model and Disease Validation by Agricultural Experts

### Panel requirement
The panel requires qualified validators capable of determining whether disease detections are correct, including agricultural experts, technicians, or experienced farmers where possible.

### Development/testing rule
Farmer UAT and IT expert evaluation are not substitutes for agricultural diagnosis validation.

The project must separately document:

- who validates field disease labels,
- how ground truth is established,
- which samples are expert-confirmed,
- how disagreements are handled,
- how field-model results are compared with actual disease observations.

---

## D-13 — Demonstration Farm-Area Layer, Farm-Level Heat and Impact Zones

### Status
**Approved (2026-12-04)** by the instructor, with the mock-ups, as reported by the team. Amended at
gate G1 the same day: farmland includes grassland, the demo areas are stored in the database, and the
demo layer is on by default. Fill in the "Approved by" line below.

### Source gap
The study requires GIS mapping and heatmaps, and the panel asked for farm information and farm
location (D-03). CornGuard colours whole barangays, and a farm is a private map pin. No farm
boundary data exists: there is no public dataset of farm parcels for Bukidnon (the DA's RSBSA
registry is restricted personal data). The team wants to demonstrate how a farm-level map could
work: each farm coloured by the disease shared from it, a card per farm, and a view of which nearby
farms, in any barangay, could be affected.

### Proposed decision (Decision Log Template)
- **Decision ID:** D-13
- **Date:** 2026-12-04 (proposed)
- **Decision:**
  1. Add a **demonstration farm-area layer**: made-up polygons labelled "Simulated farm area (demo)"
     everywhere (data, map, popups). They are not farms, are never linked to a user, and never count
     toward outbreak levels or alerts.
  2. Province and barangay outlines stay the NAMRIA/PSA boundaries already bundled
     (`bukidnon-barangays.json`). Only barangays with farmland get demo areas: at least **25 ha** of
     farmland in ESA WorldCover 2021 (10 m, CC BY 4.0), counted as cropland **plus grassland**
     (classes 40 and 30; chosen at G1 because WorldCover labels much upland and fallow corn as
     grassland, so some areas may sit on pasture). Each included barangay gets 3, 4 or 5 areas
     (under 200 ha of farmland: 3; under 1,000 ha: 4; otherwise 5), placed on farmland: 1,736 areas
     in 446 of 464 barangays. Every value is a development value set in one place
     (`gis/demo-farm-areas/rules.py`).
  3. **Farm-level heat (demo):** while the demo layer is on, the map colours each demo farm by the
     highest outbreak level among the diseases shared from it, and barangays show as outlines.
     "Severity" on a farm means the outbreak level of that disease in the farm's barangay (from the
     existing outbreak rules and admin review, D-07); CornGuard does not measure how badly a farm is
     affected. Where the barangay has no level for that disease yet, the farm shows the sample level
     stored with the demo data. The demo farms' shared reports are sample data. The layer is **on by
     default**; with it off, the map is the current barangay heat.
  4. **Farm card:** tapping a farm shows the diseases present, each one's level, report count, AI
     confidence, verification status and when it was shared.
  5. **Impact zone:** a circle of 500 m, 1 km, 2 km or 5 km around the selected farm (or the
     farmer's own farm pin, computed on the phone) lists the farms inside it and their barangays,
     across barangay and municipal lines. It is a distance check, not a prediction, and has no
     hazard-specific defaults (same rule as D-07).
  6. **Stored in the database** (amended at G1): the generated demo areas and their sample reports
     are rows of a separate Convex table, `demoFarmAreas`, loaded with `npx convex import` from the
     generator's output and read by signed-in map users. The table is not linked to `users` or
     `farms`, and outbreak counting, baselines and alerts never read it. A build switch can hide the
     layer in the app, for example in a release build.
- **Approved by:** ____________________ (name, position, date)
- **Reason:** Demonstrates farm-level monitoring without inventing real farm records, without
  exposing private farm locations (D-03 unchanged), and without changing the outbreak rules.
- **Files/contracts affected:** `08_DATA_AND_INTEGRATION_CONTRACT.md` (DemoFarmArea,
  ImpactZoneSummary); `backend/convex/schema.ts` and `demoFarmAreas.ts`;
  `docs/DEMO_FARM_AREA_METHOD.md`; `gis/demo-farm-areas/`; the app map
  (`outbreak-map.html`, `MapFragment.kt`, `MapWebViewHolder.kt`); the admin map (`MapPage.tsx`);
  `THIRD_PARTY_NOTICES.md`.
- **Migration or refactor required:** a new table only (no change to existing tables). Removing the
  demo is `npx convex import --table demoFarmAreas --replace` with an empty file, or dropping the
  table. Real farm outlines later (farmer-drawn, which would amend D-03) would be an optional field
  on `farms`, not rows in this table.

### Development rule
Until approved, work stays on feature branches. Demo areas must always be labelled as simulated and
must never feed outbreak counting, baselines or notifications.

---

## D-14 — Open Community Posting; a Post with No Disease Tag Is Not a Report

### Status
**Approved (2026-12-07)** by Fabio Joseph Tugonon and Cristian A. Aton. The Verified Farmer rules in
`backend/convex/lib/farmerVerification.ts` are still development values pending the adviser's
approval, so the adviser may turn the switch below back on.

### Source gap
The Verified Farmer feature (`cfe2986`) allowed only Verified Farmers to post and comment in the
Community. No source document requires that rule. Fabio asked that any farmer can post freely,
for example to give tips, and that such a post is not handled as a disease report. Before this
decision every post, tagged or not, was listed on the Outbreak Map's Nearby Reports as an
"Unverified" report and waited for an admin to verify or reject it.

### Decision (Decision Log Template)
- **Decision ID:** D-14
- **Date:** 2026-12-07
- **Decision:**
  1. Any active, signed-in farmer can post and comment in the Community, verified or not.
     Suspended accounts stay blocked (`requireActiveUser`). The rule is one switch,
     `FARMER_VERIFICATION_RULES.communityRequiresVerification` (now `false`).
  2. A post with **no disease tag** is a **general post** (a tip or a question), not a disease
     report: it is left out of the map's Nearby Reports (`posts:nearbyReports`), it starts no
     verification trail, and the admin cannot verify or reject it (`admin:setPostVerification`).
     It still appears in the admin Review page's Posts tab, marked "General post", for moderation
     only (hide, remove, restore), and it is not counted as an unverified post.
  3. A post with a disease tag is handled as before.
  4. No "Verified Farmer" badge on posts or comments for now.
- **Approved by:** Fabio Joseph Tugonon and Cristian A. Aton (developers), 2026-12-07. Adviser
  approval pending.
- **Reason:** Lets farmers share tips and questions without verification, while disease reports
  keep their review. Outbreak counting is unaffected: posts never count (D-08).
- **Files/contracts affected:** `backend/convex/lib/farmerVerification.ts`, `posts.ts`,
  `admin.ts`; `admin-web/src/pages/ModerationPage.tsx`; the app's Account verification screen
  (`VerificationStatusFragment.kt`, `strings.xml`); `.claude/API_CONTRACT.md`,
  `.claude/PROJECT_CONTEXT.md`; `docs/COMMUNITY_OPEN_POSTING.md`.
- **Migration or refactor required:** none. No schema change: "general" is derived from an empty
  `diseaseTag`. Older untagged posts leave the map's Nearby Reports as well, which is intended.

---

## D-15: Real Farms Coloured by Their Verified Reports (Panel Revision 1)

### Status
**Decided by Fabio Joseph Tugonon (2026-12-08)** on the panel's revision list. Adviser approval
pending.

### Source gap
The panel asked for the outbreak map to show the situation farm by farm. D-07 works out the
outbreak level per barangay and disease, and D-13 shows simulated farm areas only. Other
farmers' walked farms were drawn as plain outlines.

### Decision (Decision Log Template)
- **Decision ID:** D-15
- **Date:** 2026-12-08
- **Decision:**
  1. On the Outbreak Map, another farmer's **walked** farm is filled when a verified disease
     report was shared from it in the last 4 weeks. The fill follows the disease pills. Its card
     lists each disease with the count, the highest AI confidence, when it was last shared,
     whether it still counts this week, and the barangay's confirmed level.
  2. The outbreak level is still worked out **per barangay** (D-07 unchanged). A farm's colour
     shows its own reports. It is not a farm-level outbreak level.
  3. Pin-only farms stay private (`lib/mapPrivacy.ts`). Demo farm areas stay simulated (D-13).
- **Approved by:** Fabio Joseph Tugonon (developer), 2026-12-08. Adviser approval pending.
- **Reason:** Meets the panel's request without inventing a per-farm threshold that no source
  supports.
- **Files/contracts affected:** `backend/convex/users.ts` (`communityFarms` returns `reports`);
  the app's `CommunityFarm` model, `CommunityFarmDto` and `MapFragment`; `assets/map/outbreak-map.html`.
- **Migration or refactor required:** none. Older app builds ignore the new field.

---

## D-16: Outbreak Alerts Go to Farms Near the Reports (Panel Revision 2)

### Status
**Decided by Fabio Joseph Tugonon (2026-12-08).** The distances are **development values**
pending an agricultural expert's approval, as with D-07.

### Source gap
Alerts went to every farmer whose profile barangay was the outbreak's barangay or a bordering
one. The panel asked that only nearby farms be alerted. No source gives a distance. The research
file gives no number, and the median Bukidnon barangay is about 12.8 km² (about 4 km across).

### Decision (Decision Log Template)
- **Decision ID:** D-16
- **Date:** 2026-12-08
- **Decision:**
  1. Alerts still go out only after an admin confirms the outbreak (`lib/outbreakValidation.ts`).
  2. A farmer with at least one recorded farm (walked outline or pin) is alerted when that farm is
     within the disease's **alert distance** of a verified report behind the outbreak (the last 7
     days, the same farmers who count toward the level). The distance is measured to the farm's
     edge, or to its pin when it has no outline.
  3. Distances (`backend/convex/lib/alertDistance.ts`): **2 km** for Northern Leaf Blight and
     Gray Leaf Spot, **5 km** for Common Rust. Common Rust's spores travel further on the wind.
  4. A farmer with no located farm falls back to the old rule (profile barangay or a bordering
     one). The same applies when no report behind the outbreak has a usable location.
  5. The alert says how far the report is from the farmer's farm, and names that farm.
- **Approved by:** Fabio Joseph Tugonon (developer), 2026-12-08. Expert review: Regner T. Pinohon,
  Agricultural Technologist, Municipal Agriculture Office of Manolo Fortich, 2026-12-08: **not
  approved as fixed biological limits; change recommended**, with no replacement distance given and
  not yet applied (see D-07, "Expert review").
- **Reason:** Farmers far away inside a large barangay are no longer alerted, and nearby farms
  across a barangay line are.
- **Files/contracts affected:** `backend/convex/lib/alertDistance.ts` (and its tests),
  `outbreakAlerts.ts`; the app's notification channel texts.
- **Migration or refactor required:** none.

---

## D-17: An Opened Alert Zooms to the Reports and Shows the Latest Photo (Panel Revision 3)

### Status
**Decided by Fabio Joseph Tugonon (2026-12-08).** This **widens the map privacy rule** agreed
with the course instructor in December 2026. Instructor and adviser approval pending.

### Source gap
The panel asked that tapping an alert show where the disease is. Before this decision the alert
opened the map at the province view. The privacy rule did not let a report's photo leave the
admin review.

### Decision (Decision Log Template)
- **Decision ID:** D-17
- **Date:** 2026-12-08
- **Decision:**
  1. An outbreak alert carries the confirmed outbreak's id (`notifications.outbreakId`, the push
     field `outbreak_id`). Opening it (the push or the inbox entry) selects the disease and the
     barangay, zooms to the verified reports of the last 4 weeks, pulses the latest one and opens
     its card.
  2. The card shows the latest report's **photo**, its AI confidence, whether it was auto-verified
     or verified by an admin, when it was shared, the reporter's profile name and the farm's name
     (walked farms only). It also shows how many farms reported the disease this week and the
     alert distance.
  3. Only for a **confirmed** outbreak, only to **signed-in** users (`alertFocus:forOutbreak`).
     Email, phone and account id are never shown.
  4. The Share consent text says the photo is shown to alerted farmers if the report becomes part
     of a confirmed outbreak.
- **Approved by:** Fabio Joseph Tugonon (developer), 2026-12-08. Instructor approval for the
  privacy change pending.
- **Reason:** A farmer can see what the reported leaf looks like and compare it with their own.
- **Files/contracts affected:** `backend/convex/alertFocus.ts`, `schema.ts`, `push.ts`,
  `notifications.ts`, `outbreakAlerts.ts`, `lib/mapPrivacy.ts` (comment); the app's
  `OutbreakFocus`, `MainActivity`, `CornGuardMessagingService`, `NotificationsFragment`,
  `MapFragment`, `strings.xml`; `assets/map/outbreak-map.html`.
- **Migration or refactor required:** none. Alerts sent before this have no `outbreakId` and open
  the map as before.

---

## D-18: "Take Photo Anyway" When the Corn Gate Misses a Real Corn Leaf (Panel Revision B1-8)

### Status
**Decided by Fabio Joseph Tugonon (2026-12-08).** Adviser approval pending. The wait before the
button appears is a development value.

### Source gap
The panel reported that real corn leaves are sometimes not detected. Since 2026-12-05 the in-app
camera requires the corn gate (`cornguard_corn_gate_v1`, threshold 0.5) to accept both the whole
camera view and the leaf box (`CornGate.checkAll`). In the simulation recorded in
`09_ML_MODEL_CONTRACT.md` that accepts 68–82 of 101 corn leaves. A rejected photo was deleted with
no message, so the farmer only saw "Looking for a corn leaf…". A lower threshold could not be
measured: the 121 test photos and a TFLite runtime were not available, and choosing one without
data would be a guess.

### Decision (Decision Log Template)
- **Decision ID:** D-18
- **Date:** 2026-12-08
- **Decision:**
  1. The gate, its threshold and the two-view check are unchanged. Automatic capture still fires
     only on a corn leaf.
  2. After `manual_capture_after_checks` live checks in a row with no corn leaf (15, about 5
     seconds at 3 checks a second, `assets/capture_config.json`), the camera shows "Take photo
     anyway". It stays until the camera closes.
  3. A photo taken with it is checked by the gate again. If the gate accepts it, it is a normal
     scan. If not, the disease model still runs and the scan is saved with
     `diagnosis_records.cornUnsure = 1`.
  4. Such a scan shows "Not sure this is a corn leaf" with a retake button, and has no share or
     upload button. The share queue skips it too. It never reaches the server, so outbreak counts,
     the map and alerts are unaffected.
  5. The fallback (the phone's camera app) is unchanged: it still rejects with a message.
- **Approved by:** Fabio Joseph Tugonon (developer), 2026-12-08. Adviser approval pending.
- **Reason:** The farmer is never stuck on a real leaf, while a doubtful photo can't become a
  community report (a community report is not a confirmed outbreak, and an unsure one must not
  feed it).
- **Files/contracts affected:** `assets/capture_config.json`; `ui/scan/LeafQuality.kt`
  (`CaptureConfig.manualCaptureAfterChecks`, `ManualCaptureOffer`), `LeafCameraController.kt`,
  `ScanFragment.kt`, `ui/result/ResultBottomSheet.kt`, `data/sync/ShareQueue.kt`,
  `DiagnosisRecordEntity.kt`, `AppDatabase.kt`; `fragment_scan.xml`, `strings.xml`;
  `09_ML_MODEL_CONTRACT.md`.
- **Migration or refactor required:** Room v6 → v7 adds `cornUnsure INTEGER NOT NULL DEFAULT 0`.
  Existing scans read as sure. No backend change.
- **Still open:** measure the gate on photos taken through the in-app camera in the field (panel
  B1-8 asks for field leaves, whole-leaf images and the live camera), and record how often "Take
  photo anyway" is needed.

### Amendment (2026-12-14): no disease result for a photo the gate rejects
- **Source gap:** in the phone test of 2026-12-14 (v0.2.8.8), "Take photo anyway" photos that were
  not corn leaves got a disease name and a percentage next to "Not sure this is a corn leaf": a
  flower read "Common Rust 71.4%", another plant's leaf "Healthy 92.7% · High confidence". The disease
  model has only the four classes, so it always names one; the number looked like a confident result.
- **Decision:** item 4 above changes. A scan saved with `cornUnsure = 1` shows "Not sure this is a
  corn leaf", the photo, "it gives no result" and Retake. It shows **no disease name, percentage,
  confidence band or treatment** on the result sheet, in History or on the Home "Last scan" card, and
  it does not count toward the farm's colour on the map. The disease model still runs and its label
  stays in the record, unseen and never sent, so the team can later check how often the gate missed
  a real corn leaf (the "Still open" item above). Items 1, 2, 3 and 5 are unchanged.
- **Approved by:** Fabio Joseph Tugonon (developer), 2026-12-14. Adviser approval pending.
- **Reason:** a farmer can't act on a disease name for a photo the app itself doubts is corn, and a
  high percentage there reads as a confident diagnosis.
- **Trade-off:** a real corn leaf the gate misses now gets no result, only a retake prompt.
- **Files/contracts affected:** `ui/result/ResultBottomSheet.kt`, `sheet_result.xml`,
  `ui/history/DiagnosisHistoryAdapter.kt`, `ui/home/HomeFragment.kt`, `ui/map/FarmMapEntries.kt`,
  `strings.xml`; `09_ML_MODEL_CONTRACT.md`. No schema, API or model change. Released as v0.2.8.9.

---

## D-19: Farmer UAT With 5 Farmers and 1 IT Expert

### Status
**Approved verbally by the adviser, Archie O. Pachica, DIT, reported by Fabio Joseph Tugonon on
2026-12-13; written confirmation pending.** This changes the approved methodology (manuscript Section
3.5.3), so the written confirmation is needed before the UAT results are reported.

### Source gap
The manuscript's Section 3.5.3 set a target of 30 farmer-respondents and justified it with
Laubheimer (2018): questionnaires such as the System Usability Scale typically need at least 20 to 30
users for their results to generalize. It also set a minimum of three IT evaluators.
`12_TESTING_AND_ACCEPTANCE_PLAN.md` section 11 repeated "about 30".

### History
On 2026-12-11 Dave Anthony Panes recorded 10 farmers, with at least three IT evaluators, adviser
approval pending. The numbers below replace that. **The change to 5 and 1 was made after the forms
had been collected:** the filled forms (farmers F01 to F05 and IT evaluator IT01) are dated 7 to 10
December 2026.

### Decision (Decision Log Template)
- **Decision ID:** D-19
- **Date:** 2026-12-14 (first recorded 2026-12-11)
- **Decision:**
  1. Farmer live testing and questionnaires use **5 farmers** (F01 to F05).
  2. It is reported as a **formative usability test**: its main purpose is to find the problems
     farmers meet in the field. The System Usability Scale and the Likert items are reported
     descriptively (mean and range for these 5 farmers), never as an estimate for all corn farmers
     in Bukidnon.
  3. The ISO/IEC 25010 evaluation uses **1 IT expert** (IT01). It is reported as one evaluator's
     assessment, not as the result of an expert panel.
  4. Both small samples are stated as limitations (manuscript Section 4.5.4).
  5. Unchanged: at least 1 qualified agricultural validator for the field labels, and the instruments
     themselves.
- **Approved by:** verbal approval by the adviser, reported by Fabio Joseph Tugonon on 2026-12-13;
  written confirmation pending. Dave Anthony Panes approved recording it, 2026-12-14.
- **Reason:** these are the numbers of respondents whose forms had been collected. A sample this small
  can show usability problems but cannot support a generalizable SUS or ISO/IEC 25010 result.
- **Files/contracts affected:** manuscript Sections 3.5.3 and 4.5.4 (still say 10 farmers and three
  IT evaluators; see `MANUSCRIPT_CHECKLIST.md` items 6 and 8); the "CornGuard UAT instruments and
  test plan" document; `12_TESTING_AND_ACCEPTANCE_PLAN.md` section 11.
- **Migration or refactor required:** none; no code change.
- **Written confirmation:** marked done by Cristian A. Aton on 2026-12-14 (`MANUSCRIPT_CHECKLIST.md` item 6). The date of the written approval is still to be filled in there.

---

## D-20: No Level 2 DFDs and No Swimlane Diagram

### Status
**Approved by the adviser, Archie O. Pachica, DIT, reported by Cristian A. Aton on 2026-12-14.**
Whether the approval is verbal or written is not recorded.

### Source gap
The proposal-defense panel (2025-12-04, correction 8 in `.claude/Initial Documentations.md`) asked
the team to add Level 2 DFDs for disease detection, disease management and community management.
The manuscript had four Level 2 DFDs (Figures 9 to 12: processes 1.0, 3.0, 4.0 and 6.0) and a
swimlane diagram (Figure 13), but by 2026-12-14 their images and captions were no longer in the
manuscript, and only a sentence in Section 3.4.2 and a reference in Chapter 1 still mentioned them.

### Decision (Decision Log Template)
- **Decision ID:** D-20
- **Date:** 2026-12-14
- **Decision:**
  1. The manuscript has no Level 2 DFDs and no swimlane diagram. The data flows are described by the
     Context Diagram (Level 0, Figure 7) and the Level 1 DFD (Figure 8), with a paragraph for each
     Level 1 process.
  2. The figures after Figure 8 are renumbered: the use case diagram becomes Figure 9, the ERD
     Figure 10, and so on to Figure 19.
- **Approved by:** the adviser, reported by Cristian A. Aton, 2026-12-14. The team decided the Level 2
  diagrams are no longer needed.
- **Reason:** the team's decision; the Level 1 text already describes each process's inputs, outputs
  and data stores.
- **Files/contracts affected:** manuscript Section 3.4.2 (introduction sentence), Chapter 1 (the
  "forum data flows ... (Figure 12)" reference, now Figure 8, process 6.0), every figure number from
  14 to 24, the List of Figures; `MANUSCRIPT_CHECKLIST.md` item 17.
- **Migration or refactor required:** none; no code change.
- **Note:** this goes against a panel correction. If the panel asks at the final defense, point to
  this entry and the adviser's approval.

---

## D-21: NFR-05 App Size Limit Raised to 100 MB

### Status
**Decided by the team, reported by Cristian A. Aton on 2026-12-14. Approved verbally by the adviser
on 2026-12-14** (reported by Fabio Joseph Tugonon); the adviser said no written approval is needed.

### Source gap
NFR-05 said the APK "shall not exceed 50 MB". The release build measured in Chapter 4 (version
0.2.6.4) was 49.4 MB, and a later release build was 50,203,028 bytes (50.2 MB), over the limit.

### Decision (Decision Log Template)
- **Decision ID:** D-21
- **Date:** 2026-12-14
- **Decision:** NFR-05 becomes "The installation package (APK) shall not exceed 100 MB". Table 4.9's
  requirement column and its sentence on the APK size follow; the measured 49.4 MB is unchanged.
- **Approved by:** the team, reported by Cristian A. Aton, 2026-12-14; the adviser, Archie O.
  Pachica, Ph.D., verbally on 2026-12-14 (reported by Fabio Joseph Tugonon; no written approval
  required by the adviser).
- **Reason:** the team chose to change the limit over shrinking the app or reporting the requirement
  as not met. Most of the APK is native libraries for every phone CPU type; the two models are about
  11.7 MB.
- **Files/contracts affected:** manuscript Section 3.3.2 (NFR-05) and Table 4.9;
  `MANUSCRIPT_CHECKLIST.md` item 15.
- **Migration or refactor required:** none.
- **Still open:** nothing.

---

## Decision Log Template

Record every resolved item using:

- Decision ID
- Date
- Decision
- Approved by
- Reason
- Files/contracts affected
- Migration or refactor required

Never resolve a source conflict only inside code comments or chat messages.
