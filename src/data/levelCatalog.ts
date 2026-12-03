import {
  ALL_PIECE_TYPES,
  BoardShapeKind,
  coordKey,
  GameLanguage,
  GravityDirection,
  GridCoord,
  LevelDefinition,
  LevelGoal,
  NightmareScenario,
  ObstacleGoalKind,
  ObstacleType
} from '../types/game';
import { RemoteChapterMeta, RemoteLevelSpec } from '../types/ota';
import { BoardMasks } from './boardMasks';

const BASE_LEVELS_1_TO_30: LevelDefinition[] = [
  // 1: Compact 6x6 Rectangle
  {
    number: 1,
    chapter: 1,
    rows: 6,
    cols: 6,
    shapeKind: 'RECTANGLE',
    cellMask: BoardMasks.fullRect(6, 6),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {},
    moves: 18,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [800, 1400, 2100],
    goals: [
      { pieceType: 'ROYAL_SHIELD', targetCount: 12 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 12 }
    ],
    coinReward: 65
  },
  // 2: 7x7 Diamond
  {
    number: 2,
    chapter: 1,
    rows: 7,
    cols: 7,
    shapeKind: 'DIAMOND',
    cellMask: BoardMasks.diamond(7),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {},
    moves: 20,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [1100, 1900, 2800],
    goals: [
      { pieceType: 'MAGIC_POTION', targetCount: 14 },
      { pieceType: 'ROYAL_BANNER', targetCount: 14 }
    ],
    coinReward: 75
  },
  // 3: 8x6 Tall Vertical with Treasure Chest Drop
  {
    number: 3,
    chapter: 1,
    rows: 8,
    cols: 6,
    shapeKind: 'VERTICAL',
    cellMask: BoardMasks.fullRect(8, 6),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [coordKey(7, 1), coordKey(7, 4)],
    initialChestCoords: [coordKey(1, 1), coordKey(1, 4)],
    initialObstacles: {},
    moves: 22,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [1400, 2300, 3400],
    goals: [
      { obstacleKind: 'CHEST', targetCount: 2 },
      { pieceType: 'BATTLE_AXE', targetCount: 15 }
    ],
    coinReward: 90
  },
  // 4: KING'S NIGHTMARE #1 (Burning Castle) — 7x7 Cross
  {
    number: 4,
    chapter: 1,
    rows: 7,
    cols: 7,
    shapeKind: 'CROSS',
    cellMask: BoardMasks.cross(7, 3),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 3)]: 'FIRE_CELL',
      [coordKey(3, 2)]: 'FIRE_CELL',
      [coordKey(3, 4)]: 'FIRE_CELL',
      [coordKey(4, 3)]: 'FIRE_CELL',
      [coordKey(1, 3)]: 'CRATE_1',
      [coordKey(5, 3)]: 'CRATE_1'
    },
    moves: 18,
    timeLimitSeconds: 95,
    nightmareScenario: 'BURNING_CASTLE',
    starThresholds: [1600, 2700, 3900],
    goals: [
      { obstacleKind: 'FIRE', targetCount: 4 },
      { pieceType: 'ENERGY_FLAME', targetCount: 14 }
    ],
    coinReward: 140
  },
  // 5: 6x8 Horizontal with RIGHT Gravity & Ice Blocks
  {
    number: 5,
    chapter: 1,
    rows: 6,
    cols: 8,
    shapeKind: 'HORIZONTAL',
    cellMask: BoardMasks.fullRect(6, 8),
    gravityDirection: 'RIGHT',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(1, 5)]: 'ICE',
      [coordKey(2, 5)]: 'ICE',
      [coordKey(3, 5)]: 'ICE',
      [coordKey(4, 5)]: 'ICE',
      [coordKey(2, 6)]: 'ICE',
      [coordKey(3, 6)]: 'ICE'
    },
    moves: 22,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [1800, 3000, 4300],
    goals: [
      { obstacleKind: 'ICE', targetCount: 6 },
      { pieceType: 'ROYAL_SHIELD', targetCount: 16 }
    ],
    coinReward: 110
  },
  // 6: 7x7 L-Shape Bastion with Wooden Crates
  {
    number: 6,
    chapter: 1,
    rows: 7,
    cols: 7,
    shapeKind: 'L_SHAPE',
    cellMask: BoardMasks.lShape(7, 7, 3, 3),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(3, 2)]: 'CRATE_1',
      [coordKey(3, 3)]: 'CRATE_1',
      [coordKey(4, 2)]: 'CRATE_2',
      [coordKey(4, 4)]: 'CRATE_1',
      [coordKey(5, 3)]: 'CRATE_1',
      [coordKey(5, 4)]: 'CRATE_2'
    },
    moves: 23,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [2100, 3400, 4800],
    goals: [
      { obstacleKind: 'CRATE', targetCount: 6 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 18 }
    ],
    coinReward: 120
  },
  // 7: 8x7 Portal Islands
  {
    number: 7,
    chapter: 1,
    rows: 8,
    cols: 7,
    shapeKind: 'PORTAL_ISLANDS',
    cellMask: BoardMasks.portalIslands(8, 7),
    gravityDirection: 'DOWN',
    portals: {
      [coordKey(7, 1)]: { row: 0, col: 5 },
      [coordKey(7, 2)]: { row: 0, col: 4 }
    },
    chestDropCoords: [coordKey(7, 5)],
    initialChestCoords: [coordKey(1, 1)],
    initialObstacles: {
      [coordKey(3, 4)]: 'MAGICAL_SEAL',
      [coordKey(3, 5)]: 'MAGICAL_SEAL',
      [coordKey(4, 4)]: 'MAGICAL_SEAL',
      [coordKey(4, 5)]: 'MAGICAL_SEAL'
    },
    moves: 24,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [2400, 3900, 5400],
    goals: [
      { obstacleKind: 'CHEST', targetCount: 1 },
      { obstacleKind: 'SEAL', targetCount: 4 },
      { pieceType: 'MAGIC_POTION', targetCount: 16 }
    ],
    coinReward: 135
  },
  // 8: 7x7 T-Shape with UPWARD Gravity & Royal Locks
  {
    number: 8,
    chapter: 1,
    rows: 7,
    cols: 7,
    shapeKind: 'T_SHAPE',
    cellMask: BoardMasks.tShape(7, 7, 3, 3),
    gravityDirection: 'UP',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(1, 1)]: 'ROYAL_LOCK',
      [coordKey(1, 5)]: 'ROYAL_LOCK',
      [coordKey(1, 3)]: 'ROYAL_LOCK',
      [coordKey(2, 3)]: 'ROYAL_LOCK',
      [coordKey(4, 3)]: 'ICE',
      [coordKey(5, 3)]: 'ICE'
    },
    moves: 24,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [2600, 4200, 5900],
    goals: [
      { obstacleKind: 'LOCK', targetCount: 4 },
      { obstacleKind: 'SCORE', targetCount: 2600 }
    ],
    coinReward: 145
  },
  // 9: KING'S NIGHTMARE #2 (Rising Water) — 8x7 Hourglass
  {
    number: 9,
    chapter: 1,
    rows: 8,
    cols: 7,
    shapeKind: 'IRREGULAR',
    cellMask: BoardMasks.hourglass(8, 7),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(5, 2)]: 'WATER_CELL',
      [coordKey(5, 3)]: 'WATER_CELL',
      [coordKey(5, 4)]: 'WATER_CELL',
      [coordKey(6, 2)]: 'WATER_CELL',
      [coordKey(6, 4)]: 'WATER_CELL',
      [coordKey(3, 2)]: 'CRATE_1',
      [coordKey(3, 4)]: 'CRATE_1',
      [coordKey(4, 3)]: 'MAGICAL_SEAL'
    },
    moves: 20,
    timeLimitSeconds: 100,
    nightmareScenario: 'RISING_WATER',
    starThresholds: [2800, 4500, 6200],
    goals: [
      { obstacleKind: 'WATER', targetCount: 5 },
      { obstacleKind: 'CRATE', targetCount: 2 }
    ],
    coinReward: 175
  },
  // 10: 8x8 Citadel with Center Void Holes + Monster Blockers + Stone Barriers
  {
    number: 10,
    chapter: 1,
    rows: 8,
    cols: 8,
    shapeKind: 'CITADEL_HOLED',
    cellMask: BoardMasks.holedCitadel(8, 8, [
      { row: 3, col: 3 },
      { row: 3, col: 4 },
      { row: 4, col: 3 },
      { row: 4, col: 4 }
    ]),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 3)]: 'MONSTER_BLOCKER',
      [coordKey(2, 4)]: 'MONSTER_BLOCKER',
      [coordKey(5, 3)]: 'MONSTER_BLOCKER',
      [coordKey(5, 4)]: 'MONSTER_BLOCKER',
      [coordKey(3, 2)]: 'STONE_BARRIER',
      [coordKey(4, 5)]: 'STONE_BARRIER'
    },
    moves: 25,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [3200, 5100, 7200],
    goals: [
      { obstacleKind: 'MONSTER', targetCount: 4 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 22 }
    ],
    coinReward: 190
  },

  // CHAPTER 2: Arcane Spires (11 - 20)
  {
    number: 11,
    chapter: 2,
    rows: 8,
    cols: 6,
    shapeKind: 'VERTICAL',
    cellMask: BoardMasks.fullRect(8, 6),
    gravityDirection: 'LEFT',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 1)]: 'ICE',
      [coordKey(3, 1)]: 'ICE',
      [coordKey(4, 1)]: 'ICE',
      [coordKey(5, 1)]: 'ICE',
      [coordKey(3, 2)]: 'MAGICAL_SEAL',
      [coordKey(4, 2)]: 'MAGICAL_SEAL'
    },
    moves: 23,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [3300, 5300, 7400],
    goals: [
      { obstacleKind: 'ICE', targetCount: 4 },
      { obstacleKind: 'SEAL', targetCount: 2 },
      { pieceType: 'MAGIC_POTION', targetCount: 20 }
    ],
    coinReward: 185
  },
  {
    number: 12,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'DIAMOND',
    cellMask: BoardMasks.diamond(8),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 3)]: 'ROYAL_LOCK',
      [coordKey(2, 4)]: 'ROYAL_LOCK',
      [coordKey(5, 3)]: 'ROYAL_LOCK',
      [coordKey(5, 4)]: 'ROYAL_LOCK',
      [coordKey(3, 2)]: 'CRATE_2',
      [coordKey(4, 5)]: 'CRATE_2'
    },
    moves: 24,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [3500, 5600, 7800],
    goals: [
      { obstacleKind: 'LOCK', targetCount: 4 },
      { obstacleKind: 'CRATE', targetCount: 2 },
      { pieceType: 'ROYAL_BANNER', targetCount: 22 }
    ],
    coinReward: 190
  },
  {
    number: 13,
    chapter: 2,
    rows: 7,
    cols: 8,
    shapeKind: 'PORTAL_ISLANDS',
    cellMask: BoardMasks.portalIslands(7, 8),
    gravityDirection: 'DOWN',
    portals: {
      [coordKey(6, 1)]: { row: 0, col: 6 },
      [coordKey(6, 2)]: { row: 0, col: 5 }
    },
    chestDropCoords: [coordKey(6, 5), coordKey(6, 6)],
    initialChestCoords: [coordKey(1, 1), coordKey(1, 2)],
    initialObstacles: {
      [coordKey(3, 5)]: 'CRATE_1',
      [coordKey(3, 6)]: 'CRATE_1'
    },
    moves: 25,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [3700, 5900, 8200],
    goals: [
      { obstacleKind: 'CHEST', targetCount: 2 },
      { pieceType: 'ROYAL_SHIELD', targetCount: 22 }
    ],
    coinReward: 200
  },
  // 14: KING'S NIGHTMARE #3 (Dragon Attack) — 8x8 Cross
  {
    number: 14,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'CROSS',
    cellMask: BoardMasks.cross(8, 4),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 3)]: 'MONSTER_BLOCKER',
      [coordKey(2, 4)]: 'MONSTER_BLOCKER',
      [coordKey(5, 3)]: 'MONSTER_BLOCKER',
      [coordKey(5, 4)]: 'MONSTER_BLOCKER',
      [coordKey(3, 3)]: 'FIRE_CELL',
      [coordKey(4, 4)]: 'FIRE_CELL'
    },
    moves: 22,
    timeLimitSeconds: 105,
    nightmareScenario: 'DRAGON_ATTACK',
    starThresholds: [4000, 6300, 8700],
    goals: [
      { obstacleKind: 'MONSTER', targetCount: 4 },
      { pieceType: 'ROYAL_SHIELD', targetCount: 18 }
    ],
    coinReward: 240
  },
  {
    number: 15,
    chapter: 2,
    rows: 7,
    cols: 9,
    shapeKind: 'HORIZONTAL',
    cellMask: BoardMasks.fullRect(7, 9),
    gravityDirection: 'RIGHT',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(1, 6)]: 'ICE',
      [coordKey(2, 6)]: 'ICE',
      [coordKey(3, 6)]: 'ICE',
      [coordKey(4, 6)]: 'ICE',
      [coordKey(5, 6)]: 'ICE',
      [coordKey(3, 7)]: 'CRATE_2'
    },
    moves: 25,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [4200, 6600, 9100],
    goals: [
      { obstacleKind: 'ICE', targetCount: 5 },
      { pieceType: 'BATTLE_AXE', targetCount: 24 }
    ],
    coinReward: 210
  },
  {
    number: 16,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'L_SHAPE',
    cellMask: BoardMasks.lShape(8, 8, 3, 3),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(3, 2)]: 'MAGICAL_SEAL',
      [coordKey(3, 3)]: 'MAGICAL_SEAL',
      [coordKey(4, 3)]: 'MAGICAL_SEAL',
      [coordKey(5, 4)]: 'MAGICAL_SEAL',
      [coordKey(6, 4)]: 'CRATE_2',
      [coordKey(6, 5)]: 'CRATE_2'
    },
    moves: 25,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [4400, 6900, 9500],
    goals: [
      { obstacleKind: 'SEAL', targetCount: 4 },
      { obstacleKind: 'CRATE', targetCount: 2 },
      { pieceType: 'ENERGY_FLAME', targetCount: 22 }
    ],
    coinReward: 220
  },
  {
    number: 17,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'T_SHAPE',
    cellMask: BoardMasks.tShape(8, 8, 3, 4),
    gravityDirection: 'UP',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(1, 2)]: 'ROYAL_LOCK',
      [coordKey(1, 5)]: 'ROYAL_LOCK',
      [coordKey(2, 3)]: 'ROYAL_LOCK',
      [coordKey(2, 4)]: 'ROYAL_LOCK',
      [coordKey(5, 3)]: 'ICE',
      [coordKey(5, 4)]: 'ICE'
    },
    moves: 25,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [4600, 7200, 9900],
    goals: [
      { obstacleKind: 'LOCK', targetCount: 4 },
      { pieceType: 'ROYAL_BANNER', targetCount: 26 }
    ],
    coinReward: 225
  },
  // 18: KING'S NIGHTMARE #4 (Collapsing Tower) — 8x7 Irregular Hourglass
  {
    number: 18,
    chapter: 2,
    rows: 8,
    cols: 7,
    shapeKind: 'IRREGULAR',
    cellMask: BoardMasks.hourglass(8, 7),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 2)]: 'STONE_BARRIER',
      [coordKey(2, 4)]: 'STONE_BARRIER',
      [coordKey(5, 2)]: 'STONE_BARRIER',
      [coordKey(5, 4)]: 'STONE_BARRIER',
      [coordKey(3, 3)]: 'ROYAL_LOCK',
      [coordKey(4, 3)]: 'ROYAL_LOCK'
    },
    moves: 22,
    timeLimitSeconds: 110,
    nightmareScenario: 'COLLAPSING_TOWER',
    starThresholds: [4800, 7500, 10200],
    goals: [
      { obstacleKind: 'STONE', targetCount: 4 },
      { obstacleKind: 'LOCK', targetCount: 2 }
    ],
    coinReward: 260
  },
  {
    number: 19,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'CITADEL_HOLED',
    cellMask: BoardMasks.holedCitadel(8, 8, [
      { row: 2, col: 2 },
      { row: 2, col: 5 },
      { row: 5, col: 2 },
      { row: 5, col: 5 }
    ]),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(3, 3)]: 'CRATE_2',
      [coordKey(3, 4)]: 'CRATE_2',
      [coordKey(4, 3)]: 'CRATE_2',
      [coordKey(4, 4)]: 'CRATE_2',
      [coordKey(1, 3)]: 'ICE',
      [coordKey(1, 4)]: 'ICE',
      [coordKey(6, 3)]: 'ICE',
      [coordKey(6, 4)]: 'ICE'
    },
    moves: 26,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [5100, 7900, 10700],
    goals: [
      { obstacleKind: 'CRATE', targetCount: 4 },
      { obstacleKind: 'ICE', targetCount: 4 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 26 }
    ],
    coinReward: 235
  },
  {
    number: 20,
    chapter: 2,
    rows: 8,
    cols: 8,
    shapeKind: 'RECTANGLE',
    cellMask: BoardMasks.fullRect(8, 8),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [coordKey(7, 2), coordKey(7, 5)],
    initialChestCoords: [coordKey(0, 2), coordKey(0, 5)],
    initialObstacles: {
      [coordKey(3, 2)]: 'MONSTER_BLOCKER',
      [coordKey(3, 5)]: 'MONSTER_BLOCKER',
      [coordKey(4, 2)]: 'CRATE_2',
      [coordKey(4, 5)]: 'CRATE_2',
      [coordKey(5, 3)]: 'ROYAL_LOCK',
      [coordKey(5, 4)]: 'ROYAL_LOCK'
    },
    moves: 27,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [5400, 8400, 11400],
    goals: [
      { obstacleKind: 'CHEST', targetCount: 2 },
      { obstacleKind: 'MONSTER', targetCount: 2 },
      { pieceType: 'MAGIC_POTION', targetCount: 24 }
    ],
    coinReward: 265
  },

  // CHAPTER 3: Sunspire Throne (21 - 30)
  {
    number: 21,
    chapter: 3,
    rows: 9,
    cols: 7,
    shapeKind: 'VERTICAL',
    cellMask: BoardMasks.fullRect(9, 7),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 2)]: 'ICE',
      [coordKey(2, 4)]: 'ICE',
      [coordKey(4, 1)]: 'ICE',
      [coordKey(4, 5)]: 'ICE',
      [coordKey(6, 2)]: 'ICE',
      [coordKey(6, 4)]: 'ICE',
      [coordKey(4, 3)]: 'MAGICAL_SEAL'
    },
    moves: 26,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [5600, 8700, 11800],
    goals: [
      { obstacleKind: 'ICE', targetCount: 6 },
      { pieceType: 'ENERGY_FLAME', targetCount: 28 }
    ],
    coinReward: 265
  },
  // 22: KING'S NIGHTMARE #5 (Poisonous Trap) — 8x8 Diamond
  {
    number: 22,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'DIAMOND',
    cellMask: BoardMasks.diamond(8),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(3, 3)]: 'MOVING_HAZARD',
      [coordKey(4, 4)]: 'MOVING_HAZARD',
      [coordKey(2, 3)]: 'MOVING_HAZARD',
      [coordKey(5, 4)]: 'MOVING_HAZARD',
      [coordKey(3, 4)]: 'CRATE_1',
      [coordKey(4, 3)]: 'CRATE_1'
    },
    moves: 22,
    timeLimitSeconds: 100,
    nightmareScenario: 'POISONOUS_TRAP',
    starThresholds: [5800, 9000, 12200],
    goals: [
      { pieceType: 'MAGIC_POTION', targetCount: 22 },
      { obstacleKind: 'CRATE', targetCount: 2 }
    ],
    coinReward: 290
  },
  {
    number: 23,
    chapter: 3,
    rows: 7,
    cols: 9,
    shapeKind: 'HORIZONTAL',
    cellMask: BoardMasks.fullRect(7, 9),
    gravityDirection: 'LEFT',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 1)]: 'ICE',
      [coordKey(3, 1)]: 'ICE',
      [coordKey(4, 1)]: 'ICE',
      [coordKey(2, 2)]: 'CRATE_2',
      [coordKey(3, 2)]: 'CRATE_2',
      [coordKey(4, 2)]: 'CRATE_2'
    },
    moves: 26,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [6100, 9400, 12800],
    goals: [
      { obstacleKind: 'ICE', targetCount: 3 },
      { obstacleKind: 'CRATE', targetCount: 3 },
      { pieceType: 'ROYAL_SHIELD', targetCount: 28 }
    ],
    coinReward: 280
  },
  {
    number: 24,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'T_SHAPE',
    cellMask: BoardMasks.tShape(8, 8, 3, 4),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(1, 1)]: 'ROYAL_LOCK',
      [coordKey(1, 6)]: 'ROYAL_LOCK',
      [coordKey(2, 2)]: 'ROYAL_LOCK',
      [coordKey(2, 5)]: 'ROYAL_LOCK',
      [coordKey(4, 3)]: 'MAGICAL_SEAL',
      [coordKey(4, 4)]: 'MAGICAL_SEAL'
    },
    moves: 27,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [6300, 9700, 13200],
    goals: [
      { obstacleKind: 'LOCK', targetCount: 4 },
      { obstacleKind: 'SEAL', targetCount: 2 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 30 }
    ],
    coinReward: 290
  },
  // 25: KING'S NIGHTMARE #6 (Lava Escape) — 8x8 Portal Islands with Chest Drop
  {
    number: 25,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'PORTAL_ISLANDS',
    cellMask: BoardMasks.portalIslands(8, 8),
    gravityDirection: 'DOWN',
    portals: {
      [coordKey(7, 1)]: { row: 0, col: 6 },
      [coordKey(7, 2)]: { row: 0, col: 5 }
    },
    chestDropCoords: [coordKey(7, 5), coordKey(7, 6)],
    initialChestCoords: [coordKey(1, 1), coordKey(1, 2)],
    initialObstacles: {
      [coordKey(5, 1)]: 'FIRE_CELL',
      [coordKey(5, 2)]: 'FIRE_CELL',
      [coordKey(4, 5)]: 'CRATE_1',
      [coordKey(4, 6)]: 'CRATE_1'
    },
    moves: 24,
    timeLimitSeconds: 115,
    nightmareScenario: 'LAVA_ESCAPE',
    starThresholds: [6600, 10200, 13800],
    goals: [
      { obstacleKind: 'CHEST', targetCount: 2 },
      { obstacleKind: 'FIRE', targetCount: 2 }
    ],
    coinReward: 320
  },
  {
    number: 26,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'L_SHAPE',
    cellMask: BoardMasks.lShape(8, 8, 3, 3),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(4, 2)]: 'CRATE_2',
      [coordKey(4, 3)]: 'CRATE_2',
      [coordKey(5, 2)]: 'CRATE_2',
      [coordKey(5, 3)]: 'CRATE_2',
      [coordKey(6, 4)]: 'MONSTER_BLOCKER',
      [coordKey(6, 5)]: 'MONSTER_BLOCKER'
    },
    moves: 27,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [6900, 10600, 14400],
    goals: [
      { obstacleKind: 'CRATE', targetCount: 4 },
      { obstacleKind: 'MONSTER', targetCount: 2 },
      { pieceType: 'BATTLE_AXE', targetCount: 30 }
    ],
    coinReward: 305
  },
  {
    number: 27,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'CITADEL_HOLED',
    cellMask: BoardMasks.holedCitadel(8, 8, [
      { row: 3, col: 3 },
      { row: 3, col: 4 },
      { row: 4, col: 3 },
      { row: 4, col: 4 }
    ]),
    gravityDirection: 'RIGHT',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 5)]: 'MAGICAL_SEAL',
      [coordKey(5, 5)]: 'MAGICAL_SEAL',
      [coordKey(3, 6)]: 'ICE',
      [coordKey(4, 6)]: 'ICE',
      [coordKey(1, 5)]: 'ROYAL_LOCK',
      [coordKey(6, 5)]: 'ROYAL_LOCK'
    },
    moves: 28,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [7200, 11000, 14900],
    goals: [
      { obstacleKind: 'SEAL', targetCount: 2 },
      { obstacleKind: 'ICE', targetCount: 2 },
      { pieceType: 'ROYAL_BANNER', targetCount: 32 }
    ],
    coinReward: 320
  },
  // 28: KING'S NIGHTMARE #7 (Frozen Prison) — 8x8 Cross
  {
    number: 28,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'CROSS',
    cellMask: BoardMasks.cross(8, 4),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 3)]: 'ICE',
      [coordKey(2, 4)]: 'ICE',
      [coordKey(3, 2)]: 'ICE',
      [coordKey(4, 2)]: 'ICE',
      [coordKey(3, 5)]: 'ICE',
      [coordKey(4, 5)]: 'ICE',
      [coordKey(5, 3)]: 'ICE',
      [coordKey(5, 4)]: 'ICE',
      [coordKey(3, 3)]: 'ROYAL_LOCK',
      [coordKey(4, 4)]: 'ROYAL_LOCK'
    },
    moves: 24,
    timeLimitSeconds: 115,
    nightmareScenario: 'FROZEN_PRISON',
    starThresholds: [7500, 11500, 15500],
    goals: [
      { obstacleKind: 'ICE', targetCount: 8 },
      { obstacleKind: 'LOCK', targetCount: 2 }
    ],
    coinReward: 360
  },
  {
    number: 29,
    chapter: 3,
    rows: 8,
    cols: 7,
    shapeKind: 'IRREGULAR',
    cellMask: BoardMasks.hourglass(8, 7),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 2)]: 'CRATE_2',
      [coordKey(2, 4)]: 'CRATE_2',
      [coordKey(5, 2)]: 'CRATE_2',
      [coordKey(5, 4)]: 'CRATE_2',
      [coordKey(3, 3)]: 'MONSTER_BLOCKER',
      [coordKey(4, 3)]: 'MONSTER_BLOCKER'
    },
    moves: 28,
    timeLimitSeconds: null,
    nightmareScenario: null,
    starThresholds: [7900, 12100, 16300],
    goals: [
      { obstacleKind: 'CRATE', targetCount: 4 },
      { obstacleKind: 'MONSTER', targetCount: 2 },
      { pieceType: 'GOLDEN_CROWN', targetCount: 34 }
    ],
    coinReward: 360
  },
  // 30: KING'S NIGHTMARE #8 (Falling Stones — Chapter 3 Finale) — 8x8 Citadel
  {
    number: 30,
    chapter: 3,
    rows: 8,
    cols: 8,
    shapeKind: 'RECTANGLE',
    cellMask: BoardMasks.fullRect(8, 8),
    gravityDirection: 'DOWN',
    portals: {},
    chestDropCoords: [],
    initialChestCoords: [],
    initialObstacles: {
      [coordKey(2, 2)]: 'STONE_BARRIER',
      [coordKey(2, 5)]: 'STONE_BARRIER',
      [coordKey(5, 2)]: 'STONE_BARRIER',
      [coordKey(5, 5)]: 'STONE_BARRIER',
      [coordKey(3, 3)]: 'CRATE_2',
      [coordKey(3, 4)]: 'CRATE_2',
      [coordKey(4, 3)]: 'MONSTER_BLOCKER',
      [coordKey(4, 4)]: 'MONSTER_BLOCKER'
    },
    moves: 28,
    timeLimitSeconds: 125,
    nightmareScenario: 'FALLING_STONES',
    starThresholds: [8600, 13000, 17500],
    goals: [
      { obstacleKind: 'STONE', targetCount: 4 },
      { obstacleKind: 'CRATE', targetCount: 2 },
      { obstacleKind: 'MONSTER', targetCount: 2 }
    ],
    coinReward: 550
  }
];


