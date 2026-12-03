import React, { useEffect, useRef, useState } from 'react';
import { Flame, Pause, Settings, Sparkles } from 'lucide-react';
import { useGame } from '../context/GameContext';
import { isNightmareLevel } from '../data/levelCatalog';
import { isInsideMask } from '../engine/match3Logic';
import {
  ALL_POWERUP_TYPES,
  coordKey,
  GridCoord,
  PowerUpType
} from '../types/game';
import {
  BoardVfxOverlay,
  KingMascotCanvas,
  KingMood,
  NightmareDangerBanner,
  RoyalAnimatedBackground
} from '../components/KingdomVisuals';
import {
  ObstacleGoalBadgeIcon,
  ObstacleOverlayArtwork,
  PieceArtwork
} from '../components/PieceArtwork';
import {
  PowerUpSocketButton,
  RoyalCircleIconButton
} from '../components/RoyalUi';

function powerUpName(pu: PowerUpType, strings: ReturnType<typeof useGame>['strings']): string {
  switch (pu) {
    case 'ROYAL_HAMMER':
      return strings.powerHammer;
    case 'SIEGE_BOMB':
      return strings.powerBomb;
    case 'LIGHTNING_SWORD':
      return strings.powerLightning;
    case 'KINGS_SEAL':
      return strings.powerSeal;
  }
}

