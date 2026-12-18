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

## [2026-12-18] - Credit: Fabio worked on the model training commits

Docs only. No code, model or history change.

**Why:** the model training was done on Dave's laptop, so these commits carry only Dave's name.
Fabio Joseph Tugonon worked on them too, and his co-authorship was not added at the time. The
history is not rewritten: that would change the IDs of 253 commits on `develop` and the release
tags, so the credit is recorded here instead.

### 1. File: `.claude/TEAM.md`
* Fabio Joseph Tugonon, "Work seen in the history": adds the model training commits below.

**Commits credited** (author Dave Anthony Panes, with Fabio Joseph Tugonon as co-author):
* `c9ab91f` (2026-09-21): ML training and export pipeline (dataset preparation to TFLite export)
* `b1a90c9` (2026-09-24): the first trained model wired into the app
* `1e773cf` (2026-11-22): the on-device corn gate model
* `23e5a8d` (2026-11-28): the v5 field retraining pipeline
* `0738f88` (2026-11-28): the v5 model bundled into the app

**Unchanged:** the commits themselves and their authorship in `git log`.

---

## [2026-12-18] - Handoff: build the app with the scan location fix

Docs only.

**Why:** the app is built on ADY-117, which has the shared Convex setup.

### 1. File: `HANDOFF_SCAN_LOCATION_APK.md` (new)
* Build, signature check and phone test steps for the scan location fix below.

---

## [2026-12-18] - Scans find the location the same way as walking a farm

Android. No schema, API or model change. The app version stays 0.2.8.9.

**Why:** a farmer near the demo site could add a farm, but scans could not find the location. Walking a farm has used Google's fused location since 2026-12-05, but scans still tried the phone's basic location sources one by one, for about 8 seconds in total.

### 1. File: `CornGuard/android/app/src/main/java/com/cornguard/app/location/ScanLocationTracker.kt` (new)
* `ScanLocationTracker`: collects `LocationHelper.gpsUpdates()` from the moment the camera opens. `await()` returns a good fix at once, or waits up to 15 seconds, then uses a recent rough fix, then the old one-shot lookup.

### 2. File: `CornGuard/android/app/src/main/java/com/cornguard/app/location/ScanFixRules.kt` (new, with `ScanFixRulesTest`)
* Which fix is used: good means within 50 m, and nothing older than 2 minutes is used.

### 3. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/scan/ScanFragment.kt`
* `onCameraClicked`, `openCameraIfAllowed`, `closeLiveCamera`, `resolveCapture`, `onDestroyView`: start the tracker with the camera, use it for the photo's place, and stop it afterwards.

### 4. File: `CornGuard/android/app/src/main/java/com/cornguard/app/location/LocationHelper.kt`
* Comments only.

**Unchanged:** the 100 m rule, refusing a photo with no recent location, guest scans, farm walking, and the map picker's starting point.

---

## [2026-12-17] - Wording matched to the current paper

Admin web text and docs. No rule, schema, API or app behaviour change.

**Why:** a check of the paper's requirements (3.3) and alert rules (3.4.5) against the code found text that still described automatic alerts, a limit of 5 farms and no password reset.

### 1. Files: `CornGuard/admin-web/src/pages/DashboardPage.tsx`, `MapPage.tsx`, `LoginPage.tsx`, `src/components/Layout.tsx`
* Say that a rise is detected automatically, but farmers are alerted only after an admin confirms it, and by distance from the reports.

### 2. Docs
* `CornGuard/README.md`, `CornGuard/admin-web/README.md`, `docs/TESTING_GUIDE.md`: the admin confirmation step. The guide also has the new alert text and farmer minimums.
* `docs/OUTBREAK_DETECTION_METHOD.md`: up to 10 farms per account.
* `.claude/API_CONTRACT.md`, `.claude/CLAUDE.md`: password reset by emailed code is built.

**Unchanged:** the outbreak rules, alert distances, farm limit and sign-in code.

---

## [2026-12-17] - Moderate needs 3 different farmers

Backend, admin web text and docs. No schema or API change. Takes effect only after the backend is deployed.

**Why:** the expert (Regner T. Pinohon) advised 3 farmers instead of 2, because farms with one owner are not independent evidence. Answers received online; the signed form is expected on 18 December 2026.

### 1. File: `CornGuard/backend/convex/lib/outbreakRules.ts`
* `OUTBREAK_RULES.minModerateFarmers`: 2 is now 3.

### 2. File: `CornGuard/backend/scripts/outbreak-rules.test.mts`
* The farmer-minimum test expects Mild with 2 farmers and Moderate with 3.

### 3. File: `CornGuard/admin-web/src/pages/MapPage.tsx`
* The Moderate rule text says 3 farmers.

### 4. Docs
* `docs/OUTBREAK_DETECTION_METHOD.md`, `docs/OUTBREAK_ALERT_TRIGGER.md`, `OUTBREAK_THRESHOLD_AND_DURATION.md`, `.claude/MASTER_DEVELOPMENT_CONTEXT.md`, the two demo guides and decision gate D-07: the new rule, marked as awaiting signature.

**Unchanged:** Severe, the 2x and 3x ratios, the farm minimums, scores, warm-up, baseline, alert distances and review periods.

