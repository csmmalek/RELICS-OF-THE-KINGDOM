import React from 'react';
import {
  GraphicsQuality,
  ObstacleGoalKind,
  ObstacleType,
  PieceType,
  PowerUpType,
  SpecialType
} from '../types/game';

const PIECE_IMAGE_MAP: Record<PieceType, string> = {
  ROYAL_BANNER: '/assets/sprites/gem_ruby.png',
  ROYAL_SHIELD: '/assets/sprites/gem_sapphire.png',
  BATTLE_AXE: '/assets/sprites/gem_emerald.png',
  GOLDEN_CROWN: '/assets/sprites/gem_gold.png',
  MAGIC_POTION: '/assets/sprites/gem_amethyst.png',
  ENERGY_FLAME: '/assets/sprites/gem_aqua.png'
};

const PIECE_GLOW_COLOR: Record<PieceType, string> = {
  ROYAL_BANNER: 'rgba(255, 72, 92, 0.52)',
  ROYAL_SHIELD: 'rgba(72, 168, 255, 0.52)',
  BATTLE_AXE: 'rgba(70, 225, 130, 0.48)',
  GOLDEN_CROWN: 'rgba(255, 212, 72, 0.52)',
  MAGIC_POTION: 'rgba(205, 108, 255, 0.52)',
  ENERGY_FLAME: 'rgba(54, 225, 255, 0.52)'
};

const PIECE_SOLID_COLOR: Record<PieceType, string> = {
  ROYAL_BANNER: '#FF4757',
  ROYAL_SHIELD: '#2E9CFF',
  BATTLE_AXE: '#2ED573',
  GOLDEN_CROWN: '#FFC312',
  MAGIC_POTION: '#B55CFF',
  ENERGY_FLAME: '#22D8FF'
};

const POWERUP_IMAGE_MAP: Record<PowerUpType, string> = {
  ROYAL_HAMMER: '/assets/sprites/pu_hammer.png',
  SIEGE_BOMB: '/assets/sprites/sp_bomb.png',
  LIGHTNING_SWORD: '/assets/sprites/sp_rocket_v.png',
  KINGS_SEAL: '/assets/sprites/sp_rainbow_orb.png'
};

const SPECIAL_IMAGE_MAP: Record<Exclude<SpecialType, 'NONE'>, string> = {
  LIGHTNING_H: '/assets/sprites/sp_rocket_h.png',
  LIGHTNING_V: '/assets/sprites/sp_rocket_v.png',
  SIEGE_BOMB: '/assets/sprites/sp_bomb.png',
  KINGS_SEAL: '/assets/sprites/sp_rainbow_orb.png'
};

export const PowerUpArtwork: React.FC<{
  powerUpType: PowerUpType;
  className?: string;
}> = ({ powerUpType, className = 'w-9 h-9' }) => (
  <img
    src={POWERUP_IMAGE_MAP[powerUpType]}
    alt={powerUpType}
    draggable={false}
    className={`object-contain pointer-events-none select-none drop-shadow-[0_3px_5px_rgba(0,0,0,0.65)] ${className}`}
  />
);

export const RoyalCrownArtwork: React.FC<{ className?: string }> = ({
  className = 'w-6 h-6'
}) => (
  <img
    src="/assets/sprites/sp_crown.png"
    alt="Royal Crown"
    draggable={false}
    className={`object-contain pointer-events-none select-none drop-shadow-[0_2px_4px_rgba(0,0,0,0.6)] ${className}`}
  />
);

export const VictoryVfxBurst: React.FC<{ className?: string }> = ({
  className = 'w-28 h-28'
}) => (
  <div className={`relative flex items-center justify-center pointer-events-none select-none ${className}`}>
    <img
      src="/assets/sprites/vfx_starburst_flash.png"
      alt=""
      draggable={false}
      className="absolute inset-0 w-full h-full object-contain opacity-90 animate-royal-pulse mix-blend-screen"
    />
    <img
      src="/assets/sprites/vfx_coin_fountain.png"
      alt=""
      draggable={false}
      className="relative w-[92%] h-[92%] object-contain animate-vfx-float drop-shadow-[0_6px_14px_rgba(242,193,78,0.65)]"
    />
  </div>
);

