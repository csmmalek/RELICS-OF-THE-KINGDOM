import {
  ALL_PIECE_TYPES,
  BoardPiece,
  coordKey,
  GridCoord,
  HintPair,
  LevelDefinition,
  ObstacleGoalKind,
  ObstacleType,
  parseCoordKey,
  PieceType,
  SpecialType
} from '../types/game';

let nextPieceIdCounter = 1;

function randomChoice<T>(items: readonly T[]): T {
  return items[Math.floor(Math.random() * items.length)];
}

export function newPiece(
  type: PieceType,
  special: SpecialType = 'NONE',
  isChest = false
): BoardPiece {
  return {
    id: nextPieceIdCounter++,
    type,
    special,
    isChest
  };
}

export function isInsideMask(mask: boolean[][], row: number, col: number): boolean {
  return row >= 0 && row < mask.length && col >= 0 && col < (mask[row]?.length ?? 0) && mask[row][col];
}

export function isSolidBlocker(obs: ObstacleType): boolean {
  return (
    obs === 'CRATE_1' ||
    obs === 'CRATE_2' ||
    obs === 'STONE_BARRIER' ||
    obs === 'MAGICAL_SEAL' ||
    obs === 'MONSTER_BLOCKER'
  );
}

export function isPinnedObstacle(obs: ObstacleType): boolean {
  return isSolidBlocker(obs) || obs === 'ROYAL_LOCK';
}

export function canSwapCell(
  obstacles: ObstacleType[][],
  mask: boolean[][],
  coord: GridCoord
): boolean {
  if (!isInsideMask(mask, coord.row, coord.col)) return false;
  const obs = obstacles[coord.row]?.[coord.col] ?? 'NONE';
  if (isSolidBlocker(obs)) return false;
  return obs !== 'ROYAL_LOCK' && obs !== 'MOVING_HAZARD';
}

export function createInitialObstacles(level: LevelDefinition): ObstacleType[][] {
  return Array.from({ length: level.rows }, (_, r) =>
    Array.from({ length: level.cols }, (_, c) => {
      if (!isInsideMask(level.cellMask, r, c)) return 'NONE';
      return level.initialObstacles[coordKey(r, c)] ?? 'NONE';
    })
  );
}

export function areAdjacent(a: GridCoord, b: GridCoord): boolean {
  return Math.abs(a.row - b.row) + Math.abs(a.col - b.col) === 1;
}

export interface MatchCluster {
  cells: GridCoord[];
  cellKeys: Set<string>;
  pieceType: PieceType;
  spawnedSpecial: SpecialType;
  spawnCoord: GridCoord;
}

export interface MatchAnalysis {
  clusters: MatchCluster[];
  allMatchedKeys: Set<string>;
}

function isMatchable(piece: BoardPiece | null | undefined): piece is BoardPiece {
  return piece !== null && piece !== undefined && !piece.isChest && piece.special !== 'KINGS_SEAL';
}

