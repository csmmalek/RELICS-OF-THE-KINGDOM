# Relics of the Kingdom — AI Level Pack ZIP Schema (v1)

Generate valid ZIP archives containing 10, 50, or 100 playable stages that import directly inside the mobile **Developer Console -> Import Pack**.

## 1. Archive Structure
```
my_level_pack.zip
├── manifest.json          (Required)
├── levels/
│   ├── level_201.json     (Required per stage in manifest)
│   └── level_202.json
├── assets/                (Optional .png/.jpg/.webp/.wav/.json)
└── previews/              (Optional .png/.jpg/.webp)
```

> Security Rules enforced on import:
> - Max ZIP size: **10 MB** | Max uncompressed size: **25 MB** | Max entries: **250**
> - No `..` / absolute paths (Zip Slip), no duplicate paths or duplicate level numbers, and no executables (`.dex`, `.jar`, `.so`, `.apk`, `.sh`, `.js`, etc.).

---

## 2. `manifest.json` Schema
```json
{
  "packId": "pack_crystal_cavern_v1",
  "name": "Crystal Cavern Expansion",
  "nameAr": "توسعة كهوف الكريستال",
  "version": "1.0.0",
  "minGameVersion": "1.0.0",
  "levelCount": 2,
  "levels": [
    { "file": "levels/level_201.json", "levelNumber": 201 },
    { "file": "levels/level_202.json", "levelNumber": 202 }
  ],
  "assets": [],
  "previews": [],
  "checksums": {},
  "author": "AI Level Studio"
}
```

---

## 3. `levels/level_N.json` Schema
Supported enum values match `Match3Engine` directly:
- **rows / cols**: integer `6..9`
- **shapeKind**: `RECTANGLE`, `VERTICAL`, `HORIZONTAL`, `DIAMOND`, `CROSS`, `L_SHAPE`, `T_SHAPE`, `PORTAL_ISLANDS`, `CITADEL_HOLED`, `IRREGULAR`, `TWIN_CHAMBERS`, `ROYAL_CROWN`, `OCTAGON_BASTION`
- **cellMask** (optional): `rows x cols` boolean matrix. If omitted, derived automatically from `shapeKind`.
- **gravityDirection**: `DOWN`, `UP`, `LEFT`, `RIGHT`
- **PieceType**: `ROYAL_SHIELD`, `GOLDEN_CROWN`, `BATTLE_AXE`, `MAGIC_POTION`, `ROYAL_BANNER`, `ENERGY_FLAME`
- **ObstacleType** (`initialObstacles` keys `"row,col"`): `ICE`, `CRATE_1`, `CRATE_2`, `ROYAL_LOCK`, `STONE_BARRIER`, `MAGICAL_SEAL`, `FIRE_CELL`, `WATER_CELL`, `MONSTER_BLOCKER`, `MOVING_HAZARD`
- **ObstacleGoalKind**: `ICE`, `CRATE`, `LOCK`, `STONE`, `SEAL`, `MONSTER`, `FIRE`, `WATER`, `CHEST`, `SCORE`
- **NightmareScenario** (`null` or one of): `BURNING_CASTLE`, `DRAGON_ATTACK`, `RISING_WATER`, `COLLAPSING_TOWER`, `POISONOUS_TRAP`, `LAVA_ESCAPE`, `FROZEN_PRISON`, `FALLING_STONES`

```json
{
  "number": 201,
  "chapter": 11,
  "nameAr": "بوابة الكريستال الأولى",
  "nameEn": "First Crystal Gate",
  "rows": 8,
  "cols": 8,
  "shapeKind": "ROYAL_CROWN",
  "gravityDirection": "DOWN",
  "portals": {},
  "initialChestCoords": [],
  "chestDropCoords": [],
  "initialObstacles": {
    "3,3": "ICE",
    "3,4": "ICE",
    "4,3": "CRATE_1",
    "4,4": "CRATE_1"
  },
  "moves": 24,
  "timeLimitSeconds": null,
  "nightmareScenario": null,
  "starThresholds": [2500, 4200, 6200],
  "goals": [
    { "obstacleKind": "ICE", "targetCount": 2 },
    { "obstacleKind": "CRATE", "targetCount": 2 },
    { "pieceType": "ROYAL_SHIELD", "targetCount": 24 }
  ],
  "coinReward": 280,
  "startingSpecials": 1,
  "isTreasureRush": false,
  "isBossStage": false
}
```
