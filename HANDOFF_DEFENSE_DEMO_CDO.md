# Handoff: outbreak simulation in Cagayan de Oro

| | |
|---|---|
| For | The CornGuard team |
| Written | 2026-12-16, about 23:00 |
| Status | **Replaced on 2026-12-17 by [DEMO_DAY_GUIDE.md](DEMO_DAY_GUIDE.md).** Kept as a record of the first plan; do not follow the steps below. |
| What changed | The disease is common rust, the diseased farms are "atonity" and "Malasab", and the script commands are different |

This covers one run of the defense demo at a site **outside Bukidnon**. The general plan, the script for the presenter
and the panel questions are in [DEFENSE_DEMO_PLAN.md](DEFENSE_DEMO_PLAN.md) and
[DEFENSE_DEMO_STEP_BY_STEP.md](DEFENSE_DEMO_STEP_BY_STEP.md).

## What we are simulating

Two simulated farms have already reported a disease. Marc scans a diseased leaf, which makes a third farm. The system
flags a potential outbreak, the admin confirms it, and Marc's and Fabio's phones receive the real push notification.

## Setup

| Item | Value |
|---|---|
| Demo site | 8.486285, 124.657411 (USTP campus, Cagayan de Oro) |
| Area, exact spelling | `Barangay 26 (Pob.)`, `City of Cagayan De Oro` |
| Phone 1, live farmer | Marc. Farm "damang", about 50 m from the site |
| Phone 2, nearby farmer | Fabio. Farm "rocky", about 0.4 km from "damang" |
| Phone 3, boundary test | Ligue. **Walk with GPS** only. No farm saved at the site yet |
| Simulated farm 1 | `demo@cornguard.app`, centre 8.486285, 124.650145 |
| Simulated farm 2 | `demo3@cornguard.app`, centre 8.486285, 124.661044 |
| Admin steps | Alvin Tinoy, on `ADY-117` |
| Commands | Run on `ADY-117` only, against the shared backend, after Marc's go-ahead |

The area must match phone 1's farm exactly, because reports are counted by barangay and municipality name. Lapasan was
the first choice, but phone 1's farm was saved as Barangay 26.

The real email addresses are left out because this repository is public. Ask Marc.

## Done

- [x] Both phone accounts are registered and can receive push (**App push** = Yes on the admin site, **Users**).
- [x] Both phone farms are saved, and neither is waiting for an overlap review.
- [x] Marc's account counts toward outbreaks: its earlier verified report still shows on the admin map, which leaves
      out accounts that do not count.
- [x] The four farms are far enough apart not to overlap, and all are within the 2 km alert distance.
- [x] The setup script `cdo-demo.mjs` is drafted. It is on `ADY-117` only, **not in this repository**. Only its offline
      plan mode has been run.

## Next steps

1. On the admin site, **Users**, check that **App push** is still Yes for both phones. Use two phones: signing in to
   the second account on the same phone turns push off for the first.
2. On `ADY-117`, copy `cdo-demo.mjs` from the `cornguard-demo` folder in the user's home folder to
   `CornGuard/backend/scripts/` (do not commit it). It must be there to find the backend address. After Marc's
   go-ahead, run it from `CornGuard/backend`. The simulated reports count for 7 days from this moment, so run it on the
   day of the demo or shortly before:

   ```
   node scripts/cdo-demo.mjs setup "Barangay 26 (Pob.)" "City of Cagayan De Oro" --go
   ```

   It must end with **READY**: for each disease, 2 farms this week, 12 past scans, moderate at 3 farms and no open
   review. Do not scan before that.
3. Phone 1: within 100 m of "damang", scan a diseased leaf and tap **Share to Community**.
4. Admin: if the confidence is below 80%, check the photo under **Review** and verify it.
5. Admin: open the pending row under **Outbreaks** and confirm it. **This sends real notifications.**
6. Check that phones 1 and 2 both received the alert.
7. Reset, then do one full rehearsal before the panel.

## Reset after each run

Run from `CornGuard/backend`. These commands delete data on the shared backend. A person runs 1 and 2 by hand.

1. The outbreak, with the id from the address of its review page:

   ```
   npx convex run outbreakAlerts:deleteOutbreaks "{outbreakIds:['ID']}"
   ```

2. Each live scan shared from phone 1:

   ```
   npx convex run devAccounts:deleteRecord "{recordId:'ID'}"
   ```

3. The simulated scans and farms:

   ```
   node scripts/cdo-demo.mjs reset "Barangay 26 (Pob.)" "City of Cagayan De Oro" --go
   ```

The phone accounts and their farms stay. Run the setup again before the next run.

## Things to know

- **Others may be alerted.** Anyone with a farm within 2 km of a report gets the alert, or within 5 km for common rust.
  Dave's farm in Bulua is about 4 to 5 km away, so tell Dave before confirming a common rust outbreak.
- **No colour on the map.** The map only has Bukidnon boundaries, so Barangay 26 is not coloured. Show the farms instead.
- **Tell the panel** that Cagayan de Oro is outside the study area and is used for this simulation only, and that the
  neighbouring farms and past reports are simulated.
- **The existing scripts do not work here.** `alert-scenarios.mjs` and `devAccounts:seedAreaHistory` accept only
  Bukidnon barangays. That is why a separate script was written.
- **This differs from the demo plan.** The plan says to count an outside farm in a Bukidnon barangay. This run uses the
  real Cagayan de Oro barangay instead.

## App problem found

On **Enter coordinates** and **Draw polygon**, a farm cannot be saved when the online place lookup returns no barangay.
This happens on the USTP campus.

- The screen says to type the barangay, municipality and province, but it has no fields for them.
- **Save farm** looks active but does nothing (`FarmCoordinatesFragment.kt`, `updateSaveEnabled()` and `save()`).

**Workaround:** move the farm slightly until the app shows a barangay, or use **Walk with GPS**, where the area can be
typed. Not fixed yet.

## Still open

- [ ] Who presents each part, and the time of the defense.
- [ ] Whether phone 3 is needed on the day.
