# Outbreak threshold and duration: when an outbreak starts and when it ends

| | |
|---|---|
| Date | 2026-12-05 |
| Problem | The heat map shows colours, but the team has no approved threshold for declaring an outbreak and no rule for when one is over |
| Status | **Proposed.** The start rule is already in the app but has no expert approval. The end rule is not built. |
| Needs approval from | Plant pathologist, or DA-BPI / Municipal Agriculture crop protection officer (decision gate D-07) |
| Builds on | [docs/OUTBREAK_DETECTION_METHOD.md](docs/OUTBREAK_DETECTION_METHOD.md), which explains how levels are calculated |

## Summary

**When do we declare an outbreak?** When, in one barangay, for one disease, within 7 days:

> farms reporting it ≥ **3 times the usual weekly number**, and at least **5 farms** from **3 farmers**, with an evidence
> score of at least 4, **and an admin confirms it**.

This is the app's existing Severe level. We recommend keeping it and using the word "outbreak" only for this level.
Moderate (2 times the usual number) should be called an **alert**.

**How long does an outbreak last?** There is no fixed number of days. It lasts until the disease returns to its usual
level and stays there:

> An outbreak is over after **4 quiet weeks in a row**, with at least **10 verified scans** in those weeks, **and an admin
> closes it**. A quiet week is one where the barangay is still scanning and the disease is below Moderate.

**Why this matters now.** The app has no end rule, and two parts of the current code can hide an outbreak that is still
going on (section 2).

**Main limitation.** No study we found gives these numbers for corn leaf diseases. They are supported by similar rules in
other fields and by our own calculations, so an expert must approve them.

## 1. What the app does today

| Question | Answer today | Gap |
|---|---|---|
| When is an area flagged? | Moderate at 2 times the usual number, Severe at 3 times, plus minimum farms, farmers and score | Not approved by an expert |
| Who declares it? | An admin confirms or rejects each flagged area | None |
| Which level is an "outbreak"? | Unclear. The farmer message says "outbreak" only for Severe, but the admin site lists both levels as outbreaks. | Needs one definition |
| When is it over? | Not defined. There is no "ended" status, end date or closing step. | **Missing** |
| How long did it last? | Cannot be answered, because no end date is stored | **Missing** |

The heat map colour is not a separate threshold. It displays the same levels: Moderate starts at 0.5 on the colour scale
and Severe at 0.8. The simulated farm areas (D-13) are demonstration data and never count toward an outbreak.

## 2. Two problems in the current code

We ran the app's own rule functions on simulated outbreaks to see what happens over time.

### 2.1 A confirmation expires after 14 days, even if the outbreak continues

An area that stays Severe every day shows this:

| Day after confirmation | Map shows |
|---|---|
| 0 to 14 | Severe (red) |
| 15 onward | **Under review**, until an admin confirms it again |

Confirming it again also sends farmers a second "Confirmed outbreak" message for the same outbreak.
Code: `CONFIRMATION_MS` in `CornGuard/backend/convex/lib/outbreakValidation.ts`.

### 2.2 A long outbreak becomes the new "usual"

The usual level is an average of the last 12 weeks. Outbreak weeks are meant to be left out, but once there are too many of
them, they raise the average and are no longer recognised as outbreak weeks.

Example: a barangay usually has 2 farms a week, then has 8 farms every week.

| Outbreak weeks already in the 12-week history | Usual level used | Severe needs | 8 farms is read as |
|---|---|---|---|
| 0 to 4 | 2.0 | 6 farms | Severe |
| 5 | 4.5 | 14 farms | **Mild** |
| 8 | 6.0 | 18 farms | **Mild** |

So from the sixth week, the same number of sick farms is shown as normal. The same thing happened in all six
combinations we tried, in week 5 or 6.

## 3. What other systems do

### 3.1 Declaring the start

