# Defense demo: step by step

What each person clicks, types and says, in order. The reasons, the week-before checklist, the venue rules and the
likely panel questions are in [DEFENSE_DEMO_PLAN.md](DEFENSE_DEMO_PLAN.md).

| | |
|---|---|
| Date written | 2026-12-16 |
| Status | **Proposed.** The data commands, the outbreak, the admin approval and the local reset were tested on a local backend. The full demo with phones has not been rehearsed. |
| Length | About 12 minutes |

**The story:** a farmer is verified, scans a healthy leaf and a diseased leaf, and shares the diseased one. It is the
third farm in the barangay with that disease this week, so the system flags a potential outbreak. The admin confirms
it, and a neighbouring farmer is alerted.

| Part | When |
|---|---|
| [1. Connect to a backend](#part-1-connect-to-a-backend) | Once |
| [2. Prepare the data](#part-2-prepare-the-data) | Before every run |
| [3. The demonstration](#part-3-the-demonstration) | In front of the panel |
| [4. Reset](#part-4-reset) | After every run |

## People and devices

| Role | Device | Account |
|---|---|---|
| Presenter | none | none |
| Farmer | Phone A, mirrored to the projector | New account, registered in Part 2 |
| Neighbour | Phone B, facing the panel | `demo2@cornguard.app`, password `demo1234` |
| Admin | Laptop, on the projector | Admin account |
| Operator | Second laptop, not projected | Runs the commands |

In every command, replace `BARANGAY` and `TOWN` with the demo barangay, spelled as in the app's list, for example
`"Poblacion" "City of Valencia"`. Run the commands from `CornGuard/backend`.

---

## Part 1. Connect to a backend

Practise on the **local** backend. Use the **shared** one for the final rehearsal and the defense.

| | Local | Shared |
|---|---|---|
| Where it runs | One laptop | Online, used by the whole team |
| Team login needed | No | Yes |
| Phone connection | USB cable | Internet |
| Alert on phone B | **No**, the push key is not there | Yes |
| Reset | One command | Several steps, demo data only |

### Option A: local

Do all the steps once. After restarting the laptop, repeat steps 3, 5 and 7.

1. Install the packages:

   ```
   npm ci
   ```

2. If you have an older local backend, set its data aside. The current code can refuse old data.

   ```
   mv .convex ../../../convex-old
   ```

3. Start the backend and leave this terminal open:

   ```
   CONVEX_AGENT_MODE=anonymous npx convex dev
   ```

   **You should see** `[Local] Port 3210` and then `Convex functions ready!`. If it names a cloud deployment, press
   `Ctrl+C` at once: `.env.local` points to the shared backend.

4. In a second terminal, save the script in the [appendix](#appendix-local-authmjs) as
   `CornGuard/backend/local-auth.mjs` and run it. Do not commit it.

   ```
   node local-auth.mjs
   ```

   **You should see** five lines starting with `set`.

5. Connect phone A by USB, with USB debugging on:

   ```
   adb reverse tcp:3210 tcp:3210
   adb reverse tcp:3211 tcp:3211
   ```

6. Install a debug app built with `convex.url=http://127.0.0.1:3210` in `CornGuard/android/local.properties`. An app
   built for the shared backend does not connect to your laptop.
7. Start the admin website from `CornGuard/admin-web`. Its `.env.local` must contain
   `VITE_CONVEX_URL=http://127.0.0.1:3210`.

   ```
   npm run dev
   ```

   Open `http://localhost:5173`. The admin account is made in Part 2.

### Option B: shared

Connecting changes nothing in the cloud. These steps were checked against the Convex tool's code but have not been run
from start to end yet.

**On a new PC, first:** install Git and Node.js 18 or newer, get the code (`develop` branch), and run `npm ci` in
`CornGuard/backend`. Each PC needs its own login, because the login and `.env.local` are never in Git.

1. Get the team's Convex login from Marc Acenas.
2. If you have a local backend, keep a copy of its settings:

   ```
   cp .env.local ../../../env-local-backup
   ```

3. Log in. The browser opens; sign in with the team account.

   ```
   npx convex login
   ```

   If it waits at **Device name**, press Enter. The `localStorage` warning is harmless.

   If it asks **"Would you like to link your existing deployment to your account?"**, type `n`. The default is Yes, and
   it would add your old local backend to the team's account.

4. Select the deployment that the released app uses:

   ```
   npx convex deployment select upbeat-camel-718
   ```

5. Open `.env.local` and check that `CONVEX_URL` is `https://upbeat-camel-718.convex.cloud`.
6. Check the connection. This only lists the tables:

   ```
   npx convex data
   ```

> **On the shared backend, never run:**
> - `npx convex dev`. It replaces the team's live code with your copy.
> - `resetMapData` or `purgeTestData`. They delete much more than the demo's data.
> - `local-auth.mjs` or `admin:bootstrapFirstAdmin`. Sign-in and the admin are already set up.

Every PC connected this way uses the same data, so prepare the demo from one PC only. On a PC that is not yours, run
`npx convex logout` when you finish.

To practise locally again, copy the backup over `.env.local` first.

---

## Part 2. Prepare the data

### The day before

1. **Operator:** create the neighbouring farmers and their farms.

   ```
   node scripts/alert-scenarios.mjs farms "BARANGAY" "TOWN"
   ```

   **You should see** six accounts: `demo@cornguard.app` and `demo2@` to `demo6@cornguard.app`.

2. **Operator, local only:** make one of them the admin. Sign in to the admin site with it, password `demo1234`.

   ```
   npx convex run admin:bootstrapFirstAdmin "{email:'demo5@cornguard.app'}"
   ```

3. **Farmer, phone A:** tap **New here? Create an account** and register.
   - **Shared:** use a teammate's real email. The code arrives by email.
   - **Local:** use `farmer1@test.dev`. No email is sent, so the operator reads out the code:

     ```
     npx convex run devAccounts:latestAuthCode "{email:'farmer1@test.dev'}"
     ```

4. **Farmer:** fill in the details, add ID and document photos clearly marked "SAMPLE, FOR DEMO", and submit.
   **Do not approve the application yet.** The admin does that in front of the panel.
5. **Farmer:** open **My Farms** and record the farm around the demo place. Film this for the 20-second clip.
   - Inside Bukidnon: **Draw polygon** is easiest.
   - Outside Bukidnon: use **Walk with GPS** only, then **Pick from the Bukidnon list** and choose `BARANGAY`.
   - The leaf must be scanned within 100 m of this farm, and the farm must not overlap another one.

### The same morning

6. **Operator:** give the barangay its past weeks.

   ```
   node scripts/alert-scenarios.mjs history "BARANGAY" "TOWN" 6 3
   ```

7. **Operator:** to show real leaf photos to the admin, make the photo change in
   [the plan](DEFENSE_DEMO_PLAN.md#the-morning-of-the-defense), step 3. Without it, the neighbours' photos are blank.
8. **Operator:** share two reports for each disease, so that the live leaf is the third farm whichever disease it shows.

   ```
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" northern_leaf_blight
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" common_rust
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" common_rust
   node scripts/alert-scenarios.mjs scan 1 "BARANGAY" "TOWN" gray_leaf_spot
   node scripts/alert-scenarios.mjs scan 3 "BARANGAY" "TOWN" gray_leaf_spot
   ```

9. **Operator:** check the result.

   ```
   node scripts/alert-scenarios.mjs status "BARANGAY" "TOWN"
   ```

   **You should see,** for each disease: `MILD`, `farms this week 2`, and `moderate at 3, severe at 5 farms`.
   - `UNDETERMINED` means step 6 did not work.
   - `UNDER REVIEW` or `confirmed by an admin` means the last run was not reset. Go to [Part 4](#part-4-reset).

### Ready check

- [ ] Phone A: signed in as the farmer, location on, charged, Do Not Disturb on
- [ ] Phone B: signed in as `demo2@cornguard.app`, notifications allowed, volume up, on the Home screen
- [ ] Admin laptop: the farmer's application, **Review**, **Outbreaks** and **Outbreak Map** open in separate tabs
- [ ] The healthy and diseased leaves are dry, tested and in order
- [ ] The farm clip and the backup video open on the laptop

---

## Part 3. The demonstration

### Step 1. Introduce the demo (0:00, Presenter)
- **Do:** show the two phones and the admin site.
- **Say:** "This farmer, this farm and this scan are live. The neighbouring farms and the past weeks of data are
  simulated, because an outbreak needs several farms and a history."

### Step 2. Show the farmer and the farm (0:45, Farmer)
- **Do:** show the account, still waiting for approval. Open **My Farms**, show the farm, and play the 20-second clip.
- **Say:** "The farmer records their farm once. Reports are tied to it."

### Step 3. Verify the farmer (1:45, Admin)
- **Do:** open the application, tick the checks, and click **Approve as Verified Farmer**.
- **Say:** "Only verified farmers' reports count toward an outbreak."

### Step 4. Show the map before the scan (2:45, Farmer)
- **Do:** open **Map** in the **Heat** view.
- **The panel sees:** the barangay at its usual level.
- **Say:** "Two farms have reported. That is not enough to flag."

### Step 5. Scan the healthy leaf (3:15, Farmer)
- **Do:** tap **Scan** and fill the box with one leaf. The photo is taken by itself. Do not share it.
- **Say:** "Detection runs on the phone. This result stays on the phone unless the farmer shares it."

### Step 6. Scan the diseased leaf (4:15, Farmer)
- **Do:** scan it. Show the disease, the confidence and the treatment guide.
- **Say:** "The app identifies the disease. The guidance comes from reviewed references, not from the model."
- **If it reads as Healthy:** say so plainly and use the next tested leaf.

### Step 7. Share the report (5:30, Farmer)
- **Do:** tap **Share to Community**.
- **Say:** "The farmer is told what will be visible before sharing."

### Step 8. Check the scan (6:15, Admin)
- **Do:** open **Review**.
  - Confidence below 80%: compare the photo, then click **Verify**.
  - Confidence 80% or higher: show that it was verified automatically.
- **Say:** "Below 80%, a person checks the photo before it counts."

### Step 9. Review the outbreak (7:15, Admin)
- **Do:** open **Outbreaks**, find the new **Pending validation** row, and click **Review**. Show why it was flagged,
  the map, the history and the photos.
- **Say:** "Three farms against a usual level of zero. No farmer has been alerted yet."
- **If there is no row:** check that the farmer was approved and the farm is not waiting for review, then run `status`.

### Step 10. Confirm the outbreak (8:45, Admin)
- **Do:** click **Confirm outbreak**, then **Confirm and notify farmers**.
- **Say:** "The system flags. A person decides."

### Step 11. Show the alert (9:15, Neighbour)
- **Do:** hold up phone B, tap the alert in the notification shade, and show the map and the reports.
- **Say:** "It says how far the reports are from this farmer's own farm."
- **If it does not arrive:** open the **bell** in the app, then the **Push delivery log** on the admin site.
- **In a local rehearsal:** no alert pops up. Go to step 12.

### Step 12. Show the map after (10:15, Farmer)
- **Do:** open **Map** again.
- **The panel sees:** the barangay at its confirmed level.
- **Say:** "Every farmer in the app now sees the same level."

### Step 13. Close (10:45, Presenter)
- **Do:** close and take questions.
- **Do not say** "we declared an outbreak". Say "the admin confirmed a potential outbreak".

More fixes are in [If something goes wrong](DEFENSE_DEMO_PLAN.md#if-something-goes-wrong). If nothing works, play the
backup video and say that it is a recording.

**Practising without a phone or leaf?** This command replaces steps 5 to 7 with a simulated third farm:

```
node scripts/alert-scenarios.mjs scan 4 "BARANGAY" "TOWN" common_rust
```

---

## Part 4. Reset

Reset after **every** run. Once the admin confirms or rejects an outbreak, the same one is held for 14 days, so the next
demo would not raise a new review.

### Local

1. Open `.env.local` and check that `CONVEX_URL` is `http://127.0.0.1:3210`.
2. Clear all scans, levels and outbreaks. Accounts and farms stay.

   ```
   npx convex run devAccounts:resetMapData
   ```

3. To show the approval again, delete the farmer, then register again (Part 2, steps 3 to 5):

   ```
   npx convex run devAccounts:deleteAccount "{email:'farmer1@test.dev'}"
   ```

4. Repeat Part 2, steps 6 to 9.

### Shared

Follow [Reset after every rehearsal](DEFENSE_DEMO_PLAN.md#reset-after-every-rehearsal) in the plan. It removes only the
demo's outbreaks, scans and history. Then repeat Part 2, steps 6 to 9.

---

## Appendix: local-auth.mjs

Sets the sign-in keys and the test-account switches. It stops if `.env.local` is not the local backend. Tested on Linux.

```js
// Sets the sign-in keys and test switches on a LOCAL backend only. Run from CornGuard/backend.
import { exportJWK, exportPKCS8, generateKeyPair } from "jose";
import { execFileSync } from "node:child_process";
import { readFileSync } from "node:fs";
const env = readFileSync(".env.local", "utf8");
if (!/^CONVEX_URL=http:\/\/127\.0\.0\.1:3210\s*$/m.test(env) || !/^CONVEX_DEPLOYMENT=anonymous:/m.test(env))
  throw new Error("Stopped: .env.local is not the local backend.");
const keys = await generateKeyPair("RS256", { extractable: true });
const priv = (await exportPKCS8(keys.privateKey)).trimEnd().replace(/\n/g, " ");
const jwks = JSON.stringify({ keys: [{ use: "sig", ...(await exportJWK(keys.publicKey)) }] });
for (const [k, v] of [["JWT_PRIVATE_KEY", priv], ["JWKS", jwks], ["SITE_URL", "http://localhost:5173"],
  ["AUTH_ALLOW_TEST_DOMAINS", "1"], ["AUTH_DEV_CODES", "1"]]) {
  execFileSync("npx", ["convex", "env", "set", `${k}=${v}`], { stdio: ["ignore", "ignore", "pipe"] });
  console.log("set", k);
}
```
