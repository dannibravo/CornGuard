# Declaring an outbreak and referring it to the Municipal Agriculture Office

| | |
|---|---|
| Date | 2026-12-07 |
| Problem | CornGuard admins confirm outbreaks, but plant health standards give that decision to the government. The app has no step that passes a confirmed outbreak to the Municipal Agriculture Office (MAO), and no record of what the MAO found. |
| Status | **Proposed. Not built.** |
| Needs approval from | Adviser and agricultural expert (decision gate D-07, "verification requirement"), and the MAO, for how it wants to receive referrals |
| Builds on | [OUTBREAK_THRESHOLD_AND_DURATION.md](OUTBREAK_THRESHOLD_AND_DURATION.md) (when an outbreak starts and ends) and [docs/OUTBREAK_ALERT_TRIGGER.md](docs/OUTBREAK_ALERT_TRIGGER.md) (how an alert is raised today) |

## Summary

**Who declares an outbreak?** Under the international plant health glossary (IPPC ISPM 5), deciding whether a pest is
present in an area is the job of the national plant protection organization. In the Philippines that is the Bureau of
Plant Industry (BPI). Reports from farmers or apps are records that the government should check before using them. So
CornGuard should not claim to declare an outbreak. It declares a **potential outbreak**, warns farmers, and refers it to
the MAO, whose staff can check the fields.

**Proposed feature.** Two new steps after an admin confirms an outbreak:

1. **Refer to the MAO.** The admin opens a one-page outbreak report built from the review page, sends it to the MAO, and
   records when, how and to whom.
2. **Record the MAO's result.** The MAO either confirmed it after a field check, did not find it, or did not inspect.
   - If the MAO confirms it, the maps say "Confirmed by MAO".
   - If the MAO finds no outbreak, the outbreak is withdrawn: the map goes back to normal and farmers get a short
     correction.

Every Severe outbreak must be referred. Referring an alert (Moderate) is optional.

**What does not change.** Detection, the thresholds and the admin review stay as they are. Farmers are still warned as
soon as an admin confirms, so waiting for the MAO never delays a warning.

## 1. What the sources say

### 1.1 Who declares, and how

| Source | What it says | What it means for CornGuard |
|---|---|---|
| IPPC, ISPM 5 explanatory glossary (2025), "outbreak" [1] | "A recently detected pest population, including an incursion, or a sudden significant increase of an established pest population in an area [FAO, 1995; revised ICPM, 2003]". Note 11 explains that the second part means "an unusual increase in the population of an established pest". | Corn rust and blight are always present. For them, an outbreak is a sudden significant rise above the usual level, which is what the D-07 rule measures. |
| Same, "pest status" [1] | Presence or absence of a pest in an area, "as officially determined using expert judgement on the basis of current and historical pest records and other information". | Status is decided officially, by experts, from records. CornGuard's scans are records. |
| Same, note 16 [1] | Determining pest status and pest reporting are "mandatory to, and at the same time exclusive responsibilities of, the NPPOs". A pest record "may derive from various official or non-official sources", but "the NPPO should verify the information provided in pest records" before using it. | CornGuard cannot declare an official status. It should pass its records to the government, which checks them. |
| Same, "general surveillance" [1] | "An official process whereby information on pests in an area is obtained through various non-official or official sources other than surveys [CPM, 2024]". | App reports fit as one of the unofficial sources the government's surveillance can use. |
| DA-MIMAROPA (2017) [2] | The MAO reports to the Provincial Agriculture Office "[2nd day of the succeeding month]" and to the Regional Field Office "[5th day of the succeeding month]", with copies to the Regional Crop Protection Center (RCPC). The RCPC reports to BPI "every 15th day of every quarter". The offices agreed "to officially use the standard forms used by the BPI". | The MAO is where reports enter the government. The monthly report is too slow for an outbreak, so a direct referral is needed. |
| DA Western Visayas (2017), reported by BusinessWorld [3] | Farmers report to their local farmer technician or barangay agriculture chair, then "a report shall be submitted within two days to the agricultural extension worker who will validate the said report". | Checking a report in the field within days, by an extension worker, is already Philippine practice. |
| House Bill 4007, 19th Congress (2022) [4] | A proposed agency would "officially declare the appearance of a plant pest emergency in any province or region, based on determination that the pest incidence will reduce the regional production of a particular crop by at least 1% or the provincial production of a particular crop by at least 2%". It would also "involve provincial agriculturists as well as barangay-based farmers and stakeholders in crop protection networks as sources of information" (Section 6). | The government's level is above ours and is measured in lost production, which the app cannot measure. Barangay farmers are named as sources of information. |
| van den Bosch et al. (2023) [5] | Volunteers "may have a considerable false-positive and false-negative rate". The results "can be used to calculate the maximum plausible incidence of a plant disease based on reports of passive surveyors that have been verified by experts". | Having experts check volunteer reports is a recognised design. The MAO field check is that step. |
| Brown et al. (2020) [6] | Citizen and app reports need expert validation. | The same. Already cited in the method document. |

