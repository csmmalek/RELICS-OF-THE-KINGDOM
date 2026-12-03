# Relics of the Kingdom (آثار المملكة)

Offline-first native **Android (Kotlin + Jetpack Compose)** Match-3 puzzle adventure featuring variable-shape boards, multi-directional gravity, portals, obstacles, **King's Nightmare (`كابوس الملك`)** rescue challenges, and full **Arabic (RTL) / English (LTR)** localization.

## Features
- **30-Level Campaign** across 3 Chapters (`Courtyard Bastions`, `Arcane Spires`, `Sunspire Throne`) with non-repeating consecutive board silhouettes (`Rectangle`, `Vertical`, `Horizontal`, `Diamond`, `Cross`, `L-Shape`, `T-Shape`, `Portal Islands`, `Hollow Citadel`, `Hourglass`).
- **4 Gravity Directions** (`DOWN`, `UP`, `LEFT`, `RIGHT`), **Portal Warp Cells**, **Treasure Chest Drops**, and **10 Active Board Obstacles** (`Ice`, `Crate Lv1/Lv2`, `Royal Lock`, `Stone Barrier`, `Magical Seal`, `Monster Blocker`, `Fire`, `Water`, `Moving Hazard`).
- **King's Nightmare (`كابوس الملك`)**: 8 rescue scenarios with live danger meter, countdown timer, King emotional reactions, retry, and optional skip.
- **Meta Systems (100% Offline)**: Royal Shop, 7-Day Daily Rewards, Quests & Achievements, and Royal Relic Hall (8 relics, upgradeable Lv 1–3, 2 active equip slots).

## Local Build & Tests
There is no Gradle wrapper in this repository; use a local Gradle 9.3.1:
```bash
gradle testDebugUnitTest
gradle assembleDebug
```
Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions CI/CD
Automated builds are configured in `.github/workflows/android-build.yml`:
- Runs `testDebugUnitTest` and `assembleDebug` on every push/PR to `main` and manual `workflow_dispatch`.
- Uploads `relics-of-the-kingdom-debug-apk` as a workflow artifact.
- Optional signed release APK builds automatically when repository secrets `RELEASE_KEYSTORE_BASE64`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, and `RELEASE_KEY_PASSWORD` are configured.


## Firebase setup (email sign-in & cloud save)
Without `app/google-services.json` the game runs fully offline and the online hub/sign-in is disabled.
1. In the Firebase console, register the Android app with package `com.aistudio.relicsofthekingdom.mkrqvx`.
2. Enable **Email/Password** under *Authentication → Sign-in method*. No SHA-1 is needed for email sign-in.
3. Download `google-services.json` and add its contents as the GitHub secret `GOOGLE_SERVICES_JSON` (CI restores it), or place it at `app/google-services.json` locally. Never commit it.
4. Make sure the Firestore database named in `firebase.json` exists, then deploy `firestore.rules` to it.
5. Developer features require a verified email: after creating the account, open the verification link Firebase sends.

`debug.keystore` is a public, throw-away debug key (password `android`) so debug APKs can update each other; never use it for release builds.

## In-game updates
On launch the game checks the latest GitHub Release (retrying every 30 s until the network is reachable) and, if a newer version exists, shows an "update" dialog that downloads the APK and opens Android's installer.
Every push to `main` publishes a release `v1.0.<run number>` with the debug APK (version code = run number). Updates only install over an existing install if both APKs are signed with the same key, which is why `debug.keystore` is committed. The repository must stay public (or releases must be mirrored to a public repository) for players to reach the releases API.
