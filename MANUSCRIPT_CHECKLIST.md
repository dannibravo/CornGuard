# Manuscript checklist (team)

What the capstone manuscript still needs before it matches the system (v0.2.8.9) and the test results. Started 2026-12-14 by Fabio.

**How to use it**
* Take an item, put your name next to it, tick boxes as you go, and push your update to `develop`. Docs-only changes go straight to `develop`.
* **The repository is public.** Never put any of these here:
  * farmers' names, phone numbers, signatures or consent forms
  * the manuscript's Google Doc link
  * any other personal data
* Use the respondent codes (F01–F05, IT01) only.

**Where things are**
* **Manuscript:** the team's Google Doc "In_Revision CORNGUARD_Real-Time_Corn_Disease_Detection." (link in the team chat). Fabio's changes are made there as **suggestions**: accept or reject them under Tools → Review suggested edits.
* **Filled UAT forms and the tally:** with Fabio, kept outside the repository.
* **Exact figure changes:** `DIAGRAM_CHANGES.md`, with Fabio.

**Who**
* **[Fabio]**, **[Acenas]**: as named.
* **[Team]**: anyone.
* **[Claude]**: can be done with Claude Code.

**Progress:** 14 of 21 items done.

---

## A. Tests not yet done

### 1. Section 4.2.5: testing on the team's phones
Owner: **Ligue** (handed off by Fabio on 2026-12-14). Step-by-step guide: [TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md](TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md), Part 1. To be done at home or school with plucked corn leaves, so it is a phone test, not a field test. Status: **mostly done** (P1, P2, P3 and P9 passed on v0.2.8.9; one farm saved by P5 or P6; P7 and P11 partly; P4, P8 and the Android 8.0 phone still open). P10 moved to item 2.