### 1.2 What the sources do not give

- **Numbers for corn.** None of these sources sets an outbreak threshold for corn leaf diseases. The thresholds stay as
  proposed in D-07.
- **How an MAO should answer an app.** No source says this. We have to ask the MAO (section 7).
- **The official forms.** The DA-BPI rice surveillance protocol [7] probably has the official forms and reporting flow,
  but its website (pestrisk.da.gov.ph) could not be reached on 2026-12-05 or 2026-12-07.
- **How other maps confirm an area.** Corn ipmPIPE, a US corn disease map, shows confirmed counties but does not publish
  how a county is confirmed, so it is not used here.

## 2. What the app does today

| Step | Today | Gap |
|---|---|---|
| Detect | Moderate or Severe is calculated, a review is opened and the admins are emailed | None |
| Confirm | An admin confirms (optional remarks) or rejects (reason required). Farmers are notified once. | The push title says "Confirmed outbreak", which sounds like an official declaration |
| Tell the government | Nothing is recorded. "MAO informed" appears only as an example in the remarks box (`admin-web/src/pages/OutbreakReviewPage.tsx:154`). The Weekly Reports export gives the MAO routine weekly counts, not single outbreaks. For clusters without a baseline, the admin is told to "contact the Municipal Agriculture Office", but there is no place to record it. | **No referral step and no record** |
| Government result | Not stored | **Missing** |
| A wrong outbreak | A confirmed outbreak cannot be withdrawn. It stays confirmed for 14 days (`CONFIRMATION_MS`). | **No correction** |

## 3. Proposed feature

### 3.1 The steps

| Step | What happens | Who | Map label |
|---|---|---|---|
| 1. Detected | Unchanged | Automatic | Under review |
| 2. Confirmed by CornGuard | Unchanged. Farmers are warned once. | Admin | Level colour, "Confirmed by CornGuard" |
| 3. Referred to the MAO | The admin sends the report and records the date, method, office and person | Admin | Same as step 2. The admin list shows "Awaiting MAO". |
| 4a. Confirmed by the MAO | The MAO or its extension worker checked the farms and found the outbreak | Admin records the result | Level colour, "Confirmed by MAO" with the date |
| 4b. Not confirmed by the MAO | The MAO checked and found no outbreak | Admin records the result, with what the MAO found | **Withdrawn.** Normal colours. Farmers get a correction. |
| 4c. No field check | The MAO received the report but did not inspect | Admin records the result | Same as step 2 |

**Rules**

- **Which outbreaks are referred.** Every confirmed Severe outbreak must be referred: the admin list shows it as "To
  refer" until it is. A confirmed alert (Moderate) may be referred. Pending, rejected and expired ones cannot be.
- **Follow-up.** If there is no result 7 days after the referral, the list shows "No reply after 7 days" and the admin
  can log a follow-up, such as a call or visit. 7 days is a development value. The Western Visayas practice is
  validation within 2 days.
- **The MAO never delays the warning.** Farmers are warned at step 2, as they are today.
- **Changing a result.** "No field check" can later change to confirmed or not confirmed, if the MAO inspects later.
  Confirmed and not confirmed are final.
