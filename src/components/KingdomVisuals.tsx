import React, { useEffect, useMemo, useRef } from 'react';
import { AlertTriangle, Timer } from 'lucide-react';
import {
  GraphicsQuality,
  NightmareScenario,
  PieceType,
  VfxEvent
} from '../types/game';
import { BoardImpactEvent } from '../context/GameContext';

export type BackgroundMood = 'COURTYARD' | 'MAP' | 'NIGHTMARE' | 'VICTORY' | 'DEFEAT';

export const RoyalAnimatedBackground: React.FC<{
  mood: BackgroundMood;
  graphicsQuality: GraphicsQuality;
}> = ({ mood, graphicsQuality }) => {
  const bgUrl =
    mood === 'MAP'
      ? '/assets/images/img_kingdom_map_bg.jpg'
      : '/assets/images/img_kingdom_courtyard.jpg';

  const moteCount =
    graphicsQuality === 'LOW' ? 0 : graphicsQuality === 'MEDIUM' ? 8 : 16;

  const motes = useMemo(
    () =>
      Array.from({ length: moteCount }, (_, i) => ({
        id: i,
        left: `${((i * 17.3) % 92) + 4}%`,
        delay: `${(i * 0.7) % 6}s`,
        duration: `${7 + (i % 5) * 1.4}s`,
        size: 3 + (i % 3) * 2
      })),
    [moteCount]
  );

  const scrimGradient =
    mood === 'VICTORY'
      ? 'linear-gradient(180deg, rgba(13,30,77,0.36), rgba(16,32,74,0.35), rgba(10,20,50,0.68))'
      : mood === 'DEFEAT'
      ? 'linear-gradient(180deg, rgba(40,13,27,0.58), rgba(16,32,74,0.38), rgba(10,20,50,0.72))'
      : mood === 'NIGHTMARE'
      ? 'linear-gradient(180deg, rgba(58,12,22,0.58), rgba(31,7,14,0.45), rgba(20,5,10,0.78))'
      : mood === 'MAP'
      ? 'linear-gradient(180deg, rgba(10,20,50,0.34), rgba(16,32,74,0.34), rgba(10,20,50,0.6))'
      : 'linear-gradient(180deg, rgba(10,20,50,0.42), rgba(16,32,74,0.35), rgba(10,20,50,0.68))';

  return (
    <div className="fixed inset-0 -z-10 overflow-hidden pointer-events-none">
      <img
        src={bgUrl}
        alt=""
        className={`w-full h-full object-cover ${
          graphicsQuality === 'HIGH' ? 'scale-105 transition-transform duration-[4000ms]' : ''
        }`}
      />
      <div className="absolute inset-0" style={{ backgroundImage: scrimGradient }} />
      {motes.map((m) => (
        <span
          key={m.id}
          className="absolute bottom-0 rounded-full"
          style={{
            left: m.left,
            width: m.size,
            height: m.size,
            backgroundColor: mood === 'NIGHTMARE' ? '#FF7043' : '#FFE598',
            boxShadow: `0 0 ${m.size * 2}px ${mood === 'NIGHTMARE' ? '#FF7043' : '#FFE598'}`,
            animation: `mote-float ${m.duration} linear ${m.delay} infinite`
          }}
        />
      ))}
    </div>
  );
};

export type KingMood = 'HAPPY' | 'CHEER' | 'WORRIED';

export const KingMascotCanvas: React.FC<{
  mood?: KingMood;
  sizeClass?: string;
}> = ({ mood = 'HAPPY', sizeClass = 'w-20 h-20' }) => {
  const borderColor =
    mood === 'CHEER'
      ? 'border-[#58E691]'
      : mood === 'WORRIED'
      ? 'border-[#FF6A6A]'
      : 'border-[#FFE598]';

  return (
    <div
      className={`rounded-full border-[3px] ${borderColor} bg-[#10204A] shadow-[0_10px_24px_rgba(0,0,0,0.6)] overflow-hidden animate-royal-pulse ${sizeClass}`}
    >
      <img
        src="/assets/images/img_king_royal.jpg"
        alt="Royal King"
        className="w-full h-full object-cover"
      />
    </div>
  );
};