---

## [2026-12-17] - Severe alert says "Potential outbreak"

Backend. No schema, API or model change. Takes effect only after the backend is deployed.

**Why:** "Confirmed outbreak" sounded like an official declaration, which belongs to the Department of Agriculture. Requested by the team.

### 1. File: `CornGuard/backend/convex/outbreakAlerts.ts`
* `TEMPLATES.severe`: the title is now "Potential outbreak: {disease} in {barangay}", and the message says a potential outbreak was found.
* `TEMPLATES`: new `reviewed` line for each level. Severe says "Reports checked by CornGuard admins on {date}. Not an official DA declaration."
* `sendOutbreak`: uses the level's `reviewed` line.

### 2. File: `CornGuard/backend/scripts/smoke-test.mjs`
* The Severe alert check expects the new title.

### 3. File: `docs/OUTBREAK_ALERT_TRIGGER.md`
* The new title and message.

**Unchanged:** the Moderate alert, the thresholds, the admin review, who is alerted, and alerts already sent.

---

## [2026-12-17] - Demo day guide: clear farm labels

Docs only. No code, schema, API or model change.

**Why:** Marc found the farm names vague, because members could not tell that they were farms.

### 1. File: `DEMO_DAY_GUIDE.md`
* The farms are now called Farm 1 (atonity), Farm 2 (Malasab) and Farm 3 (damang), with a table of what each one is for.

**Unchanged:** the farm names in the app and in the commands.

---

## [2026-12-17] - Demo day guide: two phones instead of three

Docs only. No code, schema, API or model change.

**Why:** Marc decided that phone 3 is the same as phone 2.

### 1. File: `DEMO_DAY_GUIDE.md`
* Ligue now does both jobs on phone 2: adds a new farm live (step 3), then shows the alert (step 9). Phone 3 is removed.
* Explains why Ligue has two farms: one is saved beforehand, so the alert works even if the live walk fails.
* Presenter: Dave Panes. Admin and operator: Alvin Tinoy.

**Unchanged:** Marc's live scan, the admin steps and the clean-up commands.

---

## [2026-12-17] - Demo day guide for the team

Docs only. No code, schema, API or model change.

**Why:** Marc asked for one easy guide that every member can follow to demonstrate the app, with the steps first and short
explanations below.

### 1. File: `DEMO_DAY_GUIDE.md` (new)
* Roles, checks before the demo, the 10 demo steps with what to do and say, fixes, the backup without a leaf, the clean-up,
  simple explanations and panel questions. The live scan, the confirmation and the alerts are not tested yet.

### 2. File: `HANDOFF_DEFENSE_DEMO_CDO.md`
* Marked as replaced by the new guide. The disease is now common rust, and the diseased farms changed.

**Unchanged:** the app and the backend. The script `cdo-demo.mjs` is still local to one laptop.

---

## [2026-12-16] - Handoff: outbreak simulation in Cagayan de Oro

Docs only. No code, schema, API or model change.

**Why:** Marc paused the outbreak simulation for the night and wants the team to be able to continue it on 2026-12-17.

### 1. File: `HANDOFF_DEFENSE_DEMO_CDO.md` (new)
* The site, area, phones and simulated farms, what is done, the next steps, and the reset. The simulated data has not been
  added yet, and no outbreak or notification has been tested.
* Records an app problem: on Enter coordinates and Draw polygon, Save farm does nothing when the place lookup finds no
  barangay. Not fixed.

**Unchanged:** `DEFENSE_DEMO_PLAN.md`, `DEFENSE_DEMO_STEP_BY_STEP.md`, the app and the backend. The setup script
`cdo-demo.mjs` is local to one laptop and is not in the repository.

---

## [2026-12-16] - Defense demo: step-by-step guide

Docs only. No code, schema, API or model change.

**Why:** the team needs one document to follow while running the demo, including how to connect to the backend, how to
practise on a local one, and how to reset between runs.

### 1. File: `DEFENSE_DEMO_STEP_BY_STEP.md` (new)
* Connecting to the local or the shared backend (also from a new PC), preparing the data, the 13 timed demo steps, and
  the reset. The appendix holds `local-auth.mjs`, which sets the sign-in keys on a local backend only.
* The data commands, outbreak, admin approval and local reset were tested on a local backend. The demo with phones and
  the shared connection steps have not been run from start to end.

**Unchanged:** `DEFENSE_DEMO_PLAN.md`, the backend code and `scripts/alert-scenarios.mjs`.

---

## [2026-12-16] - Defense demo plan

Docs only. No code, schema, API or model change.

**Why:** Fabio asked for a plan to demonstrate the whole system to the panel: a farmer registered near
the venue, real leaves scanned, the diseased scan shared, and an outbreak confirmed by the admin.

### 1. File: `DEFENSE_DEMO_PLAN.md` (new)
* Setup, timed script, what to do when something fails, the reset after a rehearsal, and likely panel
  questions. Proposed; not rehearsed yet. Venue, date and roles are still to be filled in.

**Unchanged:** the outbreak rule and `scripts/alert-scenarios.mjs`. The photo change the plan describes
is made locally on the day and is not committed.

---

## [2026-12-15] - Manuscript: model test tables added; Chapter IV tables renumbered