export const TOTAL_CAMPAIGN_LEVELS = 200;
export const TOTAL_CHAPTERS = 10;

export function chapterForLevel(levelNumber: number): number {
  if (levelNumber <= 10) return 1;
  if (levelNumber <= 20) return 2;
  if (levelNumber <= 30) return 3;
  if (levelNumber <= 50) return 4;
  if (levelNumber <= 75) return 5;
  if (levelNumber <= 100) return 6;
  if (levelNumber <= 125) return 7;
  if (levelNumber <= 150) return 8;
  if (levelNumber <= 175) return 9;
  return 10;
}

const NIGHTMARE_SCHEDULE: Record<number, NightmareScenario> = {
  38: 'BURNING_CASTLE',
  46: 'RISING_WATER',
  56: 'DRAGON_ATTACK',
  66: 'COLLAPSING_TOWER',
  76: 'POISONOUS_TRAP',
  86: 'LAVA_ESCAPE',
  96: 'FROZEN_PRISON',
  108: 'FALLING_STONES',
  118: 'BURNING_CASTLE',
  128: 'DRAGON_ATTACK',
  140: 'RISING_WATER',
  152: 'COLLAPSING_TOWER',
  164: 'POISONOUS_TRAP',
  176: 'LAVA_ESCAPE',
  188: 'FROZEN_PRISON',
  198: 'FALLING_STONES'
};