- **Withdrawal works like a rejection.** The area is not flagged again for 14 days unless more farms report than at the
  MAO's check (the existing `REJECTION_HOLD_MS` rule). The correction is sent once, and only if farmers were warned.
- **Alerts that become outbreaks.** If an alert that was already referred is later confirmed as Severe, that is a new
  outbreak and is referred again. Its report notes the earlier referral.
- **Every step is logged** with the admin and the time, like scan verifications are today.

### 3.2 The outbreak report

The report is a print-friendly page in the admin site. The admin saves it as a PDF from the browser, or prints it. It
should fit on one page where possible.

| Part | Content | Taken from |
|---|---|---|
| Heading | "CornGuard potential outbreak report. Not an official declaration." Report number and date. | Outbreak record |
| Where and what | Barangay, municipality, disease, level | Outbreak record |
| Why it was flagged | Farms and farmers in the last 7 days, against the usual farms per week. The threshold, and whether the usual level is the barangay's own or borrowed from nearby barangays. | `trigger` and current stats |
| CornGuard review | Confirmed by (admin's name), date, remarks | Outbreak record |
| Weekly history | Farms per week for the last 12 weeks and the current 7 days | Same data as the review page |
| Map | Barangay outline and the verified scans | Same as the review page |
| Scans | Verified scans of the last 7 days: date, farm, farmer's profile name, coordinates, AI confidence, small photo | Review page evidence, verified and counted only |
| What we ask | Please check the farms listed and tell us whether you found the outbreak, did not find it, or could not inspect, and on what date | Fixed text |
| Contact | The admin's name and email | Signed-in admin |

**Privacy.** The report shows only what a shared report already shows to every signed-in farmer on the Outbreak Map:
the farmer's profile name, the farm, the location and the photo (`backend/convex/lib/mapPrivacy.ts`). It never shows an
email, phone number or account id, and it leaves out unverified and rejected scans.

But the app tells farmers that sharing puts their report on the map. It does not say the report may go to the MAO.
Because the MAO is a new recipient, one sentence should be added next to the Share button (section 4.8) before this
goes live. The adviser should check whether that is enough under the Data Privacy Act of 2012 (RA 10173). We have not
checked the law in detail.

### 3.3 Farmer messages

| Message | Today | Proposed |
|---|---|---|
| Severe, title | "Confirmed outbreak: {disease} in {barangay}" | "Outbreak warning: {disease} in {barangay}" |
| Severe, ending | "Confirmed by CornGuard admins on {date}." | "Confirmed by CornGuard admins on {date}. The Municipal Agriculture Office will be asked to check it." |
| Moderate, title | "Confirmed: {disease} cases rising in {barangay}" | "Alert: {disease} cases rising in {barangay}" (the D-07 naming) |
| New: correction | None | Title "Update: {disease} in {barangay}". Text: "The Municipal Agriculture Office checked the farms on {date} and did not find an outbreak. Keep checking your crops as usual." |
| MAO confirmed | None | No push, so farmers are not alerted twice for the same outbreak. The map shows "Confirmed by MAO". |

### 3.4 Why the MAO

- In the reporting chain above, the MAO is where reports enter the government. The RCPC and BPI receive them through it.
- The MAO has the extension workers who can visit the farms.
- CornGuard works at barangay level in a few municipalities. The MAO is the office that covers that area.

If the MAO asks for it, the report can also be copied to the Provincial Agriculture Office or the RCPC.

## 4. Proposed code changes

Paths are under `CornGuard/`. The changes follow the patterns already in the code:

- the rules go in `lib/` with no Convex imports, and are unit-tested in `scripts/`
- admin functions start with `requireAdmin`
- the audit log is a table whose rows are never changed

### 4.1 Database (`backend/convex/schema.ts`)

New values:

```ts
export const outbreakStatus = v.union(
  v.literal("pending"), v.literal("confirmed"), v.literal("rejected"), v.literal("expired"),
  v.literal("withdrawn"), // confirmed, then the MAO found no outbreak (lib/outbreakReferral.ts)
);
export const maoResult = v.union(
  v.literal("confirmed"),      // the MAO checked the farms and found the outbreak
  v.literal("not_confirmed"),  // checked and found none: the outbreak is withdrawn
  v.literal("no_field_check"), // received but not inspected; can change later
);
export const referralMethod = v.union(
  v.literal("email"), v.literal("letter"), v.literal("phone"), v.literal("in_person"), v.literal("other"),
);
```

New fields on `outbreaks`. These hold the current state, which the maps and lists read:

```ts
    // MAO referral (lib/outbreakReferral.ts). The full history is in outbreakMaoEvents.
    referredAt: v.optional(v.number()),
    maoOffice: v.optional(v.string()),            // e.g. "MAO Valencia City"
    maoResult: v.optional(maoResult),
    maoResultAt: v.optional(v.number()),          // date of the MAO's check or reply
    withdrawnAt: v.optional(v.number()),
    /** Farms in the area when it was withdrawn (it is flagged again early only with more). */
    farmsAtWithdrawal: v.optional(v.number()),
    /** When farmers were sent the correction; set once. */
    withdrawalAnnouncedAt: v.optional(v.number()),
```

New table:

```ts
  // Log of one outbreak's referral to the MAO. Rows are never changed or deleted (like verificationEvents).
  outbreakMaoEvents: defineTable({
    outbreakId: v.id("outbreaks"),
    kind: v.union(v.literal("referred"), v.literal("follow_up"), v.literal("result")),
    method: v.optional(referralMethod),
    office: v.optional(v.string()),
    contactName: v.optional(v.string()),
    contactPosition: v.optional(v.string()),
    result: v.optional(maoResult),
    eventDate: v.number(),   // when it happened (the admin may log it later)
    note: v.optional(v.string()),
    actorId: v.id("users"),
    at: v.number(),          // when it was logged
  }).index("by_outbreakId", ["outbreakId"]),
```

The history goes in its own table, not in a list on the outbreak, because the number of follow-ups is open and the
Convex guidelines advise against lists that keep growing inside one record. All new fields are optional, so existing
records need no migration and read as "not referred".

### 4.2 Referral rules (new: `backend/convex/lib/outbreakReferral.ts`)

```ts
// Referral of a confirmed outbreak to the MAO: pure rules, no Convex imports
// (scripts/outbreak-referral.test.mts).
import type { AlertLevel, OutbreakStatus } from "./outbreakValidation";

export type MaoResult = "confirmed" | "not_confirmed" | "no_field_check";
export type ReferralRow = {
  status: OutbreakStatus; level: AlertLevel; referredAt?: number; maoResult?: MaoResult;
};
export type ReferralState =
  | "not_applicable"   // pending, rejected or expired
  | "optional"         // confirmed alert, not referred
  | "to_refer"         // confirmed Severe, not referred
  | "awaiting" | "overdue"
  | "mao_confirmed" | "no_field_check" | "withdrawn";

const DAY_MS = 24 * 60 * 60 * 1000;
/** No reply after this long: the admin is asked to follow up. Development value (D-07). */
export const MAO_FOLLOW_UP_MS = 7 * DAY_MS;

export function referralState(o: ReferralRow, now: number): ReferralState {
  if (o.status === "withdrawn") return "withdrawn";
  if (o.status !== "confirmed") return "not_applicable";
  if (o.maoResult === "confirmed") return "mao_confirmed";
  if (o.maoResult === "no_field_check") return "no_field_check";
  if (o.referredAt === undefined) return o.level === "severe" ? "to_refer" : "optional";
  return now - o.referredAt >= MAO_FOLLOW_UP_MS ? "overdue" : "awaiting";
}

export const canRefer = (o: ReferralRow) => o.status === "confirmed" && o.referredAt === undefined;

/** A result is recorded once, except "no field check", which a later inspection can replace. */
export const canRecordResult = (o: ReferralRow) =>
  o.status === "confirmed" && o.referredAt !== undefined &&
  (o.maoResult === undefined || o.maoResult === "no_field_check");
```

### 4.3 Validation rules (`backend/convex/lib/outbreakValidation.ts`)

- `OutbreakStatus` gains `"withdrawn"`.
- `OutbreakDecision` gains `withdrawnAt`, `farmsAtWithdrawal`, `maoResult` and `maoResultAt`. `toDecision` in
  `outbreakAlerts.ts` copies them.
- `confirmedLevel` does not change. It only reads `"confirmed"` records, so a withdrawn outbreak stops counting at once
  and the map drops back to normal.
- `heldByRejection` also holds after a withdrawal. Without this, the next recompute would open a new review straight
  away, because the counts are still high.

```ts
/** When an outbreak was decided against, and the farms at that time, or null. */
function decidedAgainst(r: OutbreakDecision): { at: number; farms?: number } | null {
  if (r.status === "rejected") return { at: r.reviewedAt ?? 0, farms: r.farmsAtReview };
  if (r.status === "withdrawn") return { at: r.withdrawnAt ?? 0, farms: r.farmsAtWithdrawal };
  return null;
}

export function heldByRejection(rows: OutbreakDecision[], level: AlertLevel, farms: number, now: number): boolean {
  return rows.some((r) => {
    const d = decidedAgainst(r);
    return d !== null && d.at >= now - REJECTION_HOLD_MS &&
      RANK[r.level] >= RANK[level] && farms <= (d.farms ?? Number.POSITIVE_INFINITY);
  });
}
```

**Depends on the D-07 fix.** A confirmation still expires after 14 days (section 2.1 of
[OUTBREAK_THRESHOLD_AND_DURATION.md](OUTBREAK_THRESHOLD_AND_DURATION.md)). Until that is fixed, the "Confirmed by MAO"
label would disappear with it. The confirmation should last until the outbreak is closed (D-07, section 5.5).

### 4.4 Backend functions (new: `backend/convex/maoReferrals.ts`)

These go in a new file so `admin.ts` (750 lines) doesn't keep growing. All are admin-only.

| Function | Type | What it does |
|---|---|---|
| `referOutbreak` | mutation | Takes the outbreak, method, office, contact name and position (optional), date and note. Checks `canRefer`. Sets `referredAt` and `maoOffice` and logs a `referred` event. |
| `logFollowUp` | mutation | Takes the outbreak, method, date and a note (required). Allowed while waiting for a result or after "no field check". Logs a `follow_up` event. |
| `recordMaoResult` | mutation | Takes the outbreak, result, date and note. The note is required for "not confirmed" (at least 5 characters, like a rejection). Checks `canRecordResult`. For "not confirmed": sets status `withdrawn`, `withdrawnAt` and `farmsAtWithdrawal`, and schedules the correction. Logs a `result` event. |
| `referralLog` | query | The events of one outbreak, with the admins' names, for the review page |
| `outbreakReport` | query | Only the data printed on the report (section 3.2): verified scans of the last 7 days, profile names, and no account ids or contact details |

`outbreakReport` is a separate query, so the report cannot show more than it should. `admin.outbreakReview` returns
farmer ids and unverified scans, which the report must not include.

Dates entered by the admin must not be in the future. A result cannot be dated before the referral.

```ts
export const recordMaoResult = mutation({
  args: { outbreakId: v.id("outbreaks"), result: maoResult, resultOn: v.number(), note: v.optional(v.string()) },
  handler: async (ctx, args) => {
    const admin = await requireAdmin(ctx);
    const o = await ctx.db.get(args.outbreakId);
    if (!o || !canRecordResult(o)) throw new ConvexError("A result can't be recorded for this outbreak.");
    const now = Date.now();
    if (args.resultOn > now || args.resultOn < (o.referredAt ?? 0)) throw new ConvexError("Check the date.");
    const note = args.note?.trim() || undefined;
    if (args.result === "not_confirmed" && (note?.length ?? 0) < 5) {
      throw new ConvexError("Write what the MAO found (at least 5 characters).");
    }
    if (args.result === "not_confirmed") {
      const stats = await ctx.db.query("barangayDiseaseStats").withIndex("by_area_disease", (q) =>
        q.eq("barangay", o.barangay).eq("municipality", o.municipality).eq("diseaseCode", o.diseaseCode)).unique();
      await ctx.db.patch(o._id, {
        maoResult: "not_confirmed", maoResultAt: args.resultOn,
        status: "withdrawn", withdrawnAt: now, farmsAtWithdrawal: stats?.distinctFarms ?? 0,
      });
      await ctx.scheduler.runAfter(0, internal.outbreakAlerts.sendWithdrawal, { outbreakId: o._id });
    } else {
      await ctx.db.patch(o._id, { maoResult: args.result, maoResultAt: args.resultOn });
    }
    await ctx.db.insert("outbreakMaoEvents", {
      outbreakId: o._id, kind: "result", result: args.result, eventDate: args.resultOn, note,
      actorId: admin._id, at: now,
    });
  },
});
```

### 4.5 Farmer notifications (`backend/convex/outbreakAlerts.ts`)

- Change the titles in `TEMPLATES`, and the "Confirmed by CornGuard admins on {date}." line in `sendOutbreak`, to the
  wording in section 3.3.
- Add `sendWithdrawal`, an internal mutation like `sendOutbreak`. It runs only if the outbreak is withdrawn, farmers
  were warned (`announcedAt` is set) and no correction has been sent yet (`withdrawalAnnouncedAt` is not set). It uses
  the same recipients (`recipientsFor`), with type `outbreak_update`, and then sets `withdrawalAnnouncedAt`.
- The Android app shows unknown notification types on its general channel (`CornGuardMessagingService.kt`: `else ->
  Level.NONE`), so older app versions still show the correction. Adding `TYPE_OUTBREAK_UPDATE` to `AppNotification.kt`
  is optional.

### 4.6 Maps

| File | Change |
|---|---|
| `backend/convex/outbreakAlerts.ts` (`validationIndex`) | Also return `maoConfirmedAt`: the `maoResultAt` of a still-confirmed record whose `maoResult` is `"confirmed"`, else `null` |
| `backend/convex/barangayStats.ts` (`getAllStats`) | Add `maoConfirmedAt` to each row. It is a new field, so older apps ignore it. |
| `admin-web/src/pages/MapPage.tsx` (popup, about line 1408) | Show " · confirmed by MAO" in place of " · confirmed" when it is set |
| `android/app/src/main/assets/map/outbreak-map.html` | Under the level in the barangay popup: "Confirmed by the Municipal Agriculture Office ({date})". Keep both maps in sync. |

A withdrawn outbreak needs no map change: `confirmedLevel` ignores it, so the level shown goes back to normal.

### 4.7 Admin site

| File | Change |
|---|---|
| `admin-web/src/pages/OutbreaksPage.tsx` | Add `withdrawn` to `STATUS_LABEL` ("WITHDRAWN (MAO)") and `STATUS_BADGE`. Add a "To refer" tab (Severe not yet referred, or with no reply after 7 days), with a count. Add an "MAO" column showing the referral state. Add one paragraph about referral to the help text. |
| `admin-web/src/pages/OutbreakReviewPage.tsx` | Add a "Municipal Agriculture Office" section below Decision for confirmed and withdrawn outbreaks. It shows the state, an "Open report" link, the forms to refer, log a follow-up and record the result, and the event log. "Not confirmed" opens a `ConfirmDialog`: "Farmers in {barangay} and the bordering barangays will get a correction. This can't be undone." Remove "MAO informed" from the remarks example. |
| New: `admin-web/src/pages/OutbreakReportPage.tsx` | Route `/outbreaks/:outbreakId/report` in `admin-web/src/main.tsx`. Reads `maoReferrals.outbreakReport`, with a "Print or save as PDF" button (`window.print()`). Print styles hide the sidebar. |
| `backend/convex/admin.ts` | `listOutbreaks` and `outbreakReview` also return `referredAt`, `maoOffice`, `maoResult`, `maoResultAt` and `withdrawnAt`. The `status` filter accepts `withdrawn` automatically, because it uses `outbreakStatus`. |

### 4.8 Android app

| File | Change |
|---|---|
| `res/values/strings.xml`: `result_share_location_farm`, `result_share_location_phone`, `onboarding_09_body` | Add: "If an outbreak is confirmed, these reports may be sent to your Municipal Agriculture Office so it can check the farms." |
| `assets/map/outbreak-map.html` | The label in section 4.6 |
| `AppNotification.kt`, `CornGuardMessagingService.kt` | Optional: an `outbreak_update` type with its own icon |

### 4.9 Tests

| File | Cases |
|---|---|
| New: `backend/scripts/outbreak-referral.test.mts` (add it to `test:rules` in `backend/package.json`) | `referralState` for each state. Overdue at exactly 7 days. `canRefer` refuses a second referral and anything not confirmed. `canRecordResult` allows "no field check" to change to "confirmed" but refuses any change after "confirmed" or "not confirmed". |
| `backend/scripts/outbreak-validation.test.mts` | A withdrawn outbreak is ignored by `confirmedLevel`. `heldByRejection` holds for 14 days, unless farms rise above `farmsAtWithdrawal`. `nextPendingAction` returns "none" while held. |
| `backend/scripts/smoke-test.mjs` | End to end: confirm a Severe outbreak, refer it, record "not confirmed". The map shows Mild, the correction is sent once, and no new review opens. Second run: record "confirmed", and `getAllStats` returns `maoConfirmedAt`. |

### 4.10 Documents to update when it is built

- `docs/OUTBREAK_DETECTION_METHOD.md`, section 2.1: add the referral step and the withdrawal.
- `docs/OUTBREAK_ALERT_TRIGGER.md`: add the referral after step 8.
- `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md`: record the decision under D-07.
- Move this file to `docs/`.

### 4.11 Build order

1. Database, rules and their tests. Nothing visible changes.
2. Backend functions, the report query and the report page.
3. The referral section on the review page, and the "To refer" tab.
4. Map labels, the new message wording and the correction.
5. The sentence by the Share button. This must be live before the first real referral, because it changes what
   farmers agree to when they share.

**Later, if the MAO wants it.**

- **Phase 2:** a list of MAO contacts per municipality, and an "Email report" button that uses `sendEmail.ts`.
- **Phase 3:** accounts for MAO staff to record the result themselves. This needs the technician role decision (D-02).

## 5. Worked example

Common Rust in Barangay A, which usually has 2 farms a week with it.

| Day | Event | Admin site | Farmer map | Farmers get |
|---|---|---|---|---|
| 0 | 7 farms in 7 days: Severe | Pending validation | Under review | Nothing |
| 0 | An admin confirms it | Confirmed, To refer | Red, Severe | Outbreak warning |
| 1 | The admin prints the report, hands it to the MAO and logs the referral | Awaiting MAO | Red | Nothing |
| 8 | No reply yet | No reply after 7 days | Red | Nothing |
| 8 | The admin calls the MAO and logs a follow-up | Awaiting MAO | Red | Nothing |
| 10 | The extension worker visited 4 of the farms on day 9 and found rust. The admin records "confirmed", dated day 9. | Confirmed by MAO | Red, "Confirmed by MAO" | Nothing |

**If the MAO had found something else**, for example nutrient deficiency, not rust: the admin records "not confirmed"
with what the MAO found. The outbreak is withdrawn, the map goes back to normal, and farmers get the correction. The
area is not flagged again for 14 days unless more than 7 farms report.

## 6. Limitations

- **The MAO may not answer, or may have no staff to inspect.** The outbreak then stays "Confirmed by CornGuard". The
  warning rests on the admin review alone, as it does today.
- **The admin enters the MAO's result by hand.** Nothing checks that the MAO said it. The log records who entered it.
- **A field check covers a few farms on one day.** A "not confirmed" result withdraws the outbreak for the whole
  barangay. That is why the hold lasts only 14 days and lifts if more farms report.
- **A correction is a second message about the same outbreak.** We think it is worth sending, because farmers who
  believe there is an outbreak may spray when they don't need to.
- **"Confirmed by MAO" is still not an official BPI declaration.** The label says who checked it, nothing more.

## 7. Questions

**For the MAO**

| # | Question | Our proposal | Answer |
|---|---|---|---|
| 1 | How do you want to receive a referral (email, printed letter, in person), and who should receive it? | A printed or PDF report, delivered by the admin | |
| 2 | Do you use a BPI form for pest reports that we should fill in instead? | Our one-page report | |
| 3 | Can an extension worker check the farms, and how soon? | Within 7 days | |
| 4 | Do you want alerts (Moderate) too, or only outbreaks (Severe)? | Severe always, alerts if we choose | |
| 5 | Should we copy the Provincial Agriculture Office or the RCPC? | No, the MAO forwards it | |

**For the adviser and the expert**

| # | Question | Our proposal | Answer |
|---|---|---|---|
| 6 | Should a "not confirmed" result withdraw the outbreak and send farmers a correction? | Yes | |
| 7 | Can the farmer message change from "Confirmed outbreak" to "Outbreak warning"? | Yes | |
| 8 | Is the added sentence by the Share button enough notice under the Data Privacy Act? | Needs checking | |

**Approval**

| Name | Position | Decision | Date |
|---|---|---|---|
| | Adviser | | |
| | Agricultural expert | | |
| | Municipal Agriculture Office | | |

## References

"Read" means we opened the source and checked the quoted text. Check the others before citing them in the paper.

1. IPPC Secretariat (2025). *Explanatory document on ISPM 5 (Glossary of Phytosanitary Terms).* FAO on behalf of the
   Secretariat of the International Plant Protection Convention.
   https://assets.ippc.int/static/media/files/publication/en/2025/10/ISPM5_ExplanatoryDocument_AnnotatedGlossary_2025Version.pdf.
   **Read**: the entries "outbreak", "incursion", "pest status", "pest record" and "general surveillance", and notes 11
   and 16.
2. Respicio, B. Z. (2017, March 15). *Strengthening the force against harmful pests.* Department of Agriculture,
   Regional Field Office MIMAROPA.
   https://mimaropa.da.gov.ph/media-resources/news-and-events/strengthening-the-force-against-harmful-pests. **Read.**
   This is one region's workshop in 2017. National rules may differ.
3. BusinessWorld (2017, June 15). *Agri dep't urges rapid reporting of crop pests.*
   https://www.pressreader.com/philippines/business-world/20170615/281715499601922. **Not opened.** The quote comes from
   a search result. Open it before citing.
4. House of Representatives of the Philippines (2022). *House Bill No. 4007: Philippine Crop Protection Act.* 19th
   Congress, First Regular Session. https://docs.congress.hrep.online/legisdocs/basic_19/HB04007.pdf. **Read**
   (Section 6, "Powers and Functions", and Section 10). It is a filed bill. We did not check whether it passed.
5. van den Bosch, F., McRoberts, N., Bourhis, Y., Parnell, S., & Hassall, K. L. (2023). The value of volunteer
   surveillance for the early detection of biological invaders. *Journal of Theoretical Biology, 560*, 111385.
   https://doi.org/10.1016/j.jtbi.2022.111385. **Read**: the abstract, in the accepted manuscript at
   https://wrap.warwick.ac.uk/172457/.
6. Brown, N., Pérez-Sierra, A., Crow, P., & Parnell, S. (2020). The role of passive surveillance and citizen science in
   plant health. *CABI Agriculture and Bioscience, 1*, 17. https://doi.org/10.1186/s43170-020-00016-5. **Not rechecked
   here.** Taken from `docs/OUTBREAK_DETECTION_METHOD.md`.
7. Bureau of Plant Industry, PhilRice and IRRI (2020). *Philippine Pest Surveillance and Early Warning Protocol for
   Rice* (2nd ed.). https://pestrisk.da.gov.ph/?p=1158. **Not read.** The site could not be reached on 2026-12-05 or
   2026-12-07.
8. IPPC / FAO (2021). ISPM 8, *Determination of pest status in an area.* https://www.ippc.int/en/publications/612/.
   **Only the summary page was read.** The full English text could not be opened.
