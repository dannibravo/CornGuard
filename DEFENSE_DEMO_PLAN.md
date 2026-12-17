# Defense demo plan

| | |
|---|---|
| Date written | 2026-12-15 |
| Status | **Proposed.** Not rehearsed yet. |
| App and backend | v0.2.8.9 (`v4_release.apk`), shared dev backend |
| Length | About 12 minutes, plus a 2-minute optional ending |
| Still to fill in | Defense date, venue and barangay, time allowed, who does each role |

## The story

A farmer near the venue registers, is verified, and records a farm. They scan a healthy leaf, then a diseased one, and
share the diseased one. It is the third farm in the barangay with that disease this week, so the system flags a
potential outbreak. The admin reviews the evidence and confirms it. A neighbouring farmer's phone gets the alert.

**One leaf cannot raise an outbreak by itself.** The rule needs all of these, so we prepare them beforehand:

| The rule needs | Who provides it |
|---|---|
| 4 weeks or more of history and at least 10 past scans in the barangay | Script, before the demo |
| 3 farms with the same disease in 7 days, from at least 3 farmers | 2 by script, **the 3rd is the live scan** |
| An evidence score of at least 2 | The 2 scripted reports give 2.0; the live scan adds 0.3 to 1.0 |

The live scan therefore completes the count even when its confidence is low.

## Decide first

1. **Is the venue inside Bukidnon?** This decides how the farm is recorded.

   | Venue | How to record the farm | Barangay used for the demo |
   |---|---|---|
   | Inside Bukidnon | Any method. **Draw polygon** is easiest and works indoors. | The venue's own barangay |
   | Outside Bukidnon | **Walk with GPS only.** After **Stop**, tap **Pick from the Bukidnon list** and choose the demo barangay. | Any Bukidnon barangay with no real users nearby |

   Outside Bukidnon, do not use Draw polygon or Enter coordinates. They save the venue's real barangay and do not let
   you change it. That barangay has no history, so no outbreak can be raised. Tell the panel that the farm is at the
   venue but counts in a Bukidnon barangay for the demo.

2. **Who does what?** Five roles; one person can hold two.

   | Role | Device | Account |
   |---|---|---|
   | Presenter | none | none |
   | Farmer | Phone A, mirrored to the projector | A new account made with a teammate's email |
   | Neighbour | Phone B, on the table facing the panel | `demo2@cornguard.app`, farm 0.8 km from the barangay centre |
   | Admin | Laptop, on the projector | Admin account |
   | Operator | Second laptop, not projected | Must be logged in to the team's Convex account |

## Prepare

In the commands, replace `BARANGAY` and `TOWN` with the demo barangay, spelled as in the app's list. Run them from
`CornGuard/backend`, one at a time. `CONVEX_URL` in `.env.local` must end in `.convex.cloud`; `127.0.0.1` is a local
copy that the phones cannot see.

### One week before

- [ ] Choose the barangay. On the admin site, check **Users** and **Outbreak Map** for real farmers in it, in the
      bordering barangays, or within 5 km. **A confirmed outbreak is sent to real users too.** If there are any, choose
      another barangay.
- [ ] Find the leaves: 3 healthy and at least 5 diseased, from more than one plant. Scan them all with the app and keep
      the ones that read correctly. In the 14 December field test, the rust and gray leaf spot scans scored only 37–55%.
- [ ] Ask someone who can identify corn diseases to confirm the diseased leaves.
- [ ] Install v0.2.8.9 on phones A and B, plus one spare.
- [ ] In the actual room, test that phone A gets a location, that the Wi-Fi or hotspot works, and that the projector
      shows both the phone and the admin site.
