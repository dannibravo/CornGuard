# Handoff: let any farmer post in the Community (tips, not only disease reports)

**Date:** 2026-12-07
**From:** Fabio (`fablords05`), Claude session
**For:** Cristian A. Aton (`Crist96351318`), who will implement it. It changes a rule from his own Verified Farmer feature (`cfe2986`).
**Status:** built (2026-12-07, branch `feature/community-open-posting`), recorded as **D-14**. Answers to
section 5: (1) A + B; (2) yes, unverified farmers comment too; (3) no badge for now; (4) approved by
Fabio and Cristian, adviser approval pending; (5) a general post stays in the admin Review page's
Posts tab, marked "General post", with Hide, Remove and Restore only.
**Base:** `origin/develop` at `375ee73` (includes the Verified Farmer merge and releases v0.2.8.5 and v0.2.8.6)

---

## 1. The request

Fabio asked to "allow the farmer to just post on community, not just reporting the message", and then
asked: "so the farmer can freely post like just giving tips?"

The intended result: a farmer can write an ordinary post in the Community feed, such as a farming
tip or a question, without being a Verified Farmer, and without the post being treated as a
disease report.

## 2. What the app does today (`origin/develop`, `375ee73`)

### 2.1 The post itself is already free
The Create Post sheet (`android/.../ui/community/CreatePostBottomSheet.kt`, `sheet_create_post.xml`)
takes free text up to 500 characters, an optional photo and an optional disease tag. "None" is
selected by default. A tip with no disease tag is already a valid post.

### 2.2 Only Verified Farmers can post or comment
Since `cfe2986` ("Verified Farmer registration and admin verification", Cristian, 2026-12-07):

- `backend/convex/posts.ts`: `create` and `addComment` call `requireVerifiedFarmer(user)`, which uses
  `actsAsVerified` from `backend/convex/lib/farmerVerification.ts`. It allows an admin, a
  `verified` farmer, or an account made before verification existed (no `farmerVerification`
  field, while `FARMER_VERIFICATION_RULES.legacyAccountsCount` is `true`).
- An `unverified`, `pending` or `rejected` farmer gets an error: "Only Verified Farmers can post
  in the community…" or "You can post in the community once an admin has verified your account."
- The same farmer **can** still like a post (`posts:toggleUpvote`) and report a post or comment
  (`reports:create`). Both only need `requireActiveUser`. So today, liking and reporting are the
  only things an unverified farmer can do in the feed.
- The app shows the + button to every signed-in user. The farmer only finds out after tapping
  **Post**.
- The Account verification screen (`ui/verification/VerificationStatusFragment.kt`) lists "Post and
  comment in the community" as "After verification". Strings: `status_unverified_intro`,
  `status_wait_community`, `status_unlocked_community`.

No source document backs the verified-only rule. It arrived with the feature commit, and
`farmerVerification.ts` marks its values as "development values pending the adviser's approval".
Gate D-08 only says that post visibility is separate from outbreak verification.

### 2.3 Every post is still handled as a disease report
This holds even for a post with no disease tag:

| Where | What happens | Code |
|---|---|---|
| Outbreak Map, "Nearby Reports" sheet | Every visible post in the farmer's barangay is listed, with a disease badge ("None" when untagged) and an "Unverified" pill | `posts:nearbyReports`; app `ui/map/MapFragment.kt`, `NearbyReportAdapter.kt`, `GisEntryBinder.kt` |
| Admin website, Review | Every post starts as `verificationStatus: "unverified"` (logged in the verification audit trail as "posted") and waits for an admin to verify or reject it | `posts:create`, `admin:listPosts`, `admin:setPostVerification`; `admin-web/src/pages/ModerationPage.tsx` |

**Not affected:** outbreak counting. Posts never feed `barangayStats`. Only shared scans from
Verified Farmers count (D-08 and `countsTowardOutbreaks`).

## 3. Proposed change (not approved)

**A. Open posting.** Any active, signed-in farmer can post and comment.
- Add a switch to `FARMER_VERIFICATION_RULES`, for example `communityRequiresVerification: false`,
  next to `legacyAccountsCount`. `requireVerifiedFarmer` checks it, so the rule can be turned back
  on in one place if the adviser wants it.
- Suspended accounts stay blocked: `requireActiveUser` already does that.
- Remove "Post and comment in the community" from the "After verification" list and reword the
  three strings above.

**B. A tip is not a report** (only if the team wants it). A post with no disease tag is a general
post:
- leave it out of `posts:nearbyReports`, so it no longer appears on the map as an "Unverified" report;
- in the admin Review page, keep it out of the verify/reject flow. Show it for moderation only
  (hide, remove, restore). The exact behaviour is still to be decided.