const BOSS_LEVELS = new Set([50, 75, 100, 125, 150, 175, 200]);

interface ShapeSpec {
  shapeKind: BoardShapeKind;
  rows: number;
  cols: number;
  cellMask: boolean[][];
  portals: Record<string, GridCoord>;
}

function buildShapeSpec(n: number): ShapeSpec {
  const highTier = n >= 100;
  const shapes: BoardShapeKind[] = [
    'TWIN_CHAMBERS',
    'ROYAL_CROWN',
    'OCTAGON_BASTION',
    'DIAMOND',
    'PORTAL_ISLANDS',
    'CITADEL_HOLED',
    'CROSS',
    'T_SHAPE',
    'L_SHAPE',
    'IRREGULAR',
    'RECTANGLE'
  ];
  const shapeKind = BOSS_LEVELS.has(n)
    ? n === 200
      ? 'ROYAL_CROWN'
      : 'OCTAGON_BASTION'
    : shapes[(n * 3 + Math.floor(n / 7)) % shapes.length];

  switch (shapeKind) {
    case 'TWIN_CHAMBERS': {
      const rows = 8;
      const cols = 7;
      return { shapeKind, rows, cols, cellMask: BoardMasks.twinChambers(rows, cols), portals: {} };
    }
    case 'ROYAL_CROWN': {
      const rows = highTier ? 9 : 8;
      const cols = highTier ? 9 : 7;
      return { shapeKind, rows, cols, cellMask: BoardMasks.royalCrown(rows, cols), portals: {} };
    }
    case 'OCTAGON_BASTION': {
      const rows = highTier ? 9 : 8;
      const cols = highTier ? 9 : 8;
      return { shapeKind, rows, cols, cellMask: BoardMasks.octagonBastion(rows, cols), portals: {} };
    }
    case 'DIAMOND': {
      const size = highTier ? 9 : 8;
      return { shapeKind, rows: size, cols: size, cellMask: BoardMasks.diamond(size), portals: {} };
    }
    case 'PORTAL_ISLANDS': {
      const rows = 8;
      const cols = 8;
      return {
        shapeKind,
        rows,
        cols,
        cellMask: BoardMasks.portalIslands(rows, cols),
        portals: {
          [coordKey(rows - 1, 1)]: { row: 0, col: cols - 2 },
          [coordKey(rows - 1, 2)]: { row: 0, col: cols - 3 }
        }
      };
    }
    case 'CITADEL_HOLED': {
      const rows = highTier ? 9 : 8;
      const cols = highTier ? 9 : 8;
      const rMid = Math.floor(rows / 2);
      const cMid = Math.floor(cols / 2);
      return {
        shapeKind,
        rows,
        cols,
        cellMask: BoardMasks.holedCitadel(rows, cols, [
          { row: rMid - 1, col: cMid - 1 },
          { row: rMid - 1, col: cMid },
          { row: rMid, col: cMid - 1 },
          { row: rMid, col: cMid }
        ]),
        portals: {}
      };
    }
    case 'CROSS': {
      const size = highTier ? 9 : 8;
      return { shapeKind, rows: size, cols: size, cellMask: BoardMasks.cross(size, 4), portals: {} };
    }
    case 'T_SHAPE': {
      return {
        shapeKind,
        rows: 8,
        cols: 8,
        cellMask: BoardMasks.tShape(8, 8, 3, 4),
        portals: {}
      };
    }
    case 'L_SHAPE': {
      return {
        shapeKind,
        rows: 8,
        cols: 8,
        cellMask: BoardMasks.lShape(8, 8, 3, 3),
        portals: {}
      };
    }
    case 'IRREGULAR': {
      return {
        shapeKind,
        rows: 8,
        cols: 7,
        cellMask: BoardMasks.hourglass(8, 7),
        portals: {}
      };
    }
    default: {
      const rows = highTier ? 9 : 8;
      const cols = 8;
      return {
        shapeKind: 'RECTANGLE',
        rows,
        cols,
        cellMask: BoardMasks.fullRect(rows, cols),
        portals: {}
      };
    }
  }
}