export function analyzeMatches(
  board: (BoardPiece | null)[][],
  mask?: boolean[][],
  preferredSpawnKeys: Set<string> = new Set()
): MatchAnalysis {
  const rows = board.length;
  const cols = board[0]?.length ?? 0;
  if (rows === 0 || cols === 0) {
    return { clusters: [], allMatchedKeys: new Set() };
  }

  const horizontalRuns: GridCoord[][] = [];
  const verticalRuns: GridCoord[][] = [];

  for (let r = 0; r < rows; r++) {
    let c = 0;
    while (c < cols) {
      if (mask && !isInsideMask(mask, r, c)) {
        c++;
        continue;
      }
      const startPiece = board[r][c];
      if (!isMatchable(startPiece)) {
        c++;
        continue;
      }
      const run: GridCoord[] = [{ row: r, col: c }];
      let nc = c + 1;
      while (nc < cols) {
        if (mask && !isInsideMask(mask, r, nc)) break;
        const p = board[r][nc];
        if (isMatchable(p) && p.type === startPiece.type) {
          run.push({ row: r, col: nc });
          nc++;
        } else {
          break;
        }
      }
      if (run.length >= 3) {
        horizontalRuns.push(run);
      }
      c = nc;
    }
  }

  for (let c = 0; c < cols; c++) {
    let r = 0;
    while (r < rows) {
      if (mask && !isInsideMask(mask, r, c)) {
        r++;
        continue;
      }
      const startPiece = board[r][c];
      if (!isMatchable(startPiece)) {
        r++;
        continue;
      }
      const run: GridCoord[] = [{ row: r, col: c }];
      let nr = r + 1;
      while (nr < rows) {
        if (mask && !isInsideMask(mask, nr, c)) break;
        const p = board[nr][c];
        if (isMatchable(p) && p.type === startPiece.type) {
          run.push({ row: nr, col: c });
          nr++;
        } else {
          break;
        }
      }
      if (run.length >= 3) {
        verticalRuns.push(run);
      }
      r = nr;
    }
  }

  if (horizontalRuns.length === 0 && verticalRuns.length === 0) {
    return { clusters: [], allMatchedKeys: new Set() };
  }

  interface TaggedRun {
    cells: GridCoord[];
    keys: Set<string>;
    isHorizontal: boolean;
    type: PieceType;
  }

  const allRuns: TaggedRun[] = [
    ...horizontalRuns.map((cells) => ({
      cells,
      keys: new Set(cells.map((pt) => coordKey(pt.row, pt.col))),
      isHorizontal: true,
      type: board[cells[0].row][cells[0].col]!.type
    })),
    ...verticalRuns.map((cells) => ({
      cells,
      keys: new Set(cells.map((pt) => coordKey(pt.row, pt.col))),
      isHorizontal: false,
      type: board[cells[0].row][cells[0].col]!.type
    }))
  ];

  const visited = new Array<boolean>(allRuns.length).fill(false);
  const clusters: MatchCluster[] = [];

  for (let i = 0; i < allRuns.length; i++) {
    if (visited[i]) continue;
    const queue: number[] = [i];
    const groupIndices: number[] = [];
    visited[i] = true;

    while (queue.length > 0) {
      const cur = queue.shift()!;
      groupIndices.push(cur);
      for (let j = 0; j < allRuns.length; j++) {
        if (!visited[j] && allRuns[j].type === allRuns[cur].type) {
          let overlaps = false;
          for (const key of allRuns[j].keys) {
            if (allRuns[cur].keys.has(key)) {
              overlaps = true;
              break;
            }
          }
          if (overlaps) {
            visited[j] = true;
            queue.push(j);
          }
        }
      }
    }

    const mergedKeySet = new Set<string>();
    const mergedCells: GridCoord[] = [];
    let hasHoriz = false;
    let hasVert = false;
    let maxRunLen = 0;

    for (const idx of groupIndices) {
      const run = allRuns[idx];
      if (run.isHorizontal) hasHoriz = true;
      else hasVert = true;
      if (run.cells.length > maxRunLen) maxRunLen = run.cells.length;
      for (const cell of run.cells) {
        const key = coordKey(cell.row, cell.col);
        if (!mergedKeySet.has(key)) {
          mergedKeySet.add(key);
          mergedCells.push(cell);
        }
      }
    }

    let special: SpecialType = 'NONE';
    if (maxRunLen >= 5) {
      special = 'KINGS_SEAL';
    } else if (hasHoriz && hasVert) {
      special = 'SIEGE_BOMB';
    } else if (maxRunLen === 4) {
      special = hasHoriz ? 'LIGHTNING_V' : 'LIGHTNING_H';
    }

    let spawnAt = mergedCells[Math.floor(mergedCells.length / 2)];
    for (const cell of mergedCells) {
      if (preferredSpawnKeys.has(coordKey(cell.row, cell.col))) {
        spawnAt = cell;
        break;
      }
    }

    clusters.push({
      cells: mergedCells,
      cellKeys: mergedKeySet,
      pieceType: allRuns[groupIndices[0]].type,
      spawnedSpecial: special,
      spawnCoord: spawnAt
    });
  }

  const allMatchedKeys = new Set<string>();
  for (const cluster of clusters) {
    for (const key of cluster.cellKeys) {
      allMatchedKeys.add(key);
    }
  }

  return { clusters, allMatchedKeys };
}

export function areaRadius(center: GridCoord, radius: number, mask: boolean[][]): GridCoord[] {
  const result: GridCoord[] = [];
  for (let r = center.row - radius; r <= center.row + radius; r++) {
    for (let c = center.col - radius; c <= center.col + radius; c++) {
      if (isInsideMask(mask, r, c)) {
        result.push({ row: r, col: c });
      }
    }
  }
  return result;
}

