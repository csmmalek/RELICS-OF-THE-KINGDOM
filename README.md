# Relics of the Kingdom (آثار المملكة)

Interactive **React + TypeScript** Match-3 puzzle adventure featuring variable-shape boards, multi-directional gravity, portals, obstacles, **King's Nightmare (`كابوس الملك`)** rescue challenges, full **Arabic (RTL) / English (LTR)** localization, and **Firebase Auth + Cloud Firestore** online progression.

## Features
- **30-Level Campaign** across 3 Chapters (`Courtyard Bastions`, `Arcane Spires`, `Sunspire Throne`) with varied board silhouettes (`Rectangle`, `Vertical`, `Horizontal`, `Diamond`, `Cross`, `L-Shape`, `T-Shape`, `Portal Islands`, `Hollow Citadel`).
- **4 Gravity Directions** (`DOWN`, `UP`, `LEFT`, `RIGHT`), **Portal Warp Cells**, **Treasure Chest Drops**, and **10 Active Board Obstacles** (`Ice`, `Crate Lv1/Lv2`, `Royal Lock`, `Stone Barrier`, `Magical Seal`, `Monster Blocker`, `Fire`, `Water`, `Moving Hazard`).
- **King's Nightmare (`كابوس الملك`)**: 8 rescue scenarios with live danger meter, countdown timer, King emotional reactions, retry, and optional skip.
- **Game Feel & 2.5D VFX**: Deterministic Match-3 state machine (`IDLE -> SWAPPING -> CHECKING_MATCHES -> EXPLODING -> FALLING -> CASCADING -> SETTLED`), hit-stop frames, quadratic trauma screen shake, object-pooled 5-layer `<canvas>` explosions, and Web Audio combo SFX.
- **Meta & Online Systems**: Royal Shop, 7-Day Daily Rewards, Quests & Achievements, Royal Relic Hall (8 relics, Lv 1–3, 2 active equip slots), Google Sign-In cloud sync, Leaderboard, Royal Groups + Chat, Friends + Chat, Live Events, and Developer Control Panel.

## Local Development & Build
```bash
npm install
npm run dev
npm run build
npm run lint
```
