# CornGuard - Master Development Context

## 1. System Overview
CornGuard is an Android application for real-time corn leaf disease detection with a
MobileNetV2 model running on the phone, extended (per the proposal-defense panel) into a
community-based disease monitoring and alerting system for Bukidnon.

Traditional diagnosis depends on a farmer recognising symptoms or waiting for a technician, and
neighbouring farms learn about a spreading disease late. CornGuard gives the farmer a diagnosis on
the spot, even with no signal, and turns verified, shared diagnoses into per-barangay outbreak
levels that an admin confirms before nearby farmers are warned.

The detailed original context (roles, workflows, dataset counts) is
[`CornGuard/claude/01_MASTER_DEVELOPMENT_CONTEXT.md`](../CornGuard/claude/01_MASTER_DEVELOPMENT_CONTEXT.md).
Where it says Firebase, read Convex.

## 2. Architecture
Two domains, plus the admin website. The offline domain never calls the online one to classify.

- **On-device / offline domain** (Android, `CornGuard/android/`):
  - In-app CameraX camera with a fixed leaf box and live photo-quality checks (`ui/scan/LeafBox.kt`, `LeafQuality.kt`, `assets/capture_config.json`).
  - Corn gate model (`corn_gate.tflite`, `cornguard_corn_gate_v1`) and disease model (`model.tflite`, `cornguard_mobilenetv2_v5`) through TensorFlow Lite.
  - Room database: scan history, cached treatment guides, the offline share queue. Bundled treatment snapshot in `assets/treatment/`.
  - Bundled GIS data: `assets/geo/bukidnon-barangays.json`, `assets/geo/ph-places.txt`.
- **Online domain** (Convex, `CornGuard/backend/convex/`):
  - Convex Auth (Password provider + email code), tables, server functions, file storage for photos.
  - Outbreak counting (`barangayStats.ts`), review (`lib/outbreakValidation.ts`, `admin.ts`), alerts (`outbreakAlerts.ts`).
  - Push through FCM HTTP v1 (`push.ts`), email through Gmail SMTP (`sendEmail.ts`).
  - Daily cron at 18:00 UTC: `barangayStats.recomputeAll`, so old reports leave the 7-day window.
- **Maps:** Leaflet 1.9.4 pages in a WebView in the app (`assets/map/outbreak-map.html`,
  `farm-boundary.html`, `select-farm.html`) and Leaflet in the admin website (`MapPage.tsx`).
  OpenStreetMap tiles; the admin map can switch to Esri World Imagery.
- **Admin website** (`CornGuard/admin-web/`): React + Vite, signs in with a normal account that has
  the `admin` role; every admin function checks the role on the server.

## 3. Data Flow: scan to alert
1. The farmer scans a leaf. The result, confidence, model version and photo are saved locally.
   Nothing leaves the phone.
2. The farmer may share the scan, filed at one of their farms (or their Settings barangay).
   Offline, the share waits in the queue.
3. `diagnosisRecords.share` decides the status (`lib/scanReview.ts`): **verified** automatically
   when it has a photo, confidence is 80% or more and it was taken no more than 14 days before
   sharing; otherwise **unverified**, waiting for an admin. A scan taken more than 100 m from all
   of the farmer's farms is kept as their record only and never verified.
4. A verified disease scan schedules a recompute for its barangay + municipality + disease.
5. The recompute (section 4) sets the level. A rise to Moderate or Severe opens a `pending`
   review; the maps show "Under review" and nothing is sent.
6. An admin confirms or rejects (with a reason). A confirmed level shows on the maps (a
   confirmation lasts 14 days) and is pushed once to active farmers with a device in that
   barangay and the bordering ones.

## 4. Outbreak Level Calculation
*All values are development values awaiting expert approval (D-07). They live only in
`backend/convex/lib/outbreakRules.ts`; method and sources in `docs/OUTBREAK_DETECTION_METHOD.md`.*

- **Unit:** a barangay (keyed with its municipality, since names repeat) and one disease.
- **Current period:** verified farms reporting the disease in the last 7 days (rolling). Farms are
  counted per farm, and distinct farmers are counted too.
- **Baseline:** average farms per week over the previous 12 weeks, counting only weeks that have
  data and leaving out past outbreak weeks. Before a barangay has enough data it is `collecting`
  (no level, no alerts): it needs 4 weeks since its first verified scan and 10 verified scans of
  any kind. With fewer than 12 data weeks it is `provisional`. A barangay still collecting may
  borrow its neighbours' baseline after its warm-up.
- **Evidence weight** of a scan from model confidence: 1.0 at 80% or more, 0.6 at 60-80%, 0.3 below.
- **Moderate:** at least 2x the baseline, at least 3 farms from at least 2 farmers, weighted score at least 2.
- **Severe:** at least 3x the baseline, at least 5 farms from at least 3 farmers, weighted score at least 4.
- **Review:** a rejection holds the same or a lower level for 14 days unless more farms report.
- **Not built:** a rule for when an outbreak is over (`OUTBREAK_THRESHOLD_AND_DURATION.md`, proposed).

## 5. Model Contract (summary)
Full contract: [`CornGuard/claude/09_ML_MODEL_CONTRACT.md`](../CornGuard/claude/09_ML_MODEL_CONTRACT.md).
Read the shipped values from `android/app/src/main/assets/`, never from memory.

| Item | Shipped value (2026-12-07) |
|---|---|
| Disease model | `cornguard_mobilenetv2_v5` (`model_version.txt`) |
| Input | 224 x 224 x 3, RGB (`model_config.json`: `input_size` 224) |
| Normalization | `minus_one_to_one` (MobileNetV2 `[-1, 1]`) |
| Class order | 0 `northern_leaf_blight`, 1 `common_rust`, 2 `gray_leaf_spot`, 3 `healthy` (`labels.json`) |
| Corn gate | `cornguard_corn_gate_v1`; whole view and leaf box both checked, lowest score decides |
| Input tensor type / quantization | [TODO: record from the exported model] |
| Test metrics of v5 | [TODO: accuracy, macro F1, per-class; see `docs/ML_V5_FIELD_RETRAINING.md`] |
| Inference time on target phones | [TODO: measured values vs the 2.0 s target] |

Dataset (manuscript): Common Rust 1,306; Gray Leaf Spot 574; Northern Leaf Blight 1,146;
Healthy 1,162 (4,188 public images), plus local Bukidnon images. v5 added field photos; see
`docs/ML_V5_FIELD_RETRAINING.md`. Training-only augmentation: flips, rotation 15 degrees, zoom
10%, brightness 80-120%. Balanced class weights.

## 6. Privacy and Safety Principles
- A scan is private unless the farmer shares it (D-11).
- Map privacy (`backend/convex/lib/mapPrivacy.ts`, agreed with the course instructor, December
  2026; it replaced "a farm's location is private"): walked farm outlines are visible to signed-in
  farmers with the owner's profile name; pin-only farms and owner-only fields stay with the owner.
  Sharing a report is consent to show it at its exact location with the reporter's profile name
  (never email, phone or account id); the app says so next to the Share button. Admins see more
  through `admin.mapReports`. Profile visibility: `lib/profileVisibility.ts`.
- A community post is a report, not a confirmed outbreak. AI confidence and verification status
  are shown separately.
- Demo farm areas (D-13) are labelled "Simulated farm area (demo)" and never feed counting,
  baselines or alerts.
- Do not log passwords, tokens, exact private locations or personal data in release builds.