export function area3x3(center: GridCoord, mask: boolean[][]): GridCoord[] {
  return areaRadius(center, 1, mask);
}

export interface SpecialComboResult {
  clearedKeys: Set<string>;
  triggeredBombs: GridCoord[];
  triggeredRows: number[];
  triggeredCols: number[];
  triggeredSealCoord: GridCoord | null;
}

export function resolveSpecialSwap(
  board: (BoardPiece | null)[][],
  mask: boolean[][],
  a: GridCoord,
  b: GridCoord
): SpecialComboResult | null {
  const rowsCount = board.length;
  const colsCount = board[0]?.length ?? 0;
  const pieceA = board[a.row]?.[a.col];
  const pieceB = board[b.row]?.[b.col];
  if (!pieceA || !pieceB) return null;
  if (pieceA.isChest || pieceB.isChest) return null;

  const spA = pieceA.special;
  const spB = pieceB.special;
  if (spA === 'NONE' && spB === 'NONE') return null;

  // King's Seal + King's Seal -> clear entire masked board
  if (spA === 'KINGS_SEAL' && spB === 'KINGS_SEAL') {
    const all = new Set<string>();
    for (let r = 0; r < rowsCount; r++) {
      for (let c = 0; c < colsCount; c++) {
        if (isInsideMask(mask, r, c)) all.add(coordKey(r, c));
      }
    }
    return {
      clearedKeys: all,
      triggeredBombs: [a, b],
      triggeredRows: [a.row, b.row],
      triggeredCols: [a.col, b.col],
      triggeredSealCoord: b
    };
  }

  // King's Seal + any piece -> clear all of partner's type
  if (spA === 'KINGS_SEAL' || spB === 'KINGS_SEAL') {
    const sealCoord = spA === 'KINGS_SEAL' ? a : b;
    const partner = spA === 'KINGS_SEAL' ? pieceB : pieceA;
    const partnerCoord = spA === 'KINGS_SEAL' ? b : a;

    const cleared = new Set<string>([
      coordKey(sealCoord.row, sealCoord.col),
      coordKey(partnerCoord.row, partnerCoord.col)
    ]);
    const rows: number[] = [];
    const cols: number[] = [];
    const bombs: GridCoord[] = [];

    for (let r = 0; r < rowsCount; r++) {
      for (let c = 0; c < colsCount; c++) {
        if (!isInsideMask(mask, r, c)) continue;
        const p = board[r][c];
        if (p && !p.isChest && p.type === partner.type) {
          const coord = { row: r, col: c };
          cleared.add(coordKey(r, c));
          if (partner.special === 'LIGHTNING_H') rows.push(r);
          else if (partner.special === 'LIGHTNING_V') cols.push(c);
          else if (partner.special === 'SIEGE_BOMB') bombs.push(coord);
        }
      }
    }
    for (const r of rows) {
      for (let c = 0; c < colsCount; c++) {
        if (isInsideMask(mask, r, c)) cleared.add(coordKey(r, c));
      }
    }
    for (const c of cols) {
      for (let r = 0; r < rowsCount; r++) {
        if (isInsideMask(mask, r, c)) cleared.add(coordKey(r, c));
      }
    }
    for (const center of bombs) {
      for (const cell of area3x3(center, mask)) {
        cleared.add(coordKey(cell.row, cell.col));
      }
    }

    return {
      clearedKeys: cleared,
      triggeredBombs: bombs,
      triggeredRows: rows,
      triggeredCols: cols,
      triggeredSealCoord: sealCoord
    };
  }

  // Both non-seal specials -> combined special blast
  if (spA !== 'NONE' && spB !== 'NONE') {
    const cleared = new Set<string>();
    const bombs: GridCoord[] = [];
    const rows: number[] = [];
    const cols: number[] = [];

    const isBombLightning =
      (spA === 'SIEGE_BOMB' && (spB === 'LIGHTNING_H' || spB === 'LIGHTNING_V')) ||
      (spB === 'SIEGE_BOMB' && (spA === 'LIGHTNING_H' || spA === 'LIGHTNING_V'));

    if (spA === 'SIEGE_BOMB' && spB === 'SIEGE_BOMB') {
      for (const cell of areaRadius(b, 2, mask)) cleared.add(coordKey(cell.row, cell.col));
      bombs.push(b);
    } else if (isBombLightning) {
      for (let dr = -1; dr <= 1; dr++) {
        const rr = Math.max(0, Math.min(rowsCount - 1, b.row + dr));
        rows.push(rr);
        for (let c = 0; c < colsCount; c++) {
          if (isInsideMask(mask, rr, c)) cleared.add(coordKey(rr, c));
        }
      }
      for (let dc = -1; dc <= 1; dc++) {
        const cc = Math.max(0, Math.min(colsCount - 1, b.col + dc));
        cols.push(cc);
        for (let r = 0; r < rowsCount; r++) {
          if (isInsideMask(mask, r, cc)) cleared.add(coordKey(r, cc));
        }
      }
      bombs.push(b);
    } else {
      rows.push(b.row);
      cols.push(b.col);
      for (let c = 0; c < colsCount; c++) {
        if (isInsideMask(mask, b.row, c)) cleared.add(coordKey(b.row, c));
      }
      for (let r = 0; r < rowsCount; r++) {
        if (isInsideMask(mask, r, b.col)) cleared.add(coordKey(r, b.col));
      }
    }

    return {
      clearedKeys: cleared,
      triggeredBombs: bombs,
      triggeredRows: rows,
      triggeredCols: cols,
      triggeredSealCoord: null
    };
  }

  return null;
}

