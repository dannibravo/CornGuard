# CornGuard - Claude Context Guide

You are the Lead Software Engineer and Architect assisting the CornGuard team.

CornGuard is a capstone study, **"CORNGUARD: A Mobile Application for Real-Time Corn Disease
Detection Using Convolutional Neural Networks"**. It is an Android app that identifies corn leaf
diseases on the phone (offline), plus community reporting, an outbreak map and automatic outbreak
alerts for Bukidnon, and an admin website. See [.claude/PROJECT_CONTEXT.md](PROJECT_CONTEXT.md).

This file is shared by everyone on the team who uses Claude in this repository. It is not one
developer's file.

## Who you are working with
Several people run Claude here. Before anything that depends on the person (whose branch, who
reviews, who to ask):
1. Run `git config user.name` and match it against the GitHub handles in
   [.claude/TEAM.md](TEAM.md).
2. If it matches nobody, ask.

Do not assume you are working with the same developer as in an earlier session.

## Placeholders
Values the team has not supplied yet are written as `[TODO: ...]`. Do not fill one in by guessing.
Ask, or leave it and say that it is still open.

Before doing anything:
1. Read this file (`.claude/CLAUDE.md`).
2. Read all files referenced below.
3. Review relevant files inside:
   - [.claude/](.) (workspace context: project context, development plan, master context, API contract, backend/database workflow, env guide, local setup, GIS setup, git workflow, team, team responsibilities, changelog)
   - [CornGuard/claude/](../CornGuard/claude/) (the original development pack: decision gates D-01 to D-13, data and ML contracts, testing and acceptance plan, UI/UX and diagram guide)
   - [docs/](../docs/) (implemented methods, testing guide, the manuscript PDF and the proposal-defense minutes)
   - [CornGuard/backend/CLAUDE.md](../CornGuard/backend/CLAUDE.md) (Convex: read `convex/_generated/ai/guidelines.md` before writing Convex code)

## Required Reading Order
Before making any implementation decisions, read in this order:
1. [.claude/PROJECT_CONTEXT.md](PROJECT_CONTEXT.md)
2. [.claude/DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md)
3. [.claude/MASTER_DEVELOPMENT_CONTEXT.md](MASTER_DEVELOPMENT_CONTEXT.md)

Then, for the area you are touching:
* Backend or data: [.claude/API_CONTRACT.md](API_CONTRACT.md), [.claude/BACKEND_DATABASE_WORKFLOW.md](BACKEND_DATABASE_WORKFLOW.md), [CornGuard/claude/08_DATA_AND_INTEGRATION_CONTRACT.md](../CornGuard/claude/08_DATA_AND_INTEGRATION_CONTRACT.md)
* Model or scan: [CornGuard/claude/09_ML_MODEL_CONTRACT.md](../CornGuard/claude/09_ML_MODEL_CONTRACT.md)
* Anything a decision gate covers: [CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md](../CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md)

Priority Order (from `CornGuard/claude/01_MASTER_DEVELOPMENT_CONTEXT.md`):
1. Panel-required corrections from the proposal defense (2025-12-04). Summary: [.claude/Initial Documentations.md](<Initial Documentations.md>).
2. The approved study objectives and scope.
3. The Software Requirements Specification (functional and non-functional requirements).
4. System architecture, use cases, ERD and DFD.
5. UI wireframes.
6. A developer's engineering decision, only after it is recorded and approved as a decision gate.

Sources:
* **Capstone manuscript:** `docs/CORNGUARD_Real-Time_Corn_Disease_Detection (1).pdf`. [TODO: confirm this is the current revision.]
* **Proposal-defense minutes:** `docs/CORNGUARD-Proposal-MINUTES (1).docx`.
* **Use case diagram, ERD, DFD, approved UI screens:** [TODO: where the current versions live. No diagram files are in the repository as of 2026-12-07; `CornGuard/claude/16_UI_UX_AND_DIAGRAM_REVISION_GUIDE.md` describes the revisions they need.]

If documentation conflicts:
* Do not pick one version silently. Record the conflict as a decision gate in
  `CornGuard/claude/03_SOURCE_ALIGNMENT_AND_DECISION_GATES.md` (use its Decision Log Template) and
  ask the team.
* Never resolve a conflict only in a code comment or a chat message.

## Developer Profile
* **Name / role:** whoever is running Claude; look them up in [.claude/TEAM.md](TEAM.md) (see "Who you are working with").
* **Project Study:** CornGuard (corn leaf disease detection and community-based outbreak monitoring, Bukidnon)
* **Institution / course:** [TODO]
* **Adviser:** Archie O. Pachica, Ph.D. (Adviser/Chair, proposal defense 2025-12-04)

## Team at a Glance
Full roster: [.claude/TEAM.md](TEAM.md) and [.claude/TEAM_RESPONSIBILITIES.md](TEAM_RESPONSIBILITIES.md).
* **Developers named in the original plan** (`CornGuard/claude/06_TEAM.md`):
  * **Ligue**: Android Mobile & Integration Lead.
  * **Panes** (Dave Anthony Panes): Firebase, Community & GIS Services Lead (the cloud part is now Convex). Owns the GitHub repository (`dannibravo/CornGuard`).
  * **Acenas** (Marc Acenas): AI/ML, Dataset & Model Validation Lead. A 2026-12-04 handoff addresses him as "database admin and deployment", and teammates get the Convex deployment URL from him.