function obstacleToGoalKind(obs: ObstacleType): ObstacleGoalKind | null {
  switch (obs) {
    case 'ICE':
      return 'ICE';
    case 'CRATE_1':
    case 'CRATE_2':
      return 'CRATE';
    case 'ROYAL_LOCK':
      return 'LOCK';
    case 'STONE_BARRIER':
      return 'STONE';
    case 'MAGICAL_SEAL':
      return 'SEAL';
    case 'MONSTER_BLOCKER':
      return 'MONSTER';
    case 'FIRE_CELL':
      return 'FIRE';
    case 'WATER_CELL':
      return 'WATER';
    default:
      return null;
  }
}

function buildExpandedLevel(n: number): LevelDefinition {
  const chapter = chapterForLevel(n);
  const nightmareScenario = NIGHTMARE_SCHEDULE[n] ?? null;
  const isBossStage = BOSS_LEVELS.has(n);
  const isTreasureRush =
    nightmareScenario === null && !isBossStage && n % 10 === 0;
  const hasPortalsForced = n % 10 === 0 || n % 13 === 0;

  let spec = buildShapeSpec(n);
  if (isTreasureRush && Object.keys(spec.portals).length === 0) {
    // Keep treasure drops crisp & vertical
    spec = {
      shapeKind: n % 20 === 0 ? 'OCTAGON_BASTION' : 'RECTANGLE',
      rows: n >= 100 ? 9 : 8,
      cols: 8,
      cellMask:
        n % 20 === 0
          ? BoardMasks.octagonBastion(n >= 100 ? 9 : 8, 8)
          : BoardMasks.fullRect(n >= 100 ? 9 : 8, 8),
      portals: {}
    };
  } else if (hasPortalsForced && !isTreasureRush && nightmareScenario === null && spec.shapeKind !== 'PORTAL_ISLANDS') {
    spec = {
      shapeKind: 'PORTAL_ISLANDS',
      rows: 8,
      cols: 8,
      cellMask: BoardMasks.portalIslands(8, 8),
      portals: {
        [coordKey(7, 1)]: { row: 0, col: 6 },
        [coordKey(7, 2)]: { row: 0, col: 5 }
      }
    };
  }

  const { rows, cols, cellMask, portals, shapeKind } = spec;
  const hasPortals = Object.keys(portals).length > 0;

  // Gravity direction: rotate every few levels unless portals or chest rush require DOWN
  const gravPool: GravityDirection[] = ['DOWN', 'LEFT', 'RIGHT', 'UP'];
  const gravityDirection: GravityDirection =
    isTreasureRush || hasPortals || nightmareScenario !== null || isBossStage
      ? 'DOWN'
      : n % 4 === 2
      ? gravPool[(n + chapter) % gravPool.length]
      : 'DOWN';

  // Chest placement (Treasure Rush or Lava Escape nightmares)
  const chestDropCoords: string[] = [];
  const initialChestCoords: string[] = [];
  const chestColumns = new Set<number>();

  if (isTreasureRush || nightmareScenario === 'LAVA_ESCAPE') {
    const desiredChests = n >= 120 ? 3 : 2;
    for (let c = 1; c < cols - 1 && initialChestCoords.length < desiredChests; c++) {
      let allOpen = true;
      for (let r = 0; r < rows; r++) {
        if (!cellMask[r][c]) {
          allOpen = false;
          break;
        }
      }
      if (allOpen) {
        initialChestCoords.push(coordKey(0, c));
        chestDropCoords.push(coordKey(rows - 1, c));
        chestColumns.add(c);
      }
    }
  }

  // Build valid inner cells (avoiding borders & portal entries & chest columns)
  const validCells: GridCoord[] = [];
  for (let r = 1; r < rows - 1; r++) {
    for (let c = 1; c < cols - 1; c++) {
      if (!cellMask[r][c]) continue;
      if (chestColumns.has(c)) continue;
      const k = coordKey(r, c);
      if (portals[k]) continue;
      validCells.push({ row: r, col: c });
    }
  }

  // Deterministic pseudo-random selector seeded by level number
  const pickOrder = [...validCells].sort((a, b) => {
    const ha = ((a.row * 31 + a.col * 17 + n * 13) % 97);
    const hb = ((b.row * 31 + b.col * 17 + n * 13) % 97);
    return ha - hb;
  });

  const initialObstacles: Record<string, ObstacleType> = {};
  const placedCounts: Partial<Record<ObstacleGoalKind, number>> = {};

  const placeObs = (obs: ObstacleType, targetCount: number) => {
    let placed = 0;
    for (const pt of pickOrder) {
      if (placed >= targetCount) break;
      const k = coordKey(pt.row, pt.col);
      if (initialObstacles[k]) continue;
      initialObstacles[k] = obs;
      placed++;
      const gKind = obstacleToGoalKind(obs);
      if (gKind) {
        placedCounts[gKind] = (placedCounts[gKind] ?? 0) + 1;
      }
    }
  };

  if (nightmareScenario === 'BURNING_CASTLE') {
    placeObs('FIRE_CELL', Math.min(8, 4 + Math.floor(chapter / 3)));
    placeObs('CRATE_1', 4);
  } else if (nightmareScenario === 'DRAGON_ATTACK') {
    placeObs('MONSTER_BLOCKER', Math.min(7, 4 + Math.floor(chapter / 3)));
    placeObs('FIRE_CELL', 3);
  } else if (nightmareScenario === 'RISING_WATER') {
    placeObs('WATER_CELL', Math.min(8, 5 + Math.floor(chapter / 3)));
    placeObs('MAGICAL_SEAL', 3);
  } else if (nightmareScenario === 'COLLAPSING_TOWER') {
    placeObs('STONE_BARRIER', 4);
    placeObs('ROYAL_LOCK', 4);
  } else if (nightmareScenario === 'POISONOUS_TRAP') {
    placeObs('MOVING_HAZARD', Math.min(6, 3 + Math.floor(chapter / 3)));
    placeObs('CRATE_2', 4);
  } else if (nightmareScenario === 'FROZEN_PRISON') {
    placeObs('ICE', 8);
    placeObs('ROYAL_LOCK', 4);
  } else if (nightmareScenario === 'FALLING_STONES') {
    placeObs('STONE_BARRIER', 4);
    placeObs('MONSTER_BLOCKER', 4);
  } else if (isBossStage) {
    placeObs('MONSTER_BLOCKER', 4);
    placeObs('CRATE_2', 4);
    placeObs('ICE', 6);
    placeObs('STONE_BARRIER', 2);
  } else if (isTreasureRush) {
    placeObs('ICE', 4);
    placeObs('CRATE_1', 4);
  } else {
    // Rotating rich obstacle pairings every few levels
    const theme = n % 7;
    const primaryQty = Math.min(10, 4 + Math.floor(n / 35));
    const secondaryQty = Math.min(6, 2 + Math.floor(n / 50));
    if (theme === 0) {
      placeObs('ICE', primaryQty);
      placeObs('MAGICAL_SEAL', secondaryQty);
    } else if (theme === 1) {
      placeObs('CRATE_2', primaryQty);
      placeObs('ROYAL_LOCK', secondaryQty);
    } else if (theme === 2) {
      placeObs('MONSTER_BLOCKER', Math.min(6, primaryQty));
      placeObs('ICE', secondaryQty);
    } else if (theme === 3) {
      placeObs('ROYAL_LOCK', primaryQty);
      placeObs('CRATE_1', secondaryQty);
    } else if (theme === 4) {
      placeObs('MAGICAL_SEAL', Math.min(6, primaryQty));
      placeObs('MOVING_HAZARD', 2);
    } else if (theme === 5) {
      placeObs('STONE_BARRIER', Math.min(4, secondaryQty));
      placeObs('ICE', primaryQty);
    } else {
      placeObs('WATER_CELL', Math.min(6, primaryQty));
      placeObs('CRATE_2', secondaryQty);
    }
  }

  // Construct strictly solvable goals based on actual placed items
  const goals: LevelGoal[] = [];
  if (initialChestCoords.length > 0) {
    goals.push({ obstacleKind: 'CHEST', targetCount: initialChestCoords.length });
  }

  const orderedKinds: ObstacleGoalKind[] = [
    'MONSTER',
    'FIRE',
    'WATER',
    'STONE',
    'SEAL',
    'LOCK',
    'CRATE',
    'ICE'
  ];
  for (const kind of orderedKinds) {
    const count = placedCounts[kind] ?? 0;
    if (count > 0 && goals.length < 2) {
      goals.push({ obstacleKind: kind, targetCount: count });
    }
  }

  const pieceGoalTarget = Math.min(
    55,
    24 + Math.floor(n / 6) + (isBossStage ? 10 : 0)
  );
  const p1 = ALL_PIECE_TYPES[(n + chapter) % ALL_PIECE_TYPES.length];
  const p2 = ALL_PIECE_TYPES[(n + chapter + 3) % ALL_PIECE_TYPES.length];
  goals.push({ pieceType: p1, targetCount: pieceGoalTarget });
  if (goals.length < 2) {
    goals.push({ pieceType: p2, targetCount: Math.max(18, pieceGoalTarget - 6) });
  }

  // Starting specials ("Magic Surge" every 5 levels + all Boss stages + stone stages)
  const hasStones = (placedCounts.STONE ?? 0) > 0;
  const startingSpecials = isBossStage
    ? 3
    : n % 5 === 0
    ? 2
    : hasStones
    ? 2
    : 0;

  const baseMoves = nightmareScenario
    ? 24 + Math.floor(n / 55)
    : isBossStage
    ? 30 + Math.floor(n / 60)
    : 25 + Math.floor(n / 45) + (hasStones ? 2 : 0);

  const star1 = 5500 + n * 240;
  const star2 = Math.round(star1 * 1.48);
  const star3 = Math.round(star1 * 1.96);

  const coinReward = isBossStage
    ? 600 + n * 7
    : isTreasureRush
    ? 420 + n * 4
    : nightmareScenario
    ? 360 + n * 3
    : 220 + n * 2;

  return {
    number: n,
    chapter,
    rows,
    cols,
    shapeKind,
    cellMask,
    gravityDirection,
    portals,
    chestDropCoords,
    initialChestCoords,
    initialObstacles,
    moves: Math.min(36, baseMoves),
    timeLimitSeconds: nightmareScenario ? Math.min(150, 110 + Math.floor(n / 10) * 2) : null,
    nightmareScenario,
    starThresholds: [star1, star2, star3],
    goals,
    coinReward,
    startingSpecials,
    isTreasureRush,
    isBossStage
  };
}