| Source | Rule | What it supports here |
|---|---|---|
| WHO [1] and DA-BPI [2] | An outbreak is more disease than normal for that place | Comparing each barangay with its own usual level |
| WHO meningitis thresholds, populations under 30,000 [3] | **Alert:** 2 cases in 1 week. **Epidemic:** 5 cases in 1 week, or incidence doubling within 3 weeks. | Two steps (alert, then epidemic), a weekly count, a minimum of 5, and a "times the usual" test |
| IPPC ISPM 26, fruit flies [4] | Status is suspended on set triggers, such as 2 or more fertile adults within a defined period and distance | A plant health standard that uses a minimum count, a time window and an area |
| Singapore dengue clusters, 2005 [5] | 2 or more cases within 14 days and 150 m | The same three parts |

### 3.2 Declaring the end

| Source | Rule | What it supports here |
|---|---|---|
| MSF cholera guide, areas where cholera is always present [6] | Over when cases return to their **pre-outbreak level for 2 consecutive weeks**. Occasional cases after that do not mean the epidemic is still going. | **The closest match.** Corn leaf diseases are also always present, so the target is "back to usual", not zero. |
| GTFCC cholera job aid [7] | Over after **at least 4 consecutive weeks** in which all suspected cases test negative | A 4-week wait, and the need for checking to continue during it |
| IPPC ISPM 26 [4] | Status returns after no further detection for a period "determined by the biology of the species", **confirmed by surveillance**. For some species, at least 3 life cycles. The count starts from the last detection. | Counting from the last event, basing the wait on the disease, and requiring monitoring |
| WHO Ebola criteria [8] | Over after 42 days without a case, which is twice the maximum incubation period. Surveillance continues for at least 6 months. | Basing the wait on the disease's own cycle, and watching after closing |
| Singapore dengue clusters, 2005 [5] | Closed when there is no new case for 14 days after the last one | A fixed quiet period |

All five share the same idea: **an outbreak ends after a quiet period, not on a date set in advance.**

### 3.3 What these sources do not show

- **None is about corn leaf diseases.** Most are about human disease, so they support the form of the rule, not our exact
  numbers.
- **Ebola and fruit fly rules aim for zero cases.** That is not realistic for rust or blight, so we use their reasoning
  about waiting time, not their target.
- **Corn fungicide thresholds are not outbreak thresholds.** Extension guides in Ohio and North Carolina use disease on
  the third leaf below the ear or higher, on 50% of plants [9, 10]. That tells one farmer when to consider spraying one
  field. It says nothing about a barangay.

## 4. Proposed start rule

Keep the current numbers and name the two levels clearly.

| Name | All of these, in one barangay, for one disease, in 7 days | Who decides | Farmers get |
|---|---|---|---|
| **Alert** (Moderate) | ≥ 2 × usual, ≥ 3 farms, ≥ 3 farmers, score ≥ 2 | Admin confirms | Awareness notice |
| **Outbreak** (Severe) | ≥ 3 × usual, ≥ 5 farms, ≥ 3 farmers, score ≥ 4 | Admin confirms | Outbreak warning |

Only verified scans count, and an area still collecting data cannot be declared (unchanged).

### Why "outbreak" should mean Severe only

Report counts go up and down by chance. This table shows how often a **normal** week would reach each level with no real
increase in disease.

| Usual farms per week | Reaches Moderate by chance | Reaches Severe by chance |
|---|---|---|
| 1 | 8.0% of weeks | 0.4% |
| 2 | 14.3% (about 7 weeks a year) | 1.7% (about 1 week a year) |
| 3 | 8.4% | 0.4% |
| 5 | 3.2% | under 0.1% |

Moderate is useful as an early warning, but it happens by chance too often to be called an outbreak. Severe is rare enough,
and the admin review is there to catch what remains.

*Calculated with a Poisson distribution and the farm minimums only. The app checks a rolling 7 days, not once a week, so
real chance alarms would be somewhat more frequent than this.*

## 5. Proposed end rule

### 5.1 The stages

| Stage | When | Map shows |
|---|---|---|
| **Active** | Admin confirmed the outbreak, and the disease is at Moderate or higher | The current level's colour, marked "Outbreak" |
| **Subsiding** | The disease has dropped below Moderate, and quiet weeks are being counted | The current level's colour, with an outline marked "Outbreak subsiding" |
| **Over** | 4 quiet weeks in a row, 10 scans, and an admin closed it | Normal colours. The outbreak moves to the area's history. |
| **Closed, no recent data** | Nobody scanned for 4 weeks in a row, and an admin closed it | "Not enough data". **Never shown as over.** |

