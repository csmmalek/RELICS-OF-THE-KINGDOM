import { coordKey, GridCoord } from '../types/game';

export const BoardMasks = {
  fullRect(rows: number, cols: number): boolean[][] {
    return Array.from({ length: rows }, () => Array.from({ length: cols }, () => true));
  },

  diamond(size: number): boolean[][] {
    const center = Math.floor(size / 2);
    const maxDist = center + 1;
    return Array.from({ length: size }, (_, r) =>
      Array.from({ length: size }, (_, c) => Math.abs(r - center) + Math.abs(c - center) <= maxDist)
    );
  },

  cross(size: number, armThickness = 3): boolean[][] {
    const center = Math.floor(size / 2);
    const halfArm = Math.floor(armThickness / 2);
    return Array.from({ length: size }, (_, r) =>
      Array.from({ length: size }, (_, c) => Math.abs(r - center) <= halfArm || Math.abs(c - center) <= halfArm)
    );
  },

  lShape(rows: number, cols: number, cutRows: number, cutCols: number): boolean[][] {
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => !(r < cutRows && c >= cols - cutCols))
    );
  },

  tShape(rows: number, cols: number, topBarRows = 3, stemWidth = 4): boolean[][] {
    const startCol = Math.floor((cols - stemWidth) / 2);
    const endCol = startCol + stemWidth - 1;
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => r < topBarRows || (c >= startCol && c <= endCol))
    );
  },

  portalIslands(rows: number, cols: number): boolean[][] {
    const gapCol = Math.floor(cols / 2);
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => c !== gapCol && !(r === 0 && (c === 0 || c === cols - 1)))
    );
  },

  holedCitadel(rows: number, cols: number, holes: GridCoord[]): boolean[][] {
    const holeSet = new Set(holes.map((h) => coordKey(h.row, h.col)));
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => !holeSet.has(coordKey(r, c)))
    );
  },

  hourglass(rows: number, cols: number): boolean[][] {
    const mid = Math.floor(rows / 2);
    return Array.from({ length: rows }, (_, r) => {
      const indent = Math.abs(r - mid) <= 1 ? 1 : 0;
      return Array.from({ length: cols }, (_, c) => c >= indent && c < cols - indent);
    });
  },

  twinChambers(rows: number, cols: number): boolean[][] {
    const midCol = Math.floor(cols / 2);
    const midRow = Math.floor(rows / 2);
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => {
        if (c === midCol && Math.abs(r - midRow) > 1) return false;
        return true;
      })
    );
  },

  royalCrown(rows: number, cols: number): boolean[][] {
    const midCol = Math.floor(cols / 2);
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => {
        if (r === 0 && (c === 1 || c === cols - 2)) return false;
        if (r === 1 && c === midCol && cols >= 7) return false;
        if (r === rows - 1 && (c === 0 || c === cols - 1)) return false;
        return true;
      })
    );
  },

  octagonBastion(rows: number, cols: number): boolean[][] {
    return Array.from({ length: rows }, (_, r) =>
      Array.from({ length: cols }, (_, c) => {
        const cornerTop = r === 0 && (c === 0 || c === cols - 1);
        const cornerBottom = r === rows - 1 && (c === 0 || c === cols - 1);
        return !cornerTop && !cornerBottom;
      })
    );
  }
};