const EXPANDED_LEVELS_31_TO_200: LevelDefinition[] = Array.from(
  { length: TOTAL_CAMPAIGN_LEVELS - 30 },
  (_, idx) => buildExpandedLevel(31 + idx)
);

const BASE_CAMPAIGN_LEVELS_1_TO_200: LevelDefinition[] = [
  ...BASE_LEVELS_1_TO_30,
  ...EXPANDED_LEVELS_31_TO_200
];

export let LEVEL_CATALOG: LevelDefinition[] = [...BASE_CAMPAIGN_LEVELS_1_TO_200];

const REMOTE_LEVEL_NAMES_AR: Record<number, string> = {};
const REMOTE_LEVEL_NAMES_EN: Record<number, string> = {};
const REMOTE_CHAPTER_META: Record<number, RemoteChapterMeta> = {};

function maskForRemoteShape(shape: BoardShapeKind, rows: number, cols: number): boolean[][] {
  switch (shape) {
    case 'DIAMOND':
      return BoardMasks.diamond(Math.min(rows, cols));
    case 'CROSS':
      return BoardMasks.cross(Math.min(rows, cols), 3);
    case 'L_SHAPE':
      return BoardMasks.lShape(rows, cols, 2, 2);
    case 'T_SHAPE':
      return BoardMasks.tShape(rows, cols, 3, Math.max(3, Math.floor(cols / 2)));
    case 'PORTAL_ISLANDS':
      return BoardMasks.portalIslands(rows, cols);
    case 'CITADEL_HOLED':
      return BoardMasks.holedCitadel(rows, cols, [
        { row: Math.floor(rows / 2), col: Math.floor(cols / 2) },
        { row: Math.floor(rows / 2) - 1, col: Math.floor(cols / 2) - 1 }
      ]);
    case 'TWIN_CHAMBERS':
      return BoardMasks.twinChambers(rows, cols);
    case 'ROYAL_CROWN':
      return BoardMasks.royalCrown(rows, cols);
    case 'OCTAGON_BASTION':
      return BoardMasks.octagonBastion(rows, cols);
    default:
      return BoardMasks.fullRect(rows, cols);
  }
}

