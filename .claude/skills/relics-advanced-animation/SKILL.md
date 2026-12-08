---
name: relics-advanced-animation
description: Use when adding animation systems (springs, state machines, transitions, sprite sheets) in Compose.
---

# relics-advanced-animation

## Toolbox (Compose)
`Animatable`, `animate*AsState`, `updateTransition`, `rememberInfiniteTransition`, `AnimatedVisibility`, `Crossfade`, `graphicsLayer` (transform without recomposition).

## Rules
- Animate `graphicsLayer` properties (translation/scale/alpha/rotation), not layout size/padding.
- Read animated values inside `graphicsLayer {}` or `drawBehind {}` lambdas to avoid recomposition.
- Every infinite animation must be gated: `if (!reduceMotion)`.
- Duration guide: micro 100-150 ms, UI 200-300 ms, reward reveal 400-700 ms; exit faster than enter.
- Reward claim: scale 1 -> 1.15 -> 1 with spring + coin burst; never block input >500 ms.

## Pattern
Define a small state enum per component (Idle, Pressed, Claimable, Claimed) and derive visuals from it (see `PassRewardCell`).

## Validation
No animation continues when screen is left; `reduceMotion` yields static visuals.
