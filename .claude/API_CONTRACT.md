# CornGuard - API Contract (Convex functions)

CornGuard has no REST API of its own. Both clients call **Convex functions** by name
(`module:function`, e.g. `diagnosisRecords:share`) through the Convex client: the Android app with
`dev.convex:android-convexmobile`, the admin website with the Convex React client.

Last reconciled against the code on **2026-12-07** (`origin/develop` at `fda38fa`). Every function
below was read out of `CornGuard/backend/convex/`. This file documents what exists, not what is
planned. The logical data contract (entities and fields) is
[`CornGuard/claude/08_DATA_AND_INTEGRATION_CONTRACT.md`](../CornGuard/claude/08_DATA_AND_INTEGRATION_CONTRACT.md);
the tables are in `backend/convex/schema.ts`.

## Conventions (current, as implemented)

- **Arguments and return values:** each function's `args` validator (`v.*`) is the contract. Read
  it in the source before calling or changing a function. [TODO: per-function payload notes, where
  the team wants them written out here.]
- **Numbers** are float64 (`v.number()`), so the Android client sends every number as a `Double`.
- **Times** are epoch milliseconds. Every row has Convex's `_creationTime`.
- **IDs** are Convex document ids (`Id<"table">`), strings on the wire. The app keeps its own local
  Room ids separately; a farm carries the app's id so a retried offline upload never saves twice.
- **Errors:** functions throw `ConvexError` with a message for the client to show.
- **HTTP routes:** only Convex Auth's (`http.ts`: `auth.addHttpRoutes`).
- **Authentication:** Convex Auth, Password provider; sign-up sends a 6-digit email code
  (`emailOtp.ts`, 15 minutes, single use). Passwords at least 8 characters. Password reset
  emails the same kind of code (`flow: "reset"`, then `"reset-verification"`).
- **Access guards** (`lib/access.ts`), called at the top of each handler:
  - `currentUserId`: reads who is signed in; these queries return an empty or null result when signed out.
  - `requireUser`: must be signed in.
  - `requireActiveUser`: signed in **and** not suspended. Used by every write that creates content.
  - `requireAdmin`: `role === "admin"`. Every exported function in `admin.ts` calls it.
  - `assertOwnerOrAdmin`: the owner, or an admin.
- **Internal functions** (`internalQuery`/`internalMutation`/`internalAction`) cannot be called by
  clients. They run from other functions, the scheduler, crons, or `npx convex run`.

## 1. Users and farms (`users.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `viewer` | query | signed in | The current user's own profile |
| `get` | query | signed in | A profile; other users see only the public part (`lib/profileVisibility.ts`) |
| `createProfile` | mutation | active user | Create the profile after sign-up |
| `update` | mutation | active user | Update own profile |
| `completeOnboarding` | mutation | signed in | Mark the first-sign-in tutorial done or skipped |
| `createFarm` | mutation | active user | Save a farm (pin in Bukidnon, optional walked boundary); max 10 per account (`lib/farmLimit.ts`); an overlap with another owner's farm puts it in review |
| `deleteFarm` | mutation | signed in | Delete own farm |
| `farmsForUser` | query | signed in | Own farms with owner-only fields |
| `communityFarms` | query | signed in | Other farmers' walked outlines with the owner's profile name (`lib/mapPrivacy.ts`) |

