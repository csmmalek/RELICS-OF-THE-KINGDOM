---
name: relics-asset-pipeline
description: Use when adding, packaging or downloading images/audio (bundled vs cloud).
---

# relics-asset-pipeline

## Decision
- Small/UI/fallback -> `res/drawable-nodpi` (bundled).
- Large/seasonal/many (backgrounds, album cards) -> repo `cloud-assets/` or release, downloaded on demand and cached.

## Existing systems
- `CloudBackgrounds` (raw.githubusercontent URL, filesDir cache, `.part` temp + rename, prefetch +3 levels, silent fallback).
- `AlbumAssetLoader` (manifest + SHA-256 verify, ready marker). NOTE: currently `ensureEventAssetsDownloaded()` is called WITHOUT a remote URL, so it copies from bundled APK assets. To make cards cloud-only: upload to `cloud-assets/`, pass `remoteBaseUrl`, remove from `app/src/main/assets`, regenerate `ASSET_MANIFEST.json` (bytes + sha256).

## Rules
Verify with checksums; timeouts 6-15 s; never block UI thread; handle no-internet with retry UI.