const TreasureChestSvg: React.FC<{ className?: string }> = ({ className = 'w-full h-full' }) => (
  <svg viewBox="0 0 100 100" className={className}>
    <defs>
      <linearGradient id="chestWood" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stopColor="#C87B32" />
        <stop offset="100%" stopColor="#65320E" />
      </linearGradient>
    </defs>
    <rect
      x="12"
      y="24"
      width="76"
      height="62"
      rx="14"
      fill="url(#chestWood)"
      stroke="#FFE598"
      strokeWidth="6"
    />
    <line x1="12" y1="48" x2="88" y2="48" stroke="#F2C14E" strokeWidth="6" />
    <rect x="41" y="41" width="18" height="20" rx="4" fill="#FFE598" stroke="#6B4105" strokeWidth="2" />
    <circle cx="50" cy="51" r="3" fill="#0A1432" />
  </svg>
);

interface PieceArtworkProps {
  pieceType: PieceType;
  specialType?: SpecialType;
  isChest?: boolean;
  isSelected?: boolean;
  isHinted?: boolean;
  isNewDrop?: boolean;
  isExploding?: boolean;
  graphicsQuality?: GraphicsQuality;
  className?: string;
}

export const PieceArtwork: React.FC<PieceArtworkProps> = ({
  pieceType,
  specialType = 'NONE',
  isChest = false,
  isSelected = false,
  isHinted = false,
  isNewDrop = false,
  isExploding = false,
  graphicsQuality = 'HIGH',
  className = ''
}) => {
  const isSpecial = specialType !== 'NONE';
  const src = isSpecial ? SPECIAL_IMAGE_MAP[specialType] : PIECE_IMAGE_MAP[pieceType];
  const gemColor = PIECE_SOLID_COLOR[pieceType];

  return (
    <div
      className={`relative w-full h-full flex items-center justify-center transition-transform duration-150 ${
        isExploding
          ? 'animate-hit-flash'
          : isNewDrop
          ? 'animate-gem-drop'
          : isSelected
          ? 'scale-110 -translate-y-0.5'
          : isHinted
          ? 'animate-royal-pulse'
          : ''
      } ${className}`}
    >
      {/* Selected or Hint frame glow */}
      {isSelected && (
        <div
          className="absolute inset-0.5 rounded-xl border-2 border-[#FFE598] pointer-events-none"
          style={{
            boxShadow: `0 0 14px ${PIECE_GLOW_COLOR[pieceType]}, inset 0 0 8px rgba(255,229,152,0.5)`
          }}
        />
      )}
      {!isSelected && isHinted && (
        <div className="absolute inset-0.5 rounded-xl border-2 border-[#58E691] shadow-[0_0_12px_rgba(88,230,145,0.75)] pointer-events-none" />
      )}

      {/* Special Aura */}
      {specialType === 'KINGS_SEAL' && graphicsQuality !== 'LOW' && (
        <div
          className="absolute inset-0 rounded-full pointer-events-none animate-pulse"
          style={{
            background:
              'radial-gradient(circle, rgba(255,140,248,0.55) 0%, rgba(72,216,255,0.35) 55%, transparent 76%)'
          }}
        />
      )}
      {isSpecial && specialType !== 'KINGS_SEAL' && (
        <div
          className="absolute inset-0.5 rounded-xl pointer-events-none"
          style={{
            boxShadow: `inset 0 0 10px ${PIECE_GLOW_COLOR[pieceType]}`,
            border: `1.5px solid ${gemColor}99`
          }}
        />
      )}

      {/* Landing ripple */}
      {isNewDrop && graphicsQuality !== 'LOW' && (
        <div className="absolute inset-1 rounded-full border-2 border-[#FFE598]/70 animate-land-ripple pointer-events-none" />
      )}

      {/* Artwork / Chest */}
      <div className="relative w-[90%] h-[90%] flex items-center justify-center overflow-hidden rounded-xl">
        {isChest ? (
          <TreasureChestSvg className="w-[90%] h-[90%] drop-shadow-[0_3px_4px_rgba(0,0,0,0.65)]" />
        ) : (
          <>
            <img
              src={src}
              alt={isSpecial ? specialType : pieceType}
              draggable={false}
              className={`w-full h-full object-contain pointer-events-none select-none drop-shadow-[0_3px_5px_rgba(4,8,20,0.7)] ${
                isSpecial && specialType !== 'KINGS_SEAL' ? 'animate-rocket-thrum' : ''
              }`}
            />
            {/* Glossy 2.5D specular sweep */}
            {graphicsQuality === 'HIGH' && (
              <div className="absolute inset-0 overflow-hidden pointer-events-none rounded-xl">
                <div
                  className="animate-gem-shine absolute -inset-y-4 w-5 bg-gradient-to-r from-transparent via-white/45 to-transparent"
                  style={{ filter: 'blur(1px)' }}
                />
              </div>
            )}
          </>
        )}

        {/* Color indicator gem badge on colored Specials so players recognize match color instantly */}
        {!isChest && isSpecial && specialType !== 'KINGS_SEAL' && (
          <div
            className="absolute bottom-0.5 right-0.5 w-[34%] h-[34%] rounded-full border border-[#FFF8EB] bg-[#0A1432]/85 p-0.5 shadow-md pointer-events-none"
            style={{ boxShadow: `0 0 6px ${gemColor}` }}
          >
            <img
              src={PIECE_IMAGE_MAP[pieceType]}
              alt=""
              draggable={false}
              className="w-full h-full object-contain"
            />
          </div>
        )}
      </div>
    </div>
  );
};