export interface ExpandedClear {
  allClearedKeys: Set<string>;
  bombCenters: GridCoord[];
  lightningRows: number[];
  lightningCols: number[];
  sealCoords: GridCoord[];
}

export function expandSpecialChains(
  initialKeys: Set<string>,
  board: (BoardPiece | null)[][],
  mask: boolean[][]
): ExpandedClear {
  const rowsCount = board.length;
  const colsCount = board[0]?.length ?? 0;
  const cleared = new Set<string>();
  const queue: GridCoord[] = [];

  for (const key of initialKeys) {
    const coord = parseCoordKey(key);
    if (isInsideMask(mask, coord.row, coord.col)) {
      cleared.add(key);
      queue.push(coord);
    }
  }

  const processedSpecials = new Set<string>();
  const bombs: GridCoord[] = [];
  const rows: number[] = [];
  const cols: number[] = [];
  const seals: GridCoord[] = [];

  while (queue.length > 0) {
    const coord = queue.shift()!;
    const key = coordKey(coord.row, coord.col);
    const piece = board[coord.row]?.[coord.col];
    if (!piece || piece.isChest || piece.special === 'NONE' || processedSpecials.has(key)) continue;
    processedSpecials.add(key);

    const added: GridCoord[] = [];
    switch (piece.special) {
      case 'LIGHTNING_H':
        rows.push(coord.row);
        for (let c = 0; c < colsCount; c++) {
          if (isInsideMask(mask, coord.row, c)) added.push({ row: coord.row, col: c });
        }
        break;
      case 'LIGHTNING_V':
        cols.push(coord.col);
        for (let r = 0; r < rowsCount; r++) {
          if (isInsideMask(mask, r, coord.col)) added.push({ row: r, col: coord.col });
        }
        break;
      case 'SIEGE_BOMB':
        bombs.push(coord);
        added.push(...area3x3(coord, mask));
        break;
      case 'KINGS_SEAL': {
        seals.push(coord);
        const targetType = randomChoice(ALL_PIECE_TYPES);
        for (let r = 0; r < rowsCount; r++) {
          for (let c = 0; c < colsCount; c++) {
            const candidate = board[r][c];
            if (isInsideMask(mask, r, c) && candidate && !candidate.isChest && candidate.type === targetType) {
              added.push({ row: r, col: c });
            }
          }
        }
        break;
      }
    }

    for (const target of added) {
      const targetKey = coordKey(target.row, target.col);
      if (!cleared.has(targetKey)) {
        cleared.add(targetKey);
        queue.push(target);
      }
    }
  }

  return {
    allClearedKeys: cleared,
    bombCenters: bombs,
    lightningRows: rows,
    lightningCols: cols,
    sealCoords: seals
  };
}

export interface ObstacleDamageResult {
  nextObstacles: ObstacleType[][];
  brokenCounts: Partial<Record<ObstacleGoalKind, number>>;
  brokenEntries: Array<{ coord: GridCoord; obstacle: ObstacleType }>;
}

