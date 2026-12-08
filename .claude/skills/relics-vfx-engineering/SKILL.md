---
name: relics-vfx-engineering
description: Use when building reusable particle/glow/shockwave/snow effects with Canvas.
---

# relics-vfx-engineering

## Approach
Reusable composables with parameters (count, color, duration, seed) drawing on `Canvas`; particles are lightweight data computed from one progress float, no per-particle objects allocated per frame.

## Recipes
- Burst: N rays, position = center + dir * ease(progress) * radius, alpha = 1 - progress.
- Shockwave: expanding ring, strokeWidth shrinks with progress.
- Snow: 30-60 flakes, y = (seed + t*speed) % 1, x sway sin; disable at `GraphicsQuality.LOW`.
- Glow: radial `Brush` behind object; pulse alpha 0.5-1.

## Rules
Cap particles (<= 60 normal, <= 20 low quality). Respect `reduceMotion`. Draw in one Canvas per effect.

## Validation
Visual check via CI screenshot or device; no allocation in draw loop.