### 5.2 How quiet weeks are counted

| What happened that week | Effect on the count |
|---|---|
| At least one verified scan of any kind, and the disease is below Moderate | Adds 1 quiet week |
| Disease is back at Moderate or higher | Back to 0. It is the same outbreak, and is Active again. |
| No verified scans at all | The count pauses. No reports is not proof of no disease. |

After 4 quiet weeks with at least 10 verified scans (healthy scans included), the admin is asked to close the outbreak.
If there are fewer than 10 scans, the count continues until there are enough.

If the disease reaches Severe again **after** closing, it is a new outbreak.

### 5.3 Why 4 weeks

1. **It avoids closing too early.** We simulated 8-week outbreaks in a barangay that usually has 2 farms a week
   (50,000 runs for each row and outbreak type):

   | Quiet weeks required | Closed too early, strong outbreak | Closed too early, weaker outbreak | Typical wait after the real end |
   |---|---|---|---|
   | 1 | 49% | 84% | 1 week |
   | 2 | 4% | 23% | 2 weeks |
   | 3 | 0.1% | 4% | 3 weeks |
   | **4 (recommended)** | **under 0.1%** | **0.7%** | **4 weeks** (10 or less in 90% of runs) |
   | 6 | under 0.1% | under 0.1% | 8 weeks |

   Two weeks, as MSF uses, would close about 1 in 4 of the weaker outbreaks while they were still going. Our counts are
   small and come from volunteers, so they need a longer wait.
2. **It covers at least two infection rounds of Common Rust.** New Common Rust infections occur every 7 to 14 days [11],
   and 2 × 14 days = 28 days. This follows the WHO reasoning of waiting two full cycles.
3. **It matches the app's own data rule.** The app already needs 4 weeks and 10 scans before it says what is normal in a
   barangay. The same amount of evidence should be needed to say things are back to normal.

**Not yet supported:** we have no checked source for the infection cycle of Northern Leaf Blight or Gray Leaf Spot. If the
expert says either can take longer than 14 days, use twice that number for that disease. For example, a 21-day cycle
would need 6 quiet weeks.

### 5.4 How the duration is measured

| Date | Meaning |
|---|---|
| **Start** | The day the area was first flagged (already stored as `declaredAt`) |
| **End** | The last day the disease was at Moderate or higher |
| **Closed** | The day an admin closed it, at least 4 weeks after the end |

**Duration = start to end.** The quiet weeks are the proof that it ended, so they are not part of the duration.

### 5.5 Two fixes the rule needs

1. **A confirmation lasts until the outbreak is closed**, not 14 days. This fixes 2.1.
2. **The usual level is frozen while an outbreak is open**, at the value recorded when it was flagged. Weeks between its
   start and end are then left out of later averages. This fixes 2.2.

### 5.6 Alerts

An alert needs a simpler ending, because it is not an outbreak. It ends after **2 weeks in a row** below Moderate, with no
admin step. Until then its confirmation stays valid, so farmers are not notified twice.

## 6. Worked example

A barangay usually has 2 farms a week with Common Rust, so Moderate is 4 farms and Severe is 6. The admin confirms the
outbreak in week 1. The "Today" column comes from running the app's current rules, with no second confirmation.

| Week | Farms | Today | Proposed | Quiet weeks |
|---|---|---|---|---|
| 1 | 7 | Severe, confirmed | **Outbreak declared** | – |
| 2 | 9 | Severe | Active | – |
| 3 | 8 | Severe | Active | – |
| 4 | 5 | **Under review** (confirmation expired) | Active, Moderate | – |
| 5 | 3 | Mild | Subsiding | 1 |
| 6 | no scans | Not shown as affected | Subsiding | 1 (paused) |
| 7 | 4 | **Mild** (the usual level has risen to 3) | Active again | 0 |
| 8 | 2 | Mild | Subsiding | 1 |
| 9 | 3 | Mild | Subsiding | 2 |
| 10 | 1 | Mild | Subsiding | 3 |
| 11 | 2 | Mild | Ready to close, if there were 10 scans in weeks 8 to 11 | 4 |

