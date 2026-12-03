import React from 'react';
import { Star } from 'lucide-react';
import { PowerUpType } from '../types/game';
import { PowerUpArtwork } from './PieceArtwork';

export type RoyalButtonStyle =
  | 'PRIMARY_EMERALD'
  | 'SECONDARY_SAPPHIRE'
  | 'GOLD_REWARD'
  | 'CRIMSON_DESTRUCTIVE';

interface RoyalButtonProps {
  text: string;
  onClick: () => void;
  style?: RoyalButtonStyle;
  icon?: React.ReactNode;
  enabled?: boolean;
  className?: string;
  compact?: boolean;
  type?: 'button' | 'submit';
}

export const RoyalButton: React.FC<RoyalButtonProps> = ({
  text,
  onClick,
  style = 'PRIMARY_EMERALD',
  icon,
  enabled = true,
  className = '',
  compact = false,
  type = 'button'
}) => {
  const palette = !enabled
    ? {
        top: '#424E66',
        mid: '#323C50',
        lip: '#202736',
        border: '#5A6782',
        text: '#9AA7C0'
      }
    : style === 'PRIMARY_EMERALD'
    ? {
        top: '#58E691',
        mid: '#2ECC71',
        lip: '#1B8A49',
        border: '#FFE598',
        text: '#FFF8EB'
      }
    : style === 'SECONDARY_SAPPHIRE'
    ? {
        top: '#64A6FF',
        mid: '#2D7FF9',
        lip: '#17499E',
        border: '#F2C14E',
        text: '#FFF8EB'
      }
    : style === 'GOLD_REWARD'
    ? {
        top: '#FFE598',
        mid: '#F2C14E',
        lip: '#C48216',
        border: '#FFF8EB',
        text: '#0A1432'
      }
    : {
        top: '#FF7A7E',
        mid: '#E5484D',
        lip: '#971F24',
        border: '#F2C14E',
        text: '#FFF8EB'
      };

  return (
    <button
      type={type}
      disabled={!enabled}
      onClick={onClick}
      className={`group relative rounded-2xl transition-transform duration-150 ease-out select-none ${
        enabled
          ? 'cursor-pointer active:scale-[0.96] hover:brightness-105'
          : 'cursor-not-allowed opacity-85'
      } ${className}`}
      style={{
        backgroundColor: palette.lip,
        boxShadow: enabled
          ? '0 8px 18px rgba(5, 10, 28, 0.52)'
          : '0 2px 6px rgba(5, 10, 28, 0.3)',
        paddingBottom: enabled ? '5px' : '3px'
      }}
    >
      <div
        className={`w-full rounded-2xl flex items-center justify-center gap-2 font-extrabold border ${
          compact ? 'px-3.5 py-2 text-sm' : 'px-5 py-3 text-base'
        } transition-all duration-100 group-active:translate-y-[2px]`}
        style={{
          backgroundImage: `linear-gradient(180deg, ${palette.top}, ${palette.mid})`,
          borderColor: palette.border,
          color: palette.text,
          borderWidth: '1.5px'
        }}
      >
        {icon && <span className="shrink-0 flex items-center">{icon}</span>}
        <span className="truncate">{text}</span>
      </div>
    </button>
  );
};

interface RoyalCircleIconButtonProps {
  onClick: () => void;
  ariaLabel: string;
  children: React.ReactNode;
  sizePx?: number;
  className?: string;
  bgClass?: string;
}

export const RoyalCircleIconButton: React.FC<RoyalCircleIconButtonProps> = ({
  onClick,
  ariaLabel,
  children,
  sizePx = 46,
  className = '',
  bgClass = 'bg-[#18316D]'
}) => (
  <button
    type="button"
    onClick={onClick}
    aria-label={ariaLabel}
    style={{ width: sizePx, height: sizePx }}
    className={`rounded-full border-2 border-[#F2C14E]/85 ${bgClass} text-[#FFF8EB] flex items-center justify-center shadow-lg cursor-pointer hover:brightness-110 active:scale-90 transition-transform ${className}`}
  >
    {children}
  </button>
);