Docs only. No code, schema, API or model change.

**Why:** a review of the manuscript found that RQ1, Objective 7 and Section 3.5.1 promise a confusion
matrix, precision, recall and F1-score, but Chapter IV showed only accuracy for the disease classifier
and only recall and specificity for the corn-leaf check. The counts were not in the repository because
`CornGuard/ml/artifacts/` is gitignored; they come from the v5 training log (`train_run_log.txt`) and the
corn-leaf check report (`gate_evaluation.json`) on Dave's laptop.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* New TO DO 17: review the suggestions in the Doc. New Tables 4.2–4.4; the old Tables 4.2–4.11 become
  4.5–4.14; Table 4.1 corrected from 95.0% to 94.9%; the field part of RQ1 and Objective 7 reworded.
* Item 20: the List of Tables uses Tables 4.1–4.14 once those suggestions are accepted.
* Introduction to the TO DO list: suggestions are waiting for review again.

**Unchanged:** the models were not retrained or run again. The Doc changes are suggestions, not yet
accepted. Finished items and older log entries keep the table numbers used when they were written.

---

## [2026-12-15] - Manuscript: 30 November field test removed from the paper

Docs only. No code, schema, API or model change.

**Why:** Fabio asked to remove the old and obsolete test from Chapter IV, with the team's agreement:
the 30 November field test (121 photographs, 101 corn leaves) ran on version 0.2.6.1 with the gallery
and the movable frame, which the app no longer has. It is removed with no note in its place, and the
sentences in other chapters that cite it are changed too. This replaces the 2026-12-14 decision
(item 10) to keep every older test.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 10: the new decision and the full list of what was deleted, renumbered and reworded in the Doc.
* TO DO 16: accept those suggestions before the contents and the lists are rebuilt.
* Item 20: the paper now has Figures 1–15 and Tables 4.1–4.11.

**Unchanged:** the 0.2.6.4 system and outbreak tests, the expert's ten-leaf test (now 4.1.2) and the
1.3 objectives. The Doc changes were made as suggestions and accepted by Fabio on 2026-12-15.

---

## [2026-12-14] - Manuscript: item 2 results, 4.2.5 written, TO DO list before printing

Docs only. No code, schema, API or model change.

**Why:** Acenas finished the alert and rule tests (item 2), so the last empty parts of the manuscript
could be filled. Fabio asked to complete the paper, make it ready for printing and the defense, and
list what is left.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* New section "TO DO before printing" at the top: 15 steps and the likely panel questions.
* Item 1: 4.2.5 is in the Doc; P6 passed, P5 open; P9 is now a median of 1.6 s, timed from the
  recording (photo to result). What is still wrong in the report is listed apart.
* Item 2: results table; only the models of phones B and C are missing. Two app bugs noted.
* Items 3 and 11: done. Item 17: Figures 6 and 9 fixed, three images left to swap. Item 20: refreshed,
  to be refreshed again.
* Under item 21: the citations, references and old statements corrected in the Doc.
* The Android 8.0 test is dropped: no phone that old is available.
* Progress: 16 of 21.

**Unchanged:** the two app bugs are only recorded; no app or backend code was changed. The images, the
sorted references and the test evidence stay outside the repository.

---

## [2026-12-14] - Item 1 results from Ligue's phone; P10 moved to item 2

Docs only. No code, schema, API or model change.

**Why:** Ligue finished a phone test on a Galaxy A03 (testing report PDF and a screen recording, both
kept outside the repository). Fabio asked to record it and to move P10 (push notification) to item 2,
since it needs item 2's confirmed outbreak.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 1: status, a "Done so far" block for the Galaxy A03 run (P1, P2, P9 passed; one farm saved by
  P5 or P6; P4, P7, P8 open), the fixes the report needs before 4.2.5, and the clean-up still due.
* Item 1 table: Phone 2 is now the Galaxy A03; the Android 8.0 phone is still wanted; the P10 row is
  removed.
* Item 2: a P10 box.
* Log: one entry.

### 2. File: `TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md`
* Part 1 Step 14 now points to Part 2; "done when" lists P1 to P9 and P11.
* Part 2 Step 6: new sub-step 10, Test P10; Step 9 and "Part 2 is done when" follow.

**Unchanged:** the progress count (14 of 21); item 1 is not ticked. The PDF and video are not committed.

---

## [2026-12-14] - Step-by-step testing guide for checklist items 1 and 2

Docs only. No code, schema, API or model change.

**Why:** Fabio asked for detailed instructions so that Ligue can do item 1 (phone test, with plucked
corn leaves at home or school) and Acenas item 2 (outbreak rule and alerts, needs admin access).

### 1. File: `TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md` (new)
* Part 1: P1 to P11 on a phone, with a pretend farm in the yard, result tables and clean-up.
* Part 2: two alert rounds (2 km and 5 km), the sent-once check, 5 of the 8 scenarios of Table 4.10,
  and clean-up. The script commands were run on a throwaway local backend; confirming on the admin
  website, real push alerts and the dashboard clean-up were not.

### 2. File: `MANUSCRIPT_CHECKLIST.md`
* Items 1 and 2: owners and links to the guide. Log line.