export function compileRemoteLevel(spec: RemoteLevelSpec): LevelDefinition {
  const n = Math.max(1, spec.number);
  const rows = Math.max(6, Math.min(9, spec.rows ?? 9));
  const cols = Math.max(6, Math.min(9, spec.cols ?? 9));
  const shapeKind: BoardShapeKind = spec.shapeKind ?? 'RECTANGLE';
  const cellMask = maskForRemoteShape(shapeKind, rows, cols);
  const actualRows = cellMask.length;
  const actualCols = cellMask[0]?.length ?? cols;
  const gravityDirection: GravityDirection = spec.gravityDirection ?? 'DOWN';
  const nightmareScenario = spec.nightmareScenario ?? null;
  const isTreasureRush = Boolean(spec.isTreasureRush);
  const isBossStage = Boolean(spec.isBossStage);

  const portals: Record<string, GridCoord> = {};
  if (shapeKind === 'PORTAL_ISLANDS') {
    portals[coordKey(actualRows - 1, 1)] = { row: 0, col: Math.max(1, actualCols - 2) };
    portals[coordKey(actualRows - 1, 2)] = { row: 0, col: Math.max(1, actualCols - 3) };
  } else if (shapeKind === 'TWIN_CHAMBERS') {
    portals[coordKey(actualRows - 1, 1)] = { row: 0, col: actualCols - 2 };
  }

  const chestDropCoords: string[] = [];
  const initialChestCoords: string[] = [];
  const chestColumns = new Set<number>();
  const wantsChests =
    isTreasureRush ||
    nightmareScenario === 'LAVA_ESCAPE' ||
    spec.obstaclePreset === 'WATER_AND_CHESTS' ||
    Boolean(spec.goals?.some((g) => g.obstacleKind === 'CHEST'));

  if (wantsChests) {
    for (let c = 1; c < actualCols - 1 && initialChestCoords.length < 2; c++) {
      let open = true;
      for (let r = 0; r < actualRows; r++) {
        if (!cellMask[r][c]) {
          open = false;
          break;
        }
      }
      if (open) {
        initialChestCoords.push(coordKey(0, c));
        chestDropCoords.push(coordKey(actualRows - 1, c));
        chestColumns.add(c);
      }
    }
  }

  const validCells: GridCoord[] = [];
  for (let r = 1; r < actualRows - 1; r++) {
    for (let c = 1; c < actualCols - 1; c++) {
      if (!cellMask[r][c] || chestColumns.has(c)) continue;
      if (portals[coordKey(r, c)]) continue;
      validCells.push({ row: r, col: c });
    }
  }
  validCells.sort((a, b) => {
    const ha = (a.row * 29 + a.col * 19 + n * 11) % 89;
    const hb = (b.row * 29 + b.col * 19 + n * 11) % 89;
    return ha - hb;
  });

  const initialObstacles: Record<string, ObstacleType> = {};
  const placedCounts: Partial<Record<ObstacleGoalKind, number>> = {};
  const obsQuota = Math.max(0, Math.min(20, spec.obstacleCount ?? 10));

  const place = (obs: ObstacleType, count: number) => {
    let added = 0;
    for (const pt of validCells) {
      if (added >= count) break;
      const k = coordKey(pt.row, pt.col);
      if (initialObstacles[k]) continue;
      initialObstacles[k] = obs;
      added++;
      const gk = obstacleToGoalKind(obs);
      if (gk) placedCounts[gk] = (placedCounts[gk] ?? 0) + 1;
    }
  };

  const preset = spec.obstaclePreset ?? 'ICE_AND_LOCKS';
  const half = Math.max(2, Math.ceil(obsQuota / 2));
  const other = Math.max(2, obsQuota - half);
  if (preset === 'ICE') place('ICE', obsQuota);
  else if (preset === 'CRATES') place('CRATE_2', obsQuota);
  else if (preset === 'LOCKS') place('ROYAL_LOCK', obsQuota);
  else if (preset === 'ICE_AND_LOCKS') {
    place('ICE', half);
    place('ROYAL_LOCK', other);
  } else if (preset === 'STONES_AND_SEALS') {
    place('STONE_BARRIER', Math.min(6, half));
    place('MAGICAL_SEAL', other);
  } else if (preset === 'MONSTERS_AND_FIRE') {
    place('MONSTER_BLOCKER', Math.min(5, half));
    place('FIRE_CELL', Math.min(6, other));
  } else if (preset === 'WATER_AND_CHESTS') {
    place('WATER_CELL', Math.min(8, half));
    place('CRATE_1', other);
  } else if (preset === 'HAZARD_GAUNTLET') {
    place('MOVING_HAZARD', Math.min(5, half));
    place('CRATE_2', other);
  }

  let goals: LevelGoal[] = spec.goals && spec.goals.length > 0 ? [...spec.goals] : [];
  if (goals.length === 0) {
    if (initialChestCoords.length > 0) {
      goals.push({ obstacleKind: 'CHEST', targetCount: initialChestCoords.length });
    }
    const firstObs = (Object.keys(placedCounts) as ObstacleGoalKind[])[0];
    if (firstObs && (placedCounts[firstObs] ?? 0) > 0) {
      goals.push({ obstacleKind: firstObs, targetCount: placedCounts[firstObs] ?? 4 });
    }
    goals.push({
      pieceType: ALL_PIECE_TYPES[n % ALL_PIECE_TYPES.length],
      targetCount: 36
    });
  } else {
    // Clamp obstacle goals to what actually exists on board so levels never softlock
    goals = goals.map((g) => {
      if (g.obstacleKind && g.obstacleKind !== 'SCORE' && g.obstacleKind !== 'CHEST') {
        const available = placedCounts[g.obstacleKind] ?? 0;
        if (available > 0 && g.targetCount > available) {
          return { ...g, targetCount: available };
        }
      }
      if (g.obstacleKind === 'CHEST' && initialChestCoords.length > 0) {
        return { ...g, targetCount: Math.min(g.targetCount, initialChestCoords.length) };
      }
      return g;
    });
  }

  const s1 = spec.starThresholds?.[0] ?? 6500 + n * 220;
  const s2 = spec.starThresholds?.[1] ?? Math.round(s1 * 1.48);
  const s3 = spec.starThresholds?.[2] ?? Math.round(s1 * 1.95);

  return {
    number: n,
    chapter: Math.max(1, spec.chapter || chapterForLevel(n)),
    rows: actualRows,
    cols: actualCols,
    shapeKind,
    cellMask,
    gravityDirection,
    portals,
    chestDropCoords,
    initialChestCoords,
    initialObstacles,
    moves: Math.max(12, Math.min(50, spec.moves ?? 28)),
    timeLimitSeconds: spec.timeLimitSeconds ?? (nightmareScenario ? 125 : null),
    nightmareScenario,
    starThresholds: [s1, s2, s3],
    goals,
    coinReward: spec.coinReward ?? 500,
    startingSpecials: spec.startingSpecials ?? 0,
    isTreasureRush,
    isBossStage
  };
}

