# How to do checklist items 1 and 2, step by step

For items 1 and 2 of [MANUSCRIPT_CHECKLIST.md](MANUSCRIPT_CHECKLIST.md). App version to test: **0.2.8.9**.

| Part | Who | What | Where | Time |
|---|---|---|---|---|
| [Part 1](#part-1-ligue-testing-the-app-on-a-phone-item-1) | **Ligue** | Test the app on a phone with plucked corn leaves (item 1, Section 4.2.5) | Home or school | About 2 hours |
| [Part 2](#part-2-acenas-testing-the-outbreak-alerts-item-2) | **Acenas** | Test the outbreak rule and the alerts (item 2, Section 4.3.3) | Anywhere with internet | About 2 hours |

Read only your own part. You need each other twice:

* **Before Part 1:** Acenas gives Ligue a test account.
* **During Part 2:** Acenas needs 3 phones. Ligue's phone can be one of them. Test P10 (the push notification) is done there, in Part 2 Step 6.

**This repository is public.** Never push names of people, faces, phone numbers, the school's or house's location, or videos. Send videos and screenshots to Fabio privately.

**Write down what really happened.** A failed test is a useful result. Do not repeat a test until it passes and then report only the pass; write both.

---

# Part 1. Ligue: testing the app on a phone (item 1)

## What this test is, and is not

You will use **plucked corn leaves at home or school**. This checks that the app works on a real phone. It is **not a field test**, and it does not measure how accurate the model is. The paper must say "plucked corn leaves, at home/school".

The app only lets a signed-in user scan within 100 m of a recorded farm. So you will record the yard as a **pretend farm** first, then scan beside it.

> **Use the school yard if you can, not your house.** A recorded farm is visible to other signed-in users on the map, with its location and the account's name. You will delete it at the end.

## Step 1. Prepare (the day before)

1. Get these ready:
   - [ ] An Android phone, charged, with at least 1 GB free
   - [ ] The file `v4_release.apk` (ask Fabio)
   - [ ] A test account: email and password (ask Acenas)
   - [ ] A second phone or a friend, to hold leaves
   - [ ] Paper and pen
2. On the phone, open **Settings > About phone**. Write down:
   - Model: ____________
   - Android version: ____________
   - RAM: ____________

## Step 2. Get the leaves (the same day as the test)

1. Ask the owner of the corn for permission.
2. Pluck **10 whole leaves**. Try to get some healthy ones and some with spots or rust. Do not cut them into pieces.
3. Put them in a plastic bag with a slightly damp paper towel, so they do not curl.
4. Before scanning, **wipe each leaf dry**. Water drops can make the app say Common Rust.
5. Number them 1 to 10 with small pieces of tape on the stem end.

Use the leaves the same day. Dry, curled leaves may not be recognised.

## Step 3. Install the app

1. Copy `v4_release.apk` to the phone and tap it.
2. If Android asks about unknown apps, allow it, go back, and tap **Install**.
3. **If it says the app was not installed:** an older CornGuard signed with another key is on the phone. Uninstalling it deletes its saved scans. If you do not need them, uninstall it and tap the APK again.
4. Turn **on** the phone's Location (GPS) and internet.

## Step 4. Start recording the screen

1. Swipe down twice from the top of the phone and tap **Screen recorder** (or **Screen record**).
2. Keep it on during all the tests. Stop and start a new video every 10 minutes or so, so that the files stay small.

You will read the scan times from this video later, so do not skip it.

## Step 5. Test P1: open and sign in

1. Open **CornGuard**.
2. If a guide appears, tap **Skip**.
3. If the sign-in screen is not showing: tap the **initials circle at the top right of Home**, then tap **Sign In**.
4. Type the test email and password. Tap **Sign In**.
5. If the phone asks to allow notifications, tap **Allow**.
6. Check the version: tap the **initials circle** at the top right of Home, scroll down, and tap **About CornGuard**.

**You should see:** `CornGuard 0.2.8.9`.
**If the number is different:** stop. You have the wrong APK. Ask Fabio.

Mark P1: ☐ pass ☐ fail

## Step 6. Test P4: record the "farm" by walking

Do this **outdoors**, under open sky. Choose an open area of at least **15 m x 15 m**.

1. Tap the **initials circle** at the top right of Home.
2. Find **My Farms** and tap **Add farm**.
3. If asked for location, tap **Continue**, then choose **Precise** and **While using the app**.
4. Tap **Walk with GPS**.
5. Stand at one corner of the area. Wait until the screen says **GPS: good**.
6. Tap **Start**.
7. Walk slowly along the whole edge, all the way back to where you started. Keep the app open.
8. Tap **Stop**. A green shape appears on the map.
9. Type the farm name: `TEST walk`.
10. Check the barangay, municipality and province. If they are wrong, tap **Pick from the Bukidnon list**.
11. Tap **Save farm**.

**You should see:** `TEST walk` in the My Farms list, with its size in ha.

| If you see | Do this |
|---|---|
| "GPS: weak" or "searching for satellites" | Move away from roofs and trees and wait 1 to 2 minutes |
| "Too few GPS points were recorded" or "The shape is too small" | Tap **Start over** and walk a bigger area, more slowly |
| "This boundary overlaps another farm" | Tap **Go back** and use another spot |

Mark P4: ☐ pass ☐ fail

## Step 7. Test P5: record a farm by typing corners

First, get 4 corners:

1. Open **Google Maps** and find the same yard.
2. Press and hold on one corner of it. Two numbers appear, such as `7.91234, 125.08712`. The first is the **latitude**, the second the **longitude**.
3. Write them down. Do the same for the other 3 corners, **going around the edge in order** (do not cross to the opposite corner).

| Corner | Latitude | Longitude |
|---|---|---|
| 1 | | |
| 2 | | |
| 3 | | |
| 4 | | |

Then, in CornGuard:

4. Tap the **initials circle > My Farms > Add farm > Enter coordinates**.
5. Type the latitude and longitude of each corner. Tap **Add a corner** if you need another row.
6. Tap **Check boundary**. The size in ha appears.
7. Type the farm name: `TEST typed`. Check the barangay.
8. Tap **Save farm**.
9. If it says **This overlaps another of your farms**, tap **Save**. That is expected, because it is the same yard.

**You should see:** `TEST typed` in My Farms.
**If it says "The boundary crosses itself":** the corners are not in order. Retype them going around the edge.

Mark P5: ☐ pass ☐ fail

## Step 8. Test P6: record a farm by drawing

1. Tap the **initials circle > My Farms > Add farm > Draw polygon**.
2. Zoom in to the yard.
3. Tap each corner on the map, in order around the edge. Use at least 3 corners. Tap **Undo** if you make a mistake.
4. Tap **Done**.
5. The corners screen opens with your corners filled in. Tap **Check boundary**.
6. Type the farm name: `TEST drawn`. Check the barangay.
7. Tap **Save farm**. If it says it overlaps your own farm, tap **Save**.

**You should see:** `TEST drawn` in My Farms.

Mark P6: ☐ pass ☐ fail

## Step 9. Test P2: scan 5 corn leaves

Stay in or beside the yard (within 100 m), in **bright shade**, not direct sun.

1. Tap **Scan** at the bottom. The camera opens by itself. Allow the camera and location if asked.
2. Let your friend hold **leaf 1** flat and still by its ends. Keep other things out of the way.
3. Move the phone until this one leaf fills the box.
4. Hold still. **Do not tap anything.** The app takes the photo by itself.

**You should see, in this order:** "Looking for a corn leaf…" > "Corn leaf detected. Hold still…" > "Taking the photo…" > the result.

5. Fill in the table below.
6. Close the result, tap **Open Camera**, and repeat with leaves 2 to 5.

**If it stays on "Looking for a corn leaf…" for 30 seconds:**

1. Move a little closer or farther, flatten the leaf, or change what is behind it (grass, a plain wall).
2. Still nothing after another 30 seconds? Tap **Take photo anyway** and write "yes" in that column. This is a real result, so do not hide it.

| Leaf | Photo taken by itself? | "Take photo anyway" needed? | Result shown | % |
|---|---|---|---|---|
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |
| 4 | | | | |
| 5 | | | | |

Accepted by itself: ____ / 5. "Take photo anyway" needed: ____ / 5.

P2 passes if all 5 were taken without "Take photo anyway". Otherwise write the count.

Mark P2: ☐ pass ☐ fail

| If you see | Do this |
|---|---|
| "Record your farm first" | Step 6 was not saved. Do Step 6 again |
| "Couldn't get your GPS location" | Go outdoors, wait a minute, scan again |
| "Taken more than 100 m from your farms" | Move closer to the yard you recorded |
| "Not sure this is a corn leaf" | Count it as not accepted, then go to the next leaf |

## Step 10. Test P9: scan time (10 scans)

The 5 scans from Step 9 count if they were taken by themselves. Scan more leaves until you have **10**.

Read the times from the screen recording afterwards:

1. Open the video. Pause when **"Taking the photo…"** first appears. Write the time.
2. Move forward until the **result** first appears. Write the time.
3. Subtract. Use a video player that shows parts of a second if you can. If not, round to the nearest second and write that down.

| Scan | "Taking the photo…" | Result appears | Seconds |
|---|---|---|---|
| 1 | | | |
| 2 | | | |
| 3 | | | |
| 4 | | | |
| 5 | | | |
| 6 | | | |
| 7 | | | |
| 8 | | | |
| 9 | | | |
| 10 | | | |

* **Median:** write the 10 times from smallest to largest. Add the 5th and 6th, then divide by 2. Median = ____ s
* **Longest** = ____ s

The paper's target is a result within 2 to 5 seconds. If "Getting your GPS location…" was on screen for a long time, add a note, because that waiting is included.

## Step 11. Test P3: things that are not corn

1. Tap **Scan**.
2. Point the camera at a table or a wall for **60 seconds**. Do not tap anything.
3. Do the same with **another plant's leaf** (not corn) for 60 seconds.

**You should see:** "Looking for a corn leaf…" the whole time, and no photo taken. The **Take photo anyway** button will appear; leave it alone.

Mark P3: ☐ pass ☐ fail. If it took a photo, of what? ____________

## Step 12. Tests P7 and P8: no internet

1. Turn on **Airplane mode**. Check that Wi-Fi is also off. Keep **Location on**.
2. Open CornGuard. A banner says "You're offline. Scanning and history still work."
3. Tap **Scan** and scan a corn leaf that worked well in Step 9.

**P7, you should see:** the disease (or Healthy) and the percentage, with no internet.

Mark P7: ☐ pass ☐ fail

4. On that same result, tap **Share when back online**. It changes to **Will share when online**.
5. Tap **History** at the bottom. The scan has the mark **Waiting to share**.
6. Turn **Airplane mode off** and wait for the internet to come back.
7. Keep the app open for up to 2 minutes and look at History again.

**P8, you should see:** the mark changes from **Waiting to share** to **Shared**.

Mark P8: ☐ pass ☐ fail

8. **Share only this one scan.** Write down its date and time so that Acenas can delete it: ____________

If the share button is missing, the result was "Not sure this is a corn leaf", which cannot be shared. Use another leaf.

## Step 13. Test P11: screenshots for Figure 19

Press **Power + Volume down** together on each of these screens:

- [ ] The camera with a corn leaf in the box and "Corn leaf detected"
- [ ] The result of a corn leaf, showing the disease, the percentage and the share note
- [ ] **Feed** with posts, if there are any. Hide real people's names before sending

Fabio already has the other screens. Screens with a confirmed outbreak are taken in Part 2.

## Step 14. P10 is now in Part 2

The push-notification test (P10) moved to item 2, because it needs the outbreak that Acenas confirms there. If you can, bring your phone to Acenas's test (Part 2), or keep it near you with internet on while Acenas runs it. Acenas will tell you which account to sign in with.

## Step 15. Clean up

Do this after Step 12 is finished:

1. Go to the **initials circle > My Farms**.
2. Tap the **remove icon** beside `TEST walk`, then tap **Remove**. Do the same for `TEST typed` and `TEST drawn`.
3. Tell Acenas the test account and the time of the one shared scan, so that it can be deleted from the server.

## Step 16. Send the results

1. Send the videos, screenshots and filled tables to **Fabio** (private message, not GitHub).
2. Fill in the item 1 table in [MANUSCRIPT_CHECKLIST.md](MANUSCRIPT_CHECKLIST.md): your phone's model and Android version, pass or fail for P1 to P9 and P11, and the P2 and P9 numbers. Write "plucked leaves, at home/school" in the notes. Or ask Fabio to do it.

**Part 1 is done when** P1 to P9 and P11 each have a pass or a fail, and P9 has 10 times. (P10 is in Part 2.)

Still wanted, if anyone has one: the same test on a phone with **Android 8.0**, the oldest version the app supports.

---

# Part 2. Acenas: testing the outbreak alerts (item 2)

## What you will do

You will make a pretend outbreak in **Baborawon, Kalilangan** with the demo accounts, confirm it on the admin website, and see which phones get the alert. No corn leaves or farm visits are needed: a script makes the farms and the scans.

The demo farms are placed at set distances from the reports:

| Account | Farm distance | Northern Leaf Blight alert (2 km) | Common Rust alert (5 km) |
|---|---|---|---|
| `demo2@cornguard.app` | 0.8 km | **Yes** | Yes |
| `demo4@cornguard.app` | 3.5 km | **No** | **Yes** |
| `demo5@cornguard.app` | 8 km | No | **No** |
| `demo6@cornguard.app` | No farm, lives in Baborawon | **Yes** (by barangay) | **Yes** (by barangay) |

## Read this first

* **This changes the shared backend that everyone uses.** Tell the team in the group chat before you start: "Testing alerts for about 2 hours. Ignore emails about outbreaks in Baborawon, Salvacion, Sampaguita, Bobong and Omonay. Please do not deploy or use the demo accounts."
* **A confirmed outbreak is sent to real users too**, if any are near. Step 2 checks for that.
* **Do it in one sitting**, including the clean-up. Until then, the pretend outbreak shows on everyone's map.
* **Never use** `resetMapData` or `purgeTestData` for the clean-up. They delete much more than this test's data.
* The commands only work for someone logged in to the team's Convex account.

## Step 1. Prepare the computer and 3 phones

1. Open a terminal in the project folder and get the latest code:

   ```
   git checkout develop
   git pull
   cd CornGuard/backend
   npm install
   ```

2. Open the file `CornGuard/backend/.env.local`. `CONVEX_URL` must be the team's address ending in `.convex.cloud`. If it says `127.0.0.1`, that is a local copy and the phones will not get anything.
3. Make sure the backend on the server is the current `develop`. If you are not sure, follow "Risks" in [CONVEX_SETUP_TEAMMATE.md](CornGuard/backend/CONVEX_SETUP_TEAMMATE.md) before deploying.
4. Write down the backend commit. Run `git rev-parse --short HEAD`: ____________
5. Get **3 phones** with CornGuard **0.2.8.9** and internet. An emulator with Google Play can be one of them. Call them **A**, **B** and **C**. Do not sign in yet.
6. Get one more phone to **film** the screens.

## Step 2. Check that no real user will be alerted

1. Open the admin website and sign in.
2. Click **Users**. Look at the **Location** column for real people in:
   * Kalilangan: Baborawon, Bangbang, Kibaning, Malinao
   * Pangantucan: Bacusanon, Barandias, Madaya, Nabaliwa
3. Click **Outbreak Map** and look for real users' farms within 5 km of Baborawon.

**You should find:** nobody except demo accounts.
**If you find a real user:** stop and tell the team. Choose another barangay together, and use its name in place of `Baborawon` `Kalilangan` in every command.

## Step 3. Use a real leaf photo (2 minutes)

The script normally sends a blank 1-dot photo. To check that the alert shows the latest photo, give it a real one:

1. Copy a photo of a corn leaf (ask Ligue) into `CornGuard/backend/` and name it `leaf.jpg`.
2. Open `CornGuard/backend/scripts/alert-scenarios.mjs`. Find `body: TINY_JPEG` (about line 130).
3. Change `TINY_JPEG` to `readFileSync("leaf.jpg")`, so that it reads `body: readFileSync("leaf.jpg")`. Save.

Do not commit this change. Step 11 undoes it.

## Step 4. Make the accounts, farms and history

Run these from `CornGuard/backend`, one at a time.

1. Make the demo farmers and their farms:

   ```
   node scripts/alert-scenarios.mjs farms Baborawon Kalilangan
   ```

   **You should see:** a list that starts with "Sign in on the phones with these (password demo1234)", and above it lines such as "demo2@cornguard.app: Verified Farmer, farm 0.8 km east of the centre".

2. Give the barangay 6 weeks of past healthy scans, so that the rule can work:

   ```
   node scripts/alert-scenarios.mjs history Baborawon Kalilangan 6 3
   ```

   **You should see:** "added 18 verified scans over 6 week(s)".

| If you see | Do this |
|---|---|
| "Could not find function for 'devAccounts:prepareDemoFarmers'" | The server has old code. Deploy the current `develop` (Step 1.3), then try again |
| "Use your own email address: a code will be sent to it." | A demo account does not exist, and the server does not allow making test accounts. It needs `AUTH_ALLOW_TEST_DOMAINS=1` and `AUTH_DEV_CODES=1` (see `.claude/ENV_GUIDE.md`). Set them only on the dev deployment |
| "No dev code for ..." | The same: `AUTH_DEV_CODES=1` is missing |

## Step 5. Sign in on the phones

Password for all: `demo1234`

1. Phone **A**: sign in as `demo2@cornguard.app`
2. Phone **B**: sign in as `demo4@cornguard.app`
3. Phone **C**: sign in as `demo6@cornguard.app`
4. On each phone, tap **Allow** for notifications. If it did not ask, check the phone's **Settings > Apps > CornGuard > Notifications** and turn them on.
5. On each phone, press the Home button so that CornGuard is in the background.
6. On the admin website, click **Users** and make the window wide. The **App push** column must say **Yes** for demo2, demo4 and demo6. If one is missing, sign out and in again on that phone with internet on.

## Step 6. Round 1: Northern Leaf Blight (2 km)

1. Share 3 scans from 3 farmers. Run one at a time:

   ```
   node scripts/alert-scenarios.mjs scan 1 Baborawon Kalilangan northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 2 Baborawon Kalilangan northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 3 Baborawon Kalilangan northern_leaf_blight
   ```

   **After the third you should see:** "farms this week 3" and "UNDER REVIEW: calculated MODERATE, waiting for an admin". The line still starts with MILD. That is correct, because nobody has confirmed it yet.

2. Wait 1 minute. **No phone should have an alert yet.** ☐ correct ☐ wrong
3. On the admin website, click **Outbreaks**. Find Baborawon, Northern Leaf Blight, and click **Review**.
4. Put the 3 phones beside the computer screen. Start **filming** all of them together.
5. Click **Confirm outbreak**. A box opens.
6. Click **Confirm and notify farmers**. This click is the start time.
7. Keep filming until the alerts arrive, then wait **5 more minutes** to be sure about phone B.
8. Do not tap the alerts yet. Fill in:

| Phone | Account | Expected | Got it? | Seconds after the click | Distance in the message |
|---|---|---|---|---|---|
| A | demo2, 0.8 km | Yes | | | (expect about 750 m) |
| B | demo4, 3.5 km | **No** | | | |
| C | demo6, no farm | Yes | | | (expect "in or near your barangay") |

9. Refresh the review page. **Farmers notified** should say **2**. It says: ____
   If it is more than 2, someone else was alerted. Write it down and tell the team.
10. **Test P10 (moved here from Part 1): the push notification.** On phone A or C, the alert must appear as a phone notification (in the notification shade, also with the app closed), not only inside the app. If Ligue's phone is one of the 3, use it.

    Phone used (model and Android version): ____________

    Mark P10: ☐ pass ☐ fail

## Step 7. Tap the alert

1. On phone **A**, tap the alert.

**You should see:** the Outbreak Map opens on Baborawon with Northern Leaf Blight selected, zooms to the reports, and shows a card with the leaf photo.

- [ ] The map opened at the reports
- [ ] The card with the latest photo opened
- [ ] Screenshot taken of this screen (Figure 19, 5c)
- [ ] Screenshot taken of the map in **Heat** view (Figure 19, 5a)

2. Go to Home and tap the **bell**. Take a screenshot of the alert in the list (Figure 19, 10).

## Step 8. Check that it is sent only once

1. Add a fourth report of the same disease:

   ```
   node scripts/alert-scenarios.mjs scan 4 Baborawon Kalilangan northern_leaf_blight
   ```

   **You should see:** "farms this week 4" and "confirmed by an admin".

2. Wait **10 minutes**. No phone should get a second alert.
3. On the admin website, open **Outbreaks** and look at **Push delivery log**. There should be one row for each phone that was alerted.

Sent only once: ☐ yes ☐ no

## Step 9. Round 2: Common Rust (5 km)

1. On phone **A**: sign out (**initials circle > Log Out**), then sign in as `demo5@cornguard.app`. Press Home.
2. Leave phones **B** (demo4) and **C** (demo6) as they are.
3. Share 3 rust scans, one at a time:

   ```
   node scripts/alert-scenarios.mjs scan 1 Baborawon Kalilangan common_rust
   node scripts/alert-scenarios.mjs scan 2 Baborawon Kalilangan common_rust
   node scripts/alert-scenarios.mjs scan 3 Baborawon Kalilangan common_rust
   ```

4. On the admin website: **Outbreaks** > Baborawon, Common Rust > **Review**.
5. Start filming. Click **Confirm outbreak**, then **Confirm and notify farmers**.
6. Wait 5 minutes after the last alert and fill in:

| Phone | Account | Expected | Got it? | Seconds after the click | Distance in the message |
|---|---|---|---|---|---|
| A | demo5, 8 km | **No** | | | |
| B | demo4, 3.5 km | Yes | | | (expect about 3.5 km) |
| C | demo6, no farm | Yes | | | (expect "in or near your barangay") |

**Farmers notified** (expected 2): ____

If P10 was not marked in Step 6, mark it here with phone B or C.

## Step 10. The rule scenarios (Table 4.10)

These check the levels only. **Do not click Confirm for any of them.** Use the barangays exactly as written.

The tables show what you should see after each scan. "Moderate" and "Severe" mean the line "UNDER REVIEW: calculated MODERATE" or "calculated SEVERE".

### Scenario 1. A disease never reported before

```
node scripts/alert-scenarios.mjs history Salvacion Kadingilan 6 3
node scripts/alert-scenarios.mjs scan 1 Salvacion Kadingilan
node scripts/alert-scenarios.mjs scan 2 Salvacion Kadingilan
node scripts/alert-scenarios.mjs scan 3 Salvacion Kadingilan
node scripts/alert-scenarios.mjs scan 4 Salvacion Kadingilan
node scripts/alert-scenarios.mjs scan 5 Salvacion Kadingilan
```

| After scan | Expected | What you saw |
|---|---|---|
| 2 | Mild | |
| 3 | Moderate | |
| 5 | Severe | |

### Scenario 2. One farmer scanning many times

Run the second command **6 times**:

```
node scripts/alert-scenarios.mjs history Sampaguita Kibawe 6 3
node scripts/alert-scenarios.mjs scan 6 Sampaguita Kibawe
```

| After | Expected | What you saw |
|---|---|---|
| 6 scans | Still Mild, "farms this week 1" | |

### Scenario 3. A new barangay with no history

There is no `history` command here, on purpose.

```
node scripts/alert-scenarios.mjs scan 1 Bobong Kitaotao
node scripts/alert-scenarios.mjs scan 2 Bobong Kitaotao
node scripts/alert-scenarios.mjs scan 3 Bobong Kitaotao
node scripts/alert-scenarios.mjs scan 4 Bobong Kitaotao
node scripts/alert-scenarios.mjs scan 5 Bobong Kitaotao
node scripts/alert-scenarios.mjs scan 6 Bobong Kitaotao
```

| After | Expected | What you saw |
|---|---|---|
| 6 scans | UNDETERMINED, "collecting data" | |
| On the admin website, **Outbreaks** | Bobong is listed under **Clusters without a baseline** | |

### Now do Step 11 once, before Scenarios 4 and 5

Each account can have only **30 scans a day**, and the history scans count too. Scenarios 4 and 5 need almost all of them, so clean up first.

### Scenarios 4 and 5. Steady disease, then a real spike

This barangay usually has 2 farms a week with the disease.

```
node scripts/alert-scenarios.mjs history Omonay Damulog 12 3 northern_leaf_blight 2
node scripts/alert-scenarios.mjs scan 1 Omonay Damulog
node scripts/alert-scenarios.mjs scan 2 Omonay Damulog
node scripts/alert-scenarios.mjs scan 3 Omonay Damulog
node scripts/alert-scenarios.mjs scan 4 Omonay Damulog
node scripts/alert-scenarios.mjs scan 5 Omonay Damulog
node scripts/alert-scenarios.mjs scan 6 Omonay Damulog
```

| After scan | Scenario | Expected | What you saw |
|---|---|---|---|
| 2 | 4. Steady | Mild, "moderate at 4, severe at 6" | |
| 4 | 5. Spike | Moderate | |
| 6 | 5. Spike | Severe | |

**If you see "You can share up to 30 scans a day":** Step 11 was not finished, or the demo accounts were used earlier today. Clean up, or continue after 24 hours.

Then do Step 11 again for Omonay.

**Not covered here:** three scenarios of Table 4.10 have no ready commands in this guide (a new barangay with active neighbours, growth in app users, and a long outbreak). In the paper, say they were not repeated on this version.

## Step 11. Clean up

1. Take the screenshots you need first. This removes the test data.
2. Remove the history scans. Run the line for each barangay you used:

   ```
   node scripts/alert-scenarios.mjs history Baborawon Kalilangan 0 0
   node scripts/alert-scenarios.mjs history Salvacion Kadingilan 0 0
   node scripts/alert-scenarios.mjs history Sampaguita Kibawe 0 0
   node scripts/alert-scenarios.mjs history Omonay Damulog 0 0
   ```

   **You should see:** "removed 18" (60 for Omonay), "added 0". Bobong has no history to remove.

3. Open the Convex dashboard (`npx convex dashboard`) and click **Data**.
4. Open the table **diagnosisRecords**. Filter by `barangay` equals `Baborawon`. Select only the rows whose `localId` starts with `scenario-` and delete them. Repeat for Salvacion, Sampaguita, Bobong and Omonay.
5. Open the table **outbreaks**. Filter by the same barangays and delete those rows.
6. Delete Ligue's one shared scan from Part 1 in **diagnosisRecords** (by its account and time).
7. Recalculate the map:

   ```
   npx convex run barangayStats:recomputeAll
   ```

8. Check. Run this for each barangay:

   ```
   node scripts/alert-scenarios.mjs status Baborawon Kalilangan
   ```

   **You should see:** "(no reports)" or "farms this week 0", and no "UNDER REVIEW".

9. When everything is finished, undo the photo change and delete `leaf.jpg`:

   ```
   git checkout -- scripts/alert-scenarios.mjs
   ```

10. The demo accounts now have farms and profiles in Baborawon. To move them back for the defense demo, run:

    ```
    node scripts/alert-scenarios.mjs farms Poblacion "City of Valencia"
    ```

11. Tell the team that the test is finished.

**Careful in the dashboard:** check the barangay of every row before you delete. Deleting cannot be undone.

## Step 12. Send the results

1. Fill in:
   * App version: 0.2.8.9
   * Backend commit: ____________
   * Date of the test: ____________
   * Phones A, B and C (model and Android version): ____________
2. Send this, the filled tables, the screenshots and the video to **Fabio**.
3. Tick the item 2 boxes in [MANUSCRIPT_CHECKLIST.md](MANUSCRIPT_CHECKLIST.md), or ask Fabio to do it.

**Part 2 is done when** both alert rounds, P10 and the 5 scenarios are filled in, "sent only once" is answered, and the clean-up check shows no test reports.

---

## After both parts

Fabio uses the results to write Sections 4.2.5 and 4.3.3, then item 3 (the abstract's key results and the alerting conclusion in 5.1).