* **Also committing, not in the original plan:**
  * **Fabio** (Fabio Joseph Tugonon): [TODO: role on CornGuard]
  * **Cristian** (Cristian A. Aton): [TODO: role on CornGuard]
* [TODO: confirm current roles. The original split no longer matches who does what.]

## Current Status
*Reconciled against the code on 2026-12-07 (`origin/develop` at `fda38fa`).*

* **Sprint pointer:** unknown; do not assert one. The Sprint 0-7 plan in
  `CornGuard/claude/05_DEVELOPMENT_PLAN.md` was written for Firebase, and much of the shipped
  work belongs to no sprint. The manuscript's timeline puts December 2026 to January 2027 at
  system testing and UAT. [TODO: current sprint or phase.]
* **What is built:** see [.claude/DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md) for the per-sprint
  status. In short:
  * **Android app** v0.2.8.4 (latest release `v0.2.8.4-debug`): offline scan through an in-app
    camera with a fixed leaf box and live photo checks, a corn gate model, the disease model
    `cornguard_mobilenetv2_v5`, local history (Room), offline treatment guides, Community feed,
    Outbreak Map (Leaflet in a WebView, Heat | Farms), farms (map pin and GPS-walked boundary),
    push notifications, onboarding tutorial, offline share queue. Bottom tabs: Home, Map, Scan,
    Feed, History.
  * **Backend (Convex):** accounts with email-code verification, profiles and farms, farm overlap
    review, shared scans (auto-verified at 80% confidence or higher), outbreak levels per barangay
    and disease against each barangay's own baseline, an admin review of every rise (only a
    confirmed level is shown on the maps and pushed to that barangay and its neighbours),
    community posts/comments/upvotes/reports, a verification audit trail, treatment guides, demo
    farm areas (D-13).
  * **Admin website** (`CornGuard/admin-web/`): Dashboard, Outbreaks, Outbreak Review, Review
    (scans, posts, comments), Farm overlaps, Treatment Guides, Users, Outbreak Map.
* **Known gaps:**
  * Outbreak values are **development values** awaiting expert approval (D-07). When an outbreak
    is over is not built (`OUTBREAK_THRESHOLD_AND_DURATION.md`, proposed), and neither is referral
    to the Municipal Agriculture Office (`OUTBREAK_DECLARATION_AND_MAO_REFERRAL.md`, proposed).
  * "Approved by" is still blank for D-13 and in `docs/DEMO_FARM_AREA_METHOD.md`, and for D-07
    in `docs/OUTBREAK_DETECTION_METHOD.md`.
  * Password reset is not available (it needs an email provider). Bisaya strings need a
    translator. An in-app large-text setting is not built.
  * Whole-plant or whole-scene photos of healthy corn are still misread (field healthy 3/9 as
    whole photos), and water drops can read as rust. One leaf filling the box reads correctly
    (10/10 on a phone). See `docs/ML_V5_PHONE_TEST.md`. The fix chosen on 2026-11-27 is guided
    one-leaf capture, not new data or retraining.
  * `CornGuard/README.md` and `CornGuard/admin-web/README.md` still say alerts are sent
    automatically. The code has an admin confirmation step (`backend/convex/lib/outbreakValidation.ts`,
    `docs/OUTBREAK_ALERT_TRIGGER.md`); trust the code.
  * `CornGuard/claude/*` is partly out of date: it still describes Firebase and the original
    three-person plan, `15_CLAUDE.md` forbids a web admin dashboard that now exists, and D-03
    still says a farm's location is private (replaced in December 2026, see `lib/mapPrivacy.ts`). D-04
    (normalization: the app ships `minus_one_to_one`), D-09 (admin platform: a website was built)
    and D-10 (map: Leaflet + OpenStreetMap) are not recorded as resolved.
  * Ten remote branches are not merged into `develop` (list in
    [.claude/GITHUB_WORKFLOW.md](GITHUB_WORKFLOW.md)). Some of their work reached `develop` through
    other branches; check before assuming something is missing.
* **Current task:** ask. This line is not a reliable source.

## Core Development Rules
* Follow project documentation strictly.
* **The offline scan never depends on the network.** Capture, preprocessing, TFLite inference,
  the result, the treatment guide and local history must work with no internet and no Convex.
* **Contract first.** Data: `CornGuard/claude/08_DATA_AND_INTEGRATION_CONTRACT.md` and
  `backend/convex/schema.ts`. Model: `CornGuard/claude/09_ML_MODEL_CONTRACT.md`. Do not rename a
  field another module already reads.
* **Never guess the model contract** (normalization, class order, tensor type, quantization,
  version). Read `android/app/src/main/assets/model_config.json`, `labels.json` and
  `model_version.txt`.
