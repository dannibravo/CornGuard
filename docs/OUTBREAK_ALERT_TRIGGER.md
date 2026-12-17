# How the outbreak alert is triggered

This explains the path from a farmer's scan to a farmer-facing outbreak alert. The level rules are in `CornGuard/backend/convex/lib/outbreakRules.ts`, the review rules in `CornGuard/backend/convex/lib/outbreakValidation.ts`, and the method and sources in `docs/OUTBREAK_DETECTION_METHOD.md`.

## Short version

1. A verified disease scan is saved.
2. That save schedules a recompute for its barangay and disease.
3. The recompute counts the recent farms and compares them with the barangay's own baseline.
4. If the level reaches **Moderate** or **Severe**, an admin review is opened. Nothing is sent to farmers yet.
5. An admin confirms or rejects the review on the admin site.
6. Only a **confirmed** level is shown on the maps and pushed, once, to farmers whose farm is near the reports (or, without a recorded farm, who live in or next to the barangay).

## Step by step

### 1. A scan becomes countable

Only **verified** scans count (`diagnosisRecords`, status `verified`). Scans from suspended accounts are ignored. Scans from outside the farm are saved but do not trigger a recompute.

### 2. The recompute is scheduled

`scheduleRecompute` (`barangayStats.ts`) runs with `runAfter(0)` for the record's barangay, municipality and disease. It is called when a scan is shared or deleted (`diagnosisRecords.ts`), when an admin changes a scan's verification or suspends or reactivates an account (`admin.ts`), and when a scan held during a farm review is restored as verified (`farmOverlaps.ts`). Healthy scans do not trigger it.

A daily cron (`crons.ts`, 18:00 UTC) calls `recomputeAll`, which recomputes every row. This lets old reports drop out of the 7-day window even when no new scan arrives.

### 3. The recompute measures the current week

`barangayStats.recompute` works on one barangay, one municipality and one disease:

- **Current level input:** verified reports of this disease in the last **7 days** (`windowDays`). It counts distinct **farms** (a scan's `farmId`, or its account if none) and distinct **farmers** (accounts). It also sums a **confidence weight**: 1.0 for confidence ≥ 0.8, 0.6 for ≥ 0.6, otherwise 0.3.
- **Baseline:** the average number of farms reporting this disease per week over the previous **12 weeks** (`baselineWeeks`). A week with no scans at all is missing data and is skipped. Weeks that were already outbreak-level are left out of the baseline, so past outbreaks do not hide new ones.

### 4. Warm-up: is there enough data?

`monitoringStatus` returns:

- **collecting**: fewer than 4 weeks since the first verified scan, or fewer than 10 verified scans in the baseline weeks. The level is always Mild and shown as "Undetermined". No alert is possible.
- **provisional**: detection is on, but fewer than 12 weeks of baseline data exist.
- **established**: full 12-week baseline.

A barangay still collecting 4 weeks after its first disease report may borrow its neighbours' baseline (`neighbourhoodWeeks`). The result is always labelled provisional.

### 5. The level is classified

`classifyOutbreak` compares the current week with the baseline. All three conditions must hold for a level.

| Level | Farms needed | Farmers needed | Weighted score needed |
|---|---|---|---|
| **Moderate** (2× baseline) | at least 3 and at least 2× baseline | at least 3 | at least 2 |
| **Severe** (3× baseline) | at least 5 and at least 3× baseline | at least 3 | at least 4 |

Farms needed = `max(minimum farms, ceil(ratio × baseline))`. If the status is still collecting, the result is always Mild.

Example: a barangay averages 1 farm per week. Moderate needs 3 farms (the minimum), 3 farmers and a score of 2. Three farms reporting with confidence 0.8 or higher, from three farmers, is enough.

### 6. A review is opened (`outbreakAlerts.raisePending`)

This runs at the end of every recompute, unless the barangay is still collecting data and has no stats row for this disease yet (`barangayDiseaseStats`). `nextPendingAction` (`outbreakValidation.ts`) decides:

- **Create** a pending `outbreaks` row if the level is above the confirmed level, there is no open review, and the barangay is not in a rejection hold.
- **Update** the open review if the level moves between Moderate and Severe. Admins are emailed when it reaches Severe.
- **Expire** the open review if, before anyone reviews it, the level drops back to Mild or to a level an admin already confirmed.
- **Do nothing** otherwise.

Rules for reviews:

- Only one open review per barangay and disease.
- After a rejection, the same or a lower level is not raised again for **14 days**, unless the farm count rises above the count at the time of review.
- A confirmed level stays in force for **14 days**. A dip and rise within that time shows directly and does not re-alert.

Admins receive a "needs review" email (`sendEmail.sendOutbreakReview`) with the disease, area, level, detection date, farm and farmer counts and the threshold.

### 7. The admin decides

On the admin site, `admin.approveOutbreak` or `admin.rejectOutbreak` records the reviewer and the time. Remarks are optional when approving. Rejecting requires a reason of at least 5 characters.

- **Approve:** the row becomes `confirmed`, and `sendOutbreak` is scheduled.
- **Reject:** the row becomes `rejected` and nothing is shown or sent.

Until approval, the maps show the area as "Under review" rather than its level (`validationIndex` caps the shown level at the confirmed one).

### 8. Farmers are notified (`outbreakAlerts.sendOutbreak`)

This runs once per outbreak (guarded by `announcedAt`).

- **Recipients (D-16, 2026-12-08):** active, non-suspended farmers, chosen by `chooseRecipients` in `lib/alertDistance.ts`:
  - A farmer with a recorded farm (walked outline or pin) is alerted when one of their farms is within the disease's **alert distance** of a verified report behind the outbreak (the last 7 days, the same reports that count toward the level). The distance is measured to the farm's edge, or to its pin. Alert distances: **2 km** for Northern Leaf Blight and Gray Leaf Spot, **5 km** for Common Rust (development values, pending expert approval).
  - A farmer with no located farm is alerted by the old rule: profile barangay the same as the outbreak barangay or a bordering one (`BARANGAY_NEIGHBORS`), names compared in normalised form. The same rule is used for everyone if no report behind the outbreak has a usable location.
  - Rejected farms are ignored. Only farmers with an active device token receive a push; every recipient gets the inbox entry.
- **Message:** says how far the report is from the farmer's nearest farm and names it ("1.2 km from your farm (Lower field)"), or "in or near your barangay" under the old rule.
- **Opening it (D-17):** the notification carries the outbreak's id (`outbreakId`, push field `outbreak_id`). The app selects the disease and the barangay, zooms to the verified reports, pulses the latest one and opens its card with the photo (`alertFocus.forOutbreak`, signed-in users, confirmed outbreaks only).
- **Moderate** → type `disease_awareness`, title "Confirmed: … cases rising in …".
- **Severe** → type `outbreak_alert`, title "Potential outbreak: … in …". The body says the reports were checked by CornGuard admins and that it is not an official DA declaration.
- **Message body:** the template, the date the admin confirmed it, "Tap to see the reports on the map.", and the first sentences of the disease's prevention steps, unless the admin wrote a custom message.

Each notification is stored and then sent through `push.sendNotification`.

## Key constants

All values are in `OUTBREAK_RULES` (`lib/outbreakRules.ts`). They are development values pending expert approval (decision gate D-07). Change them only there, and record the approval in `docs/OUTBREAK_DETECTION_METHOD.md`.

| Constant | Value |
|---|---|
| `windowDays` | 7 |
| `baselineWeeks` | 12 |
| `warmupWeeks` | 4 |
| `warmupMinScans` | 10 |
| `moderateRatio` / `severeRatio` | 2 / 3 |
| `minModerateFarms` / `minSevereFarms` | 3 / 5 |
| `minModerateFarmers` / `minSevereFarmers` | 3 / 3 |
| `moderateScore` / `severeScore` | 2 / 4 |
| Confirmation window | 14 days |
| Rejection hold | 14 days |
| Alert distance (`lib/alertDistance.ts`) | 2 km (Northern Leaf Blight, Gray Leaf Spot), 5 km (Common Rust) |

## Research behind this design

These studies support the approach described above.

| Research | What it supports in CORNGUARD |
|---|---|
| *Forecasting Risk of Crop Disease with Anomaly Detection Algorithms (2021)* | Using historical crop disease information to identify unusual disease patterns. |
| *Spatial-temporal analysis and trend prediction of regional crop disease (2024)* | Analyzing crop disease patterns based on location and time. |
| *Early Detection Surveillance for an Emerging Plant Pathogen (2015)* | Using surveillance and early detection to identify possible disease outbreaks. |
| *Two-stage Algorithms for Visually Exploring Spatio-temporal Clustering of Avian Influenza Outbreaks (2021)* | Supporting the use of a 7-day period to identify disease clusters in time and location. |
| *Citizen Science in Plant Disease Surveillance (2026)* | Supporting voluntary public participation and farmer-contributed disease reports. |

Sources, found by title search on 2026-12-07 and not yet read in full. Titles 2, 3 and 4 are shortened in the table.

1. Skelsey, P. (2021). Forecasting risk of crop disease with anomaly detection algorithms. *Phytopathology, 111*(2), 321–332. https://pubmed.ncbi.nlm.nih.gov/32748734/
2. *Spatial-temporal analysis and trend prediction of regional crop disease based on electronic medical records* (2024). *Applied Soft Computing*. Authors not checked. https://www.sciencedirect.com/science/article/pii/S1568494624011979
3. Parnell, S., Gottwald, T. R., Cunniffe, N. J., Alonso Chavez, V., & van den Bosch, F. (2015). Early detection surveillance for an emerging plant pathogen: a rule of thumb to predict prevalence at first discovery. *Proceedings of the Royal Society B, 282*, 20151478. https://doi.org/10.1098/rspb.2015.1478
4. Wu, H.-D. I., & Chao, D.-Y. (2021). Two-stage algorithms for visually exploring spatio-temporal clustering of avian influenza virus outbreaks in poultry farms. *Scientific Reports*. https://doi.org/10.1038/s41598-021-01207-4
5. Martin, A., & Goltz, N. (2026). Citizen science in plant disease surveillance. *Frontiers in Plant Science*. https://doi.org/10.3389/fpls.2026.1775094

## Where to look in the code

- `backend/convex/barangayStats.ts`: `scheduleRecompute`, `areaHistory`, `recompute`, `recomputeAll`
- `backend/convex/lib/outbreakRules.ts`: thresholds, baseline, warm-up, classification
- `backend/convex/lib/outbreakValidation.ts`: review actions, confirmation and rejection holds
- `backend/convex/outbreakAlerts.ts`: `raisePending`, `sendOutbreak`, message templates, recipients
- `backend/convex/admin.ts`: `approveOutbreak`, `rejectOutbreak`
- `backend/convex/crons.ts`: daily decay
- Tests: `backend/scripts/outbreak-rules.test.mts`, `backend/scripts/outbreak-validation.test.mts`