export function applyObstacleDamage(
  obstacles: ObstacleType[][],
  mask: boolean[][],
  matchedKeys: Set<string>,
  blastKeys: Set<string>,
  hasStrongBlast: boolean
): ObstacleDamageResult {
  const rows = obstacles.length;
  const cols = obstacles[0]?.length ?? 0;
  const next = obstacles.map((row) => [...row]);
  const brokenCounts: Partial<Record<ObstacleGoalKind, number>> = {};
  const brokenEntries: Array<{ coord: GridCoord; obstacle: ObstacleType }> = [];

  const incCount = (kind: ObstacleGoalKind) => {
    brokenCounts[kind] = (brokenCounts[kind] ?? 0) + 1;
  };

  const directHitKeys = new Set<string>([...matchedKeys, ...blastKeys]);
  const orthogonalToMatch = new Set<string>();
  for (const key of matchedKeys) {
    const coord = parseCoordKey(key);
    const neighbors = [
      { row: coord.row - 1, col: coord.col },
      { row: coord.row + 1, col: coord.col },
      { row: coord.row, col: coord.col - 1 },
      { row: coord.row, col: coord.col + 1 }
    ];
    for (const adj of neighbors) {
      if (isInsideMask(mask, adj.row, adj.col)) {
        orthogonalToMatch.add(coordKey(adj.row, adj.col));
      }
    }
  }

  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      if (!isInsideMask(mask, r, c)) continue;
      const key = coordKey(r, c);
      const obs = next[r][c];
      if (obs === 'NONE') continue;

      const hitDirectly = directHitKeys.has(key);
      const hitBlast = blastKeys.has(key) && hasStrongBlast;
      const hitAdjacent = orthogonalToMatch.has(key);
      const coord = { row: r, col: c };

      switch (obs) {
        case 'ICE':
          if (hitDirectly) {
            next[r][c] = 'NONE';
            incCount('ICE');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'ROYAL_LOCK':
          if (hitDirectly) {
            next[r][c] = 'NONE';
            incCount('LOCK');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'CRATE_2':
          if (hitBlast || hitAdjacent) {
            next[r][c] = 'CRATE_1';
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'CRATE_1':
          if (hitBlast || hitAdjacent) {
            next[r][c] = 'NONE';
            incCount('CRATE');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'MAGICAL_SEAL':
          if (hitBlast || hitAdjacent) {
            next[r][c] = 'NONE';
            incCount('SEAL');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'MONSTER_BLOCKER':
          if (hitBlast || hitAdjacent) {
            next[r][c] = 'NONE';
            incCount('MONSTER');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'STONE_BARRIER':
          if (hitBlast) {
            next[r][c] = 'NONE';
            incCount('STONE');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'FIRE_CELL':
          if (hitDirectly || hitAdjacent) {
            next[r][c] = 'NONE';
            incCount('FIRE');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'WATER_CELL':
          if (hitDirectly || hitAdjacent) {
            next[r][c] = 'NONE';
            incCount('WATER');
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
        case 'MOVING_HAZARD':
          if (hitBlast || hitAdjacent || hitDirectly) {
            next[r][c] = 'NONE';
            brokenEntries.push({ coord, obstacle: obs });
          }
          break;
      }
    }
  }

  return { nextObstacles: next, brokenCounts, brokenEntries };
}

export function shiftMovingHazards(
  obstacles: ObstacleType[][],
  board: (BoardPiece | null)[][],
  mask: boolean[][]
): ObstacleType[][] {
  const rows = obstacles.length;
  const cols = obstacles[0]?.length ?? 0;
  const next = obstacles.map((row) => [...row]);
  const hazardCoords: GridCoord[] = [];

  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      if (next[r][c] === 'MOVING_HAZARD') {
        hazardCoords.push({ row: r, col: c });
      }
    }
  }

  for (const h of hazardCoords) {
    const candidates = [
      { row: h.row - 1, col: h.col },
      { row: h.row + 1, col: h.col },
      { row: h.row, col: h.col - 1 },
      { row: h.row, col: h.col + 1 }
    ].filter(
      (adj) =>
        isInsideMask(mask, adj.row, adj.col) &&
        next[adj.row][adj.col] === 'NONE' &&
        board[adj.row]?.[adj.col]?.isChest !== true
    );
    if (candidates.length > 0) {
      const dest = randomChoice(candidates);
      next[h.row][h.col] = 'NONE';
      next[dest.row][dest.col] = 'MOVING_HAZARD';
    }
  }

  return next;
}

export function spreadFireIfNeeded(
  obstacles: ObstacleType[][],
  board: (BoardPiece | null)[][],
  mask: boolean[][]
): ObstacleType[][] {
  const rows = obstacles.length;
  const cols = obstacles[0]?.length ?? 0;
  const fires: GridCoord[] = [];
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      if (obstacles[r][c] === 'FIRE_CELL') fires.push({ row: r, col: c });
    }
  }
  if (fires.length === 0) return obstacles;

  const candidateKeys = new Set<string>();
  const candidates: GridCoord[] = [];
  for (const f of fires) {
    const adjs = [
      { row: f.row - 1, col: f.col },
      { row: f.row + 1, col: f.col },
      { row: f.row, col: f.col - 1 },
      { row: f.row, col: f.col + 1 }
    ];
    for (const adj of adjs) {
      const key = coordKey(adj.row, adj.col);
      if (
        !candidateKeys.has(key) &&
        isInsideMask(mask, adj.row, adj.col) &&
        obstacles[adj.row][adj.col] === 'NONE' &&
        board[adj.row]?.[adj.col]?.isChest !== true
      ) {
        candidateKeys.add(key);
        candidates.push(adj);
      }
    }
  }

  if (candidates.length === 0) return obstacles;
  const pick = randomChoice(candidates);
  const next = obstacles.map((row) => [...row]);
  next[pick.row][pick.col] = 'FIRE_CELL';
  return next;
}

export interface GravityResult {
  board: (BoardPiece | null)[][];
  chestsCollected: number;
  portalWarps: GridCoord[];
  spawnedOrMovedIds: number[];
}

export function applyGravityAndRefill(
  board: (BoardPiece | null)[][],
  obstacles: ObstacleType[][],
  level: LevelDefinition
): GravityResult {
  const rows = level.rows;
  const cols = level.cols;
  const mask = level.cellMask;
  const next = board.map((row) => [...row]);
  const warps: GridCoord[] = [];
  const warpKeys = new Set<string>();
  const touchedIds = new Set<number>();
  let chestsCollected = 0;

  let dr = 1;
  let dc = 0;
  switch (level.gravityDirection) {
    case 'DOWN':
      dr = 1;
      dc = 0;
      break;
    case 'UP':
      dr = -1;
      dc = 0;
      break;
    case 'LEFT':
      dr = 0;
      dc = -1;
      break;
    case 'RIGHT':
      dr = 0;
      dc = 1;
      break;
  }

  const portalExits = new Set(Object.values(level.portals).map((p) => coordKey(p.row, p.col)));

  const isOpenCell = (r: number, c: number) =>
    isInsideMask(mask, r, c) && !isPinnedObstacle(obstacles[r][c]);

  const collectChestsAtDrops = (): boolean => {
    let collectedNow = false;
    for (const dropKey of level.chestDropCoords) {
      const drop = parseCoordKey(dropKey);
      if (isInsideMask(mask, drop.row, drop.col)) {
        const piece = next[drop.row][drop.col];
        if (piece && piece.isChest) {
          next[drop.row][drop.col] = null;
          chestsCollected++;
          collectedNow = true;
        }
      }
    }
    return collectedNow;
  };

  collectChestsAtDrops();

  const rowOrder: number[] = [];
  if (dr >= 0) {
    for (let r = rows - 1; r >= 0; r--) rowOrder.push(r);
  } else {
    for (let r = 0; r < rows; r++) rowOrder.push(r);
  }

  const colOrder: number[] = [];
  if (dc >= 0) {
    for (let c = cols - 1; c >= 0; c--) colOrder.push(c);
  } else {
    for (let c = 0; c < cols; c++) colOrder.push(c);
  }

  const maxPasses = rows * cols + 16;
  for (let pass = 0; pass < maxPasses; pass++) {
    let changed = false;

    for (const r of rowOrder) {
      for (const c of colOrder) {
        if (!isOpenCell(r, c)) continue;
        const piece = next[r][c];
        if (!piece) continue;
        const nr = r + dr;
        const nc = c + dc;
        const portalDest = level.portals[coordKey(r, c)];

        if (isOpenCell(nr, nc) && next[nr][nc] === null) {
          next[nr][nc] = piece;
          next[r][c] = null;
          touchedIds.add(piece.id);
          changed = true;
        } else if (
          portalDest &&
          isOpenCell(portalDest.row, portalDest.col) &&
          next[portalDest.row][portalDest.col] === null
        ) {
          next[portalDest.row][portalDest.col] = piece;
          next[r][c] = null;
          touchedIds.add(piece.id);
          const wKey = coordKey(portalDest.row, portalDest.col);
          if (!warpKeys.has(wKey)) {
            warpKeys.add(wKey);
            warps.push(portalDest);
          }
          changed = true;
        }
      }
    }

    if (collectChestsAtDrops()) {
      changed = true;
    }

    if (!changed) {
      for (const r of rowOrder) {
        for (const c of colOrder) {
          if (!isOpenCell(r, c) || next[r][c] !== null) continue;
          const upR = r - dr;
          const upC = c - dc;
          const upstreamBlocked = !isInsideMask(mask, upR, upC) || isPinnedObstacle(obstacles[upR][upC]);
          if (!upstreamBlocked) continue;

          for (const off of [-1, 1]) {
            const sr = dr !== 0 ? r - dr : r + off;
            const sc = dr !== 0 ? c + off : c - dc;
            if (isOpenCell(sr, sc) && next[sr][sc] !== null) {
              const moved = next[sr][sc]!;
              next[r][c] = moved;
              next[sr][sc] = null;
              touchedIds.add(moved.id);
              changed = true;
              break;
            }
          }
          if (changed) break;
        }
        if (changed) break;
      }
    }

    let spawned = false;
    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        if (!isOpenCell(r, c) || next[r][c] !== null) continue;
        if (portalExits.has(coordKey(r, c))) continue;
        const upR = r - dr;
        const upC = c - dc;
        if (!isInsideMask(mask, upR, upC)) {
          const fresh = newPiece(randomChoice(ALL_PIECE_TYPES));
          next[r][c] = fresh;
          touchedIds.add(fresh.id);
          spawned = true;
          changed = true;
        }
      }
    }

    if (collectChestsAtDrops()) {
      changed = true;
    }

    if (!changed && !spawned) break;
  }

  // Safety fill
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      if (isOpenCell(r, c) && next[r][c] === null) {
        const fresh = newPiece(randomChoice(ALL_PIECE_TYPES));
        next[r][c] = fresh;
        touchedIds.add(fresh.id);
      }
    }
  }
  collectChestsAtDrops();

  return {
    board: next,
    chestsCollected,
    portalWarps: warps,
    spawnedOrMovedIds: Array.from(touchedIds)
  };
}