export const NightmareDangerBanner: React.FC<{
  scenario: NightmareScenario;
  scenarioTitle: string;
  dangerLabel: string;
  dangerFraction: number;
  timeLeftSeconds: number;
}> = ({ scenario, scenarioTitle, dangerLabel, dangerFraction, timeLeftSeconds }) => {
  const accent =
    scenario === 'BURNING_CASTLE' || scenario === 'LAVA_ESCAPE'
      ? '#FF6D00'
      : scenario === 'RISING_WATER'
      ? '#29B6F6'
      : scenario === 'FROZEN_PRISON'
      ? '#81D4FA'
      : scenario === 'POISONOUS_TRAP'
      ? '#66BB6A'
      : '#E53935';

  const clampedPct = Math.round(Math.max(0, Math.min(1, dangerFraction)) * 100);

  return (
    <div
      className="w-full rounded-2xl border-[1.5px] bg-[#2B0B14]/95 px-3 py-2 shadow-lg"
      style={{ borderColor: accent }}
    >
      <div className="flex items-center justify-between gap-2 mb-1.5">
        <div className="flex items-center gap-1.5 min-w-0">
          <AlertTriangle className="w-4 h-4 shrink-0" style={{ color: accent }} />
          <span className="text-xs font-extrabold text-[#FFF8EB] truncate">
            {dangerLabel} • {scenarioTitle}
          </span>
        </div>
        <div
          className={`shrink-0 rounded-full border border-[#FFE598] px-2.5 py-0.5 flex items-center gap-1 text-xs font-extrabold text-[#FFF8EB] ${
            timeLeftSeconds <= 20 ? 'bg-[#C62828] animate-pulse' : 'bg-[#451020]'
          }`}
        >
          <Timer className="w-3.5 h-3.5 text-[#FFE598]" />
          <span>{timeLeftSeconds}s</span>
        </div>
      </div>
      <div className="w-full h-2 rounded-full bg-[#14060A] overflow-hidden">
        <div
          className="h-full rounded-full transition-all duration-300"
          style={{ width: `${clampedPct}%`, backgroundColor: accent }}
        />
      </div>
    </div>
  );
};

// Object-Pooled Sprite-Sheet + Multi-Layer Explosion & Game-Feel VFX Canvas
type VfxSpriteKey =
  | 'gold_shatter'
  | 'shockwave'
  | 'lightning'
  | 'fire'
  | 'purple_vortex'
  | 'ice_shatter'
  | 'starburst'
  | 'coin_fountain'
  | 'galaxy_vortex'
  | 'ice_spikes';

const VFX_SPRITE_URLS: Record<VfxSpriteKey, string> = {
  gold_shatter: '/assets/sprites/vfx_gold_shatter.png',
  shockwave: '/assets/sprites/vfx_shockwave_debris.png',
  lightning: '/assets/sprites/vfx_lightning_arc.png',
  fire: '/assets/sprites/vfx_fire_explosion.png',
  purple_vortex: '/assets/sprites/vfx_purple_vortex.png',
  ice_shatter: '/assets/sprites/vfx_ice_shatter.png',
  starburst: '/assets/sprites/vfx_starburst_flash.png',
  coin_fountain: '/assets/sprites/vfx_coin_fountain.png',
  galaxy_vortex: '/assets/sprites/vfx_galaxy_vortex.png',
  ice_spikes: '/assets/sprites/vfx_ice_spikes.png'
};

const PIECE_RGB: Record<PieceType, string> = {
  ROYAL_SHIELD: '72, 168, 255',
  GOLDEN_CROWN: '255, 212, 72',
  BATTLE_AXE: '70, 225, 130',
  MAGIC_POTION: '205, 108, 255',
  ROYAL_BANNER: '255, 72, 92',
  ENERGY_FLAME: '54, 225, 255'
};

interface ParticleSlot {
  active: boolean;
  x: number;
  y: number;
  vx: number;
  vy: number;
  life: number;
  maxLife: number;
  size: number;
  rgb: string;
  gravity: number;
  kind: 'spark' | 'plume' | 'smoke';
}

interface ShockwaveSlot {
  active: boolean;
  x: number;
  y: number;
  life: number;
  maxLife: number;
  maxRadius: number;
  rgb: string;
  hasCoreFlash: boolean;
}

