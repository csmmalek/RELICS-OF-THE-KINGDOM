---
name: relics-game-feel
description: Use when improving responsiveness of taps, swaps, cascades, combos and feedback without altering rules.
---

# relics-game-feel

## Principles
- Feedback within 100 ms of touch; motion explains cause and effect.
- Plain pieces are static (user requirement): no idle rotation/bob; only specials, hints and selection animate.
- Messages (targeting hint, combo callouts) are OVERLAYS above the board; they must never resize or shift the board.
- Combo meter row has fixed height.

## Techniques
- `spring(dampingRatio=0.6, stiffness=Spring.StiffnessMedium)` for pops; `tween(120-220)` for fades; slide-in 8-12 dp for toasts.
- Haptics via `HapticsManager`, sound via `SoundEngine`; respect `settings.reduceMotion`.
- Screen shake/flash only on special detonation, max 150 ms, off when reduceMotion.

## Validation
Board bounds identical with and without a banner shown (assert in layout code), no frame >16 ms in compose metrics when available.