export let NIGHTMARE_LEVELS: LevelDefinition[] = LEVEL_CATALOG.filter(isNightmareLevel);

export function setDynamicOtaOverlay(
  remoteSpecs: RemoteLevelSpec[],
  remoteChapters: RemoteChapterMeta[]
): void {
  Object.keys(REMOTE_LEVEL_NAMES_AR).forEach((k) => delete REMOTE_LEVEL_NAMES_AR[Number(k)]);
  Object.keys(REMOTE_LEVEL_NAMES_EN).forEach((k) => delete REMOTE_LEVEL_NAMES_EN[Number(k)]);
  Object.keys(REMOTE_CHAPTER_META).forEach((k) => delete REMOTE_CHAPTER_META[Number(k)]);

  remoteChapters.forEach((ch) => {
    REMOTE_CHAPTER_META[ch.chapter] = ch;
  });

  const mergedMap = new Map<number, LevelDefinition>();
  BASE_CAMPAIGN_LEVELS_1_TO_200.forEach((lvl) => {
    mergedMap.set(lvl.number, lvl);
  });

  remoteSpecs.forEach((spec) => {
    const compiled = compileRemoteLevel(spec);
    mergedMap.set(compiled.number, compiled);
    if (spec.nameAr) REMOTE_LEVEL_NAMES_AR[compiled.number] = spec.nameAr;
    if (spec.nameEn) REMOTE_LEVEL_NAMES_EN[compiled.number] = spec.nameEn;
  });

  LEVEL_CATALOG = Array.from(mergedMap.values()).sort((a, b) => a.number - b.number);
  NIGHTMARE_LEVELS = LEVEL_CATALOG.filter(isNightmareLevel);
}

