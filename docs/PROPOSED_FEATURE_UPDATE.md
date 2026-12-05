# Proposed feature update: stricter scan review

| | |
|---|---|
| Date | 2026-12-04 |
| Status | **Built on `develop` (2026-12-04) as a development value. Not approved yet:** the decisions in section 9 are still open. |
| Affects | Backend, admin website, Android app |
| Evidence | [SCAN_REVIEW_THRESHOLD.md](SCAN_REVIEW_THRESHOLD.md) |
| Needs approval from | Agricultural expert or adviser (decision gate D-07), and the team |

## 1. Summary

Today a shared scan with a recent photo is verified automatically at 60% confidence and counts toward outbreaks with no
person checking it. In our test of the current model (v5), about 1 in 10 of those scans was wrong.

We propose four changes:

| # | Change | Who notices |
|---|---|---|
| 1 | Raise the automatic verification cutoff from 60% to **80%** | Admins, farmers |
| 2 | Show farmers two separate messages: "retake the photo" and "an admin will check this" | Farmers |
| 3 | Show admins **why** each scan is waiting for review | Admins |
| 4 | Add a short disease comparison guide to the Review page | Admins |

The disease model, the corn/not-corn check (50%) and the outbreak rules do not change.

## 2. Problem

1. **Wrong scans can count toward outbreaks.** At 60%, 5 of the 49 test scans that passed were wrong (10.2%).
2. **The cutoff is out of date.** It was set in October 2026 for an earlier model.
3. **Admins don't see why a scan is waiting.** It could be low confidence, a missing photo or an old scan, and the list
   does not say which.
4. **Admins get no help telling diseases apart.** The page says to reject a scan that "shows a different disease", but
   not how to recognise one.

## 3. Proposed changes

### 3.1 Raise the cutoff to 80%

A shared scan is verified automatically only if **all** of these are true:

- confidence is **80% or higher** (now 60%)
- it has a photo (no change)
- it was captured within the last 14 days (no change)

Every other shared scan waits for an admin.

| Result on 56 test images | 60% (now) | 80% (proposed) |
|---|---|---|
| Wrong among automatically verified scans | 5 of 49 (10.2%) | 1 of 35 (2.9%) |
| Wrong results caught by review | 5 of 10 | 9 of 10 |
| Scans an admin must review | 7 of 56 (12%) | 21 of 56 (38%) |

The sample is small, so these figures are estimates. The evidence document gives the ranges and limitations.

### 3.2 Two separate messages for farmers

The app uses one cutoff for two messages: "retake the photo" and "an admin checks this". If that cutoff simply moved to
80%, three times as many test scans would be told to retake (21 instead of 7), including many correct ones. We propose
separating them:

| Confidence | Label | Message | Retake button |
|---|---|---|---|
| 80% or higher | High confidence | None | No |
| 60–79% | Medium confidence | **New:** "If you share this, an admin checks it before it counts on the map." | No |
| Below 60% | Low confidence | Same as now: "Not sure. Retake the photo closer to one leaf, in good light. If you share this, an admin checks it before it counts on the map." | Yes |

The farmer still gets a result and treatment guidance at every level.

### 3.3 Show why a scan is waiting

Add the reason to each scan in the "Awaiting review" list. A scan can have more than one.

| Reason shown | When |
|---|---|
| Low confidence | Below 80% |
| No photo | Shared without a photo |
| Old scan | Captured more than 14 days before it was shared |

```
PHOTO   MODEL SAYS             CONFIDENCE   FARMER     AREA         WHY IT'S HERE
[img]   Northern Leaf Blight   72%          J. Cruz    Brgy. 1      [Low confidence]
[ – ]   Common Rust            91%          A. Reyes   Poblacion    [No photo]
```

### 3.4 Disease comparison guide

Add a section to the Review page that opens on click, like "How validation works" on the Outbreaks page:

```
(?) How to tell the diseases apart  >

  Common Rust            Small, raised, reddish-brown bumps with powdery spores
  Northern Leaf Blight   Large, flat, tan, cigar-shaped lesions that cross the veins
  Gray Leaf Spot         Narrow, flat, rectangular lesions bounded by the veins

  Not clear enough to tell? Don't verify it. Leave it waiting or ask an agriculturist.
```

An agriculturist should approve this wording before release.

## 4. Not included

- **Retraining the model.** The team has already decided against this for now.
- **Changing the corn/not-corn check.** It stays at 50% until it is tested on new field photos.
- **Changing outbreak rules or score weights.** Scans at 60–79% keep their lower weight of 0.6, but count only after an
  admin verifies them.
- **Detecting more diseases, pests or nutrient problems.**

## 5. Technical changes

Paths are under `CornGuard/` unless they start with `docs/`. No database change is needed, because the review reasons can
be worked out from fields that are already stored.