export function swapPieces(
  board: (BoardPiece | null)[][],
  a: GridCoord,
  b: GridCoord
): (BoardPiece | null)[][] {
  const copy = board.map((row) => [...row]);
  const temp = copy[a.row][a.col];
  copy[a.row][a.col] = copy[b.row][b.col];
  copy[b.row][b.col] = temp;
  return copy;
}

export function findFirstValidHint(
  board: (BoardPiece | null)[][],
  obstacles: ObstacleType[][],
  mask: boolean[][]
): HintPair | null {
  const rows = board.length;
  const cols = board[0]?.length ?? 0;

  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      const cur: GridCoord = { row: r, col: c };
      if (!canSwapCell(obstacles, mask, cur)) continue;
      const p = board[r][c];
      if (!p) continue;

      if (c + 1 < cols) {
        const right: GridCoord = { row: r, col: c + 1 };
        if (canSwapCell(obstacles, mask, right)) {
          const pR = board[r][c + 1];
          if (pR) {
            if (
              !p.isChest &&
              !pR.isChest &&
              (p.special === 'KINGS_SEAL' ||
                pR.special === 'KINGS_SEAL' ||
                (p.special !== 'NONE' && pR.special !== 'NONE'))
            ) {
              return { a: cur, b: right };
            }
            const swapped = swapPieces(board, cur, right);
            if (analyzeMatches(swapped, mask).allMatchedKeys.size > 0) {
              return { a: cur, b: right };
            }
          }
        }
      }

      if (r + 1 < rows) {
        const down: GridCoord = { row: r + 1, col: c };
        if (canSwapCell(obstacles, mask, down)) {
          const pD = board[r + 1][c];
          if (pD) {
            if (
              !p.isChest &&
              !pD.isChest &&
              (p.special === 'KINGS_SEAL' ||
                pD.special === 'KINGS_SEAL' ||
                (p.special !== 'NONE' && pD.special !== 'NONE'))
            ) {
              return { a: cur, b: down };
            }
            const swapped = swapPieces(board, cur, down);
            if (analyzeMatches(swapped, mask).allMatchedKeys.size > 0) {
              return { a: cur, b: down };
            }
          }
        }
      }
    }
  }

  return null;
}