**Unchanged:** test results, the progress count and the manuscript.

---

## [2026-12-14] - Checklist: item 17 corrected after checking the figures

Docs only. No code, schema, API or model change.

**Why:** the previous entry marked Figure 6 and the other figures done without looking at them. A
check of the Doc's PDF export against the text showed Figures 6, 9, 14 and 15 still need work.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 17: status back to open; one box per figure with what is wrong; Figures 7, 8 and 10 confirmed
  against their team notes. Log line.

**Unchanged:** the manuscript.

---

## [2026-12-14] - Checklist: item 17, Fig 6 in the Doc

Docs only. No code, schema, API or model change.

**Why:** Fabio placed the redrawn Figure 6 (System Architecture) in the manuscript. A read of the Doc
found six other "[Note for the team: check Figure N…]" paragraphs still in place.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 17: Fig 6 ticked; status "figures done"; a new open box for the six team notes (Figures 7–10,
  14, 15), with a warning about the Gantt (Figure 15). Log line.

**Unchanged:** in the Google Doc (not in the repository) only the Figure 6 note paragraph in 3.4.1
was deleted; the other six notes are left for the team.

---

## [2026-12-14] - Checklist: item 21 (manuscript gaps) done; List of Figures/Tables in item 20

Docs only. No code, schema, API or model change.

**Why:** checking whether the paper is ready for the defense found four manuscript gaps not on the
checklist. Fabio decided each: remove the descriptive-scale promise, add a two-version limitation
sentence, add the "planned ten, five took part" sentence, and handle the missing List of Figures and
List of Tables with the Table of Contents.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* New section G, item 21: the three Doc edits (3.5.3, 4.5.4, 4.4.1), ticked, with the reason the
  removal is harmless.
* Item 20: a sub-task to add a List of Figures and a List of Tables if the USTP format requires them.
* Progress 14 of 21; log lines for items 13–15 (missed earlier) and item 21.

**Unchanged:** the manuscript edits themselves are in the Google Doc, which is not in the repository.

---

## [2026-12-14] - D-21 approved by the adviser; checklist item 15 done

Docs only. No code, schema, API or model change.

**Why:** Fabio reported that the adviser approved the 100 MB APK limit (NFR-05) verbally on
2026-12-14 and said no written approval is needed.

### 1. File: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`
* D-21: status, "Approved by" and "Still open" updated with the adviser's verbal approval.

### 2. File: `MANUSCRIPT_CHECKLIST.md`
* Item 15: adviser approval ticked. Progress 13 of 20.

**Unchanged:** the manuscript; NFR-05 in 3.3.2 and Table 4.9 already say 100 MB.

---

## [2026-12-14] - Checklist: item 14 done (Bisaya summaries checked)

Docs only. No code, schema, API or model change.

**Why:** Dave checked the English summaries of the farmers' Bisaya answers (Form C, Q1–Q3) against
the originals and found them faithful. Fabio chose "Bisaya" over "Cebuano" in 4.4.4 and to keep the
summary sentence as it is.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 14: status done; checker, language word and the two points left out on purpose recorded; a
  note that 4.4.1 still says "Cebuano" for the earlier interviews. Progress 12 of 20.

**Unchanged:** the summaries themselves. In the Google Doc (not in the repository) only 4.4.4's
"answered in Cebuano" became "answered in Bisaya".

---

## [2026-12-14] - Checklist: item 13 done

Docs only. No code, schema, API or model change.

**Why:** Fabio reported the paper corrections made and initialled: F03's Forms A, B and C (date
to 10 December, by the observer) and Form E (signature date to 9 December, by the expert).

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 13: status done; both paper correction tasks ticked. Progress 11 of 20; log line.

**Unchanged:** the manuscript; it already matched.

---

## [2026-12-14] - Checklist: item 12 done; item 13 F03 forms

Docs only. No code, schema, API or model change.

**Why:** Fabio confirmed the expert's field test was in the afternoon of 9 December (so 0.2.8.7
fits) and F03 was on 10 December. F03's Forms A, B and C all say 9 December, so the correction
covers all three, not Form A alone.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 12: status done; the field test time marked confirmed. Progress 10 of 20.
* Item 13: F03's slip covers Forms A, B and C; the paper correction task names all three. Log line.

**Unchanged:** the manuscript; it already says what these answers confirm.

---

## [2026-12-14] - Checklist: item 13 answered (UAT session dates and versions)

Docs only. No code, schema, API or model change.

**Why:** Fabio answered the date conflicts on the UAT forms. Checking item 12's versions against
4.4.4 had shown F03 used "Take photo anyway", which is not in 0.2.8.6; F03's session was on
10 December, so Form A's "9 December" for F03 is the slip.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 13: rule (only the signer corrects a date, initialled; never change a filled form or its
  scan); answers: the 10-farmer target is not a date conflict; F01, F02 on 9 December with 0.2.8.6;
  F03 on 10 December with 0.2.8.8; Form E's 8 December signature a typo for 9 December; forms filled
  in on the day. Two paper corrections left for the team. Codes only.
* Item 12: the version lines moved F03 to 10 December and 0.2.8.8. Log line.

