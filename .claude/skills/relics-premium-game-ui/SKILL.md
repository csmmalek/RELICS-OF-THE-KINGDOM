---
name: relics-premium-game-ui
description: Use when designing screens (home, pass, album, shop, gameplay HUD) in Royal-Match-style premium look.
---

# relics-premium-game-ui

## Visual language
Chunky rounded shapes, gold borders (`RoyalColors.Gold/GoldBright`), jewel gradients, glossy top highlight, thick bottom edge, press-scale 0.96.

## Components
- Buttons: `RoyalButton(tone = GOLD/EMERALD/AMETHYST/NAVY)`.
- Icon kit: `ui_ic_*`, `ui_coin`, `ui_cash` (extracted from supplied references).
- Reward track (Pass): tier badge | free cell | premium cell, states LOCKED/CLAIMABLE/CLAIMED.
- Collection: header with prize + progress bar, 3-column set tiles (cut-corner), card grid.

## Rules
- Distinct composition per screen; do not repeat the same card layout everywhere.
- Real profile data only; no mock numbers. Localized names only (never show enum ids like LIGHTNING_SWORD).
- Touch targets >= 44 dp; RTL-safe (use Start/End, test Arabic).
- Use `ui-ux-pro-max` and `frontend-design` skills for decisions, then implement in Compose.
