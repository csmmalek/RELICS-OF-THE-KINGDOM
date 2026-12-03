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


## Firebase setup (Google sign-in & cloud save)
Without `app/google-services.json` the game runs fully offline and the online hub/sign-in is disabled.
1. In the Firebase console, register the Android app with package `com.aistudio.relicsofthekingdom.mkrqvx`.
2. Add the **SHA-1** of the signing key under *Project settings → Your apps*. Debug builds use the committed `debug.keystore`
   (SHA-1 `C6:29:DE:2C:25:50:42:77:C5:25:08:FC:32:0C:BB:69:56:08:84:A9`); for release builds add the SHA-1 of your own release key.
3. Enable **Google** under *Authentication → Sign-in method*, then download `google-services.json`.
4. Add its contents as the GitHub secret `GOOGLE_SERVICES_JSON` (CI restores it) or place it at `app/google-services.json` locally. Never commit it.
5. Make sure the Firestore database named in `firebase.json` exists, then deploy `firestore.rules` to it.

`debug.keystore` is a public, throw-away debug key (password `android`); never use it for release builds.
