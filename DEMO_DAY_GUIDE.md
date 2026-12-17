# CornGuard demo day guide

**In short:** Farm 1 and Farm 2, near USTP, already have common rust. Marc scans a diseased leaf live at Farm 3. The
system flags a potential outbreak, the admin confirms it, and nearby farmers get an alert on their phones.

| | |
|---|---|
| Written | 2026-12-17 |
| Where | USTP, Cagayan de Oro (simulation only) |
| Length | About 10 minutes |
| Ready | Accounts, farms, two diseased farms, past scans, the confirm button |
| **Not tested yet** | Marc's live scan, the confirmation, and the alert reaching the phones. **Do one full rehearsal first.** |

Follow Parts 1 to 4. The reasons are in [Simple explanations](#simple-explanations) at the end.

---

## Who does what

| Role | Person | Device |
|---|---|---|
| Presenter | Dave Panes | None. Keep your own phone on silent: it may get the alert too |
| Live farmer | Marc | Phone 1, shown on the projector |
| Nearby farmer: adds a new farm, then gets the alert | Ligue | Phone 2, facing the panel |
| Admin | Alvin Tinoy | ADY-117 laptop, admin website on the projector |
| Operator | Alvin Tinoy | ADY-117 laptop, PowerShell. Keep this window off the projector |

Account emails and passwords are **not** in this file, because the repository is public. Ask Marc.

## The farms

| Farm | Name in the app | What it is for |
|---|---|---|
| **Farm 1** | atonity | Already has common rust (simulated) |
| **Farm 2** | Malasab | Already has common rust (simulated) |
| **Farm 3** | damang | Marc's farm, for the live scan |
| **Ligue's farm** | Ligue chooses it | No disease. Its farmer gets the alert |

---

## Part 1. Before the demo

> [!IMPORTANT]
> ## ⭐ DO THIS FIRST: Ligue adds a farm near the demo site
>
> **Without this farm, Ligue's phone gets no alert.** Do it before anything else. [TODO: not done yet on 2026-12-17.]
>
> 1. On **phone 2**, sign in as **Ligue**. Allow notifications.
> 2. Go to **My Farms → Add farm → Enter coordinates**.
> 3. Type these corners in order. Tap **Add a corner** for the fourth.
>
>    | Corner | Latitude | Longitude |
>    |---|---|---|
>    | 1 | `8.483121` | `124.656957` |
>    | 2 | `8.483121` | `124.657865` |
>    | 3 | `8.484025` | `124.657865` |
>    | 4 | `8.484025` | `124.656957` |
>
> 4. Tap **Check boundary**. It should show about **1 ha** and a barangay.
> 5. Name the farm and tap **Save farm**.
> 6. Check on the admin website, under **Users**, that **App push** says **Yes** for Ligue.
>
> The farm is about 0.3 km from the demo site. **Do not share a scan from it.** If the app warns about another farm, tap
> **Go back** and tell Marc.

### The day before
1. Collect common rust leaves. Bring several, and keep them dry.
2. Scan each one in the app. **Do not share.** Keep the leaves that read **Common Rust**.
3. Tell Dave and Fabio that a test alert may arrive.
4. **Phone 2:** at the site, choose open ground for the farm that Ligue will walk live. Marc's farm is only about 50 m from the site, so keep
   clear of it and of the other farms. Practise the walk, but do not save it.

### One hour before
1. **Phone 1:** sign in as Marc. **Phone 2:** sign in as Ligue. Use two separate phones.
2. On each phone, turn on internet, location and notifications. Turn the volume up.
3. **Phone 2:** check that Ligue's farm is under **My Farms** and is not **Pending review**.
4. **Admin website → Users:** check that **App push** says **Yes** for Marc and Ligue.
5. **Admin website → Outbreaks:** check that **Pending** is 0.
6. **ADY-117:** open PowerShell in `CornGuard\backend` and run:

   ```
   node scripts/cdo-demo.mjs status "Barangay 26 (Pob.)" "City of Cagayan De Oro"
   ```

   **You should see,** for common rust: **2 farms, score 2.0, 12 past scans, review none.**
   If not, go to [Set up again](#set-up-again).

---

## Part 2. The demo

### 1. Introduce (Presenter)
- **Do:** show the phones and the admin website.
- **Say:** "Marc's scan at Farm 3 is live. Farm 1, Farm 2 and the past scans are simulated."

### 2. Show the farms (Marc)
- **Do:** open **Map** and choose the **Farms** view. Show Farm 1 (atonity), Farm 2 (Malasab) and Farm 3 (damang).
- **Say:** "Farm 1 and Farm 2 have reported common rust. Two farms are not enough to flag an outbreak."

### 3. Add a new farm (Ligue, phone 2)
- **Do:** open **My Farms → Add farm → Walk with GPS**. Tap **Start**, walk around the edge, then tap **Stop**.
- **Do:** check the green shape. If the area is empty, type the barangay, municipality and province. Name the farm, then
  tap **Save farm**.
- **Say:** "A farmer records the farm once, by walking around it."
- **If it warns about another farm:** tap **Go back** and walk on different ground.
- **Short on time?** Play a clip of the walk instead.

### 4. Scan the leaf (Marc)
- **Do:** stand within 100 m of Farm 3 (damang). Tap **Scan** and fill the box with one leaf. The photo is taken by itself.
- **Do:** show the disease, the confidence and the treatment guide.
- **Say:** "The diagnosis runs on the phone, even without internet."
- **Check:** it must say **Common Rust**. If not, use the next leaf.

### 5. Share it (Marc)
- **Do:** check that the farm is Farm 3 (damang), then tap **Share to Community**.
- **Say:** "Nothing leaves the phone until the farmer shares it."

### 6. Check the scan (Alvin)
- **Do:** open **Review**.
  - **Below 80%:** compare the photo, then click **Verify**.
  - **80% or higher:** it is already verified.
- **Say:** "When the app is less sure, a person checks the photo."

### 7. Open the outbreak (Alvin)
- **Do:** open **Outbreaks**. On the **Pending validation** row, click **Review**. Show Farm 1, Farm 2, Farm 3 and the photos.
- **Say:** "Three farms in one week. No farmer has been alerted yet."

### 8. Confirm it (Alvin)
- **Do:** click **Confirm outbreak**, then **Confirm and notify farmers**.
- **Say:** "The system flags. A person decides."

### 9. Show the alert (Ligue)
- **Do:** hold up phone 2. Tap the alert to open the map.
- **Say:** "This farm has no disease. Its farmer is warned because a report is nearby."

### 10. Close (Presenter)
- **Say:** "The farmer scans, the admin confirms, and nearby farmers are warned."
- Say "**confirmed a potential outbreak**". Do not say "declared an outbreak".

---

## Part 3. If something goes wrong

| Problem | Do this |
|---|---|
| The leaf reads as another disease or Healthy | Say so, then use the next leaf. Do not share the wrong result. |
| No leaf works | Use the [backup](#backup-no-usable-leaf). |
| "Taken more than 100 m from your farms" | Move closer to Farm 3 (damang) and scan again. |
| No location | Go near a window or outside, wait a moment, and scan again. |
| No internet | Scan anyway. Turn on mobile data, then share. |
| No pending outbreak | Check that the scan is verified, says Common Rust, and came from Farm 3 (damang). Then run `status`. |
| A phone gets no alert | Open the **bell** in the app. Then check the **Push delivery log** under **Outbreaks**. |
| Nothing works | Play the rehearsal video and say it is a recording. [TODO: record it.] |

### Backup: no usable leaf

Use this **instead of** steps 4 to 6. On ADY-117, run it as one line, and Marc types the password:

```
node scripts/cdo-demo.mjs report "Barangay 26 (Pob.)" "City of Cagayan De Oro" "MARC_EMAIL" "damang" common_rust --go --open-review
```

Then continue from step 7. **Tell the panel that this report is simulated.**

---

## Part 4. After every run

Do this after the rehearsal too. Otherwise the next run will not raise a new outbreak.

### Clean up (Alvin, on ADY-117)

1. See what will be deleted. This changes nothing:

   ```
   node scripts/cdo-demo.mjs revert "Barangay 26 (Pob.)" "City of Cagayan De Oro" --include-live
   ```

2. Read the list. If it is correct, delete it, in a normal PowerShell window. Type `REVERT` when asked:

   ```
   node scripts/cdo-demo.mjs revert "Barangay 26 (Pob.)" "City of Cagayan De Oro" --include-live --go
   ```

The accounts and their farms stay, including the farm Ligue walked. To show that step again, first remove it in
**My Farms → Remove**. Alerts already on the phones cannot be taken back.

If someone shared a scan from one of Ligue's farms, add this to both commands, with that farm's name at the end:
`--live-farms=damang,rocky,atonity,Malasab,FARM_NAME`

### Set up again

Only for another run. Run one line at a time. The real emails are on ADY-117.

1. The past scans. It must say **HISTORY READY**:

   ```
   node scripts/cdo-demo.mjs history "Barangay 26 (Pob.)" "City of Cagayan De Oro" --go
   ```

2. Farm 1 (atonity). Type that account's password:

   ```
   node scripts/cdo-demo.mjs report "Barangay 26 (Pob.)" "City of Cagayan De Oro" "CRISTIAN_TEST_EMAIL" "atonity" common_rust --go
   ```

3. Farm 2 (Malasab):

   ```
   node scripts/cdo-demo.mjs report "Barangay 26 (Pob.)" "City of Cagayan De Oro" "MALASAB_TEST_EMAIL" "Malasab" common_rust --go
   ```

4. Run `status` from Part 1. It must show 2 farms and no review.
5. Marc must take a **new** scan. The old one may still show as shared in the phone's **History**.

---

## Do not

- **Do not share a rust scan before the demo,** from any phone. It can become the third farm and open the outbreak early.
- **Do not click Confirm or Reject while practising,** unless you will clean up afterwards.
- **Do not use one phone for two accounts.** Only the last account signed in gets alerts.
- **Do not run `npx convex dev` or `npx convex deploy`** on demo day. They can replace the team's live code.
- **Do not put passwords** in a chat, in this file or in a Claude session.

---

## Simple explanations

**Why three farms?**
One sick plant is not an outbreak. The system waits for at least 3 farms with the same disease in 7 days, from at least
3 different farmers. (The live backend still accepts 2 farmers until the 17 December change is deployed. The demo uses 3
accounts, so it works either way.)

**Why simulated past scans?**
The system must know what is normal for a barangay before it can say "too many". It needs at least 4 weeks and 10 scans.

**Why does an admin confirm?**
The app can be wrong. A person checks the photos before farmers are warned.

**Who gets the alert?**
Farmers with a farm near a report, with the app signed in and notifications on:

| Disease | Distance |
|---|---|
| Common rust | 5 km |
| Northern Leaf Blight, Gray Leaf Spot | 2 km |

Marc's own phone gets it too, because Farm 3 is in range. So may Fabio, Dave and the two test accounts.

**Why Barangay 26 in Cagayan de Oro?**
It is where the demo is held. The study covers Bukidnon, so tell the panel this place is for simulation only. The map has
no barangay outline here, so the barangay is not coloured. Use the **Farms** view.

**Who else is contacted?**
The admins may get an email each time an outbreak opens for review.

**What is real, and what is simulated?**

| Real | Simulated |
|---|---|
| Marc's scan and diagnosis | The reports of Farm 1 and Farm 2 |
| The outbreak rule and the admin's decision | The 12 past healthy scans |
| The alert on the phones | All farm boundaries |

**Why does Ligue have two farms?**
The first one is saved before the demo, so the alert works even if the live walk fails. The second shows the panel how a
farm is added.

**Why walk around the farm?**
The app needs to know where the farm is. It files each scan under a farm and finds which farmers are near a report.

**How long does the setup last?**
The simulated reports count for 7 days. The ones added on 17 December last until 23 December 2026. After that, clean up
and set up again.

**Where is the script?**
`cdo-demo.mjs` is only on ADY-117, with a copy in the `cornguard-demo` folder there. It also needs that laptop's Convex
login and the photo `demo-common_rust.jpg`. It is not in this repository, so the commands work only on that laptop.

---

## Questions the panel may ask

| Question | Short answer |
|---|---|
| Did you declare an outbreak? | No. An admin confirmed a potential outbreak. Official declaration belongs to the government. |
| Can one farmer trigger it? | No. It takes 3 farms, 3 farmers and an admin. |
| Does it work offline? | Scanning does. Sharing and alerts need internet. |
| Do you send SMS? | No. Alerts are app notifications. |
| Are the limits and distances final? | No. The expert approved the 7-day window and the 80% level as set, and asked for changes to other values. |
| What if the app is wrong? | Scans below 80% wait for a person, and an admin reviews every outbreak. |

---

## Still open

- [ ] Full rehearsal with the live scan, the confirmation and the alerts, recorded as the backup video
- [ ] **First:** Ligue's farm and App push on phone 2
- [ ] Date and time of the defense
- [ ] Source of the rust photo on the two simulated reports, and someone to confirm that it shows common rust

More detail: [DEFENSE_DEMO_PLAN.md](DEFENSE_DEMO_PLAN.md), and [DEFENSE_DEMO_STEP_BY_STEP.md](DEFENSE_DEMO_STEP_BY_STEP.md)
for a demo inside Bukidnon.