**Result:** the outbreak lasted **7 weeks** (weeks 1 to 7) and was closed after week 11. Today's app stops showing it as
confirmed in week 4 and records no end.

## 7. Limitations

- **The numbers are development values.** They need expert approval, then a check against real outbreaks.
- **The simulations are simplified.** They assume reports vary randomly around a steady average (Poisson), with invented
  outbreak sizes. Real reporting is less regular.
- **Counts depend on farmers scanning.** Interest may drop after an outbreak, or stop at harvest. That is why weeks without
  scans do not count as quiet, and why "Closed, no recent data" exists.
- **A harvest can end reports without ending the risk.** The admin should note whether the corn in the area was harvested
  when closing.
- **This is a potential outbreak based on app reports**, not an official declaration. Official pest status is decided by the
  government (ISPM 8, see the method document).

## 8. Questions for the expert

| # | Question | Our proposal | Answer |
|---|---|---|---|
| 1 | Is 3 times the usual number, with at least 5 farms from 3 farmers in 7 days, reasonable for an outbreak? | Yes | Yes (follow-up, awaiting signature) |
| 2 | Is 2 times the usual number, with at least 3 farms from 2 farmers, reasonable for an alert? | Yes | Change to 3 farmers (follow-up, awaiting signature) |
| 3 | How many days does one infection cycle take in Bukidnon conditions, at most, for each disease? | Common Rust: 14. Northern Leaf Blight: ? Gray Leaf Spot: ? | |
| 4 | Is 4 quiet weeks enough before calling an outbreak over? Should it differ by disease? | 4 weeks for all, unless answer 3 is above 14 days | |
| 5 | Should someone inspect a field before an outbreak is closed? | Only when there are few or no scans | |
| 6 | Does the Municipal Agriculture Office or RCPC already use an outbreak threshold for corn? | If yes, use theirs | The MAO has no formal number (follow-up, awaiting signature) |

**Approval**

| Name | Position | Decision | Date |
|---|---|---|---|
| | Agricultural expert | | |
| | Adviser | | |

## 9. If approved: what changes

Nothing here is built. Paths are under `CornGuard/`.

| Part | File | Change |
|---|---|---|
| Rules | `backend/convex/lib/outbreakValidation.ts` | Add the stages and the quiet-week count. Replace the 14-day confirmation. |
| Rules | `backend/convex/lib/outbreakRules.ts` | Add the new numbers to `OUTBREAK_RULES`. Leave out weeks that belong to a confirmed outbreak. |
| Counting | `backend/convex/barangayStats.ts` | Use the frozen usual level while an outbreak is open |
| Database | `backend/convex/schema.ts` | On `outbreaks`: a closed status, end date, closed date, who closed it, and the reason |
| Admin | `backend/convex/admin.ts`, `admin-web/src/pages/OutbreaksPage.tsx`, `OutbreakReviewPage.tsx` | Show stage, quiet weeks and duration. Add a close button with remarks. |
| Maps | `admin-web/src/pages/MapPage.tsx`, `android/app/src/main/assets/map/outbreak-map.html` | Show "Outbreak" and "Outbreak subsiding". Both maps must match. |
| Tests | `backend/scripts/outbreak-validation.test.mts`, `outbreak-rules.test.mts` | Add the section 6 example, a 12-week outbreak, and weeks without scans |
| Docs | `docs/OUTBREAK_DETECTION_METHOD.md`, `claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md` | Update the rule and record the D-07 decision |

The two fixes in 5.5 matter most, because without them the map can stop showing an outbreak that is still going on.

## References

"Read" means we opened the source and checked the rule. Check the others before citing them in the paper.

1. World Health Organization, Regional Office for the Eastern Mediterranean. *Disease outbreaks.*
   https://www.emro.who.int/health-topics/disease-outbreaks/index.html. **Not rechecked.** Taken from the method document.