export function hasValidMoves(
  board: (BoardPiece | null)[][],
  obstacles: ObstacleType[][],
  mask: boolean[][]
): boolean {
  return findFirstValidHint(board, obstacles, mask) !== null;
}

export function generateInitialBoard(
  level: LevelDefinition,
  obstacles: ObstacleType[][] = createInitialObstacles(level)
): (BoardPiece | null)[][] {
  const { rows, cols } = level;
  const initialChests = new Set(level.initialChestCoords);

  for (let attempt = 0; attempt < 50; attempt++) {
    const grid: (BoardPiece | null)[][] = Array.from({ length: rows }, () =>
      Array.from({ length: cols }, () => null)
    );

    for (let r = 0; r < rows; r++) {
      for (let c = 0; c < cols; c++) {
        if (!isInsideMask(level.cellMask, r, c)) continue;
        const obs = obstacles[r][c];
        if (isSolidBlocker(obs)) continue;

        const key = coordKey(r, c);
        if (initialChests.has(key)) {
          grid[r][c] = newPiece('GOLDEN_CROWN', 'NONE', true);
          continue;
        }

        const forbidden = new Set<PieceType>();
        if (
          c >= 2 &&
          isInsideMask(level.cellMask, r, c - 1) &&
          isInsideMask(level.cellMask, r, c - 2)
        ) {
          const p1 = grid[r][c - 1];
          const p2 = grid[r][c - 2];
          if (p1 && p2 && !p1.isChest && !p2.isChest && p1.type === p2.type) {
            forbidden.add(p1.type);
          }
        }
        if (
          r >= 2 &&
          isInsideMask(level.cellMask, r - 1, c) &&
          isInsideMask(level.cellMask, r - 2, c)
        ) {
          const p1 = grid[r - 1][c];
          const p2 = grid[r - 2][c];
          if (p1 && p2 && !p1.isChest && !p2.isChest && p1.type === p2.type) {
            forbidden.add(p1.type);
          }
        }

        const allowed = ALL_PIECE_TYPES.filter((t) => !forbidden.has(t));
        grid[r][c] = newPiece(randomChoice(allowed.length > 0 ? allowed : ALL_PIECE_TYPES));
      }
    }

    if (hasValidMoves(grid, obstacles, level.cellMask)) {
      return grid;
    }
  }

  return Array.from({ length: rows }, (_, r) =>
    Array.from({ length: cols }, (_, c) => {
      if (!isInsideMask(level.cellMask, r, c) || isSolidBlocker(obstacles[r][c])) return null;
      if (initialChests.has(coordKey(r, c))) return newPiece('GOLDEN_CROWN', 'NONE', true);
      return newPiece(randomChoice(ALL_PIECE_TYPES));
    })
  );
}