**C. Optional.** A small "Verified Farmer" badge on posts and comments by verified authors, so
readers can tell them apart. It is a new UI element, so only if the team wants it.

## 4. Files likely affected

| Area | File | Change |
|---|---|---|
| Backend | `backend/convex/lib/farmerVerification.ts` | New rule switch; update the header comment ("only a Verified Farmer can post or comment") |
| Backend | `backend/convex/posts.ts` | `requireVerifiedFarmer` reads the switch. If B: `nearbyReports` skips untagged posts and `create` sets the status for untagged posts. If C: `toPost` and `toComment` return the author's verification |
| Backend | `backend/convex/admin.ts` | If B: `listPosts` and `setPostVerification` handle general posts |
| Backend tests | `backend/scripts/farmer-verification.test.mts` | Cover the new switch |
| App | `ui/verification/VerificationStatusFragment.kt`, `res/values/strings.xml` | Verification screen rows and text |
| App (if C) | `data/model/CommunityModels.kt`, `ConvexCommunityRepository.kt`, `CommunityPostAdapter.kt`, `CommentsAdapter.kt`, `item_community_post.xml` | Badge |
| Admin web (if B) | `admin-web/src/pages/ModerationPage.tsx` | General posts without verify/reject |
| Docs | `.claude/FUNCTION_CHANGES.md` | Required entry in the commit |
| Docs | `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md` | Record the decision as **D-14** (Decision Log Template), so it isn't decided only in code |
| Docs | `.claude/PROJECT_CONTEXT.md`, `.claude/API_CONTRACT.md` | Who can post; what `nearbyReports` returns |

## 5. Open questions

1. **Scope:** is A enough, or should B (a tip is not a report) be included? Fabio's follow-up
   ("freely post like just giving tips") points to A + B.
2. **Comments:** should unverified farmers comment too? The recommendation is yes. Otherwise a
   farmer could post but not reply on their own post.
3. **Badge (C):** wanted or not?
4. **Who approves:** Fabio, Cristian, or the adviser? The verification rules are marked pending
   the adviser. Whoever decides goes in D-14's "Approved by".
5. **If B:** should a general post appear in the admin Review page at all, or only when a farmer
   reports it?

## 6. Dependencies and risks

- **The server is what blocks posting.** An app-only change does nothing. The new `posts.ts` must
  reach the shared Convex deployment through `npx convex dev`. A developer runs it after pulling
  and checking that nobody has unpushed backend changes
  (`backend/CONVEX_SETUP_TEAMMATE.md`, "Risks"). Claude must not run it.
- **It reverses part of the Verified Farmer rule** (from `cfe2986`). Keep the app, the backend
  and the admin website in step: `farmerVerification.ts` says "KEEP IN SYNC" with the app's
  `FarmerVerification.kt` and the admin website's `src/farmerVerification.ts`.
- **Spam:** more accounts can post. Existing defences: an email code at sign-up; reporting
  (reasons include "Spam or selling" and "Not about corn farming"); admin hide and remove;
  account suspension.
- **Location:** a post is filed under the author's profile barangay, as now. Map privacy
  (`lib/mapPrivacy.ts`) is unchanged.
- **Existing posts:** if B filters on the server, older untagged posts also leave the map's
  Nearby Reports list. That is intended.
- **Outbreaks:** no effect, because posts are never counted (D-08).

## 7. Next steps

1. Answer section 5 and record D-14.
2. Create a branch from `origin/develop`, for example `feature/community-open-posting`. The local
   `develop` may be stale.
3. Implement the agreed parts.
4. Check:
   - `npm run typecheck` and `npm run test:rules` in `CornGuard/backend/`;
   - Gradle build and unit tests in `CornGuard/android/`;
   - `npm run build` in `CornGuard/admin-web/` if B touches it.
5. Add the `.claude/FUNCTION_CHANGES.md` entry. Commit with the developer's name only (no Claude
   lines). The developer pushes and runs `npx convex dev`.

## 8. Test checklist (once built)

- [ ] An `unverified` farmer can create a post with no disease tag and see it in the feed.
- [ ] A `pending` farmer and a `rejected` farmer can both post.
- [ ] An unverified farmer can comment, if question 2 is yes.
- [ ] A suspended farmer still cannot post or comment.
- [ ] If B: a tip with no disease tag does not appear in the map's Nearby Reports. A post tagged
      with a disease still does.
- [ ] If B: the admin Review page shows a tip without verify/reject, as agreed.
- [ ] The Account verification screen no longer says posting needs verification.
- [ ] Outbreak levels are unchanged by any post.
