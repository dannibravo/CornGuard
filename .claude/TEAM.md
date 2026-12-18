# CornGuard - Development Team

Reconciled with [CLAUDE.md](CLAUDE.md) and the git history on **2026-12-07**. `CLAUDE.md`'s "Team
at a Glance" is the summary; this file is the expanded roster. The original role descriptions are
in [`CornGuard/claude/06_TEAM.md`](../CornGuard/claude/06_TEAM.md).

> The roles below come from the original plan, which no longer matches who does what (for
> example, the backend is now Convex, and two contributors are not in the plan at all). Entries
> marked `[TODO]` are for the team to fill in.

## How Claude identifies you
Claude matches `git config user.name` against the **Git name** column. Add yours if it is missing.

| Person | Git name(s) on commits | GitHub |
|---|---|---|
| Ligue | `Ligue` | [TODO] |
| Dave Anthony Panes | `Dave Anthony Panes`, `Dave Panes` | `dannibravo` |
| Marc Acenas | `LEDEUX-sketch` (some older commits use his email address as the name) | `LEDEUX-sketch` |
| Fabio Joseph Tugonon | `fablords05` | `fablords05` |
| Cristian A. Aton | `Crist96351318` | `Crist96351318` |

## Developers

### Ligue
* **Full name:** [TODO]
* **Original role:** Android Mobile & Integration Lead
* **Original focus:** Kotlin app architecture, XML UI, navigation, camera, permissions, local
  storage, offline treatment guides, TFLite integration, scan history, connectivity-aware UX,
  release builds, end-to-end mobile integration.
* **Current role:** [TODO]

### Dave Anthony Panes
* **Original role:** Firebase, Community & GIS Services Lead (the cloud is now Convex)
* **Original focus:** authentication, cloud schema and security, storage, community backend,
  location-aware feed, GIS data, heatmap aggregation, push notifications, moderation/admin
  services. Owns the GitHub repository (`dannibravo/CornGuard`).
* **Current role:** [TODO]

### Marc Acenas
* **Original role:** AI/ML, Dataset & Model Validation Lead
* **Original focus:** dataset, MobileNetV2 training and evaluation, TFLite export, model contract
  and versioning, Android parity, field validation evidence.
* **Also, as of December 2026:** addressed as "database admin and deployment" (handoff of
  2026-12-04); teammates get the Convex deployment URL from him (`CONVEX_SETUP_TEAMMATE.md`).
* **Current role:** [TODO: confirm]

### Fabio Joseph Tugonon
* **Role on CornGuard:** [TODO]
* **Work seen in the history:** UI redesign (earth palette, heatmap); five-tab navigation, Home
  area card, low-confidence retake and offline share queue; admin weekly reports and verification
  history; the verification audit trail; local-backend support for debug builds; the corn
  gate/classifier photo test; model training with Dave on his laptop, so the commits carry only
  Dave's name (`c9ab91f`, `b1a90c9`, `1e773cf`, `23e5a8d`, `0738f88`; recorded in
  [FUNCTION_CHANGES.md](FUNCTION_CHANGES.md), 2026-12-18); design documents (multi-photo capture, scan review threshold,
  outbreak alert trigger, outbreak threshold and duration, MAO referral).
* **Tooling:** uses Claude Code in this repository.

### Cristian A. Aton
* **Role on CornGuard:** [TODO]
* **Work seen in the history:** D-13 demo farm areas with farm-level heat and impact zones; GPS
  farm boundaries and camera-only, location-checked scans; the Outbreak Map Heat | Farms redesign;
  merging feature branches into `develop`.

## Shared responsibilities (from the original plan)
Everyone follows the Git workflow, reviews pull requests, keeps the contracts current, takes part
in integration testing, records bugs and fixes, protects credentials and user/location data, and
takes part in farmer UAT and the final demo.

## Ownership rule
Primary ownership means the named developer is responsible for the module's quality and
documentation. It does not mean others may change that module without coordination. A change to
another module's public contract needs that module owner's review before merge.

## Adviser and panel
From the proposal-defense minutes (2025-12-04):
* **Archie O. Pachica, Ph.D.:** Adviser / Chair of the examination committee
* **Engr. Jay Noel N. Rojo, MSIT:** member
* **Ms. Charlane Vallar, MIT:** member
* **Dr. Al-Vince Calo:** member
* **Washington M. Aguilar III:** documenter
* **Course instructor:** [TODO: name] (approved D-13 and the December 2026 map privacy rule)
* **Agricultural expert(s) for D-07 / D-12:** [TODO: name, position]