export function reshuffleBoard(
  board: (BoardPiece | null)[][],
  obstacles: ObstacleType[][],
  level: LevelDefinition
): (BoardPiece | null)[][] {
  const { rows, cols, cellMask } = level;
  const movableCoords: GridCoord[] = [];
  const movablePieces: BoardPiece[] = [];

  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      const obs = obstacles[r][c];
      const p = board[r][c];
      if (isInsideMask(cellMask, r, c) && !isPinnedObstacle(obs) && p && !p.isChest) {
        movableCoords.push({ row: r, col: c });
        movablePieces.push(p);
      }
    }
  }

  if (movableCoords.length < 3) return board;

  for (let attempt = 0; attempt < 40; attempt++) {
    const shuffled = [...movablePieces];
    for (let i = shuffled.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      const tmp = shuffled[i];
      shuffled[i] = shuffled[j];
      shuffled[j] = tmp;
    }
    const candidate = board.map((row) => [...row]);
    movableCoords.forEach((coord, idx) => {
      candidate[coord.row][coord.col] = shuffled[idx];
    });
    if (
      analyzeMatches(candidate, cellMask).allMatchedKeys.size === 0 &&
      hasValidMoves(candidate, obstacles, cellMask)
    ) {
      return candidate;
    }
  }

  const fallback = board.map((row) => [...row]);
  movableCoords.forEach((coord) => {
    fallback[coord.row][coord.col] = newPiece(randomChoice(ALL_PIECE_TYPES));
  });
  return fallback;
}