export const GameplayScreen: React.FC = () => {
  const {
    profile,
    settings,
    strings,
    activeLevel,
    boardImpact,
    openPause,
    openSettings,
    selectPowerUp,
    onTileTapped,
    onSwipeSwap
  } = useGame();

  // Quadratic Trauma-Based Screen Shake (frame-rate independent)
  const boardContainerRef = useRef<HTMLDivElement | null>(null);
  const traumaRef = useRef<number>(0);
  const lastImpactIdRef = useRef<number>(0);

  useEffect(() => {
    if (!boardImpact || boardImpact.id === lastImpactIdRef.current) return;
    lastImpactIdRef.current = boardImpact.id;
    traumaRef.current = Math.min(1, traumaRef.current + boardImpact.trauma);
  }, [boardImpact]);

  useEffect(() => {
    let raf = 0;
    let prev = performance.now();
    const tick = (ts: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (ts - prev) / 1000));
      prev = ts;

      const el = boardContainerRef.current;
      if (el) {
        if (traumaRef.current > 0.004) {
          const t = traumaRef.current;
          const shake = t * t; // quadratic trauma curve
          const phase = ts * 0.065;
          const ox = Math.sin(phase * 1.13) * 9 * shake;
          const oy = Math.cos(phase * 1.47) * 9 * shake;
          const rot = Math.sin(phase * 0.89) * 1.6 * shake;
          el.style.transform = `translate3d(${ox.toFixed(2)}px, ${oy.toFixed(
            2
          )}px, 0) rotate(${rot.toFixed(2)}deg)`;
          traumaRef.current = Math.max(0, t - 2.3 * dt);
        } else if (el.style.transform) {
          traumaRef.current = 0;
          el.style.transform = '';
        }
      }

      raf = window.requestAnimationFrame(tick);
    };
    raf = window.requestAnimationFrame(tick);
    return () => window.cancelAnimationFrame(raf);
  }, []);

  // Drag / Swipe pointer tracking
  const dragStartRef = useRef<{
    coord: GridCoord;
    x: number;
    y: number;
    swiped: boolean;
    tileSize: number;
  } | null>(null);
  const [boardWidthPx, setBoardWidthPx] = useState(340);

  useEffect(() => {
    const updateSize = () => {
      const vw = window.innerWidth;
      const vh = window.innerHeight;
      const maxW = Math.min(vw - 24, 460);
      const maxH = Math.max(260, vh - 300);
      setBoardWidthPx(Math.max(260, Math.min(maxW, maxH)));
    };
    updateSize();
    window.addEventListener('resize', updateSize);
    return () => window.removeEventListener('resize', updateSize);
  }, []);

  if (!activeLevel) return null;

  const level = activeLevel.level;
  const isNightmare = isNightmareLevel(level);
  const bgMood =
    activeLevel.phase === 'VICTORY'
      ? 'VICTORY'
      : activeLevel.phase === 'DEFEAT'
      ? 'DEFEAT'
      : isNightmare
      ? 'NIGHTMARE'
      : 'COURTYARD';

  const kingMood: KingMood =
    activeLevel.phase === 'VICTORY' || activeLevel.comboCount >= 2 || activeLevel.feverActive
      ? 'CHEER'
      : activeLevel.movesLeft <= 4 || activeLevel.dangerMeter >= 0.65
      ? 'WORRIED'
      : 'HAPPY';

  const cellSize = Math.floor((boardWidthPx - 20) / Math.max(level.rows, level.cols));
  const gridPixelW = cellSize * level.cols;
  const gridPixelH = cellSize * level.rows;

  const portalOrigins = new Set(Object.keys(level.portals));
  const portalTargets = new Set(
    Object.values(level.portals).map((p) => coordKey(p.row, p.col))
  );
  const chestDropSet = new Set(level.chestDropCoords);
  const explodingSet = new Set(activeLevel.explodingCells);
  const newPieceSet = new Set(activeLevel.newPieceIds);

  const isBoardLocked = activeLevel.phase !== 'IDLE';

  return (
    <div className="relative min-h-screen flex flex-col items-center px-3 py-2.5 overflow-x-hidden">
      <RoyalAnimatedBackground mood={bgMood} graphicsQuality={settings.graphicsQuality} />

      <div className="w-full max-w-[560px] flex-1 flex flex-col items-center justify-between gap-2">
        {/* Top Gameplay HUD */}
        <div className="w-full flex flex-col gap-2">
          <div className="w-full flex items-center justify-between gap-2">
            <RoyalCircleIconButton ariaLabel={strings.pause} onClick={openPause} sizePx={42}>
              <Pause className="w-5 h-5" />
            </RoyalCircleIconButton>

            <div className="flex-1 rounded-2xl bg-[#10204A]/94 border-[1.5px] border-[#F2C14E] px-3 py-1.5 flex items-center justify-between gap-2 shadow-lg">
              <div className="flex items-center gap-2 min-w-0">
                <KingMascotCanvas mood={kingMood} sizeClass="w-10 h-10 shrink-0" />
                <div className="min-w-0">
                  <div className="text-xs font-extrabold text-[#FFE598] truncate">
                    {strings.levelPrefix(level.number)} • {strings.levelName(level.number)}
                  </div>
                  <div className="text-[11px] font-bold text-[#C2D1F0]">
                    {strings.score}: <span className="text-[#FFF8EB]">{activeLevel.score}</span>
                  </div>
                </div>
              </div>

              <div className="shrink-0 rounded-xl bg-[#18316D] border border-[#F2C14E] px-3 py-1 text-center">
                <div className="text-[10px] font-bold text-[#C2D1F0] leading-tight">
                  {strings.moves}
                </div>
                <div
                  className={`text-base font-extrabold leading-tight ${
                    activeLevel.movesLeft <= 5 ? 'text-[#FF6A6A] animate-pulse' : 'text-[#FFE598]'
                  }`}
                >
                  {activeLevel.movesLeft}
                </div>
              </div>
            </div>

            <RoyalCircleIconButton ariaLabel={strings.settings} onClick={openSettings} sizePx={42}>
              <Settings className="w-5 h-5" />
            </RoyalCircleIconButton>
          </div>

          {/* Goals + Combo Fever Strip */}
          <div className="w-full flex items-center justify-between gap-2">
            <div className="flex-1 flex flex-wrap items-center gap-1.5">
              {level.goals.map((goal, i) => {
                const curCount = goal.pieceType
                  ? activeLevel.collectedPieceGoals[goal.pieceType] ?? 0
                  : goal.obstacleKind === 'SCORE'
                  ? activeLevel.score
                  : goal.obstacleKind
                  ? activeLevel.collectedObstacleGoals[goal.obstacleKind] ?? 0
                  : 0;
                const done = curCount >= goal.targetCount;
                return (
                  <div
                    key={i}
                    className={`rounded-xl border px-2 py-1 flex items-center gap-1.5 text-xs font-extrabold shadow ${
                      done
                        ? 'bg-[#1B8A49]/90 border-[#58E691] text-[#FFF8EB]'
                        : 'bg-[#10204A]/92 border-[#F2C14E]/70 text-[#FFF8EB]'
                    }`}
                  >
                    <div className="w-5 h-5 shrink-0">
                      {goal.pieceType ? (
                        <PieceArtwork pieceType={goal.pieceType} />
                      ) : goal.obstacleKind ? (
                        <ObstacleGoalBadgeIcon kind={goal.obstacleKind} className="w-5 h-5" />
                      ) : null}
                    </div>
                    <span>
                      {Math.min(curCount, goal.targetCount)}/{goal.targetCount}
                    </span>
                  </div>
                );
              })}
            </div>

            {/* Combo Fever Meter */}
            <div className="w-28 sm:w-32 rounded-xl bg-[#10204A]/92 border border-[#F2C14E]/75 px-2.5 py-1">
              <div className="flex items-center justify-between text-[10px] font-extrabold text-[#FFE598] mb-0.5">
                <span className="flex items-center gap-1 truncate">
                  <Flame className="w-3 h-3 text-[#FF9800] shrink-0" />
                  {strings.comboMeterLabel}
                </span>
              </div>
              <div className="w-full h-1.5 rounded-full bg-[#0A1432] overflow-hidden">
                <div
                  className={`h-full rounded-full transition-all duration-300 ${
                    activeLevel.feverActive
                      ? 'bg-gradient-to-r from-[#FFE598] via-[#FF7043] to-[#D57BFF]'
                      : 'bg-gradient-to-r from-[#2ECC71] to-[#F2C14E]'
                  }`}
                  style={{ width: `${Math.round(activeLevel.comboFever * 100)}%` }}
                />
              </div>
            </div>
          </div>

          {/* Nightmare Banner */}
          {isNightmare && level.nightmareScenario && activeLevel.timeLeftSeconds !== null && (
            <NightmareDangerBanner
              scenario={level.nightmareScenario}
              scenarioTitle={strings.nightmareTitle(level.nightmareScenario)}
              dangerLabel={strings.nightmareDangerLabel}
              dangerFraction={activeLevel.dangerMeter}
              timeLeftSeconds={activeLevel.timeLeftSeconds}
            />
          )}

          {/* Callout or Targeting Pill */}
          <div className="h-7 flex items-center justify-center">
            {activeLevel.activePowerUp ? (
              <div className="rounded-full bg-[#1B8A49] border border-[#FFE598] px-4 py-1 flex items-center gap-2 text-xs font-extrabold text-[#FFF8EB] shadow-md animate-combo-pop">
                <Sparkles className="w-3.5 h-3.5 text-[#FFE598]" />
                <span>
                  {strings.targetingPrompt(powerUpName(activeLevel.activePowerUp, strings))}
                </span>
                <button
                  type="button"
                  onClick={() => selectPowerUp(activeLevel.activePowerUp!)}
                  className="underline text-[#FFE598] cursor-pointer"
                >
                  {strings.cancelTargeting}
                </button>
              </div>
            ) : activeLevel.bannerCallout ? (
              <div className="rounded-full bg-gradient-to-r from-[#971F24] via-[#E5484D] to-[#971F24] border border-[#FFE598] px-4 py-1 text-xs sm:text-sm font-extrabold text-[#FFF8EB] shadow-lg animate-combo-pop">
                {activeLevel.bannerCallout}
              </div>
            ) : null}
          </div>
        </div>

        {/* Central Match-3 Game Board (STRICT dir="ltr" + Trauma Screen Shake) */}
        <div className="flex-1 flex items-center justify-center w-full">
          <div
            ref={boardContainerRef}
            dir="ltr"
            className="relative rounded-3xl border-[3px] border-[#F2C14E] bg-gradient-to-b from-[#162C63]/95 to-[#0D1A3D]/95 p-2.5 shadow-[0_20px_50px_rgba(3,8,24,0.85)] will-change-transform"
          >
            <div
              className="relative touch-none select-none"
              style={{ width: gridPixelW, height: gridPixelH }}
              onPointerUp={() => {
                dragStartRef.current = null;
              }}
              onPointerCancel={() => {
                dragStartRef.current = null;
              }}
            >
              <div
                className="grid"
                style={{
                  gridTemplateColumns: `repeat(${level.cols}, ${cellSize}px)`,
                  gridTemplateRows: `repeat(${level.rows}, ${cellSize}px)`
                }}
              >
                {Array.from({ length: level.rows }).map((_, r) =>
                  Array.from({ length: level.cols }).map((__, c) => {
                    const inside = isInsideMask(level.cellMask, r, c);
                    if (!inside) {
                      return <div key={`${r}-${c}`} style={{ width: cellSize, height: cellSize }} />;
                    }

                    const k = coordKey(r, c);
                    const piece = activeLevel.board[r]?.[c] ?? null;
                    const obstacle = activeLevel.obstacles[r]?.[c] ?? 'NONE';
                    const isSelected =
                      activeLevel.selectedCell?.row === r && activeLevel.selectedCell?.col === c;
                    const isHinted =
                      (activeLevel.hintPair?.a.row === r && activeLevel.hintPair?.a.col === c) ||
                      (activeLevel.hintPair?.b.row === r && activeLevel.hintPair?.b.col === c);
                    const isPortal = portalOrigins.has(k) || portalTargets.has(k);
                    const isDropTarget = chestDropSet.has(k);
                    const isExploding = explodingSet.has(k);
                    const isNewDrop = piece ? newPieceSet.has(piece.id) : false;

                    return (
                      <div
                        key={`${r}-${c}`}
                        onPointerDown={(e) => {
                          if (isBoardLocked) return;
                          dragStartRef.current = {
                            coord: { row: r, col: c },
                            x: e.clientX,
                            y: e.clientY,
                            swiped: false,
                            tileSize: cellSize
                          };
                        }}
                        onPointerMove={(e) => {
                          const start = dragStartRef.current;
                          if (!start || start.swiped || isBoardLocked) return;
                          if (activeLevel.activePowerUp !== null) return;
                          const dx = e.clientX - start.x;
                          const dy = e.clientY - start.y;
                          const threshold = start.tileSize * 0.34;
                          if (Math.abs(dx) < threshold && Math.abs(dy) < threshold) return;

                          start.swiped = true;
                          let target: GridCoord;
                          if (Math.abs(dx) >= Math.abs(dy)) {
                            target = {
                              row: start.coord.row,
                              col: start.coord.col + (dx > 0 ? 1 : -1)
                            };
                          } else {
                            target = {
                              row: start.coord.row + (dy > 0 ? 1 : -1),
                              col: start.coord.col
                            };
                          }
                          onSwipeSwap(start.coord, target);
                        }}
                        onPointerUp={(e) => {
                          const start = dragStartRef.current;
                          dragStartRef.current = null;
                          if (!start || start.swiped || isBoardLocked) return;
                          if (
                            Math.hypot(e.clientX - start.x, e.clientY - start.y) <
                            start.tileSize * 0.3
                          ) {
                            onTileTapped({ row: r, col: c });
                          }
                        }}
                        className={`relative p-0.5 rounded-lg border transition-colors ${
                          (r + c) % 2 === 0 ? 'bg-[#0D1A3D]/90' : 'bg-[#12234F]/90'
                        } ${
                          isPortal
                            ? 'border-[#40E0FF] shadow-[inset_0_0_8px_rgba(64,224,255,0.45)]'
                            : isDropTarget
                            ? 'border-[#FFE598] shadow-[inset_0_0_8px_rgba(255,229,152,0.35)]'
                            : 'border-[#253C7A]/50'
                        } ${isBoardLocked ? 'cursor-default' : 'cursor-pointer'}`}
                        style={{ width: cellSize, height: cellSize }}
                      >
                        {piece && (
                          <PieceArtwork
                            pieceType={piece.type}
                            specialType={piece.special}
                            isChest={piece.isChest}
                            isSelected={isSelected}
                            isHinted={isHinted}
                            isNewDrop={isNewDrop}
                            isExploding={isExploding}
                            graphicsQuality={settings.graphicsQuality}
                          />
                        )}
                        {obstacle !== 'NONE' && (
                          <div className="absolute inset-0.5 pointer-events-none">
                            <ObstacleOverlayArtwork obstacleType={obstacle} />
                          </div>
                        )}
                      </div>
                    );
                  })
                )}
              </div>

              {/* 5-Layer Canvas Explosion & Score Popup Overlay */}
              <BoardVfxOverlay
                vfxEvents={activeLevel.vfxEvents}
                boardImpact={boardImpact}
                rows={level.rows}
                cols={level.cols}
                graphicsQuality={settings.graphicsQuality}
              />
            </div>
          </div>
        </div>

        {/* Bottom 4 Power-Up Dock */}
        <div className="w-full max-w-[440px] rounded-3xl bg-[#10204A]/94 border-[1.5px] border-[#F2C14E] px-3 py-2 flex items-center justify-around shadow-xl">
          {ALL_POWERUP_TYPES.map((pu) => (
            <PowerUpSocketButton
              key={pu}
              powerUpType={pu}
              count={profile.powerUps[pu] ?? 0}
              isActive={activeLevel.activePowerUp === pu}
              label={powerUpName(pu, strings)}
              onClick={() => selectPowerUp(pu)}
            />
          ))}
        </div>
      </div>
    </div>
  );
};
