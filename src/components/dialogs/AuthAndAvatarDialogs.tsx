import React, { useMemo, useState } from 'react';
import { CheckCircle2, Loader2, Lock, Save, UserCircle } from 'lucide-react';
import { useGame } from '../../context/GameContext';
import { AVATAR_CATALOG, computeUnlockedAvatars } from '../../data/avatarCatalog';
import { KingMascotCanvas } from '../KingdomVisuals';
import {
  RoyalButton,
  RoyalDialogHeader,
  RoyalOverlayBackdrop,
  RoyalPanel
} from '../RoyalUi';

export const AuthPromptDialog: React.FC = () => {
  const {
    strings,
    guestMaxLevel,
    isSigningIn,
    authErrorMessage,
    triggerGoogleSignIn,
    dismissAuthPrompt
  } = useGame();

  return (
    <RoyalOverlayBackdrop onDismiss={!isSigningIn ? dismissAuthPrompt : undefined}>
      <RoyalPanel className="w-full max-w-[430px] p-5 flex flex-col gap-3.5">
        <RoyalDialogHeader title={strings.linkGoogleTitle} />

        <div className="flex flex-col items-center gap-2.5 text-center">
          <KingMascotCanvas mood="HAPPY" sizeClass="w-24 h-24" />
          <div className="w-full rounded-xl bg-[#10204A] border border-[#F2C14E]/60 px-3 py-2 text-xs font-extrabold text-[#FFE598]">
            {strings.guestTrialBanner(guestMaxLevel)}
          </div>
          <p className="text-xs sm:text-sm text-[#FFF8EB]/95 leading-relaxed">
            {strings.linkGoogleBody}
          </p>
        </div>

        {authErrorMessage && (
          <div className="rounded-xl bg-[#971F24]/90 border border-[#FF7A7E] p-2.5 text-xs text-[#FFF8EB] text-center">
            {authErrorMessage}
          </div>
        )}

        {isSigningIn ? (
          <div className="flex items-center justify-center gap-2 py-2 text-sm font-bold text-[#FFF8EB]">
            <Loader2 className="w-5 h-5 text-[#FFE598] animate-spin" />
            <span>{strings.loadingLabel}</span>
          </div>
        ) : (
          <div className="flex flex-col gap-2.5">
            <RoyalButton
              text={strings.signInWithGoogle}
              onClick={() => void triggerGoogleSignIn()}
              style="PRIMARY_EMERALD"
              icon={<UserCircle className="w-5 h-5" />}
            />
            <RoyalButton
              text={strings.continueAsGuest}
              onClick={dismissAuthPrompt}
              style="SECONDARY_SAPPHIRE"
            />
          </div>
        )}
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};

export const AvatarPickerDialog: React.FC = () => {
  const { strings, profile, selectAvatarAndName, closeAvatarPicker } = useGame();

  const unlockedSet = useMemo(() => new Set(computeUnlockedAvatars(profile)), [profile]);
  const [selectedAvatar, setSelectedAvatar] = useState(profile.equippedAvatarId);
  const [nameInput, setNameInput] = useState(profile.displayName);

  return (
    <RoyalOverlayBackdrop onDismiss={closeAvatarPicker}>
      <RoyalPanel className="w-full max-w-[480px] p-5 flex flex-col gap-3">
        <RoyalDialogHeader title={strings.avatarsTitle} />

        <div className="flex flex-col gap-1">
          <label className="text-xs font-extrabold text-[#FFE598]">
            {strings.displayNameLabel}
          </label>
          <input
            type="text"
            value={nameInput}
            maxLength={40}
            onChange={(e) => setNameInput(e.target.value)}
            className="w-full rounded-xl bg-[#10204A] border border-[#F2C14E]/75 px-3 py-2 text-sm text-[#FFF8EB] focus:outline-none focus:border-[#FFE598]"
          />
        </div>

        <div className="max-h-[48vh] overflow-y-auto pr-1 grid grid-cols-2 gap-2.5">
          {AVATAR_CATALOG.map((avatar) => {
            const isUnlocked = unlockedSet.has(avatar.id);
            const isSelected = avatar.id === selectedAvatar;
            const title = strings.avatarNames[avatar.id] ?? avatar.id;
            const hint = strings.avatarUnlockHints[avatar.id] ?? '';

            return (
              <button
                key={avatar.id}
                type="button"
                disabled={!isUnlocked}
                onClick={() => isUnlocked && setSelectedAvatar(avatar.id)}
                className={`rounded-2xl p-2.5 flex flex-col items-center text-center border transition ${
                  isUnlocked ? 'cursor-pointer hover:brightness-110' : 'cursor-not-allowed opacity-75'
                } ${
                  isSelected
                    ? 'bg-[#18316D] border-2 border-[#58E691]'
                    : isUnlocked
                    ? 'bg-[#10204A] border-[#F2C14E]/65'
                    : 'bg-[#10204A]/80 border-[#7D93C4]/40'
                }`}
              >
                <div className="relative">
                  <img
                    src={avatar.imageUrl}
                    alt={title}
                    className={`w-16 h-16 rounded-full object-cover border-2 ${
                      isSelected ? 'border-[#58E691]' : 'border-[#F2C14E]'
                    } ${!isUnlocked ? 'opacity-45' : ''}`}
                  />
                  {isSelected ? (
                    <CheckCircle2 className="w-5 h-5 text-[#58E691] bg-[#10204A] rounded-full absolute -bottom-0.5 -right-0.5" />
                  ) : !isUnlocked ? (
                    <Lock className="w-5 h-5 text-[#FFE598] bg-[#10204A] rounded-full p-0.5 absolute -bottom-0.5 -right-0.5" />
                  ) : null}
                </div>
                <div
                  className={`text-xs sm:text-sm font-extrabold mt-1.5 truncate max-w-full ${
                    isUnlocked ? 'text-[#FFF8EB]' : 'text-[#7D93C4]'
                  }`}
                >
                  {title}
                </div>
                <div
                  className={`text-[10px] font-semibold mt-0.5 line-clamp-2 ${
                    isUnlocked ? 'text-[#58E691]' : 'text-[#F2C14E]'
                  }`}
                >
                  {isUnlocked ? strings.avatarUnlocked : hint}
                </div>
              </button>
            );
          })}
        </div>

        <div className="flex gap-2.5 pt-1">
          <RoyalButton
            text={strings.close}
            onClick={closeAvatarPicker}
            style="SECONDARY_SAPPHIRE"
            className="flex-1"
            compact
          />
          <RoyalButton
            text={strings.saveIdentity}
            onClick={() => selectAvatarAndName(selectedAvatar, nameInput)}
            style="PRIMARY_EMERALD"
            icon={<Save className="w-4 h-4" />}
            className="flex-[1.3]"
            compact
          />
        </div>
      </RoyalPanel>
    </RoyalOverlayBackdrop>
  );
};
