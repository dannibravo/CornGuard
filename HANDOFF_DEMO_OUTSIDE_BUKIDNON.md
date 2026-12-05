# Handoff: demo switch to save farms walked outside Bukidnon

**For:** the CornGuard team
**Date:** 2026-12-05 (work done 2026-12-04)
**Branch:** `feature/demo-outside-bukidnon` (created from `feature/farm-boundary-gps-scan`), pushed to `origin`. **Not merged.**
**Commit:** `992b173 feat(app): demo switch to save farms walked outside Bukidnon`
**Released in:** v0.2.6.7-debug (demo build, switch ON), together with the leaf camera and the scan review. See `HANDOFF_SCAN_CAMERA_AND_REVIEW.md` on `feature/leaf-camera-guide`.
**What you need to do:** nothing for normal builds. Read §4 before building any APK.

---

## 1. Why

The farm-boundary feature (`HANDOFF_FARM_BOUNDARY.md`) only saves a farm whose walked boundary lies **inside Bukidnon**. A farmer walks the farm edge, and the app finds the barangay at the middle of the boundary. Outside Bukidnon there is no barangay, so the farm can't be saved, and without a farm a signed-in farmer can't scan.

Our **live demo happens outside Bukidnon on a physical phone**, so the demo couldn't record a farm or scan. This switch lets a demo build save such a farm.

---

## 2. What it does

With the switch on, after **Stop** on a farm walked outside Bukidnon:

1. The message reads: "This farm is outside Bukidnon. Demo build: pick the Bukidnon barangay it should count in."
2. A **Pick a barangay (demo)** button opens the existing barangay picker.
3. After picking, the area line reads "Counts in *Barangay*, *Municipality* (demo: farm is outside Bukidnon)", and the button becomes **Change barangay (demo)**.
4. **Save** works as usual.

What stays real and what is borrowed:

| Part | Value |
|---|---|
| Boundary (GPS points) and its middle point | **Where it was walked** (the real spot) |
| 100 m farm rule for scans | Uses the real boundary, so it works at the demo place |
| Scan dots on the map | Drawn at the **real spot** |
| Barangay / municipality saved with the farm and its scans | The **picked Bukidnon barangay**, so heat and outbreak levels count there |

With the switch **off** (the default), nothing changes: a farm outside Bukidnon shows the old "outside Bukidnon" message and can't be saved.

---

## 3. Changes

App only. **No backend or database change:** `createFarm` checks only the barangay name, and the boundary has no province limit.

| File | Change |
|---|---|
| `android/app/build.gradle.kts` | Reads `demo.farmsAnywhere` from `android/local.properties` (or the env var `DEMO_FARMS_ANYWHERE`) into `BuildConfig.DEMO_FARMS_ANYWHERE`. Default `false` |
| `ui/profile/FarmBoundaryViewModel.kt` | New state `outsideBukidnon`; new `chooseBarangay()`, which does nothing unless the switch is on |
| `ui/profile/FarmBoundaryFragment.kt` | Pick/Change button, picker result, demo texts |
| `res/layout/fragment_farm_boundary.xml` | The `farmBoundaryPickArea` button (hidden by default) |
| `res/values/strings.xml` | `farm_boundary_outside_demo`, `farm_boundary_pick_area`, `farm_boundary_change_area`, `farm_boundary_area_demo` |

---

## 4. How to turn it on or off

On the PC that builds the APK, in `CornGuard/android/local.properties` (not in git):

```
# TEST/DEMO ONLY: farms walked outside Bukidnon count in a picked barangay. Remove before any farmer build.
demo.farmsAnywhere=true
```

Rebuild after changing it; the value is baked into the APK. To check a built APK, open `app/build/generated/source/buildConfig/debug/com/cornguard/app/BuildConfig.java` and look for `DEMO_FARMS_ANYWHERE = true`.

> **Never build an APK for farmers with this on.** Remove the line (or set it to `false`) and rebuild. It is ON on Marc's PC right now, and the v0.2.6.7 demo release has it on.

---

## 5. How to test

On a phone outside Bukidnon (or the emulator with a GPS spot outside Bukidnon), with a demo build:

1. Sign in. Go to My Farms → record a farm and walk the edge → **Stop**.
2. **Expected:** the demo message and **Pick a barangay (demo)**. Pick one, for example Poblacion, City of Valencia, then **Save**.
3. Scan at the farm. **Expected:** the scan is filed at the farm; if shared, it shows at the real spot and counts in the picked barangay.
4. With a normal build (switch off), repeat step 1. **Expected:** "outside Bukidnon", no button, can't save.

**Tested on the emulator (2026-12-04):** a farm walked at 7.910, 125.090 was saved as "Test farm" under Poblacion, City of Valencia, and the camera opened for a scan there.

---

## 6. Known limits and notes

- **The app's map search is still Bukidnon-only.** Searching a place outside Bukidnon won't find it. There's no "go to my farm" button yet (offered, not built).
- **Farms disappearing after an app restart:** the farm-boundary sync could delete the phone's farms at start-up. It's fixed on `feature/leaf-camera-guide` (commit `eb94ffc`, backend only, deployed to dev). Without that fix, a demo farm may vanish for up to 15 minutes after reopening the app.
- Dev Convex currently runs `feature/leaf-camera-guide`, which contains this branch.
- Don't merge this into `develop` without the team agreeing. Being off by default, it's harmless there, but it's demo-only code.