**Unchanged:** the manuscript's 4.4 introduction was changed in the Google Doc itself, which is not
in the repository. Item 12 stays open for the field test's time (0.2.8.7 needs after 14:48).

---

## [2026-12-14] - Checklist: item 12 reopened (UAT versions from the APK file times)

Docs only. No code, schema, API or model change.

**Why:** Fabio's APK folder shows 0.2.8.7 dated 9 Dec 14:48 and 0.2.8.8 dated 9 Dec 22:29, both
after the 9 December sessions, so the earlier answer (a local 0.2.8.8 build on 9 December) does not
hold. Fabio chose to follow the file times.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 12: the version sub-item rewritten: 9 December farmers 0.2.8.6; 9 December field test
  0.2.8.7 (Form E's L010 used "Take photo anyway", absent from 0.2.8.6); 10 December 0.2.8.8.
  Item 12 reopened until the observer confirms the field test's time. Progress 9 of 20; log line.

**Unchanged:** IT01's version (0.2.8.8), IT01's location and the interview overlap answers. The two
version sentences were corrected in the Google Doc itself, which is not in the repository.

---

## [2026-12-14] - Checklist: item 12 done (UAT app version, IT01 location, interview overlap)

Docs only. No code, schema, API or model change.

**Why:** Fabio: settle the [CHECK] markers left from the 14 December suggestions. Answers from Fabio:
the UAT and IT01 used 0.2.8.8, which on 9 December was a local build made before the GitHub release
commit `fa0d3c8` (9 Dec 22:29), the only reason the release history looked later than the 9 December
sessions; IT01 is in Manolo Fortich; no farmer took part in both the interviews and the UAT.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 12: status done; each [CHECK] sub-item answered and ticked, with the local-build note (the
  9 December phones may not have had the map-chip fix `b0c3cc9`). Progress 10 of 20; log line added.

**Unchanged:** the manuscript's four [CHECK] markers (field test version, interview overlap in the
4.4 introduction, IT01's location in Table 4.12, IT01's version in 4.4.5) were replaced, and a
version sentence added to the 4.4 introduction, in the Google Doc itself, which is not in the
repository. Items 13 to 15 are still open.

---

## [2026-12-14] - Checklist: item 3 planned as the next step after testing

Docs only. No code, schema, API or model change.

**Why:** Fabio: mark the abstract and 5.1 work as the thing to do next once items 1 and 2 (testing)
are finished, with what to write and how.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 3: status "next, after the testing"; sub-tasks for the abstract (alert sentence, model, user
  evaluation, phone and alert results) and for 5.1 "Alerting (RQ4)" (admin confirmation, recipients
  by distance, time, sent once, tap opens the map, a limit, the RQ2 privacy line); each marked with
  whether it needs item 1, item 2 or no new tests; a three-step "How".

**Unchanged:** no box ticked; progress stays 9 of 20.

---

## [2026-12-14] - Checklist: ERD updated

Docs only. No code, schema, API or model change.

**Why:** Cristian updated the ERD (Fig 10) in the team's draw.io file with the diseaseReferences and verificationEvents tables from `backend/convex/schema.ts`.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 17: Fig 10 ticked; only Fig 6 (on hold) left. Log entry added.

**Unchanged:** progress stays 9 of 20.

---

## [2026-12-14] - Checklist: item 1 phone run on v0.2.8.9

Docs only. No code, schema, API or model change.

**Why:** Fabio: record the 2026-12-14 Infinix X6886 run on v0.2.8.9 (driven over adb) in the team
checklist, so the next tester knows what is done and what still needs real corn leaves.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 1: status "partly done"; new "Done so far" block for v0.2.8.9: install over v0.2.8.8 kept the
  data, P1 passed, the D-18 amendment confirmed on Home, History and the result sheet, P3 passed with
  a real table (90 s, nothing taken), P7 passed offline but with a non-corn photo, P11 partly (10
  screens taken, kept outside the repository; the rest listed with what each needs), one unconfirmed
  early close of the result sheet.
* Table: P1 and P3 ticked, P7 and P11 ticked "partly", with notes.

**Unchanged:** P2, P4–P6, P8–P10 and Phone 2 stay open; the progress count stays 7 of 20 (item 1 is
not finished).

---

## [2026-12-14] - Checklist: items 6 and 10 done

Docs only. No code, schema, API or model change.

**Why:** Cristian marked the adviser's written approval of the UAT sample as done, and decided to keep the older Chapter IV tests as historical results.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 6: written-approval box ticked; status done.
* Item 10: decision "keep" recorded; status done.
* Progress 9 of 20; log entry added.

### 2. File: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`
* D-19: "Still open: the adviser's written confirmation" replaced by the note that it was marked done.

**Unchanged:** the manuscript (the captions already say "tested on version 0.2.6.x").

---

## [2026-12-14] - Checklist: item 17 status corrected

Docs only. No code, schema, API or model change.

**Why:** Cristian reported that the ERD (Fig 10) is still being updated, and that Figs 7, 8, 9, 11, 12, 13, 14 and 16 are done.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 17: split into Pending (Figs 6 and 10) and Done (Figs 7, 8, 9, 11, 12, 13, 14, 15 kept, 16); log entry added.

**Unchanged:** progress stays 7 of 20.

---

