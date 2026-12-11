# CornGuard - Project Context

## Overview
CornGuard is an Android application for smallholder corn farmers in Bukidnon. A farmer photographs
a corn leaf and the phone itself (no internet needed) identifies **Common Rust, Gray Leaf Spot,
Northern Leaf Blight or Healthy**, then shows treatment and prevention guidance.

The proposal-defense panel (2025-12-04) asked the study to focus on **community-based outbreak
monitoring**, not classification alone. So farmers can also share a scan from one of their farms;
verified scans are counted per barangay, and a barangay whose count rises well above its own usual
level goes to an admin for review. Once an admin confirms it, the level shows on the Outbreak Map
and farmers whose farm is near the reports are alerted (D-16). Admins review scans, posts and
outbreaks and manage treatment guides on a website.

The system covers visible leaf symptoms only. It does not diagnose root, stem or internal
diseases, or any class it was not trained on.

## Technology Stack
- **Android app** (`CornGuard/android/`): Kotlin, XML layouts, AndroidX (Navigation, Lifecycle,
  Fragments), Room 2.6 for local data, CameraX 1.3 for the in-app camera, TensorFlow Lite 2.17 for
  on-device inference, Coil for images, Play Services Location, kotlinx.serialization. The maps
  are Leaflet 1.9.4 pages in a WebView (`assets/map/`). `minSdk` 26 (Android 8.0),
  `targetSdk`/`compileSdk` 34. Application ID `com.cornguard.app` (debug: `.debug`).
- **Backend** (`CornGuard/backend/`): **Convex**: database, server functions, file storage,
  scheduled jobs, and Convex Auth (Password provider with a 6-digit email code). Replaced
  Firestore, Firebase Auth, Cloud Storage and Cloud Functions (D-01, resolved). Android client:
  `dev.convex:android-convexmobile` 0.8.0.
- **Push notifications:** Firebase Cloud Messaging (HTTP v1), delivery only. Firebase project
  `cornguard-app`; nothing else uses Firebase.
- **Email:** Gmail over SMTP (an App password), for sign-up codes and outbreak review emails.
- **Admin website** (`CornGuard/admin-web/`): React 18 + TypeScript, Vite 5, Leaflet, the Convex
  React client. Has a `vercel.json`. [TODO: where the admin website is deployed.]
- **Machine learning** (`CornGuard/ml/`): Python, TensorFlow/Keras, MobileNetV2 transfer learning,
  TensorFlow Lite export, OpenCV, NumPy, scikit-learn, Google Colab notebooks.
- **GIS data** (`CornGuard/gis/`): NAMRIA/PSA barangay boundaries, a Philippine place list, and a
  Python generator for the demo farm areas (ESA WorldCover). See [GIS_SETUP.md](GIS_SETUP.md).
- **Distribution:** debug APKs as GitHub Releases (`vX.Y.Z-debug`). No Play Store release yet.
  [TODO: release/signing plan for the final build.]
- **Version control:** Git + GitHub (`dannibravo/CornGuard`).

