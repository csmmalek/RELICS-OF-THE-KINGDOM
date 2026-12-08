---
name: relics-game-engineering
description: Use when changing any Kotlin/Compose game code in Relics of the Kingdom (screens, ViewModel, data catalogs) without breaking backend, economy or progression.
---

# relics-game-engineering

## Purpose
Safe, repeatable way to change the Android game (Kotlin 2 / Jetpack Compose, package `com.example.relics`, R class `com.example.R`).

## Stack (verified in repo)
- UI: Compose screens in `ui/screens`, shared parts in `ui/components` (`RoyalButton`, `RoyalPanel`, `RoyalAnimatedBackground`, `PieceArtwork`).
- State: single `GameViewModel` (StateFlows: profile, settings, strings...). Strings in `i18n/GameStrings.kt` (AR + EN).
- Rules/engine: `engine/Match3Engine.kt`. Data catalogs: `data/*Catalog.kt`.
- Backend (DO NOT TOUCH in visual tasks): `firebase/*`, `cloudflare-worker/`, `functions/`, `firestore.rules`, economy fields on `profile`.

## Workflow
1. Read the file fully before editing; check callers with Grep.
2. Change presentation only: no new economy values, no rule changes, no schema changes.
3. Every user-visible string goes through `GameStrings` (both languages) or an `isAr` branch.
4. Add `testTag`s to new interactive nodes.
5. No Gradle in the sandbox: push a branch, open a PR, read check-runs (`gh api repos/<repo>/commits/<sha>/check-runs`). Never claim a build/test passed unless CI ran.

## Rules
- Never delete `functions/`. Never print or commit secrets (SA_JSON, google-services).
- Keep public composable signatures backward compatible (add params with defaults).
- Use `@DrawableRes`, `painterResource`; new images go to `res/drawable-nodpi`.

## Quality criteria
Compiles in CI, existing tests green, no hard-coded Arabic outside i18n, no new network call without timeout/fallback.