| Part | File | Change |
|---|---|---|
| Backend | `backend/convex/diagnosisRecords.ts` | `AUTO_VERIFY_CONFIDENCE` from 0.6 to 0.8. Replace the outdated comment. |
| Backend | `backend/convex/admin.ts` (`listRecords`) | Return the review reasons for each waiting scan, using the same constants as the sharing rule |
| Backend | `backend/scripts/smoke-test.mjs` | Update the 60% checks. Add cases at 79%, 80% and for each review reason. |
| Admin | `admin-web/src/pages/ModerationPage.tsx` | New reason column, comparison guide, and 80% in the note |
| Admin | `admin-web/src/components/VerificationHistoryModal.tsx` | Remove the number from "Verified automatically (≥ 60 % …)", since older entries used 60% and new ones will use 80% |
| App | `android/.../model/ConfidenceBand.kt` | Split the cutoff: retake below 0.60, review below 0.80 |
| App | `android/.../ui/result/ResultBottomSheet.kt`, `res/values/strings.xml` | Show the new message for medium confidence |
| App | `android/.../model/ConfidenceBandTest.kt` | Test both cutoffs |
| Docs | `android/README.md`, `docs/TESTING_GUIDE.md` | Replace the 60% auto-verify descriptions and add the new test steps |

## 6. Release order

1. **Get approval** for the cutoff and the guide wording (section 9).
2. **Release the backend and admin website together.** Older app versions keep working. Until farmers update, they won't
   see the new message for scans at 60–79%, but those scans will still wait for review.
3. **Release the app update.** It must not go first, or it would promise an admin check that the old backend skips.

**To undo:** set the cutoff back to 0.6 in the backend. Scans already waiting stay in the list until an admin reviews them.

## 7. Risks

| Risk | What we would do |
|---|---|
| **Late reviews could hide a real outbreak.** Outbreak levels use scans captured in the last 7 days, so a scan verified after that no longer counts toward the current level. | Agree on a review target, for example within 2 days, and name who is responsible. Work from the oldest scan first by sorting on "Scanned". |
| **More work for admins**, about three times as many scans in our test | Reasons and the guide make each review faster. Check the number waiting each week after release. |
| **Scans hidden by the list limit.** The review list loads only the newest 200. | Keep the number waiting below 200. Add paging if it gets close. |
| **Admins may verify wrong scans**, because they are not necessarily disease experts | The guide, and the option to ask an agriculturist |
| **Some wrong scans still pass.** One test scan was wrong at 87%. | Admins can still reject verified scans. Better photo framing is a separate task. |

## 8. How we will know it works

**The update is ready to release when:**

- [ ] A recent scan with a photo is verified automatically at 80%, and waits at 79%.
- [ ] A scan at 90% with no photo waits, and shows "No photo".
- [ ] A scan at 90% captured 15 days before sharing waits, and shows "Old scan".
- [ ] A scan at 72% with no photo shows both "Low confidence" and "No photo".
- [ ] In the app, 85% shows no notice, 70% shows only the admin message, and 50% shows the retake message and button.
- [ ] A waiting scan does not change the outbreak level until an admin verifies it.
- [ ] Scanning still works offline.
- [ ] The backend checks, the admin website build and the Android unit tests all pass.

**After release, check each week for the first month:**

- how many scans are waiting, and how long reviews take
- how many reviewed scans were rejected, grouped by confidence (60–69%, 70–79%)
- how many automatically verified scans an admin later rejected

If admins verify almost everything at 70–79%, the cutoff may be stricter than it needs to be.

## 9. Decisions needed

| # | Decision | Who | Recommendation |
|---|---|---|---|
| 1 | Is 80% the right minimum confidence for automatic verification? Gate D-07 requires expert or adviser approval of the confidence needed for a report to count toward outbreaks. | Agricultural expert or adviser | Approve 80% as a development value, then confirm it with 100–200 expert-labelled field photos |
| 2 | Is the disease comparison wording correct? | Agricultural expert | Approve or correct the text in section 3.4 |
| 3 | Who reviews scans, and how quickly? | Team | Name one main reviewer and one backup, with a 2-day target |
| 4 | What happens to scans already verified at 60–79%? | Team | Leave them verified. They stop counting toward current levels after 7 days, although they stay in the 12-week baseline. Admins can reject any that look wrong. |

**Approval**

| Name | Role | Decision | Date |
|---|---|---|---|
| | Agricultural expert | | |
| | Adviser | | |
| | Team representative | | |

## 10. Work plan

Each step is its own branch from `develop`, and can be reviewed separately.

| Step | Work | Size | Depends on |
|---|---|---|---|
| 1 | Backend: cutoff, review reasons, tests | Small | Decision 1 |
| 2 | Admin website: reason column, guide, updated text | Small | Step 1, decision 2 |
| 3 | App: separate messages, tests | Small | Step 1 |
| 4 | Update the docs and run the checks in section 8 | Small | Steps 1–3 |
| 5 | Field photo test with expert labels, then confirm or adjust 80% | Large | Can start now |