**Done so far (2026-12-14, Fabio's realme RMX3890, Android 15)**
* v0.2.8.8 (`v3_release.apk`, build 27, shared backend) installed and opened.
* Signed-out ("Not now") scan reached the in-app camera. Its "Looking for a corn leaf…", "Hold still" hint and "Take photo anyway" button all appeared.
* The leaf used was a photo shown on a screen, so the run **does not count** for P2. Nothing else was tested.

**Done so far (2026-12-14, Infinix X6886, Android 15, v0.2.8.8, signed in with a team account)**
* P1: the app opened and signed in.
* P3, partly: over three 90-second runs the app never took a photo of something that is not corn by itself (lens covered; flowers and leaves shown on a screen). The 6 photos of things that were not corn were all taken with "Take photo anyway", and all were marked "not sure it's corn" and not shareable. Real objects were tested later on v0.2.8.9 (below).
* Finding: those 6 photos still showed a disease and a percentage (a flower as "Common Rust 71.4%", another plant's leaf as "Healthy 92.7%"). Fixed in **v0.2.8.9** (D-18 amendment): such a scan now shows no disease result. Re-checked on v0.2.8.9 (below): fixed.
* Finding: one close-up of a corn leaf on a screen was rejected by the corn check (the known gap D-18 is for).

**Done so far (2026-12-14, Infinix X6886, Android 15, v0.2.8.9, same team account, run by Fabio with Claude over adb)**
* v0.2.8.9 (`v4_release.apk`, build 28) installed over v0.2.8.8: the install worked and the phone's scans and sign-in were kept, so the signing key matches.
* P1: the app opened, still signed in.
* D-18 amendment confirmed on the phone: the old "not sure it's corn" scans from the v0.2.8.8 run, including the flower once shown as "Common Rust 71.4%", now show no disease and no percentage on Home ("Last scan"), in History and on the result sheet. The sheet says "The app couldn't confirm this is a corn leaf, so it gives no result", offers "Retake photo" and says "Saved on this phone only · can't be shared".
* P3 with a real object: the camera was held over a real table (tablecloth, a green plastic food cover, a water jug, a stool) for 90 seconds. Nothing was taken by itself; it stayed on "Looking for a corn leaf…" and from 15 seconds showed "Is this a corn leaf? Fill the box with one leaf, or take the photo yourself." with "Take photo anyway". The photo then taken with "Take photo anyway" was saved as "Not sure this is a corn leaf" with no result. Further photos of a wall, the table and a real plant taken by hand gave the same.
* P7, with a limit: in airplane mode (no network at all) the app showed its offline banner, the camera and corn check ran, and the result sheet appeared and stayed open. No corn leaf was at hand, so the photo was of the table and the result was "Not sure this is a corn leaf". It shows the scan path works offline; an offline scan of a real corn leaf (with a disease result) is still to do.
* P11, partly: 10 of the Figure 19 screens are taken on v0.2.8.9 (Home; camera looking and with "Take photo anyway"; Full Details; Map Farms view and a demo farm card; Create post; History, two views; Verified Farmer status and form). Kept with Fabio, outside the repository. Still to take: 2b and 3 (need a real corn leaf; the result sheet taken was of a screen photo, placeholder only), 5a with heat and 5c and 10 (need item 2's confirmed outbreak), 6 (the Feed had no posts), 8 (taken, but it shows the phone's live position on a street map: blur it or retake elsewhere), 11 (optional; needs signing out).
* Seen once: after "Take photo anyway" the result sheet closed about a second after opening while the phone was being held. Not seen again in later scans, most likely a touch. Note it if it happens again.
* Not done: P2, P4, P8 and P9 (need real corn leaves or a farm walk), P5 and P6 (each saves a farm on the shared backend), P10 (needs item 2; now part of item 2).

**Done so far (2026-12-14, Ligue's Galaxy A03, Android 13, v0.2.8.9, team test account, on mobile data)**
Evidence: Ligue's testing report (PDF, 3 pages) and a 5 min 44 s screen recording, both with Fabio, outside the repository. Checked by Fabio with Claude.
* Done **in a corn field in Damilag** on leaves still on the plant. That is stronger evidence than plucked leaves, but 4.2.5 must say "in the field, leaves on the plant", not "plucked leaves at home/school".
* P1: signed in with the team test account.
* P2: every corn leaf was taken by itself ("Corn leaf detected. Hold still…", then "Taking the photo…"). "Take photo anyway" was never needed. The report lists 10 scans; the recording has **13**.
* P9: the report's 10 scans took 1 to 5 s; mean 2.9 s, **median 3 s, longest 5 s**. Timed from the recording, not with adb logcat.
* P5 or P6: one farm saved (Farm 1, 1.97 ha, 4 corners). The recording shows the corners drawn on the map and then the same corners on the typed-corners screen, so it is unclear which method saved it. Ask Ligue.
* P4: the Walk with GPS screen was only opened.
* P7: the offline banner shows once, while the camera is on soil; every corn result came while online. Still to do: a corn leaf scanned in airplane mode.
* P8: one scan (Healthy 62.7%) was shared **online** and shows "Shared". The offline queue (Waiting to share, then Shared) is still to do.
* P11: the recording has result sheets of real corn leaves (screens 2b and 3). The opening frames show personal data (an email address, a chat bubble with names) and the street map shows the phone's live position: do not use those frames.
* Results (no confirmed diagnosis of any leaf, so this is not accuracy): Healthy 6, Common Rust 3, Gray Leaf Spot 1 of the report's 10. Mean confidence 61.48%. 5 of the 10 are under 60% and marked low confidence, including all three Common Rust (42.5–55.3%) and the Gray Leaf Spot (49.0%).
* **Fix in the report before 4.2.5 is written:**
  - [ ] Include the 3 scans left out (Healthy 74.1%, Common Rust 37.3%, Healthy 62.7%, the shared one), or say why only the first 10 are used.
  - [ ] "Ten plucked corn leaf samples": the leaves were on the plants.
  - [ ] Say how the processing time was measured (from what moment to what moment, and with what).
  - [ ] Typos: "Android !3", "1 seconds".
* **Clean-up still due** (guide Step 15): the test account's Farm 1 in Damilag is on the shared backend's map, and so is the scan shared at 11:19 on 14 Dec.

**How to do it with just your phone (no computer needed)**
1. Get **CornGuard 0.2.8.9** (build 28) and install it over the old one. It must be built by whoever built v3 (0.2.8.8): the same signing key installs over it and keeps the phone's scans, and the build has the shared backend's address. If the install fails, the APK was signed with another key.
2. Sign in with a team test account (ask Acenas), or tap **Not now** to scan without an account. Signed out, the scans are not saved: enough for P2, P3, P7 and P9, but not for P4–P6 and P8.
3. Turn on your phone's **screen recorder** before scanning. It gives the scan times for P9 and the screenshots for Figure 19. Send the video to Fabio.
4. Use **real corn leaves** in a field or garden, not photos on a screen.
5. Fill in the table below and push it, or send it to Fabio.

**Phone 1 (tester):** model Infinix X6886, Android 15, mid-range? yes (MediaTek MT6789, 8 GB RAM)
**Phone 2 (Ligue):** Samsung Galaxy A03, Android 13, 4 GB RAM (entry-level)
**Still wanted:** a phone on **Android 8.0**, the app's minimum. Model ______

| # | Test | Who | Phone 1 | Phone 2 | Notes |
|---|---|---|---|---|---|
| P1 | App opens, sign in with a test account | tester taps | ☑ | ☑ | v0.2.8.8 and v0.2.8.9 |
| P2 | In-app camera on 5 real corn leaves: box shown, "Corn leaf detected", photo taken by itself | tester | ☐ | ☑ | Phone 2: accepted 13/13 (report lists 10); "Take photo anyway" needed 0; in the field, leaves on the plant |
| P3 | Camera pointed at something that is not corn: nothing is taken | tester | ☑ | ☐ | real table, 90 s, v0.2.8.9; forced photo gives no result |
| P4 | Record a farm by **walking it with GPS** | tester walks | ☐ | ☐ | Phone 2: screen only opened |
| P5 | Record a farm by **entering corners** | tester | ☐ | ☑ one of P5/P6 | Phone 2: Farm 1, 1.97 ha saved; which method is unclear, ask Ligue |
| P6 | Record a farm by **drawing it on the map** | tester | ☐ | ☑ one of P5/P6 | see P5 |
| P7 | Airplane mode: scan a leaf, the result appears | tester + adb | ☑ partly | ☐ | works offline, but scanned a table ("not sure"); redo with a corn leaf |
| P8 | Airplane mode: share the scan, internet back on: the share is sent | tester + adb | ☐ | ☐ | Phone 2: one scan shared online only |
| P9 | Scan time over 10 scans (median, longest) | adb logcat | ☐ | ☑ | Phone 2: median 3 s, longest 5 s (mean 2.9 s), timed from the recording |
| P11 | Screenshots for Figure 19 | adb screencap | ☑ partly | ☑ partly | 10 screens taken on v0.2.8.9; Phone 2's recording adds 2b and 3 |

P10 (a push notification arrives) moved to item 2: it needs the confirmed outbreak of item 2.

- [ ] [Claude] Write Section 4.2.5 in the Doc (as a suggestion).
- [ ] [Team] Accept it.

### 2. Section 4.3.3: re-test the outbreak rule and alerts on v0.2.8.9
Owner: **Acenas** (has admin access). Step-by-step guide: [TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md](TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md), Part 2. Status: **not started**
- [ ] [Acenas] Set up test accounts:
  - farms **inside** and **outside** 2 km of the test reports (Northern Leaf Blight or Gray Leaf Spot)
  - one Common Rust case at 5 km
  - one account with **no farm** (should fall back to its barangay and the bordering ones)
- [ ] [Acenas] Run the scenario tests (Table 4.10). The smoke-test and alert scripts are on the "do not run" list for the shared backend (`CornGuard/backend/CONVEX_SETUP_TEAMMATE.md`), so only the deployment owner runs them.
- [ ] [Team] Confirm the outbreak on the admin website.
- [ ] [Team] Record: who got the alert, the time from confirmation to the phone, and whether it was sent only once.
- [ ] [Team] Record: whether tapping the alert opened the reports on the map with the latest photo.
- [ ] [Acenas] **P10** (moved from item 1): a push notification arrives on a phone as a system notification, not only inside the app. Write the phone's model and Android version. If Ligue's phone is one of the 3 phones, use it.
- [ ] Record the app version ______ and backend commit ______.
- [ ] [Claude] Write Section 4.3.3 in the Doc.

### 3. Abstract "key results" and the 5.1 alerting conclusion
Status: **next, after the testing (items 1 and 2) is finished** (Fabio, 2026-12-14). Check the current wording in the Doc first: the plan below was made from the 11 December PDF.

**A. Abstract: add the key results** (2–4 sentences before "CORNGUARD aims to…"; keep it to one page)
- [ ] Replace "An automatic notification mechanism informs farmers in affected and neighboring barangays…": a rise starts an admin review and only a confirmed outbreak is announced, to farms within 2 km of the reports (Northern Leaf Blight, Gray Leaf Spot) or 5 km (Common Rust); farmers with no recorded farm fall back to their own and bordering barangays (D-16). Does not need new tests.
- [ ] Model result: 95.9% test accuracy, and on field photos the result depends on framing (Chapter IV). Does not need new tests.
- [ ] User evaluation: 5 farmers and 1 IT expert, SUS and feedback (Section 4.4). Does not need new tests.
- [ ] Phone result: works offline, median scan time, the corn check on real objects and real leaves. **Needs item 1** (P2 counts, P9 times).
- [ ] Alert result: confirmed outbreak, who received it, how fast, sent once. **Needs item 2.**

**B. Section 5.1, "Alerting (RQ4)"** (it still reports the v0.2.6.4 automatic alerts to affected and bordering barangays). Rewrite from item 2's results on v0.2.8.9. **Needs item 2.**
- [ ] Alerts go out only after an admin confirms the outbreak.
- [ ] Who got it: farms inside the distance yes, outside no; the 5 km Common Rust case; the account with no farm fell back to its barangays.
- [ ] Time from confirmation to the phone, and sent only once.
- [ ] Tapping the alert opened the map at the reports with the latest photo.
- [ ] One honest limit (for example how many phones were tested).
- [ ] Same section: the RQ2 paragraph still says privacy "needs a decision" (D-17 decided it), and the "Overall" paragraph must agree with item 2.

**How**
1. [Claude] Draft the parts marked "does not need new tests" (needs the Doc link or the current text).
2. [Claude] Add the item 1 and item 2 results once those are done.
3. Put the text in the Doc as suggestions; [Team] accept them; tick this item.

---

## B. Wrong or old text in the Doc

### 4. FR-01 still says "mobile number"
Status: **accepted in the Doc (2026-12-14)**
- [x] Remove it. The app no longer collects a mobile number.
- [x] Add: reset a forgotten password with an emailed code.

### 5. Section 3.4.4 says Room "holds two tables"
Status: **accepted in the Doc (2026-12-14)**
- [x] Change to **three**: diagnosis_records, disease_references, farms.

### 6. Section 3.5.3 plans 10 farmers and "a minimum of three (3) IT evaluators"
Status: **done**. Text accepted in the Doc (2026-12-14), also in the abstract and the introduction to the testing phase.
- [x] Change to **5 farmers** and **1 IT evaluator**. The adviser approved this verbally (reported by Fabio, 2026-12-13).
- [x] Rewrite the "With 10 farmers…" sentence.
- [x] [Fabio] Get the adviser's approval **in writing**. Marked done by Cristian, 2026-12-14. Date of the written approval: ______

### 7. The 4.4 introduction and 4.4.1 describe only the earlier interviews
Status: **accepted in the Doc (2026-12-14)**. Two [CHECK] markers remain: IT01's location in Table 4.12, and whether any interview farmer (F1–F4) is also one of F01–F05.
- [x] Add F01–F05 and IT01 to the text and to Table 4.12.

### 8. Section 4.5.4 says "limited to 10 farmers"
Status: **accepted in the Doc (2026-12-14)**
- [x] Change to 5 farmers in 2 barangays and 1 IT evaluator.

### 9. Section 5.1 says "with the current 60% cut-off"
Status: **accepted in the Doc (2026-12-14)**
- [x] Change to "the 60% cut-off used at the time (now 80%)".

### 10. Older Chapter IV tests still describe a gallery and barangay-based alerts (4.1.2, the FR-03 row of 4.2.2, 4.2.3, 4.3.1, 4.3.2)
Status: **done**. Decision: **keep them as historical results** (Cristian, 2026-12-14).
- [x] [Team] Decide: keep them as historical results (recommended) or re-test. **Keep.**
- [x] Make sure each table caption says "tested on version 0.2.6.x". Accepted 2026-12-14: Tables 4.2–4.5 (0.2.6.1) and 4.7–4.11 (0.2.6.4). These match the decision to keep.

### 11. Table 4.15 (summary)
- [x] Accept Fabio's suggestion that lists 4 rows.
- [x] Copy the rows into the table: field test, expert review, SUS, IT expert. Accepted 2026-12-14; the note below the table now asks only for the 4.2.5 and 4.3.3 rows.
- [ ] Add the 4.2.5 and 4.3.3 rows after items 1 and 2.

---

## C. Things to check or confirm

### 12. Review the suggestions in the Doc
Status: **done** (Fabio, 2026-12-14)

These are Fabio's 10 suggestions of 2026-12-14 in 4.1.6, 4.3.4, 4.4.4, 4.4.5, Table 4.15 and 5.1.
- [x] Accept or reject each one. All accepted by 2026-12-14.
- [x] Resolve the [CHECK] markers (none is left in the Doc):
  - [x] app version used in the field test and the UAT, **from the APK file times** (Fabio's APK folder, 2026-12-14; replaces the earlier "local 0.2.8.8 build" answer, which those times rule out):
    - 9 December farmers (F01, F02): **0.2.8.6**, the newest APK then (file dated 7 December 23:13). 0.2.8.7 is dated 9 December 14:48 and 0.2.8.8 22:29, both after these sessions. F03 was on 10 December (item 13).
    - 9 December field test (Form E): **0.2.8.7**. Leaf L010 was taken with "Take photo anyway", which 0.2.8.6 does not have, so the test must have run after 14:48. Confirmed: the field test was in the afternoon (Fabio, 2026-12-14).
    - 10 December (F03, F04, F05, IT01): **0.2.8.8**. It differs from 0.2.8.7 only in the map-chip layout (`b0c3cc9`) and the version number.
    - In the Doc: the 4.4 introduction (F01, F02 on 9 December with 0.2.8.6; F03, F04, F05, IT01 on 10 December with 0.2.8.8) and the field test paragraph in 4.1 (0.2.8.7). Not 0.2.8.9, which was created on 14 December.
  - [x] how the farmers were selected: convenience sampling (Cristian, 2026-12-14). In 4.4.4.
  - [x] the version IT01 tested: **0.2.8.8**; "CornGuard Ver 3.0" on the form is `v3_release.apk` (Fabio, 2026-12-14). In the Doc: 4.4.5.
  - [x] IT01's location in Table 4.12: **Manolo Fortich** (Fabio, 2026-12-14). In the Doc.
  - [x] whether any interview farmer (F1–F4) is also one of F01–F05: **no** (Fabio, 2026-12-14). In the 4.4 introduction.

### 13. Confirm the dates on the UAT forms with the observer
Status: **done** (Fabio, 2026-12-14); the paper corrections are initialled. A wrong date on a form is corrected only by the person who signed it, initialled. Never change a filled form, or its scan, to make it agree.
- [x] Form A's "target: 10 farmers": not a date conflict; the target was 10 before the sessions. Five took part and the adviser approved 5 afterwards (item 6).
- [x] F01 and F02: **9 December, version 0.2.8.6** (the newest APK then; neither needed "Take photo anyway").
- [x] F03: **10 December, version 0.2.8.8**; consent and session on the same day (confirmed again by Fabio, 2026-12-14). The consent date (10 December) is right; the "9 December" on F03's Forms A, B and C is the slip (Form A also says 1 PM). This also fits F03's "Take photo anyway" (4.4.4), which 0.2.8.6 does not have.
- [x] Expert (Form E): signed on the session day, 9 December; the "8 December" signature date is a typo. The field test used 0.2.8.7 (item 12).
- [x] The forms were filled in during the sessions, on the day.
- [x] In the Doc: the 4.4 introduction says F01 and F02 on 9 December with 0.2.8.6, and F03, F04, F05 and IT01 on 10 December with 0.2.8.8. No [CHECK] marker is left in the Doc.
- [x] [Team] F03's Forms A, B and C: the date corrected to 10 December and initialled by the observer (reported by Fabio, 2026-12-14).
- [x] [Team] Form E: the signature date corrected to 9 December and initialled by the expert (reported by Fabio, 2026-12-14).

### 14. Check the English summaries of the farmers' Bisaya answers (Section 4.4.4)
Status: **done** (2026-12-14)
- [x] Checked by **Dave** (2026-12-14), against Form C questions 1–3 for F01–F05: the summaries are faithful; no change.
- [x] 4.4.4 now says the answers were "in Bisaya" (was "in Cebuano"), as the farmers themselves call it (Fabio, 2026-12-14).
- [x] Two points not in the 4.4.4 summary sentence (F03: disease information hard to understand; F04: clearer notices) left out on purpose: the sentence is a summary, not a full list (Fabio, 2026-12-14).
- Still says "Cebuano": 4.4.1, about the earlier interviews (F1–F4). Change it too if the team wants one term throughout.

### 15. App size, NFR-05
The release build is 50,203,028 bytes = 50.2 MB, over the 50 MB limit by the paper's own counting.
- [x] Decide: shrink the app / change the limit / report "not met". Decision: **change the limit to 100 MB** (team, 2026-12-14; decision gate D-21). In the Doc: NFR-05 in 3.3.2 and Table 4.9.
- [x] Adviser approval of the new limit (it changes an approved requirement): **approved verbally, 2026-12-14**; the adviser said no written approval is needed (reported by Fabio). Recorded in D-21.

---

## D. Citations

### 16. Add sources to References, or keep [CITATION NEEDED]
Status: **accepted in the Doc (2026-12-14)**. Every source was checked against the paper or page itself.
- [x] Interpreting the SUS score (mean 79.5): Bangor, Kortum & Miller (2009), Table 3 ("good" 71.4, "excellent" 85.5). Replaces the [CITATION NEEDED] in 4.4.4.
- [x] Why 5 farmers are enough: Virzi (1992); Nielsen & Landauer (1993); Faulkner (2003) as the counterpoint. Added to 3.5.3.
- [x] The alert distances (2 km / 5 km): Crop Protection Network (2018a–c); Rees & Jackson (2008); Salgado, Schoenhals & Paul (2016), with the scaling to barangay size (median 12.8 km², about 4 km across). No source gives a distance in kilometres; 3.4.5 now says so. Same reasoning in `docs/OUTBREAK_DETECTION_METHOD.md`.
- [x] The 80% cut-off: Singh et al. (2026), maize field app (0.6 for leaf blight lesions, 0.8 for fall armyworm vs Common Rust), added to References; Khan et al. (2023), maize (0.3), already there. Hasani et al. (2026) left out: not a corn study.

---

## E. Figures

### 17. Redraw the figures (exact changes in `DIAGRAM_CHANGES.md`, ask Fabio)
Status: **open** (figures checked against the text in the Doc's PDF export, 2026-12-14)
- [ ] Fig 6 Architecture (3.4.1): a new figure is in the Doc (Fabio, 2026-12-14) and its team note is removed. Left: the figure runs off the bottom of page 62, so its lower half (database, alert sender, Firebase) is cut off; and the text says "organized in four tiers", which this figure does not show.
- [ ] Fig 9 Use case (3.4.3): missing "Apply as Verified Farmer" (Farmer), and "Review verification applications" and "Review farm overlaps" (Administrator), which the text describes.
- [ ] Fig 14 Screens (3.5.5): still the old screens ("Pick from Gallery", a map without Heat | Farms). Replace with the v0.2.8.9 screenshots (item 1, P11). The Feed screenshot shows a user's name; use a demo account.
- [ ] Fig 15 Gantt (3.6): still says "PlantVillage + local images" and "Firebase, forum, notifications", and puts user acceptance testing in January 2027. The text says public datasets only and Convex; the UAT was on 9 and 10 December 2026.
- [ ] Figs 7, 8 and 10 match their team notes: delete those three notes. Delete the notes of Figs 9, 14 and 15 once the figures are fixed.
- [x] Fig 10 ERD (was Fig 15): updated with diseaseReferences and verificationEvents, matching the 3.4.4 text (Cristian, 2026-12-14). Paste the new export into the manuscript if not done yet.

Done (Cristian, 2026-12-14):
- [x] Fig 7 Level 0 DFD
- [x] Fig 8 Level 1 DFD
- [x] Fig 9 Use case (was Fig 14)
- [x] Fig 11 MobileNetV2-based model (was Fig 16)
- [x] Fig 12 CNN architecture (was Fig 17)
- [x] Fig 13 Flowchart (was Fig 18)
- [x] Fig 14 Screens (was Fig 19)
- [x] Fig 15 Gantt (was Fig 20): not redrawn; the team keeps it as it is
- [x] Fig 16 Corn probability of the field photographs (was Fig 21)

Removed (decision gate D-20, adviser approved, 2026-12-14): the Level 2 DFDs (old Figs 9–12), the swimlane (old Fig 13) and the optional Level 2 DFD for 5.0. The Doc is renumbered (Figures 1–19, no gaps); `DIAGRAM_CHANGES.md` and the List of Figures still use the old numbers.

---

## F. Housekeeping

### 18. Delete the UAT test accounts by 18 Dec 2026, as the consent form promises
Status: **tentative, to be deleted later** (Fabio, 2026-12-14). The accounts are kept for now. The new date is still open; the consent form promises 18 Dec 2026.
- [ ] New deletion date agreed: ______
- [ ] Deleted on ______ by ______

### 19. Push D-19 (UAT sample: 5 farmers, 1 IT expert)
Done: on `develop` as `25f2d41` (2026-12-14). The adviser's written confirmation is still pending.
- [x] Dave approved (verbal, reported by Fabio, 2026-12-14)
- [x] [Dave] D-19 on the branch says **5 farmers and 1 IT expert**, not 10 farmers. Check before pushing.
- [x] [Dave] Pushed

### 20. Rebuild the Table of Contents, last
- [ ] Done
- [ ] At the same time, add a **List of Figures** and a **List of Tables** after the Table of Contents, if the USTP format requires them. The Doc has neither (checked 2026-12-14). Google Docs cannot build them automatically, so type them with page numbers once all other edits are finished. Use the current numbers (Figures 1–19), not the old ones in `DIAGRAM_CHANGES.md`.

---

## G. Gaps found on 2026-12-14 (not in items 1–20)

### 21. Manuscript gaps found while checking defense readiness
Status: **done** (Fabio, 2026-12-14). All in the Doc, read back after the edit.
- [x] 3.5.3 promised that results would be "interpreted against a descriptive scale", but no scale is defined. **Removed the promise** (Fabio's decision). Harmless: SUS is interpreted with Bangor et al. (2009), the IT ratings with Form D's own labels, and the farmers' Likert means are reported as numbers.
- [x] 4.5.4 "Small usability sample": **one sentence added** that F01 and F02 used 0.2.8.6, which lacked open posting, the farm-colored map, alerts by distance, the reporter's name on shared reports and "Take photo anyway", so their ratings of these features (e.g. C12) rest on a version without them; the disease model was the same.
- [x] 4.4.1: **one sentence added**: "The test was planned for ten farmers; five took part, and the research adviser approved this sample size." Explains Form A's "target: 10 farmers".
- [x] List of Figures / List of Tables: the Doc has none, so there is nothing to renumber; adding them is now part of item 20.

---

## Log
* 2026-12-14 (Fabio): checklist created.
  * UAT tallied.
  * 10 suggestions added to the Doc.
  * Expert review recorded on `develop` (`a255a30`).
  * Phone 1 connected for item 1.
  * Item 1 handed off: no phone or real leaves on hand. A first run on a screen photo does not count.
  * Item 19: Dave approved D-19 verbally. The branch is on his PC, so he pushes it after changing it to 5 farmers and 1 IT expert.
  * Item 19: pushed to `develop` (`25f2d41`).
* 2026-12-14 (Dave): items 4, 5, 6, 8 and 9 added to the Doc as suggestions. Tick them once accepted.
* 2026-12-14 (Cristian): items 4–9 and 11 accepted in the Doc; items 4, 5, 7, 8 and 9 ticked. Item 6 waits for the written approval, item 10 for the team's decision, item 11 for the 4.2.5 and 4.3.3 rows.
  * Item 16: the citations above added to the Doc as suggestions. Singh et al. (2026) and Khan et al. (2023), both maize studies, now support the 80% cut-off note; Hasani et al. (2026) was not used because it is not a corn study.
* 2026-12-14 (Fabio): item 18 marked tentative; the UAT accounts are to be deleted later.
* 2026-12-14 (Cristian): item 16 accepted in the Doc and ticked.
* 2026-12-14 (Fabio): item 1 on the Infinix X6886 (P1 passed, P3 partly). The app moves to **v0.2.8.9**: a "Take photo anyway" photo the corn check rejects now shows no disease result (D-18 amendment). The tests in the table are to be done on v0.2.8.9.
* 2026-12-14 (Cristian): item 10 waits for the new version to be rebuilt before the keep-or-re-test decision.
* 2026-12-14 (Cristian): Part C and figures.
  * Item 12: all suggestions accepted; farmer selection answered (convenience sampling). The version [CHECK]s stay open: 0.2.8.9 did not exist yet at the UAT.
  * Item 15: limit changed to 100 MB (D-21), suggested in the Doc; adviser approval pending.
  * Item 17: Level 2 DFDs and swimlane removed with the adviser's approval (D-20). Figures renumbered 1–19 in the Doc as suggestions.
  * Items 13 and 14 need Fabio's forms and the Bisaya originals.
* 2026-12-14 (Cristian): the Part C and figure suggestions are now final in the Doc (written in directly at Cristian's request); caption formatting checked.
* 2026-12-14 (Cristian): item 17. Figures 7–10, 13 and 14 redrawn and pasted into the Doc (source: the team's draw.io file "Diagrams" on Drive for 7, 8, 10 and 13). Gantt kept as it is. Architecture (Fig 6) on hold, so item 17 stays open.
* 2026-12-14 (Cristian): item 17 corrected: Fig 10 ERD is being updated (pending, with Fig 6 on hold); Figs 7, 8, 9, 11, 12, 13, 14 and 16 done.
* 2026-12-14 (Cristian): item 6 marked done (adviser's written approval); item 10 decided: keep the older Chapter IV tests as historical results. Progress 9 of 20.
* 2026-12-14 (Cristian): item 17, Fig 10 ERD updated (diseaseReferences and verificationEvents added). Only Fig 6 (on hold) is left.
* 2026-12-14 (Fabio): item 12 done. UAT and IT01 used 0.2.8.8 (on 9 December a local build made before the GitHub release); IT01 in Manolo Fortich; no farmer was in both the interviews and the UAT. All four [CHECK] markers replaced in the Doc (field test version, 4.4 introduction, Table 4.12, 4.4.5), and a version sentence added to the 4.4 introduction. No [CHECK] marker is left in the Doc. Progress 10 of 20.
* 2026-12-14 (Fabio): item 12 reopened. The APK file times show 0.2.8.8 did not exist during the 9 December sessions: the 9 December farmers used 0.2.8.6, the field test 0.2.8.7 (needs "Take photo anyway"), 10 December 0.2.8.8. The Doc corrected to match. Open: the observer confirms the field test's time. Progress 9 of 20.
* 2026-12-14 (Fabio): item 13 answered. F01, F02 on 9 December with 0.2.8.6; F03 on 10 December with 0.2.8.8 (Form A's "9 December" is the slip); Form E's "8 December" signature is a typo for 9 December; forms filled in on the day. The Doc's 4.4 introduction updated; no [CHECK] left. Left: the two initialled corrections on paper, and item 12's field test time.
* 2026-12-14 (Fabio): item 12 done: the expert's field test was in the afternoon of 9 December (0.2.8.7). Item 13: F03 confirmed on 10 December; the slip is the "9 December" on F03's Forms A, B and C, to be corrected and initialled by the observer. The Doc needs no change. Progress 10 of 20.
* 2026-12-14 (Fabio): item 13 done: F03's Forms A, B and C (observer) and Form E's signature date (expert) corrected and initialled on paper. Item 14 done: Dave checked the Bisaya summaries; 4.4.4 now says "in Bisaya". Item 15 done: the adviser approved the 100 MB limit verbally (D-21). Progress 13 of 20.
* 2026-12-14 (Fabio): new item 21 (gaps found while checking defense readiness), done in the Doc: the descriptive-scale promise removed from 3.5.3; a two-version sentence added to 4.5.4; "planned ten, five took part" added to 4.4.1. Adding a List of Figures and List of Tables moved into item 20. Progress 14 of 21.
* 2026-12-14 (Fabio): item 17, Fig 6 placed in the Doc and its team note removed. Item 17 stays open only for the six "[Note for the team…]" paragraphs of Figures 7–10, 14 and 15 (check each figure, then delete the note; look closely at the Gantt, Figure 15). Progress 14 of 21.
* 2026-12-14 (Fabio): item 17 corrected after checking every figure in the Doc's PDF export: Figs 7, 8 and 10 match the text; Figs 6, 9, 14 and 15 still need work (see item 17).
* 2026-12-14 (Fabio): items 1 and 2 have owners (Ligue for item 1, Acenas for item 2) and a step-by-step guide, `TESTING_INSTRUCTIONS_ITEMS_1_AND_2.md`. Item 1 will use plucked corn leaves at home or school. No test result changed; progress stays 14 of 21.
* 2026-12-14 (Fabio): item 1 on Ligue's Galaxy A03 (Android 13, v0.2.8.9), from Ligue's report and screen recording: P1, P2 and P9 passed, one farm saved (P5 or P6), P7 and P8 still open, P11 has screens 2b and 3. The report needs fixes before 4.2.5 (listed under item 1). **P10 moved to item 2**, where the confirmed outbreak sends the push.
