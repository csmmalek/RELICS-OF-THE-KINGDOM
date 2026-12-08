---
name: relics-visual-qa
description: Use when verifying UI changes visually or by tests before delivery.
---

# relics-visual-qa

## What can actually be run here
- Unit tests only via CI (no Gradle locally).
- Visual checks: render procedural assets with PIL and view them; Playwright is installed for HTML mockups only (not for the Android app).

## Checklist before reporting done
1. CI green on the PR head SHA (check-runs).
2. New composables have testTags; strings in both languages.
3. Assets: sizes, transparency, no halo edges (view on dark + light backgrounds).
4. RTL: no hard-coded Left/Right; icons mirrored only if directional.
5. State plainly what was NOT run on a real device.
