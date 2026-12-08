---
name: relics-2.5d-art-direction
description: Use when composing layered 2.5D scenes, backgrounds and parallax for screens and levels.
---

# relics-2.5d-art-direction

## Layers (back to front)
sky/scene image -> far silhouette -> mid props -> board/panel -> particles -> UI.

## Repo mechanics
- `RoyalAnimatedBackground(sceneRes=..., cloudBgIndex=...)`: bundled fallback scene + cloud image crossfade.
- Level backgrounds: `CloudBackgrounds.indexForLevel` (15 images, change every 15 levels), bundled `levelSceneRes` fallback (6 scenes / 10 levels).
- Darken scene with a vertical scrim so panels keep contrast >= 4.5:1.

## Rules
Board must stay readable on every background; no busy detail behind tiles (use scrim 0.1-0.4 alpha).