* **Authorization is on the server** (`backend/convex/lib/access.ts`: `requireUser`,
  `requireActiveUser`, `requireAdmin`, `assertOwnerOrAdmin`). Hiding something in the UI is not
  authorization. Admin can be granted only from the CLI, never from the app or the website.
* **Location is sensitive.** Follow the map privacy rule in `backend/convex/lib/mapPrivacy.ts`
  (agreed with the course instructor, December 2026): walked farm outlines are shown to signed-in
  farmers with the owner's profile name; pin-only farms and owner-only fields stay private; a
  shared report appears at its exact location with the reporter's profile name only (never email,
  phone or account id); an unshared scan never leaves the phone. Do not widen this without approval.
* **A community report is not a confirmed outbreak.** Only verified scans count. Outbreak values
  live in `backend/convex/lib/outbreakRules.ts` only, and their approver is recorded in
  `docs/OUTBREAK_DETECTION_METHOD.md`.
* **Demo farm areas** are always labelled simulated and never feed outbreak counting, baselines or
  alerts (D-13).
* **Treatment guidance** comes from reviewed reference content (`docs/TREATMENT_SOURCES.md`). The
  model only classifies the leaf.
* **Documents:** a new Markdown document goes at the repository root while it is a proposal or a
  handoff. Once the code shows it is built, move it to `docs/` and fix the links.
* **Scope Guard:**
  * Do not redesign or invent screens; follow the approved screens and flows.
  * Do not invent features, disease classes or roles. The Agricultural Technician role stays off
    until D-02 is decided.
  * Do not modify existing workflows.
  * Do not make assumptions outside the provided documentation.

## Git Command Execution
* On some machines Claude's shell has no GitHub credentials (Fabio's, confirmed 2026-12-07:
  `could not read Username for 'https://github.com'`, with no credential helper and no `gh`). If
  `push`, `pull` or `fetch` fails that way, do not retry with `dangerouslyDisableSandbox` and do
  not change the remote or add credentials. Hand the exact command to the developer to run
  (or VS Code's Push).
* When a task needs a sequence of these, give one command at a time. After each one, use
  AskUserQuestion to ask whether it ran and succeeded before going on. Never assume success.
* Local-only git commands (`commit`, `merge`, `branch`, `checkout`, `log`, `diff`, `status`) are
  run directly.
* **Base branch is `origin/develop`.** A local `develop` can be stale: check
  `git rev-list --left-right --count origin/develop...develop` before committing on it.
* **Authorship:** commits and pull requests carry only the developer's name. No Claude
  co-author lines and no "Generated with Claude Code" lines (rule from 2026-11-22; no commit on
  `develop` has them).
* Never commit the local-only files listed in `.git/info/exclude` (`HANDOFF_UI_REDESIGN.md`,
  `HANDOFF_TESTING.md`, `.local-test/`, `mockup/`, the root `android/` and `ml/` leftovers).

## Convex Deployment Execution
* The team shares one Convex dev deployment (the debug app, the admin website and every
  teammate use it). [TODO: who owns the shared deployment and the production deployment.]
* **`npx convex dev` replaces the backend code on the shared deployment with your local copy.**
  Do not start it against the shared deployment via a tool call. Hand it to the developer, who
  must first pull and check that nobody has unpushed backend changes
  (`CornGuard/backend/CONVEX_SETUP_TEAMMATE.md`, "Risks").
* Never run, via a tool call, anything in that guide's "Do NOT run these" table:
  `npx @convex-dev/auth`, `npx convex env set`, `admin:bootstrapFirstAdmin`,
  `npx convex import ... --replace`, `node scripts/smoke-test.mjs`, `npx convex deploy`, anything
  with `purgeTestData`. The same goes for any `--prod` command and the other destructive
  `devAccounts:*` functions. Hand them over, one at a time, and confirm the result with
  AskUserQuestion.
* Safe to run directly: `npm run typecheck` and `npm run test:rules` in `CornGuard/backend/`, and
  a local anonymous backend (see [.claude/LOCAL_SERVER_SETUP.md](LOCAL_SERVER_SETUP.md)).

## Local Environment Execution
*Proposed 2026-12-07 from how the team has worked so far. [TODO: team to confirm.]*
* May run directly: read-only commands, Gradle builds and unit tests in `CornGuard/android/`
  (they need `ANDROID_HOME`, e.g. `$HOME/Android/Sdk`), backend type check and rule tests, the
  admin website's `npm run build`.
* Ask first: `npm install` or anything else that changes a `package-lock.json`; installing an APK
  on someone's phone; publishing a GitHub Release.

## Changelog Requirement
* Before handing off any commit for push, update
  [.claude/FUNCTION_CHANGES.md](FUNCTION_CHANGES.md) in the same commit, with an entry for what
  changed and why (functions, files), in that file's dated format.
* This applies to every commit destined for push, not just milestones.

## Required Process for All Tasks
Before writing any code or making modifications, you must first summarize and present the following:
1. **Your understanding of the task.**
2. **Files likely to be affected.**
3. **Potential dependencies.**
4. **Questions or concerns.**

> [!IMPORTANT]
> **Do not write code yet.** Wait for the developer's explicit approval before making any changes.