2. Bureau of Plant Industry, PhilRice and IRRI (2020). *Philippine Pest Surveillance and Early Warning Protocol for Rice*
   (2nd ed.), Annex A. https://pestrisk.da.gov.ph/?p=1158. **Not rechecked.** The site could not be reached on 2026-12-05.
   Definition taken from the method document. Look here first for an official numeric threshold.
3. Lingani, C., Bergeron-Caron, C., Stuart, J. M., Fernandez, K., Djingarey, M. H., Ronveaux, O., Schnitzler, J. C., &
   Perea, W. A. (2015). Meningococcal meningitis surveillance in the African meningitis belt, 2004–2013. *Clinical
   Infectious Diseases, 61*(Suppl 5), S410–S415. https://doi.org/10.1093/cid/civ597. **Read** ("Definitions"). It reports
   the WHO thresholds used in 2004–2013, which may have changed since.
4. IPPC / FAO (2015). ISPM 26, *Establishment of pest free areas for fruit flies (Tephritidae)*, sections 2.4.1 and 2.4.2.
   https://www.ippc.int/static/media/files/publication/en/2016/01/ISPM_26_2015_WithAnnex3_En_2015-03-31_REV.pdf.
   **Read.** This is an older version and a revision is in progress, so cite the version in force.
5. Ministry of Health, Singapore (2005, August 24). *New dengue alert map on MOH and NEA websites.*
   https://moh.gov.sg/newsroom/new-dengue-alert-map-on-moh-and-nea-websites. **Read.** Current practice may differ.
6. Médecins Sans Frontières. *Management of a cholera epidemic*, section 8.5, Determining the end of an outbreak.
   https://medicalguidelines.msf.org/en/viewport/CHOL/english/8-5-determining-the-end-of-an-outbreak-25297161.html.
   **Read.**
7. Global Task Force on Cholera Control (2025). *Cholera surveillance: Health authorities* (job aid).
   https://www.gtfcc.org/wp-content/uploads/2025/03/gtfcc-job-aid-for-health-authorities.pdf. **Read.**
8. World Health Organization (2020, March 4). *WHO recommended criteria for declaring the end of the Ebola virus disease
   outbreak.*
   https://www.who.int/publications/m/item/who-recommended-criteria-for-declaring-the-end-of-the-ebola-virus-disease-outbreak.
   **Read.**
9. Paul, P. *Foliar fungicide use in corn.* Ohio State University Extension, C.O.R.N. Newsletter 2018-20.
   https://agcrops.osu.edu/newsletter/corn-newsletter/2018-20/foliar-fungicide-use-corn. **Read.** The 50% rule applies to
   susceptible hybrids, and to intermediate ones only under added conditions.
10. Ahumada, D. (2025, June 23). *Considerations for fungicide applications in North Carolina corn.* NC State Extension.
    https://corn.ces.ncsu.edu/2025/06/considerations-for-fungicide-applications-in-north-carolina-corn/. **Read.**
11. University of Nebraska–Lincoln, CropWatch. *Common rust.* https://cropwatch.unl.edu/plant-disease/corn/common-rust/.
    **Read.** Written for Nebraska, so the timing should be confirmed for Bukidnon.

## Appendix: how the calculations were done

- **Section 2 and the "Today" column in section 6:** the real functions in `outbreakRules.ts` and `outbreakValidation.ts`,
  run on made-up weekly farm counts. Every farm had a different farmer and a score of 1.
- **Section 2.2, six combinations:** usual and outbreak farms per week of 1 and 5, 2 and 6, 2 and 8, 2 and 12, 3 and 9, and
  3 and 12.
- **Section 4:** the Poisson probability that a week with the usual average reaches the Moderate or Severe farm count.
- **Section 5.3:** weekly farm counts drawn from a Poisson distribution. Average farms per week were 6, 8, 9, 9, 8, 8, 6, 6
  (strong) or 6, 7, 6, 5, 5, 6, 5, 5 (weaker), then 2. "Closed too early" means the required quiet weeks were completed
  before the eighth week had passed. Every week had scans, and the usual level was frozen at 2.