- [ ] Do one full rehearsal, record it as the backup video, then do the [reset](#reset-after-every-rehearsal).

### The day before: create the farmer

1. **Operator:** create the neighbours and their farms. Do this before step 4, so that an overlap is caught early.

   ```
   node scripts/alert-scenarios.mjs farms "BARANGAY" "TOWN"
   ```

2. **Phone A:** open the app and choose **New here? Create an account**. Enter the code sent by email, then the farmer's
   details. The home barangay must be in Bukidnon.
3. **Phone A:** add the ID and farming document photos. Use cards clearly marked "SAMPLE, FOR DEMO", never a real
   person's ID. Submit, but **leave the application pending**: the admin approves it live.
4. **Phone A:** go to **My Farms** and record a farm around the venue, using the method from the table above.
   - The scan must happen within 100 m of this farm.
   - It must not overlap another farm. An overlapping farm waits for review, and its scans do not count.
   - Film this step, so it can be shown in 20 seconds during the demo.
5. Pick the leaves and keep them flat, cool and **dry**. Water drops on a healthy leaf have been misread as rust.

### The morning of the defense

1. Tell the team: no deploys, no use of the demo accounts, and ignore outbreak emails for the demo barangay.
2. Give the barangay its history:

   ```
   node scripts/alert-scenarios.mjs history "BARANGAY" "TOWN" 6 3
   ```

3. So that the admin sees real leaves, put three of our own photos in `CornGuard/backend/`, named
   `demo-northern_leaf_blight.jpg`, `demo-common_rust.jpg` and `demo-gray_leaf_spot.jpg`. In
   `scripts/alert-scenarios.mjs`, change `body: TINY_JPEG` to ``body: readFileSync(`demo-${disease}.jpg`)``. Do not
   commit this.
4. Share two reports for **each** disease. Whichever disease the live leaf reads as, it will be the third farm.

   ```
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" common_rust
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" common_rust
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" gray_leaf_spot
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" gray_leaf_spot
   ```

5. Check that everything is ready:

   ```
   node scripts/alert-scenarios.mjs status "BARANGAY" "TOWN"
   ```

   **You should see,** for each disease: MILD, "farms this week 2", "moderate at 3, severe at 5", and no "UNDER REVIEW".
   If it says UNDETERMINED, step 2 did not work.
6. **Phone B:** sign in as `demo2@cornguard.app` (password `demo1234`), allow notifications, turn the volume up, and
   press Home. On the admin site, **Users** must show **Yes** under **App push** for this account.
7. **Phone A:** signed in, location on, charged, Do Not Disturb on until the alert step. Scan one leaf in the room to
   check the location and the light. Do not share it.
8. **Admin laptop:** open the farmer's verification, **Review**, **Outbreaks** and **Outbreak Map** in separate tabs.

## The demo

| Time | Who | What happens | What to say |
|---|---|---|---|
| 0:00 | Presenter | Introduce the two phones and the admin site | "This farmer, this farm and this scan are live. The neighbouring farms and the past weeks of data are simulated, because an outbreak needs several farms and a history." |
| 0:45 | Farmer | Show the account (pending), then **My Farms** and the farm near the venue. Play the 20-second clip of recording it. | "The farmer records their farm once. Reports are tied to it." |
| 1:45 | Admin | Open the application, tick the checks, click **Approve as Verified Farmer** | "Only verified farmers' reports count toward an outbreak." |
| 2:45 | Farmer | Open **Map**: the barangay is at its usual level | "Two farms have reported. That is not enough to flag." |
| 3:15 | Farmer | **Scan** the healthy leaf. The photo is taken by itself. Do not share it. | "Detection runs on the phone. This result stays on the phone unless the farmer shares it." |
| 4:15 | Farmer | **Scan** the diseased leaf. Show the result, the confidence and the treatment guide. | "The app identifies the disease. The guidance comes from reviewed references, not from the model." |
| 5:30 | Farmer | Tap **Share to Community** | "The farmer is told what will be visible before sharing." |
| 6:15 | Admin | If the confidence was below 80%: **Review**, compare the photo, click **Verify**. If it was 80% or higher, it was verified automatically: show it in the list. | "Below 80%, a person checks the photo before it counts." |
| 7:15 | Admin | **Outbreaks**: a new **Pending validation** row. Click **Review**. Show why it was flagged, the map, the history and the photos. | "Three farms against a usual level of zero. No farmer has been alerted yet." |
| 8:45 | Admin | Click **Confirm outbreak**, then **Confirm and notify farmers** | "The system flags. A person decides." |
| 9:15 | Neighbour | Phone B receives the alert. Hold it up, tap it, and show the map, the reports and the photo. | "It says how far the reports are from this farmer's own farm." |
| 10:15 | Farmer | Show the map again: the barangay now has the confirmed level | "Every farmer in the app now sees the same level." |
| 10:45 | Presenter | Close, take questions | |

On phone B the alert plays a sound and appears in the notification shade, but does not pop up over the screen. In the
14 December test it arrived about 2 seconds after the click. Use the map's **Heat** view: in **Farms** view a switch
covers the top line of the alert card.

### Optional ending: from Moderate to Severe (2 minutes)

The live scan raises a **Moderate** level, and its alert says "cases rising". To show the red **Severe** level, whose
alert says "Confirmed outbreak" and pops up on the screen, the operator adds two more farms. Use the disease the live
leaf showed:

```
node scripts/alert-scenarios.mjs scan 4 "BARANGAY" "TOWN" common_rust
node scripts/alert-scenarios.mjs scan 6 "BARANGAY" "TOWN" common_rust
```

A second review appears as SEVERE. The admin confirms it the same way. Tell the panel these two reports are simulated.

## If something goes wrong

| Problem | What to do |
|---|---|
| The camera keeps "Looking for a corn leaf…" | Fill the box with one leaf on a plain background, in better light. Avoid **Take photo anyway**: if the app is still not sure it is corn, the scan cannot be shared. |
| The diseased leaf reads as Healthy | Say so plainly, then use the next tested leaf. Accuracy is a fair question; do not hide the miss. |
| It reads as a different disease than expected | Continue only if the photo supports the result. Otherwise the admin rejects it, which shows why the review exists, and the farmer scans another leaf. |
| No location in the room | Move beside a window and retry. A scan needs a location from the last 2 minutes. |
| "Taken more than 100 m from your farms" | That scan cannot be used. Move closer to the farm, or record a second farm around the room, then scan again. |
| No internet | Scan anyway, since detection works offline, then switch to the hotspot and share. |
| The scan is verified but no review appears | Check that the farmer was approved and the farm is not waiting for review. Then run `status`. |
| Phone B gets no alert | Show the alert under the **bell** in the app, and the **Push delivery log** on the admin site. |
| Nothing works | Play the rehearsal video and say that it is a recording. |

## Reset after every rehearsal

**A confirmed or rejected outbreak blocks the same one for 14 days.** Without this reset, the live scan on defense day
will not raise a review. The same steps are the clean-up after the defense.

1. Remove the outbreaks. Each id is the last part of the review page's address:

   ```
   npx convex run outbreakAlerts:deleteOutbreaks "{outbreakIds:['ID1','ID2']}"
   ```

2. Remove the farmer's shared scans. Find each id in the Convex dashboard, table `diagnosisRecords`:

   ```
   npx convex run devAccounts:deleteRecord "{recordId:'ID'}"
   ```

3. In the same table, filter by the demo barangay and delete the rows whose `localId` starts with `scenario-`.
4. Remove the history, then recalculate:

   ```
   node scripts/alert-scenarios.mjs history "BARANGAY" "TOWN" 0 0
   npx convex run barangayStats:recomputeAll
   ```

5. Run `status`. It should say "(no reports)" or "farms this week 0", with no "UNDER REVIEW".
6. To show the approval live again, rehearse with a different farmer account than the one for the defense.
7. After the defense only: delete the farmer's farm in **My Farms**, undo the script change
   (`git checkout -- scripts/alert-scenarios.mjs`), and delete the three photos.

Never use `resetMapData` or `purgeTestData`. They delete much more than the demo's data.

## Questions the panel may ask

- **"Did you declare an outbreak?"** No. Say "confirmed a potential outbreak". Official declaration belongs to the
  government's plant health authority. Referral to the Municipal Agriculture Office is proposed, not built
  ([OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md](OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md)).
- **"Are the thresholds approved?"** Not all of them. The expert review approved the 7-day window and the 80%
  auto-verify level as set, and asked for changes to others. Do not say "approved" about the rest.
- **"Is the data real?"** The live farmer, farm and scans are. The neighbours, their reports and the history are not.
- **"Can one farmer trigger an outbreak?"** No. It takes at least 3 farms and 3 farmers, and then an admin.
- **"What if the model is wrong?"** Scans below 80% wait for a person, and every outbreak is reviewed before an alert.