## [2026-12-14] - Checklist: item 17 figures redrawn

Docs only. No code, schema, API or model change.

**Why:** Cristian reported the figures redrawn and pasted into the manuscript, the Gantt chart kept as it is, and the architecture figure on hold.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 17: Figs 7, 8, 9, 10, 13, 14 ticked; Fig 15 (Gantt) ticked as kept; Fig 6 marked on hold. Noted that the ERD lacks verificationEvents, which the 3.4.4 text describes. Log entry added.

**Unchanged:** progress stays 7 of 20 (item 17 waits for Fig 6).

---

## [2026-12-14] - Checklist: Part C and figure changes final in the Doc

Docs only. No code, schema, API or model change.

**Why:** Cristian asked for the suggested Part C and figure changes to be applied. They were written into the Google Doc directly, with the captions' original formatting kept.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Items 12, 15 and 17: "suggested" wording changed to say the text is in the Doc; log entry added.

**Unchanged:** no box ticked; progress stays 7 of 20.

---

## [2026-12-14] - Decision gates D-20 and D-21; checklist Part C and figures

Docs only. No code, schema, API or model change.

**Why:** Cristian asked to proceed with checklist Part C and reported two team decisions: the Level 2
DFDs (and the swimlane) are removed with the adviser's approval, and the NFR-05 app-size limit becomes
100 MB.

### 1. File: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`
* D-20: no Level 2 DFDs and no swimlane; figures after Figure 8 renumbered. Notes that the panel had
  asked for Level 2 DFDs.
* D-21: NFR-05 limit raised from 50 MB to 100 MB; adviser approval still open.

### 2. File: `MANUSCRIPT_CHECKLIST.md`
* Item 12: suggestions-accepted box ticked; farmer selection answered; the version checks note that
  0.2.8.9 postdates the UAT.
* Item 15: decision recorded; adviser approval added as an open box.
* Item 17: Level 2 DFD and swimlane entries removed; remaining figures listed with their new numbers.
* Log entry added.

**Unchanged:** `DIAGRAM_CHANGES.md` (not in the repository), progress count (7 of 20).

---

## [2026-12-14] - Checklist: item 10 waits for the rebuild

Docs only. No code, schema, API or model change.

**Why:** Cristian said the decision on the older Chapter IV tests waits for the new version to be rebuilt.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 10: status line added; log entry added.

**Unchanged:** no box ticked; progress stays 7 of 20.

---

## [2026-12-14] - Release v0.2.8.9 (debug)

Android version bump only. No schema, API or model change.

**Why:** Fabio: the D-18 amendment (no disease result for "not sure it's corn" scans) ships under its
own version, so the tests on v0.2.8.8 and on v0.2.8.9 stay distinguishable in the manuscript. The
APK must be built by whoever built v0.2.8.8 (same signing key, shared backend address).

### 1. File: `CornGuard/android/app/build.gradle.kts`
* `versionCode` 27 -> 28, `versionName` "0.2.8.8" -> "0.2.8.9".

### 2. File: `MANUSCRIPT_CHECKLIST.md`
* Version references moved to v0.2.8.9; item 1 records the 2026-12-14 Infinix X6886 run (P1 passed,
  P3 partly) and how to get the 0.2.8.9 APK.

---

## [2026-12-14] - No disease result for "not sure it's corn" scans (D-18 amendment)

Android only. No schema, API or model change. Room is unchanged (`cornUnsure` already exists).

**Why:** Fabio, after the 2026-12-14 phone test on v0.2.8.8: "Take photo anyway" photos of things that
were not corn showed a disease and a percentage (a flower as "Common Rust 71.4%", another plant's
leaf as "Healthy 92.7% · High confidence") next to "Not sure this is a corn leaf". Recorded as an
amendment to D-18.

### 1. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/result/ResultBottomSheet.kt`
* `bind()`: when `record.cornUnsure`, the heading reads "Not sure this is a corn leaf", the
  confidence line and the Recommended Action card are hidden, and the treatment lookup and the
  Full Details link are skipped. The notice says the app gives no result and offers Retake.

### 2. File: `CornGuard/android/app/src/main/res/layout/sheet_result.xml`
* The Recommended Action card gets an id, `resultTreatmentCard`, so it can be hidden.

### 3. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/history/DiagnosisHistoryAdapter.kt`
* `ViewHolder.bind()`: a `cornUnsure` row shows a neutral "Not sure this is a corn leaf" badge, no
  confidence, and "No result. Retake…" in place of the treatment preview.

### 4. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/home/HomeFragment.kt`
* `renderLastScan()`: the "Last scan" card shows "Not sure this is a corn leaf" with no disease or
  percentage for a `cornUnsure` scan.

### 5. File: `CornGuard/android/app/src/main/java/com/cornguard/app/ui/map/FarmMapEntries.kt`
* `farmScanStatus()`: `cornUnsure` scans no longer count toward a farm's colour (a forced photo read
  as a disease could turn the farm red). Test: `FarmMapEntriesTest.scansNotSureToBeCornDoNotCount`.

### 6. File: `CornGuard/android/app/src/main/res/values/strings.xml`
* `result_corn_unsure_title` replaced by `result_corn_unsure_label`; `result_corn_unsure_body`
  reworded ("so it gives no result"); new `history_corn_unsure_note`.