export const RoyalPanel: React.FC<{
  children: React.ReactNode;
  className?: string;
}> = ({ children, className = '' }) => (
  <div
    className={`rounded-3xl border-2 border-[#F2C14E] bg-gradient-to-b from-[#1E3B82] via-[#152B62] to-[#0F1F47] shadow-[0_18px_48px_rgba(4,10,28,0.75)] ${className}`}
  >
    {children}
  </div>
);

export const RoyalDialogHeader: React.FC<{
  title: string;
  className?: string;
}> = ({ title, className = '' }) => (
  <div
    className={`w-full rounded-2xl border-[1.5px] border-[#FFE598] px-4 py-2.5 text-center shadow-md ${className}`}
    style={{
      backgroundImage: 'linear-gradient(90deg, #971F24, #E5484D, #971F24)'
    }}
  >
    <h2 className="text-lg sm:text-xl font-extrabold text-[#FFF8EB] truncate drop-shadow">
      {title}
    </h2>
  </div>
);

interface PowerUpSocketButtonProps {
  powerUpType: PowerUpType;
  count: number;
  isActive: boolean;
  label: string;
  onClick: () => void;
}

export const PowerUpSocketButton: React.FC<PowerUpSocketButtonProps> = ({
  powerUpType,
  count,
  isActive,
  label,
  onClick
}) => {
  const disabled = count <= 0;
  return (
    <div className="flex flex-col items-center gap-1">
      <div className="relative">
        <button
          type="button"
          onClick={onClick}
          disabled={disabled}
          aria-label={label}
          title={label}
          className={`w-14 h-14 sm:w-16 sm:h-16 rounded-full flex items-center justify-center p-2.5 shadow-lg transition-all duration-150 ${
            disabled ? 'opacity-45 cursor-not-allowed' : 'cursor-pointer active:scale-90 hover:brightness-110'
          } ${
            isActive
              ? 'bg-[#1B8A49] border-[3px] border-[#58E691] ring-4 ring-[#58E691]/35 scale-105'
              : 'bg-[#18316D] border-2 border-[#F2C14E]'
          }`}
        >
          <PowerUpArtwork powerUpType={powerUpType} className="w-full h-full drop-shadow" />
        </button>
        <span
          className={`absolute -bottom-0.5 -right-0.5 w-6 h-6 rounded-full border-[1.5px] border-[#FFE598] flex items-center justify-center text-xs font-extrabold text-[#FFF8EB] shadow ${
            count > 0 ? 'bg-[#E5484D]' : 'bg-[#47536B]'
          }`}
        >
          {count}
        </span>
      </div>
      <span className="text-[10px] sm:text-[11px] font-bold text-[#C2D1F0] max-w-[74px] truncate text-center">
        {label}
      </span>
    </div>
  );
};

export const StarRatingRow: React.FC<{
  stars: number;
  sizePx?: number;
  className?: string;
}> = ({ stars, sizePx = 24, className = '' }) => (
  <div className={`flex items-center gap-1 ${className}`}>
    {[1, 2, 3].map((i) => {
      const filled = i <= stars;
      return (
        <Star
          key={i}
          style={{ width: sizePx, height: sizePx }}
          className={
            filled
              ? 'text-[#FFE598] fill-[#F2C14E] drop-shadow-[0_0_8px_rgba(242,193,78,0.65)]'
              : 'text-[#7D93C4]/50 fill-transparent'
          }
        />
      );
    })}
  </div>
);

export const RoyalOverlayBackdrop: React.FC<{
  onDismiss?: () => void;
  children: React.ReactNode;
}> = ({ onDismiss, children }) => (
  <div
    className="fixed inset-0 z-50 bg-[#070E24]/80 backdrop-blur-[3px] flex items-center justify-center p-4 overflow-y-auto"
    onClick={(e) => {
      if (e.target === e.currentTarget && onDismiss) {
        onDismiss();
      }
    }}
  >
    <div
      className="w-full flex items-center justify-center animate-modal-pop"
      onClick={(e) => e.stopPropagation()}
    >
      {children}
    </div>
  </div>
);
