---
name: relics-visual-generation
description: Use when producing original image assets in this sandbox (procedural/PIL) or briefing an external generator.
---

# relics-visual-generation

## Honest capability statement
This environment has NO built-in image-generation model. Available: Python + PIL/numpy/scipy for procedural art (gradients, scenes, icons, cutouts) and cropping/upscaling supplied images. Photoreal/painterly art (e.g. the 72 album cards) must come from an external generator (Gemini etc.) using the brief in `docs/card-gen-ref/`.

## Workflow
1. Check license of any sourced asset (CC0 preferred); record it in `ASSET_SOURCES.md`.
2. Procedural scripts live in scratch dirs, outputs go to `res/drawable-nodpi` (small) or `cloud-assets/` (large/seasonal).
3. Cut-outs: flood-fill background from corners, feather alpha 0.8 px, trim bbox.
4. Upscale 4x LANCZOS + mild UnsharpMask; state honestly that this adds no real detail.

## Rules
Never copy known characters/logos; originals only. Keep visual family consistent (palette, lighting).
