# Handoff: build the 0.2.8.9 app with the scan location fix

**For:** Alvin, and the Claude session on ADY-117. **From:** Marc. **Date:** 18 December 2026.

**The task:** build a new debug APK on ADY-117 from `develop`, then report back before anyone installs it.

> [!IMPORTANT]
> The fix (commit `c2e553a`) has **not been compiled or tested yet**. The build on ADY-117 is its first check.

## Why

- Ligue added farms near the demo site, but scanning real leaves could not find his location.
- The likely cause: walking a farm uses Google's location service, while scanning still tried the phone's basic sources
  one by one, for about 8 seconds in total. The exact message on Ligue's phone is not confirmed yet.

## What changed

- A scan now uses the same location service as the walk. It starts looking when the camera opens, and waits up to
  15 seconds after the photo.
- **Files:** `ScanLocationTracker.kt` and `ScanFixRules.kt` (new), `ScanFixRulesTest.kt` (new), `ScanFragment.kt`.
  `LocationHelper.kt` has comment changes only.
- **Unchanged:** the 100 m rule, refusing old locations, walking a farm, the backend and the disease model.
- **The version stays 0.2.8.9** (version code 28). Marc decided this. Do not raise it.

## Steps

1. Pull `develop`. Check that `git log` shows `c2e553a`.
2. Open `CornGuard/android/local.properties`. `convex.url` must be `https://upbeat-camel-718.convex.cloud`, not a
   `127.0.0.1` address. If it is different, ask Alvin before changing it.
3. In `CornGuard/android`, run:

   ```
   gradlew.bat testDebugUnitTest assembleDebug
   ```

   If it fails, send Marc the exact error. Do not change the code.
4. The APK is `CornGuard/android/app/build/outputs/apk/debug/app-debug.apk`.
5. **Check the signature before installing.** Android only updates an app that was signed by the same PC. Compare the new
   APK with the app already on the demo phones:

   ```
   apksigner verify --print-certs app-debug.apk
   ```

   For reference, Marc's PC signs with SHA-256 `7e4e1c5950637485e8d68d776c2de4a3f9a10000bb0bb471aa7c94f5efe68d22`.
6. Send Marc the test result, the SHA-256 and the `convex.url` used.

## Test on the phones

1. Install over the current app. **If Android refuses, stop and tell Marc. Do not uninstall:** that signs the account out
   and can delete scans saved only on the phone.
2. The version number is the same as before, so write down which phones have the new build.
3. At the demo spot, scan a leaf on Marc's phone and on Ligue's phone. The result should show the farm's barangay.
4. **Do not tap Share to Community.** A shared rust scan before the demo can become the third farm and open the outbreak
   review early.

## Do not

- **Do not run `npx convex dev` or `npx convex deploy`.** This app does not need a backend change. Deploying commit
  `09329ac` is a separate decision that is still open: it waits for Dave's all-clear and Alvin's approval.
- **Do not run the `cdo-demo.mjs` commands, or confirm or reject a review,** as part of this task.
- **Do not commit** `demo-common_rust.jpg` or `cdo-demo.mjs`.
- **Do not publish a GitHub release.**