export const ObstacleOverlayArtwork: React.FC<{
  obstacleType: ObstacleType;
  className?: string;
}> = ({ obstacleType, className = 'w-full h-full' }) => {
  if (obstacleType === 'NONE') return null;

  return (
    <svg viewBox="0 0 100 100" className={`pointer-events-none ${className}`}>
      {obstacleType === 'ICE' && (
        <>
          <defs>
            <linearGradient id="iceGrad" x1="0" y1="0" x2="1" y2="1">
              <stop offset="0%" stopColor="rgba(188,235,255,0.62)" />
              <stop offset="50%" stopColor="rgba(90,200,250,0.44)" />
              <stop offset="100%" stopColor="rgba(229,248,255,0.65)" />
            </linearGradient>
          </defs>
          <rect
            x="4"
            y="4"
            width="92"
            height="92"
            rx="16"
            fill="url(#iceGrad)"
            stroke="#DFF7FF"
            strokeWidth="5.5"
          />
          <line x1="18" y1="20" x2="46" y2="48" stroke="rgba(255,255,255,0.78)" strokeWidth="4" strokeLinecap="round" />
          <line x1="80" y1="25" x2="56" y2="62" stroke="rgba(255,255,255,0.72)" strokeWidth="3.5" strokeLinecap="round" />
        </>
      )}

      {(obstacleType === 'CRATE_1' || obstacleType === 'CRATE_2') && (
        <>
          <defs>
            <linearGradient id={`crate-${obstacleType}`} x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor={obstacleType === 'CRATE_2' ? '#8C532A' : '#B5723E'} />
              <stop offset="100%" stopColor={obstacleType === 'CRATE_2' ? '#5D3418' : '#834C24'} />
            </linearGradient>
          </defs>
          <rect
            x="6"
            y="6"
            width="88"
            height="88"
            rx="14"
            fill={`url(#crate-${obstacleType})`}
            stroke={obstacleType === 'CRATE_2' ? '#C5D0E6' : '#C48216'}
            strokeWidth="7"
          />
          <line x1="17" y1="17" x2="83" y2="83" stroke="#3E200C" strokeWidth="7" strokeLinecap="round" />
          <line x1="83" y1="17" x2="17" y2="83" stroke="#3E200C" strokeWidth="7" strokeLinecap="round" />
          {obstacleType === 'CRATE_2' && (
            <circle cx="50" cy="50" r="12" fill="#DCE7F9" stroke="#3E200C" strokeWidth="3" />
          )}
        </>
      )}

      {obstacleType === 'ROYAL_LOCK' && (
        <>
          <line x1="10" y1="10" x2="90" y2="90" stroke="#D5DCEB" strokeWidth="8.5" strokeLinecap="round" />
          <line x1="90" y1="10" x2="10" y2="90" stroke="#D5DCEB" strokeWidth="8.5" strokeLinecap="round" />
          <path
            d="M39 43 V36 A11 11 0 0 1 61 36 V43"
            fill="none"
            stroke="#FFE598"
            strokeWidth="5.5"
            strokeLinecap="round"
          />
          <rect x="34" y="42" width="32" height="28" rx="6" fill="#F2C14E" stroke="#6B4105" strokeWidth="2.5" />
          <circle cx="50" cy="56" r="4" fill="#0A1432" />
        </>
      )}

      {obstacleType === 'STONE_BARRIER' && (
        <>
          <defs>
            <linearGradient id="stoneGrad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stopColor="#919DB5" />
              <stop offset="100%" stopColor="#475063" />
            </linearGradient>
          </defs>
          <polygon
            points="16,28 45,12 84,24 90,68 62,88 14,78"
            fill="url(#stoneGrad)"
            stroke="#282E3A"
            strokeWidth="5"
            strokeLinejoin="round"
          />
          <line x1="30" y1="32" x2="56" y2="52" stroke="#CFD8EA" strokeWidth="3.5" strokeLinecap="round" />
        </>
      )}

      {obstacleType === 'MAGICAL_SEAL' && (
        <>
          <rect x="8" y="8" width="84" height="84" rx="18" fill="rgba(46,18,94,0.9)" stroke="#D57BFF" strokeWidth="4" />
          <circle cx="50" cy="50" r="28" fill="none" stroke="#D57BFF" strokeWidth="5.5" />
          <circle cx="50" cy="50" r="12" fill="#FFE598" />
        </>
      )}

      {obstacleType === 'MONSTER_BLOCKER' && (
        <>
          <defs>
            <radialGradient id="dragonGrad">
              <stop offset="0%" stopColor="#7C1832" />
              <stop offset="100%" stopColor="#220912" />
            </radialGradient>
          </defs>
          <circle cx="50" cy="50" r="42" fill="url(#dragonGrad)" stroke="#F2C14E" strokeWidth="5" />
          <circle cx="36" cy="44" r="8.5" fill="#FFD84D" />
          <circle cx="64" cy="44" r="8.5" fill="#FFD84D" />
          <line x1="34" y1="68" x2="66" y2="68" stroke="#FF5E5B" strokeWidth="6" strokeLinecap="round" />
        </>
      )}

      {obstacleType === 'FIRE_CELL' && (
        <rect
          x="4"
          y="4"
          width="92"
          height="92"
          rx="16"
          fill="rgba(255,61,0,0.48)"
          stroke="#FF9100"
          strokeWidth="7"
        />
      )}

      {obstacleType === 'WATER_CELL' && (
        <rect
          x="4"
          y="4"
          width="92"
          height="92"
          rx="16"
          fill="rgba(2,136,209,0.5)"
          stroke="#40C4FF"
          strokeWidth="6.5"
        />
      )}

      {obstacleType === 'MOVING_HAZARD' && (
        <>
          <rect
            x="4"
            y="4"
            width="92"
            height="92"
            rx="16"
            fill="rgba(56,176,0,0.52)"
            stroke="#80ED99"
            strokeWidth="6.5"
          />
          <circle cx="80" cy="20" r="11" fill="#B5FF7D" />
        </>
      )}
    </svg>
  );
};