### 7. Files: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`, `CornGuard/claude/09_ML_MODEL_CONTRACT.md`
* D-18 amendment (2026-12-14, adviser approval pending); the ML contract's D-18 paragraph notes it.

**Unchanged:** the corn gate, its threshold and the two-view check; automatic capture; when "Take
photo anyway" appears; the share block for these scans. The disease model still runs on them and
its label stays in the local record, never shown and never sent.

---

## [2026-12-14] - Checklist: item 16 accepted

Docs only. No code, schema, API or model change.

**Why:** Cristian accepted the Section D citation suggestions in the Google Doc.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 16: status set to accepted and its four boxes ticked; progress 7 of 20; log entry added.

**Unchanged:** every other item.

---

## [2026-12-14] - Checklist: item 18 (delete UAT accounts) marked tentative

Docs only. No code, schema, API or model change.

**Why:** The team decided to delete the UAT test accounts later, not now.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 18: status "tentative, to be deleted later", plus a box for the new deletion date; one log line.

**Unchanged:** the other 19 items. The consent form still promises deletion by 18 Dec 2026, and no new date is set.

---

## [2026-12-14] - Checklist: Sections B and D; checked sources for the alert distances

Docs only. No code, schema, API or model change.

**Why:** Cristian asked for checklist Sections B and D to be done in the manuscript and recorded. Section B is now accepted in the Google Doc. The Section D citations are there as suggestions.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Items 4, 5, 7, 8 and 9 ticked as accepted; progress 6 of 20.
* Items 6, 10 and 11: done parts ticked; what is left is named (written approval, team decision, 4.2.5/4.3.3 rows).
* Item 16: each citation listed with its source; boxes stay open until the suggestions are accepted.
* Log entry added.

### 2. File: `docs/OUTBREAK_DETECTION_METHOD.md`
* Section 2.5, alert distance: the "[TODO: add checked citations]" replaced with the checked sources (Crop Protection Network 2018; Salgado, Schoenhals & Paul 2016; Rees & Jackson 2008) and the scaling to barangay size. The median barangay area (12.8 km², 464 barangays) was recomputed from the bundled boundary file.

**Unchanged:** the alert distances themselves (`backend/convex/lib/alertDistance.ts`) and their status as development values awaiting expert approval.

---

## [2026-12-14] - Checklist: item 7 suggested in the manuscript

Docs only. No code, schema, API or model change.

**Why:** Dave asked for the UAT participants to be added to Section 4.4. Table 4.12 now has them as suggestions in the Google Doc.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 7: status line added.

**Unchanged:** no box ticked and progress stays 1 of 20.

---

## [2026-12-14] - Checklist: item 6 note corrected

Docs only. No code, schema, API or model change.

**Why:** Dave asked for the remaining "IT experts" wording and the outdated "which is planned" to be fixed. Both are now suggestions in the manuscript, so the note saying they were not was wrong.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 6: status note corrected.

**Unchanged:** no box ticked and progress stays 1 of 20.

---

## [2026-12-14] - Checklist: items 4, 5, 6, 8 and 9 suggested in the manuscript

Docs only. No code, schema, API or model change.

**Why:** Dave asked for the five wording fixes on the manuscript checklist. They are in the Google Doc as suggestions, so the team can accept or reject them.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Items 4, 5, 6, 8 and 9: status line added; one log line.

**Unchanged:** no box ticked and progress stays 1 of 20 until the suggestions are accepted.

---

## [2026-12-14] - Checklist: D-19 pushed (item 19 done)

Docs only. No code, schema, API or model change.

**Why:** D-19 is on `develop` (`25f2d41`), so item 19 of the manuscript checklist is done.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 19 ticked; progress 1 of 20; one log line.

**Unchanged:** the other 19 items. The adviser's written confirmation of D-19 is still pending.

---

## [2026-12-14] - UAT sample: 5 farmers and 1 IT expert (D-19)

Docs only. No application code, schema, API or model change.

**Why:** Fabio reports that the adviser verbally approved 5 farmers and 1 IT expert (2026-12-13);
written confirmation is pending. Dave approved recording it. The targets changed after the forms for
F01 to F05 and IT01 had been collected.

### 1. File: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`
* D-19 recorded: 5 farmers, reported as a formative usability test with descriptive SUS and Likert
  results, and 1 IT expert, reported as one evaluator's assessment. It replaces the 10-farmer version
  of 2026-12-11, which had not been pushed.

### 2. File: `CornGuard/claude/12_TESTING_AND_ACCEPTANCE_PLAN.md`
* Section 11, Farmer UAT: 5 farmers and 1 IT expert (was about 30 farmers).

**Unchanged:** at least 1 qualified agricultural validator; the UAT instruments. The manuscript is not
changed by this commit.

---

## [2026-12-14] - Checklist: Dave's approval of D-19 (item 19)

Docs only. No code, schema, API or model change.

**Why:** Fabio reports that Dave approved D-19 (UAT sample: 5 farmers, 1 IT expert) verbally. The branch is on Dave's PC, so only he can push it.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 19: "Dave approved" ticked as verbal, reported by Fabio. Notes that the branch `fix/uat-sample-size` is on Dave's PC. Adds a check that D-19 says 5 farmers and 1 IT expert before Dave pushes it.
* Log: one line for item 19.