interface BeamSlot {
  active: boolean;
  horizontal: boolean;
  pos: number;
  life: number;
  maxLife: number;
  thickness: number;
}

interface SpriteVfxSlot {
  active: boolean;
  sprite: VfxSpriteKey;
  x: number;
  y: number;
  w: number;
  h: number;
  startScale: number;
  endScale: number;
  rotation: number;
  spinSpeed: number;
  life: number;
  maxLife: number;
  additive: boolean;
}

interface ScorePopupSlot {
  active: boolean;
  x: number;
  y: number;
  life: number;
  maxLife: number;
  text: string;
}

const MAX_PARTICLES = 220;
const MAX_SHOCKWAVES = 28;
const MAX_BEAMS = 12;
const MAX_SPRITE_VFX = 48;
const MAX_POPUPS = 14;

function easeOutExpo(t: number): number {
  return t >= 1 ? 1 : 1 - Math.pow(2, -10 * t);
}

function easeOutBack(t: number): number {
  const c1 = 1.70158;
  const c3 = c1 + 1;
  return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
}

export const BoardVfxOverlay: React.FC<{
  vfxEvents: VfxEvent[];
  boardImpact: BoardImpactEvent | null;
  rows: number;
  cols: number;
  graphicsQuality: GraphicsQuality;
}> = ({ vfxEvents, boardImpact, rows, cols, graphicsQuality }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const lastSeenVfxIdsRef = useRef<Set<number>>(new Set());
  const lastImpactIdRef = useRef<number>(0);
  const spritesRef = useRef<Partial<Record<VfxSpriteKey, HTMLImageElement>>>({});

  // Preload all 10 high-impact VFX sprite sheets once
  useEffect(() => {
    const map: Partial<Record<VfxSpriteKey, HTMLImageElement>> = {};
    (Object.keys(VFX_SPRITE_URLS) as VfxSpriteKey[]).forEach((key) => {
      const img = new Image();
      img.src = VFX_SPRITE_URLS[key];
      map[key] = img;
    });
    spritesRef.current = map;
  }, []);

  // Pre-allocated Object Pools (zero allocation inside RAF loop)
  const particlePoolRef = useRef<ParticleSlot[]>(
    Array.from({ length: MAX_PARTICLES }, () => ({
      active: false,
      x: 0,
      y: 0,
      vx: 0,
      vy: 0,
      life: 0,
      maxLife: 0.4,
      size: 4,
      rgb: '255, 228, 122',
      gravity: 160,
      kind: 'spark'
    }))
  );
  const shockwavePoolRef = useRef<ShockwaveSlot[]>(
    Array.from({ length: MAX_SHOCKWAVES }, () => ({
      active: false,
      x: 0,
      y: 0,
      life: 0,
      maxLife: 0.28,
      maxRadius: 60,
      rgb: '255, 228, 122',
      hasCoreFlash: true
    }))
  );
  const beamPoolRef = useRef<BeamSlot[]>(
    Array.from({ length: MAX_BEAMS }, () => ({
      active: false,
      horizontal: true,
      pos: 0,
      life: 0,
      maxLife: 0.34,
      thickness: 14
    }))
  );
  const spritePoolRef = useRef<SpriteVfxSlot[]>(
    Array.from({ length: MAX_SPRITE_VFX }, () => ({
      active: false,
      sprite: 'starburst',
      x: 0,
      y: 0,
      w: 64,
      h: 64,
      startScale: 0.4,
      endScale: 1.4,
      rotation: 0,
      spinSpeed: 0,
      life: 0,
      maxLife: 0.4,
      additive: true
    }))
  );
  const popupPoolRef = useRef<ScorePopupSlot[]>(
    Array.from({ length: MAX_POPUPS }, () => ({
      active: false,
      x: 0,
      y: 0,
      life: 0,
      maxLife: 0.72,
      text: ''
    }))
  );

  // Spawn pooled particles & sprites when new VfxEvents arrive
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas || rows <= 0 || cols <= 0 || vfxEvents.length === 0) return;

    const width = canvas.width;
    const height = canvas.height;
    if (width <= 0 || height <= 0) return;
    const cellW = width / cols;
    const cellH = height / rows;
    const sparkFactor =
      graphicsQuality === 'LOW' ? 4 : graphicsQuality === 'MEDIUM' ? 8 : 13;

    const allocParticle = (init: Omit<ParticleSlot, 'active'>) => {
      const pool = particlePoolRef.current;
      for (let i = 0; i < pool.length; i++) {
        if (!pool[i].active) {
          pool[i] = { ...init, active: true };
          return;
        }
      }
    };

    const allocShockwave = (init: Omit<ShockwaveSlot, 'active'>) => {
      const pool = shockwavePoolRef.current;
      for (let i = 0; i < pool.length; i++) {
        if (!pool[i].active) {
          pool[i] = { ...init, active: true };
          return;
        }
      }
    };

    const allocBeam = (init: Omit<BeamSlot, 'active'>) => {
      const pool = beamPoolRef.current;
      for (let i = 0; i < pool.length; i++) {
        if (!pool[i].active) {
          pool[i] = { ...init, active: true };
          return;
        }
      }
    };

    const allocSprite = (init: Omit<SpriteVfxSlot, 'active'>) => {
      const pool = spritePoolRef.current;
      for (let i = 0; i < pool.length; i++) {
        if (!pool[i].active) {
          pool[i] = { ...init, active: true };
          return;
        }
      }
    };

    for (const ev of vfxEvents) {
      if (lastSeenVfxIdsRef.current.has(ev.id)) continue;
      lastSeenVfxIdsRef.current.add(ev.id);
      if (lastSeenVfxIdsRef.current.size > 200) {
        lastSeenVfxIdsRef.current.clear();
        lastSeenVfxIdsRef.current.add(ev.id);
      }

      const cx = (ev.col + 0.5) * cellW;
      const cy = (ev.row + 0.5) * cellH;
      const rgb =
        ev.kind === 'ICE_SHATTER'
          ? '160, 233, 255'
          : ev.kind === 'CRATE_BREAK'
          ? '214, 154, 86'
          : ev.kind === 'FIRE_EXTINGUISH'
          ? '64, 196, 255'
          : ev.kind === 'PORTAL_WARP'
          ? '185, 118, 255'
          : ev.kind === 'SEAL_SURGE'
          ? '213, 123, 255'
          : PIECE_RGB[ev.pieceType];

      if (ev.kind === 'LIGHTNING_ROW') {
        allocBeam({ horizontal: true, pos: cy, life: 0, maxLife: 0.36, thickness: cellH * 0.44 });
        allocSprite({
          sprite: 'lightning',
          x: width * 0.5,
          y: cy,
          w: width * 1.05,
          h: cellH * 1.65,
          startScale: 0.72,
          endScale: 1.08,
          rotation: 0,
          spinSpeed: 0,
          life: 0,
          maxLife: 0.38,
          additive: true
        });
        allocSprite({
          sprite: 'starburst',
          x: cx,
          y: cy,
          w: cellW * 2.1,
          h: cellH * 2.1,
          startScale: 0.3,
          endScale: 1.25,
          rotation: Math.random() * 0.8,
          spinSpeed: 1.6,
          life: 0,
          maxLife: 0.32,
          additive: true
        });
      } else if (ev.kind === 'LIGHTNING_COL') {
        allocBeam({ horizontal: false, pos: cx, life: 0, maxLife: 0.36, thickness: cellW * 0.44 });
        allocSprite({
          sprite: 'lightning',
          x: cx,
          y: height * 0.5,
          w: height * 1.05,
          h: cellW * 1.65,
          startScale: 0.72,
          endScale: 1.08,
          rotation: Math.PI / 2,
          spinSpeed: 0,
          life: 0,
          maxLife: 0.38,
          additive: true
        });
        allocSprite({
          sprite: 'starburst',
          x: cx,
          y: cy,
          w: cellW * 2.1,
          h: cellH * 2.1,
          startScale: 0.3,
          endScale: 1.25,
          rotation: Math.random() * 0.8,
          spinSpeed: -1.6,
          life: 0,
          maxLife: 0.32,
          additive: true
        });
      } else if (ev.kind === 'BOMB_BLAST') {
        allocShockwave({
          x: cx,
          y: cy,
          life: 0,
          maxLife: 0.38,
          maxRadius: cellW * 2.6,
          rgb: '255, 198, 72',
          hasCoreFlash: true
        });
        allocSprite({
          sprite: 'shockwave',
          x: cx,
          y: cy,
          w: cellW * 3.1,
          h: cellH * 3.1,
          startScale: 0.42,
          endScale: 1.35,
          rotation: 0,
          spinSpeed: 0.8,
          life: 0,
          maxLife: 0.42,
          additive: true
        });
        allocSprite({
          sprite: 'fire',
          x: cx,
          y: cy,
          w: cellW * 2.8,
          h: cellH * 2.8,
          startScale: 0.35,
          endScale: 1.25,
          rotation: (Math.random() - 0.5) * 0.5,
          spinSpeed: 0.4,
          life: 0,
          maxLife: 0.46,
          additive: true
        });
        allocSprite({
          sprite: 'starburst',
          x: cx,
          y: cy,
          w: cellW * 2.4,
          h: cellH * 2.4,
          startScale: 0.5,
          endScale: 1.45,
          rotation: 0,
          spinSpeed: 2.2,
          life: 0,
          maxLife: 0.3,
          additive: true
        });
        const sparks = sparkFactor + 8;
        for (let i = 0; i < sparks; i++) {
          const ang = (Math.PI * 2 * i) / sparks + Math.random() * 0.3;
          const speed = cellW * (2.8 + Math.random() * 4.5);
          allocParticle({
            x: cx,
            y: cy,
            vx: Math.cos(ang) * speed,
            vy: Math.sin(ang) * speed,
            life: 0,
            maxLife: 0.42 + Math.random() * 0.18,
            size: Math.max(3, cellW * 0.11),
            rgb: i % 2 === 0 ? '255, 232, 132' : '255, 112, 48',
            gravity: cellW * 3.5,
            kind: 'spark'
          });
        }
      } else if (ev.kind === 'SEAL_SURGE' || ev.kind === 'PORTAL_WARP') {
        allocShockwave({
          x: cx,
          y: cy,
          life: 0,
          maxLife: 0.42,
          maxRadius: cellW * 2.4,
          rgb: '213, 123, 255',
          hasCoreFlash: true
        });
        allocSprite({
          sprite: 'galaxy_vortex',
          x: cx,
          y: cy,
          w: cellW * (ev.kind === 'SEAL_SURGE' ? 3.1 : 1.9),
          h: cellH * (ev.kind === 'SEAL_SURGE' ? 3.1 : 1.9),
          startScale: 0.35,
          endScale: 1.35,
          rotation: 0,
          spinSpeed: 3.4,
          life: 0,
          maxLife: 0.5,
          additive: true
        });
        allocSprite({
          sprite: 'purple_vortex',
          x: cx,
          y: cy,
          w: cellW * (ev.kind === 'SEAL_SURGE' ? 2.6 : 1.6),
          h: cellH * (ev.kind === 'SEAL_SURGE' ? 2.6 : 1.6),
          startScale: 0.5,
          endScale: 1.2,
          rotation: 0.6,
          spinSpeed: -4.2,
          life: 0,
          maxLife: 0.46,
          additive: true
        });
      } else if (ev.kind === 'ICE_SHATTER' || ev.kind === 'FIRE_EXTINGUISH') {
        allocSprite({
          sprite: ev.kind === 'ICE_SHATTER' ? 'ice_spikes' : 'ice_shatter',
          x: cx,
          y: cy,
          w: cellW * 1.85,
          h: cellH * 1.85,
          startScale: 0.45,
          endScale: 1.22,
          rotation: (Math.random() - 0.5) * 0.4,
          spinSpeed: 0.5,
          life: 0,
          maxLife: 0.4,
          additive: true
        });
        allocSprite({
          sprite: 'ice_shatter',
          x: cx,
          y: cy,
          w: cellW * 1.6,
          h: cellH * 1.6,
          startScale: 0.5,
          endScale: 1.35,
          rotation: 0,
          spinSpeed: -1.1,
          life: 0,
          maxLife: 0.36,
          additive: true
        });
      } else if (ev.kind === 'CRATE_BREAK') {
        allocSprite({
          sprite: 'shockwave',
          x: cx,
          y: cy,
          w: cellW * 1.85,
          h: cellH * 1.85,
          startScale: 0.4,
          endScale: 1.25,
          rotation: Math.random() * 1.2,
          spinSpeed: 1.1,
          life: 0,
          maxLife: 0.38,
          additive: true
        });
        allocSprite({
          sprite: 'gold_shatter',
          x: cx,
          y: cy,
          w: cellW * 1.65,
          h: cellH * 1.65,
          startScale: 0.4,
          endScale: 1.2,
          rotation: 0,
          spinSpeed: -0.9,
          life: 0,
          maxLife: 0.35,
          additive: true
        });
      } else if (ev.kind === 'COMBO_STARS') {
        allocSprite({
          sprite: 'starburst',
          x: cx,
          y: cy,
          w: cellW * 3.4,
          h: cellH * 3.4,
          startScale: 0.35,
          endScale: 1.45,
          rotation: 0,
          spinSpeed: 2.0,
          life: 0,
          maxLife: 0.56,
          additive: true
        });
        allocSprite({
          sprite: 'coin_fountain',
          x: cx,
          y: cy,
          w: cellW * 3.0,
          h: cellH * 3.0,
          startScale: 0.4,
          endScale: 1.25,
          rotation: 0,
          spinSpeed: 0,
          life: 0,
          maxLife: 0.62,
          additive: true
        });
      } else {
        // Basic tile SHATTER
        allocShockwave({
          x: cx,
          y: cy,
          life: 0,
          maxLife: 0.22,
          maxRadius: cellW * 0.95,
          rgb,
          hasCoreFlash: true
        });
        if (graphicsQuality !== 'LOW') {
          const spriteKey: VfxSpriteKey =
            ev.pieceType === 'ENERGY_FLAME' || ev.pieceType === 'ROYAL_SHIELD'
              ? 'ice_shatter'
              : ev.pieceType === 'MAGIC_POTION'
              ? 'purple_vortex'
              : 'gold_shatter';
          allocSprite({
            sprite: spriteKey,
            x: cx,
            y: cy,
            w: cellW * 1.45,
            h: cellH * 1.45,
            startScale: 0.45,
            endScale: 1.18,
            rotation: (Math.random() - 0.5) * 1.4,
            spinSpeed: (Math.random() - 0.5) * 2.2,
            life: 0,
            maxLife: 0.29,
            additive: true
          });
        }
        const count = Math.max(4, Math.floor(sparkFactor * 0.6));
        for (let i = 0; i < count; i++) {
          const ang = (Math.PI * 2 * i) / count + (Math.random() - 0.5) * 0.4;
          const speed = cellW * (1.8 + Math.random() * 2.4);
          allocParticle({
            x: cx,
            y: cy,
            vx: Math.cos(ang) * speed,
            vy: Math.sin(ang) * speed,
            life: 0,
            maxLife: 0.34 + Math.random() * 0.15,
            size: Math.max(2.5, cellW * 0.095),
            rgb,
            gravity: cellW * 4.2,
            kind: 'spark'
          });
        }
      }
    }
  }, [vfxEvents, rows, cols, graphicsQuality]);

  // Spawn floating score popups on impact
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas || !boardImpact || !boardImpact.scorePopup || rows <= 0 || cols <= 0) return;
    if (lastImpactIdRef.current === boardImpact.id) return;
    lastImpactIdRef.current = boardImpact.id;

    const cellW = canvas.width / cols;
    const cellH = canvas.height / rows;
    const { row, col, amount } = boardImpact.scorePopup;
    const pool = popupPoolRef.current;
    for (let i = 0; i < pool.length; i++) {
      if (!pool[i].active) {
        pool[i] = {
          active: true,
          x: (col + 0.5) * cellW,
          y: (row + 0.35) * cellH,
          life: 0,
          maxLife: 0.72,
          text: `+${amount}`
        };
        break;
      }
    }
  }, [boardImpact, rows, cols]);

  // Resize observer + frame-rate independent RAF loop
  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const syncSize = () => {
      const parent = canvas.parentElement;
      if (!parent) return;
      const w = parent.clientWidth;
      const h = parent.clientHeight;
      if (w > 0 && h > 0 && (canvas.width !== w || canvas.height !== h)) {
        canvas.width = w;
        canvas.height = h;
      }
    };
    syncSize();
    const ro = new ResizeObserver(syncSize);
    if (canvas.parentElement) ro.observe(canvas.parentElement);

    let rafId = 0;
    let prevTs = performance.now();

    const frame = (ts: number) => {
      const dt = Math.min(0.05, Math.max(0.001, (ts - prevTs) / 1000));
      prevTs = ts;

      const w = canvas.width;
      const h = canvas.height;
      ctx.clearRect(0, 0, w, h);

      // 1 & 2. Shockwaves + Core Flash
      const shockwaves = shockwavePoolRef.current;
      for (let i = 0; i < shockwaves.length; i++) {
        const sw = shockwaves[i];
        if (!sw.active) continue;
        sw.life += dt;
        const p = sw.life / sw.maxLife;
        if (p >= 1) {
          sw.active = false;
          continue;
        }
        if (sw.hasCoreFlash && sw.life < 0.09) {
          const fAlpha = 1 - sw.life / 0.09;
          const r = sw.maxRadius * 0.48 * easeOutExpo(sw.life / 0.09);
          const grad = ctx.createRadialGradient(sw.x, sw.y, 0, sw.x, sw.y, Math.max(4, r));
          grad.addColorStop(0, `rgba(255, 255, 255, ${0.92 * fAlpha})`);
          grad.addColorStop(0.5, `rgba(${sw.rgb}, ${0.55 * fAlpha})`);
          grad.addColorStop(1, 'rgba(255,255,255,0)');
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(sw.x, sw.y, Math.max(4, r), 0, Math.PI * 2);
          ctx.fill();
        }
        const radius = sw.maxRadius * easeOutExpo(p);
        const alpha = (1 - p) * 0.85;
        ctx.strokeStyle = `rgba(${sw.rgb}, ${alpha})`;
        ctx.lineWidth = Math.max(1.5, (1 - p) * 6);
        ctx.beginPath();
        ctx.arc(sw.x, sw.y, radius, 0, Math.PI * 2);
        ctx.stroke();
      }

      // 3. Lightning beams
      const beams = beamPoolRef.current;
      for (let i = 0; i < beams.length; i++) {
        const bm = beams[i];
        if (!bm.active) continue;
        bm.life += dt;
        const p = bm.life / bm.maxLife;
        if (p >= 1) {
          bm.active = false;
          continue;
        }
        const alpha = 1 - p * p;
        const lw = bm.thickness * (1 - p * 0.45);
        ctx.lineCap = 'round';
        ctx.strokeStyle = `rgba(102, 227, 255, ${0.85 * alpha})`;
        ctx.lineWidth = lw;
        ctx.beginPath();
        if (bm.horizontal) {
          ctx.moveTo(0, bm.pos);
          ctx.lineTo(w, bm.pos);
        } else {
          ctx.moveTo(bm.pos, 0);
          ctx.lineTo(bm.pos, h);
        }
        ctx.stroke();

        ctx.strokeStyle = `rgba(255, 248, 235, ${alpha})`;
        ctx.lineWidth = Math.max(2, lw * 0.34);
        ctx.stroke();
      }

      // 4. Pooled Additive Sprite-Sheet VFX (New Explosion / Lightning / Ice / Vortex / Coin Sprites)
      const spritePool = spritePoolRef.current;
      const loadedSprites = spritesRef.current;
      for (let i = 0; i < spritePool.length; i++) {
        const sp = spritePool[i];
        if (!sp.active) continue;
        sp.life += dt;
        const p = sp.life / sp.maxLife;
        if (p >= 1) {
          sp.active = false;
          continue;
        }
        const img = loadedSprites[sp.sprite];
        if (!img || !img.complete || img.naturalWidth === 0) continue;

        const eased = easeOutExpo(p);
        const scale = sp.startScale + (sp.endScale - sp.startScale) * eased;
        const alpha = p < 0.2 ? 0.95 : Math.max(0, 1 - (p - 0.2) / 0.8);
        const rot = sp.rotation + sp.spinSpeed * sp.life;

        ctx.save();
        ctx.globalCompositeOperation = sp.additive ? 'lighter' : 'source-over';
        ctx.globalAlpha = alpha;
        ctx.translate(sp.x, sp.y);
        ctx.rotate(rot);
        ctx.scale(scale, scale);
        ctx.drawImage(img, -sp.w * 0.5, -sp.h * 0.5, sp.w, sp.h);
        ctx.restore();
      }

      // 5. Pooled Sparks, Energy Plumes, Smoke
      const particles = particlePoolRef.current;
      for (let i = 0; i < particles.length; i++) {
        const pt = particles[i];
        if (!pt.active) continue;
        pt.life += dt;
        const p = pt.life / pt.maxLife;
        if (p >= 1) {
          pt.active = false;
          continue;
        }
        pt.vy += pt.gravity * dt;
        pt.vx *= 1 - 1.8 * dt;
        pt.x += pt.vx * dt;
        pt.y += pt.vy * dt;

        if (pt.kind === 'spark') {
          const alpha = 1 - p;
          ctx.strokeStyle = `rgba(${pt.rgb}, ${alpha})`;
          ctx.lineWidth = Math.max(1.5, pt.size * (1 - p * 0.5));
          ctx.lineCap = 'round';
          ctx.beginPath();
          ctx.moveTo(pt.x, pt.y);
          ctx.lineTo(pt.x - pt.vx * 0.032, pt.y - pt.vy * 0.032);
          ctx.stroke();
        } else if (pt.kind === 'plume') {
          const alpha = (1 - p) * 0.55;
          const r = pt.size * (0.4 + 0.9 * easeOutExpo(p)) * (1 - p * 0.3);
          const grad = ctx.createRadialGradient(pt.x, pt.y, 0, pt.x, pt.y, Math.max(2, r));
          grad.addColorStop(0, `rgba(255, 250, 220, ${alpha})`);
          grad.addColorStop(0.5, `rgba(${pt.rgb}, ${alpha * 0.8})`);
          grad.addColorStop(1, 'rgba(0,0,0,0)');
          ctx.fillStyle = grad;
          ctx.beginPath();
          ctx.arc(pt.x, pt.y, Math.max(2, r), 0, Math.PI * 2);
          ctx.fill();
        } else {
          const alpha = (1 - p) * 0.28;
          const r = pt.size * (0.7 + p * 0.7);
          ctx.fillStyle = `rgba(${pt.rgb}, ${alpha})`;
          ctx.beginPath();
          ctx.arc(pt.x, pt.y, r, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Floating Score Popups (EaseOutBack scale + upward drift)
      const popups = popupPoolRef.current;
      for (let i = 0; i < popups.length; i++) {
        const pop = popups[i];
        if (!pop.active) continue;
        pop.life += dt;
        const p = pop.life / pop.maxLife;
        if (p >= 1) {
          pop.active = false;
          continue;
        }
        const scale = p < 0.28 ? easeOutBack(p / 0.28) : 1;
        const yOffset = -34 * easeOutExpo(p);
        const alpha = p > 0.65 ? Math.max(0, 1 - (p - 0.65) / 0.35) : 1;

        ctx.save();
        ctx.translate(pop.x, pop.y + yOffset);
        ctx.scale(scale, scale);
        ctx.globalAlpha = alpha;
        ctx.font = '800 18px "Cairo", "Plus Jakarta Sans", sans-serif';
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.lineWidth = 4;
        ctx.strokeStyle = 'rgba(10, 20, 50, 0.92)';
        ctx.strokeText(pop.text, 0, 0);
        ctx.fillStyle = '#FFE598';
        ctx.fillText(pop.text, 0, 0);
        ctx.restore();
      }

      rafId = window.requestAnimationFrame(frame);
    };

    rafId = window.requestAnimationFrame(frame);
    return () => {
      window.cancelAnimationFrame(rafId);
      ro.disconnect();
    };
  }, []);

  return (
    <canvas
      ref={canvasRef}
      className="absolute inset-0 w-full h-full pointer-events-none z-20"
    />
  );
};