export const ObstacleGoalBadgeIcon: React.FC<{
  kind: ObstacleGoalKind;
  className?: string;
}> = ({ kind, className = 'w-6 h-6' }) => {
  switch (kind) {
    case 'ICE':
      return <ObstacleOverlayArtwork obstacleType="ICE" className={className} />;
    case 'CRATE':
      return <ObstacleOverlayArtwork obstacleType="CRATE_1" className={className} />;
    case 'LOCK':
      return <ObstacleOverlayArtwork obstacleType="ROYAL_LOCK" className={className} />;
    case 'STONE':
      return <ObstacleOverlayArtwork obstacleType="STONE_BARRIER" className={className} />;
    case 'SEAL':
      return <ObstacleOverlayArtwork obstacleType="MAGICAL_SEAL" className={className} />;
    case 'MONSTER':
      return <ObstacleOverlayArtwork obstacleType="MONSTER_BLOCKER" className={className} />;
    case 'FIRE':
      return <ObstacleOverlayArtwork obstacleType="FIRE_CELL" className={className} />;
    case 'WATER':
      return <ObstacleOverlayArtwork obstacleType="WATER_CELL" className={className} />;
    case 'CHEST':
      return <TreasureChestSvg className={className} />;
    case 'SCORE':
      return <RoyalCrownArtwork className={className} />;
  }
};