## 2. Shared scans (`diagnosisRecords.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `share` | mutation | active user | Share a scan; sets verified/unverified by `lib/scanReview.ts`; schedules the barangay recompute |
| `listForUser` | query | signed in | Own shared scans |
| `remove` | mutation | owner or admin | Delete a shared scan (recompute follows) |
| `mapReports` | query | signed in | Shared reports for the map (exact location, reporter's profile name only) |
| `verifiedOccurrences` | query | signed in | Verified occurrences |
| `heatmapAggregates` | query | signed in | Heatmap aggregates |

## 3. Outbreak levels and demo layer

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `barangayStats:getAllStats` | query | signed in | Shown level per barangay + disease; admins can ask for baselines (`includeBaselines`) |
| `demoFarmAreas:list` | query | signed in | Simulated demo farm areas (D-13) |
| `alertFocus:forOutbreak` | query | signed in | A **confirmed** outbreak an alert points at: barangay, level, report points (28 days), latest report with photo URL, AI confidence, reporter's profile name, farm name (D-17). Null otherwise |
| `barangayStats:recompute`, `recomputeAll` | internal | — | Recount one barangay + disease / all rows (daily cron) |
| `outbreakAlerts:sendOutbreak`, `deleteOutbreaks`, `reviewEmailData` | internal | — | Send a confirmed alert to farms near the reports (D-16; each notification carries `outbreakId`); cleanup; data for review emails |

## 4. Community (`posts.ts`, `reports.ts`, `storage.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `posts:create` | mutation | active user (any farmer, D-14) | New post (optional disease tag, optional photo, optional linked scan). No tag = a general post (tip or question) |
| `posts:feed` | query | signed in | Feed |
| `posts:get` | query | signed in | One post |
| `posts:updateContent` | mutation | active user | Edit own post |
| `posts:remove` | mutation | owner or admin | Delete a post |
| `posts:addComment` | mutation | active user (any farmer, D-14) | Comment; notifies the post's author |
| `posts:comments` | query | signed in | A post's comments |
| `posts:toggleUpvote` | mutation | active user | One upvote per user per post |
| `posts:nearbyReports` | query | signed in | Reports near the user: posts with a disease tag only (general posts are left out, D-14) |
| `reports:create` | mutation | active user | Flag a post or comment for admin review (hides it only for the reporter) |
| `storage:generateUploadUrl` | mutation | active user | Upload URL for a photo |

## 5. Notifications and devices (`notifications.ts`, `devices.ts`, `push.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `notifications:mine` | query | signed in | Own notifications |
| `notifications:unreadCount` | query | signed in | Unread count |
| `notifications:markRead`, `markAllRead` | mutation | signed in | Mark read |
| `devices:registerToken`, `deactivateToken` | mutation | signed in | FCM device token |
| `push:sendNotification` | internal action | — | Deliver through FCM HTTP v1; dead tokens are switched off |

## 6. Treatment guides (`diseaseReferences.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `list` | query | **public** (no guard) | Published guides; the app syncs them into Room for offline use |
| `adminList` | query | admin | All guides with review status |
| `create`, `update`, `remove` | mutation | admin | Manage guides; editing text resets the review unless re-marked |
| `importSnapshot` | internal | — | Load guides from a snapshot |

## 7. Farm overlap review (`farmOverlaps.ts`)

| Function | Kind | Access | Purpose |
|---|---|---|---|
| `checkFarmOverlap` | query | signed in | Check a boundary before saving |
| `listFarmOverlaps`, `pendingFarmReviewCount` | query | admin | Review queue and count |
| `resolveFarmOverlap` | mutation | admin | Clear or reject an overlapping farm |

## 8. Administration (`admin.ts`): every function requires `admin`

| Function | Kind | Purpose |
|---|---|---|
| `stats` | query | Dashboard counts |
| `listRecords`, `setRecordVerification` | query, mutation | Shared scans and why each waits; verify or reject |
| `listPosts`, `setPostVerification`, `setPostModeration` | query, mutation | Posts: verify/reject; hide/remove/restore |
| `listComments`, `setCommentModeration` | query, mutation | Comments: hide/remove/restore |
| `listReports`, `resolveReports` | query, mutation | Farmer reports queue |
| `verificationHistory` | query | Audit trail (`verificationEvents`) |
| `listUsers`, `setAccountStatus` | query, mutation | Suspend or reactivate accounts |
| `promoteToAdmin` | mutation | Grant admin (the website has no button for it) |
| `listOutbreaks`, `outbreakReview`, `approveOutbreak`, `rejectOutbreak` | query, mutation | Outbreak log and review (`lib/outbreakValidation.ts`) |
| `dataPoorClusters` | query | Clusters in areas without a baseline |
| `mapReports`, `walkedFarms` | query | Admin map data with more detail than the public map |
| `weeklyReports` | query | Weekly chart and CSV (`lib/weeklyReports.ts`) |
| `recentNotifications` | query | Push delivery log |
| `bootstrapFirstAdmin` | internal | Make an account admin, from the CLI |

`CornGuard/admin-web/README.md` still names a `dismissOutbreak` function; it no longer exists.

## 9. Development and maintenance (internal only)

Run with `npx convex run <module>:<function>` against a **dev** deployment only, and only after
reading [CLAUDE.md](CLAUDE.md)'s "Convex Deployment Execution".

- `devAccounts.ts`: `setPassword`, `purgeTestData`, `resetMapData`, `setRecordLocation`,
  `deleteRecord`, `sendTestAlert`, `backdateRecord`, `seedAreaHistory`, `seedFarmBaseline`,
  `prepareDemoFarmers` (defense demo: demo@ .. demo6@ as Verified Farmers with farms 0 to 8 km apart),
  `storeAuthCode`, `latestAuthCode`, `deleteAccount`. Several delete data.
- `authMigrations.ts`: `markExistingVerified` (once, on a deployment that had accounts before email verification).
- `emailOtp.ts`, `sendEmail.ts` (`sendCode`, `sendOutbreakReview`), `pushData.ts`: used by the functions above.