## User Roles
1. **Farmer** (`farmer`): uses the Android app.
   - Scans leaves (offline), reads the result and the treatment guide, keeps local history.
   - Registers farms as a boundary inside Bukidnon, recorded one of three ways on the same screen
     (`FarmBoundaryFragment`): Walk with GPS, Enter coordinates (`FarmCoordinatesFragment`) or Draw polygon
     (tap the corners, `FarmSelectMapFragment`); up to 10 per account. A signed-in farmer needs at least one
     farm with a boundary before the first scan. Older pin-only farms (no boundary) still exist in the data.
   - Shares a scan from a farm, posts and comments in the Feed (no verification needed, D-14), upvotes, reports posts.
   - Sees the Outbreak Map (other farmers' farms with a boundary, filled by their verified reports, D-15) and receives
     outbreak alerts when a farm of theirs is near the reports (2 km, or 5 km for Common Rust; without a recorded
     farm, for their barangay and the bordering ones) (D-16). Opening an alert zooms to the reports and shows the
     latest one's photo (D-17).
2. **Administrator** (`admin`): uses the admin website.
   - Verifies or rejects shared scans and disease-tagged posts; hides, removes or restores posts and comments.
   - Reviews outbreaks, false alarms, data-poor clusters and farm overlaps.
   - Edits treatment guides (published to farmers' apps, which keep an offline copy).
   - Suspends or reactivates accounts. Admin is granted only from the CLI
     (`admin:bootstrapFirstAdmin`), never from the app or website.
3. **Agricultural Technician**: **not enabled.** Conditional on decision gate D-02. The
   verification audit trail (`verificationEvents`) is kept so the role can be added later without
   a destructive migration.

Role enforcement is on the server (`backend/convex/lib/access.ts`). A suspended account cannot
post or share, gets no alerts, and its scans stop counting.

## Core Features & Logic
- **Offline disease scan.** In-app camera with a fixed square leaf box (75% of the short edge).
  Live checks three times a second (corn gate, sharpness, steadiness, brightness, glare) before the
  shutter is enabled; these are development values (`assets/capture_config.json`). The same box
  crop goes to the corn gate and the disease model, and is what History saves.
- **Models.** Disease model `cornguard_mobilenetv2_v5`: 224 x 224 RGB, normalization
  `minus_one_to_one`, class order 0 Northern Leaf Blight, 1 Common Rust, 2 Gray Leaf Spot,
  3 Healthy. Corn gate `cornguard_corn_gate_v1` rejects photos that are not corn; the lowest score
  of the whole view and the box decides. Contract: `CornGuard/claude/09_ML_MODEL_CONTRACT.md`.
- **Treatment guides.** One per class, edited by admins, synced into the app's Room cache; a
  bundled snapshot covers a phone that has never been online. Sources: `docs/TREATMENT_SOURCES.md`.
- **Sharing and verification.** A scan stays private unless the farmer shares it (D-11). A shared
  scan is verified automatically when it has a photo, its confidence is 80% or higher, and it was
  taken no more than 14 days before it was shared; any other shared scan waits for an admin
  (`backend/convex/lib/scanReview.ts`; 80% is a development value, D-07). A scan taken more than 100 m from all of the farmer's farms is kept as
  their record only and never verified.
- **Outbreak level** per barangay and disease: verified farms in the last 7 days compared with the
  barangay's own 12-week baseline. Moderate at 2x the baseline, Severe at 3x, with minimum farm,
  farmer and confidence-weighted score counts. No level while a barangay is still collecting data.
  **All values are development values awaiting expert approval (D-07)**:
  `backend/convex/lib/outbreakRules.ts`, method in `docs/OUTBREAK_DETECTION_METHOD.md`.
- **Outbreak review and alerts.** A barangay rising to Moderate or Severe is only a *potential*
  outbreak: it opens a `pending` review and nothing is shown or sent (the maps say "Under review").
  An admin confirms or rejects it (a rejection needs a reason). Only a confirmed level is shown on
  the maps and pushed, once, to farmers whose farm is near the reports (`lib/alertDistance.ts`, D-16;
  without a recorded farm, the barangay and the bordering ones). A pending review
  whose level drops back to Mild expires. Rules: `backend/convex/lib/outbreakValidation.ts`;
  path: `docs/OUTBREAK_ALERT_TRIGGER.md`.
- **Community.** Posts with an optional disease tag, optional photo and linked scan; comments, upvotes,
  reports; moderation and verification status shown separately from AI confidence. Any active farmer
  can post; a post with no disease tag is a general post (tip or question), moderated only and not
  shown on the map (D-14).
- **Outbreak Map.** Barangay heat colours, and a Farms view with demo farm areas (D-13, simulated,
  on by default) and impact circles of 500 m to 5 km.
- **Farms and map privacy.** One owner per farm, many farms per farmer (D-03). Since December 2026
  (agreed with the course instructor, `backend/convex/lib/mapPrivacy.ts`), a farm's **boundary**
  (walked, entered or drawn; the code and `mapPrivacy.ts` still call it the "walked outline") is shown
  to other signed-in farmers with the owner's profile name; older pin-only farms and owner-only fields
  stay private. A shared report shows at its exact location with the reporter's
  profile name. A boundary that overlaps another owner's farm is held for admin review, and its
  scans are held out of outbreak counts until it is cleared.

## Offline-First Boundary
Works with no internet: capture, preprocessing, classification, confidence, treatment guide, local
history, and queuing a share for later. Needs internet: sign-in for a new session, sharing,
Community, live Outbreak Map data, push alerts, admin work.

## Non-Functional Targets (from the manuscript)
- Model accuracy at least 90%; F1 at least 0.88.
- Result within 2.0 seconds on a mid-range phone (the stricter of the manuscript's 2 s and 3 s).
- APK under 50 MB.
- Camera reachable within three taps from Home.
- Usable on low- to mid-range Android phones (Android 8.0 or newer).