**Unchanged:** D-19 itself (not on this machine); the progress count (item 19 is not done until it is pushed).

---

## [2026-12-14] - Checklist: hand off the phone test (item 1)

Docs only. No code, schema, API or model change.

**Why:** Fabio has no phone or real corn leaves to finish the phone test; another member has to do it.

### 1. File: `MANUSCRIPT_CHECKLIST.md`
* Item 1: owner set to "open, needs a volunteer".
* Records what was done on 2026-12-14. A screen-photo run does not count.
* Adds steps a member can follow with only their own phone: the v3 APK, the screen recorder for scan times, real leaves only.

**Unchanged:** the other 19 items.

---

## [2026-12-14] - Team checklist for the manuscript

Docs only. No code, schema, API or model change.

**Why:** Fabio wants the remaining manuscript work tracked where every member can pick up and tick
off items.

### 1. File: `MANUSCRIPT_CHECKLIST.md` (new, repository root)
* 20 items:
  * tests still to run: the team's phones, the retest on v0.2.8.8
  * text in the manuscript to correct
  * checks, citations and figures
  * housekeeping
* Each item has steps, an owner and a status.
* It holds no personal data and no link to the manuscript; the repository is public.

**Unchanged:** everything else.

---

## [2026-12-14] - Record the expert review of the outbreak values (D-07, D-16)

Docs only. No code, schema, API or model change.

**Why:** The agricultural technologist returned the signed review of the outbreak values (dated
2026-12-08). Fabio decided to report it as "approved with recommended changes" and to keep the
current values for now.

### 1. File: `docs/OUTBREAK_DETECTION_METHOD.md`
* Status note: records the review.
  * Approved as set: the 7-day window and automatic verification at 80%.
  * Change recommended: baseline, warm-up, Moderate, Severe, weights, alert distance and review periods.
  * The changes are not applied.
* §2.5: the alert-distance "Approved by" blank now records "not approved as fixed biological limits; change recommended".

### 2. File: `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`
* D-07: new "Expert review (2026-12-08)" section.
* D-16: "Approved by" records the expert's result for the distances.

**Unchanged:** every value in `backend/convex/lib/outbreakRules.ts`, `lib/scanReview.ts` and
`lib/alertDistance.ts`. They remain development values.

---

## [2026-12-11] - Farm text names all three ways to record a farm

Android (strings only), docs. No schema, API or model change.

**Why:** Requested by Dave Anthony Panes. The app's tutorial and farm prompts still said a farm is a
dropped pin or must be walked, but the Add Farm screen (`FarmBoundaryFragment`) offers three ways to
record the boundary: Walk with GPS, Enter coordinates and Draw polygon. The manuscript was corrected the
same day.

### 1. File: `CornGuard/android/app/src/main/res/values/strings.xml`
* `scan_need_farm_message`, `result_farm_hint`, `details_boundary_body`, `auth_farm_optional` (unused):
  name the three ways instead of walking only. `scan_need_farm_message` drops "No internet needed"
  (drawing on the map needs the street map to be useful).
* `onboarding_23_body`: "dropping a pin on the map" replaced by the three ways; every recorded farm is
  shown on the Outbreak Map, not only walked ones.
* `onboarding_17_body`: "other farmers' walked farms" is now "other farmers' farms".
* `farm_privacy_note`: removed the sentence about pin-only farms (new farms always have a boundary).

### 2. File: `.claude/PROJECT_CONTEXT.md`
* Farmer role and "Farms and map privacy": farms are boundaries recorded in one of three ways; pin-only
  farms are older data only.

**Unchanged:** the farm screens, the walk-with-GPS instructions, the tutorial pictures, the map privacy
rule and `mapPrivacy.ts` (its comments still say "walked outline").

---

## [2026-12-09] - Release v0.2.8.8 (debug)

Android version bump only. No schema, API or model change.

**Why:** Requested by Cristian: a new APK with Dave's Outbreak map chip fix
(`feature/farm-boundary-v2`, `b0c3cc9`). The APK is kept outside GitHub (no GitHub Release).

### 1. File: `CornGuard/android/app/build.gradle.kts`
* `versionCode` 26 -> 27, `versionName` "0.2.8.7" -> "0.2.8.8".

---

## [2026-12-09] - Release v0.2.8.7 (debug)

Android version bump; backend generated types. No schema, API or model change.

**Why:** Requested by Cristian: a new APK with the work merged since v0.2.8.6 (D-14 open Community
posting, D-15 to D-17 panel revisions, D-18 "take photo anyway").

### 1. File: `CornGuard/android/app/build.gradle.kts`
* `versionCode` 25 -> 26, `versionName` "0.2.8.6" -> "0.2.8.7".

### 2. File: `CornGuard/README.md`
* Latest release link points to `v0.2.8.7-debug`.

### 3. File: `CornGuard/backend/convex/_generated/api.d.ts`
* Regenerated by `npx convex dev`: registers `alertFocus` and `lib/alertDistance` (added in D-15 to
  D-17, missing from the generated types).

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
