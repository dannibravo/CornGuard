# CornGuard - Environment Variable Guide

CornGuard has no single `.env`. Configuration lives in four places: the Android app's
`local.properties`, the backend's `.env.local` (written by Convex), the admin website's
`.env.local`, and environment variables set **on the Convex deployment** itself. **Never commit
`local.properties` or any `.env*` file**; the `.gitignore` files under `CornGuard/` already cover them.

## 1. Android app: `CornGuard/android/local.properties`
Copy `local.properties.example`. Read by `app/build.gradle.kts`.

| Key | Description | Where to get it |
|---|---|---|
| `sdk.dir` | Android SDK path. Optional if `ANDROID_HOME` is set in the shell. | Your SDK install, e.g. `$HOME/Android/Sdk`. |
| `convex.url` | Convex deployment URL, baked into `BuildConfig.CONVEX_URL`. Falls back to the `CONVEX_URL` environment variable. Empty = sign-in fails with "Couldn't reach the server". | `CONVEX_URL` in `backend/.env.local`, or ask Acenas. Local backend: `http://127.0.0.1:3210` (debug builds only, see [LOCAL_SERVER_SETUP.md](LOCAL_SERVER_SETUP.md)). |
| `MAPS_API_KEY` | Reserved, unused. The maps are Leaflet + OpenStreetMap and need no key. | n/a |

`android/app/google-services.json` (FCM client config, Firebase project `cornguard-app`) **is**
committed. It is a client config, not a secret. Release signing: [TODO: keystore location, who
holds it, and the signing config. Never commit a keystore.]

## 2. Backend: `CornGuard/backend/.env.local`
Written by `npx convex dev`. Do not edit by hand.

| Variable | Description |
|---|---|
| `CONVEX_DEPLOYMENT` | Which deployment `npx convex` commands talk to. |
| `CONVEX_URL` | The deployment URL the clients use. |
| `CONVEX_SITE_URL` | The deployment's HTTP actions URL (Convex Auth routes). |

## 3. Admin website: `CornGuard/admin-web/.env.local`

| Variable | Description |
|---|---|
| `VITE_CONVEX_URL` | Same value as `CONVEX_URL`. Public by design: Vite ships every `VITE_` variable into the browser bundle, so never put a secret in one. |

## 4. On the Convex deployment (`npx convex env set ...`)
These live on the deployment, not in any file. On the shared deployment they are **already set**:
do not change them (see [CLAUDE.md](CLAUDE.md), "Convex Deployment Execution").

| Variable | Description | Where to get it |
|---|---|---|
| `JWT_PRIVATE_KEY`, `JWKS`, `SITE_URL` | Convex Auth signing keys and site URL. Regenerating them logs out every user. | `npx @convex-dev/auth` on a new deployment. |
| `FCM_SERVICE_ACCOUNT_JSON` | Firebase service-account key for push delivery (`push.ts`). Unset = notifications are recorded with status `failed`; everything else works. **Secret.** | Firebase console (`cornguard-app`) → Project settings → Service accounts → Generate new private key. Save outside the repo; `--from-file`. |
| `GMAIL_USER`, `GMAIL_APP_PASSWORD` | Sends sign-up codes and outbreak review emails (`sendEmail.ts`). **Secret.** | A Gmail account with 2-Step Verification and an App password. |
| `ADMIN_SITE_URL` | Optional. Adds a direct link to the admin website in review emails. | The admin website's URL. [TODO: the deployed URL.] |
| `AUTH_ALLOW_TEST_DOMAINS` | **Dev only.** `1` allows new `@cornguard.app` / `@test.dev` accounts. Never on production. | Set by hand on a dev deployment. |
| `AUTH_DEV_CODES` | **Dev only.** `1` stores sign-up codes in `devAuthCodes` instead of emailing them (`devAccounts:latestAuthCode`). Never on production. | Set by hand on a dev deployment. |

## Rules
1. Never commit `local.properties`, `.env`, `.env.local`, service-account JSON files
   (`*firebase-adminsdk*.json`, `*service-account*.json`), keystores or APKs. All are git-ignored.
2. Anything in the APK or in a `VITE_` variable is public. Secrets go only on the Convex deployment.
3. A debug build may point at `http://127.0.0.1:3210`; a release build must never ship a local URL.
4. When you add a variable, add it to this file (and to `local.properties.example` for Android)
   in the same commit.
5. Shared deployment credentials: [TODO: where the team keeps the shared Convex login, the Gmail
   App password and the FCM key.]