export function getTotalChaptersCount(): number {
  const maxChapterInLevels = LEVEL_CATALOG.reduce((m, l) => Math.max(m, l.chapter), TOTAL_CHAPTERS);
  const maxRemoteChapter = Object.keys(REMOTE_CHAPTER_META).reduce(
    (m, k) => Math.max(m, Number(k) || 0),
    TOTAL_CHAPTERS
  );
  return Math.max(TOTAL_CHAPTERS, maxChapterInLevels, maxRemoteChapter);
}

export function getRemoteLevelCustomName(levelNumber: number, lang: GameLanguage): string | null {
  return lang === 'ar'
    ? REMOTE_LEVEL_NAMES_AR[levelNumber] ?? null
    : REMOTE_LEVEL_NAMES_EN[levelNumber] ?? null;
}

export function getRemoteChapterCustomName(chapterNumber: number, lang: GameLanguage): string | null {
  const meta = REMOTE_CHAPTER_META[chapterNumber];
  if (!meta) return null;
  return lang === 'ar' ? meta.nameAr : meta.nameEn;
}

export function dynamicChapterForLevel(levelNumber: number): number {
  const found = LEVEL_CATALOG.find((lvl) => lvl.number === levelNumber);
  if (found) return found.chapter;
  return chapterForLevel(levelNumber);
}

export function levelByNumber(number: number): LevelDefinition {
  return LEVEL_CATALOG.find((lvl) => lvl.number === number) ?? LEVEL_CATALOG[0];
}

export function isNightmareLevel(level: LevelDefinition): boolean {
  return level.nightmareScenario !== null;
}


