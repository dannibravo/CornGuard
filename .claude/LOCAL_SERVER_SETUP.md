# CornGuard - Local Setup (app, backend, admin website)

How to build and run CornGuard on a developer machine, against either the team's shared Convex
dev deployment or a private local backend. Secrets (Convex login, Gmail App password, FCM key)
never go into this file. See [ENV_GUIDE.md](ENV_GUIDE.md).

---

## 1. Prerequisites (one-time)

| Component | Notes |
|---|---|
| Android SDK | Platform 34 (`compileSdk`/`targetSdk` 34, `minSdk` 26). Set `ANDROID_HOME` (e.g. `$HOME/Android/Sdk`) or `sdk.dir` in `android/local.properties`. |
| JDK | [TODO: version the team uses; AGP 8.7.3, Kotlin 2.0.21] |
| Android Studio | Optional. Open `CornGuard/android/` (not the repo root). Without it: [`docs/ANDROID_EMULATOR_SETUP.md`](../docs/ANDROID_EMULATOR_SETUP.md). |
| Node.js | 18 or newer, for `CornGuard/backend/` and `CornGuard/admin-web/`. |
| Python | Only for `CornGuard/ml/` and `CornGuard/gis/` (their own README and `requirements.txt`). |
| A phone | Android 8.0 or newer, USB debugging on, for camera and GPS tests. |

---

## 2. Option A: the shared dev deployment (most teammates)
Follow [`CornGuard/backend/CONVEX_SETUP_TEAMMATE.md`](../CornGuard/backend/CONVEX_SETUP_TEAMMATE.md).
In short:
- Only building the app? You don't need Convex at all: put the deployment URL (ask Acenas) in
  `android/local.properties` as `convex.url=https://<name>.convex.cloud`.
- Changing backend code? `npm install` and `npx convex dev` in `CornGuard/backend/` with the shared
  login, choosing the **existing** project. This pushes your backend code to everyone's dev
  deployment. Read that guide's "Do NOT run these" and "Risks" first.

## 3. Option B: a private local backend (testing without touching the shared one)
Set up on 2026-11-27 for phone tests without a cloud URL.

1. Start a local anonymous backend (it runs until you stop it; data persists locally):
   ```bash
   cd CornGuard/backend
   CONVEX_AGENT_MODE=anonymous npx convex dev
   ```
   It must report a local backend at `http://127.0.0.1:3210`. If it names a cloud deployment
   instead (for example because `backend/.env.local` points at the shared one), stop it at once.
   [TODO: confirm the safest way to keep a shared `.env.local` and a local backend apart.]
2. Set the auth variables **on the local backend** (safe here, never on the shared one):
   `JWT_PRIVATE_KEY`, `JWKS` and `SITE_URL` (the 2026-11-27 setup generated the keys with the
   `jose` library), plus `AUTH_ALLOW_TEST_DOMAINS=1` and `AUTH_DEV_CODES=1` so test accounts can
   finish sign-up without email.
3. Seed demo accounts and map data: `node scripts/seed-map-demo.mjs` (creates
   `demo@cornguard.app` to `demo5@cornguard.app`, password `demo1234`).
4. Optional demo farm areas:
   `npx convex import --table demoFarmAreas --replace ../gis/demo-farm-areas/out/demo-farm-areas.convex.jsonl`.
5. Optional admin account for the admin website:
   `npx convex run admin:bootstrapFirstAdmin "{email:'<an account you created>'}"`.
6. Point the app at it: `convex.url=http://127.0.0.1:3210` in `android/local.properties`.
   Debug builds allow plain HTTP to `127.0.0.1`/`localhost` only
   (`app/src/debug/res/xml/network_security_config.xml`); release builds stay HTTPS-only.
7. Phone over USB:
   ```bash
   adb reverse tcp:3210 tcp:3210
   adb reverse tcp:3211 tcp:3211
   ```

## 4. Build and run the Android app
From `CornGuard/android/`:
```bash
./gradlew assembleDebug                 # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest        # unit tests
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
The debug app's ID is `com.cornguard.app.debug`, so it installs beside a release build.

## 5. Run the admin website
From `CornGuard/admin-web/`, with `.env.local` holding `VITE_CONVEX_URL` (the shared URL, or
`http://127.0.0.1:3210` for a local backend):
```bash
npm install
npm run dev        # http://localhost:5173
npm run build      # type-check + production build in dist/
```
Sign in with an account that has the `admin` role; others see "Admins only".

## 6. Test accounts and what to test
[`docs/TESTING_GUIDE.md`](../docs/TESTING_GUIDE.md) §2.4 lists the shared test accounts and walks
through every feature with expected results. The admin password is not written down; ask the
project owner.

## 7. Troubleshooting
- **"Couldn't reach the server" at sign-in:** `convex.url` is empty or wrong, or (local backend)
  the `adb reverse` lines weren't run, or the backend stopped.
- **Gradle can't find the SDK:** set `ANDROID_HOME` or `sdk.dir`.
- **Schema push refused:** stored rows don't match your `schema.ts`; see
  [BACKEND_DATABASE_WORKFLOW.md](BACKEND_DATABASE_WORKFLOW.md) §2.
- [TODO: other problems the team runs into.]
