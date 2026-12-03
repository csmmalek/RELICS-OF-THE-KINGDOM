export type SoundEffect =
  | 'PIECE_SELECT'
  | 'VALID_SWAP'
  | 'INVALID_SWAP'
  | 'MATCH_3'
  | 'MATCH_4'
  | 'MATCH_5'
  | 'CASCADE_COMBO'
  | 'PIECE_LAND'
  | 'ICE_BREAK'
  | 'CRATE_BREAK'
  | 'POWERUP_HAMMER'
  | 'POWERUP_BOMB'
  | 'POWERUP_LIGHTNING'
  | 'POWERUP_SEAL'
  | 'VICTORY'
  | 'DEFEAT'
  | 'UI_CLICK'
  | 'UI_PRESS'
  | 'PANEL_OPEN'
  | 'PANEL_CLOSE'
  | 'REWARD_COLLECT'
  | 'LEVEL_SELECT'
  | 'SETTINGS_TOGGLE'
  | 'RELIC_UNLOCK';

const SFX_FILES: Record<SoundEffect, string> = {
  PIECE_SELECT: '/assets/audio/sfx_piece_select.wav',
  VALID_SWAP: '/assets/audio/sfx_valid_swap.wav',
  INVALID_SWAP: '/assets/audio/sfx_invalid_swap.wav',
  MATCH_3: '/assets/audio/sfx_match_3.wav',
  MATCH_4: '/assets/audio/sfx_match_4.wav',
  MATCH_5: '/assets/audio/sfx_match_5.wav',
  CASCADE_COMBO: '/assets/audio/sfx_cascade_combo.wav',
  PIECE_LAND: '/assets/audio/sfx_piece_land.wav',
  ICE_BREAK: '/assets/audio/sfx_ice_break.wav',
  CRATE_BREAK: '/assets/audio/sfx_crate_break.wav',
  POWERUP_HAMMER: '/assets/audio/sfx_hammer.wav',
  POWERUP_BOMB: '/assets/audio/sfx_bomb.wav',
  POWERUP_LIGHTNING: '/assets/audio/sfx_lightning.wav',
  POWERUP_SEAL: '/assets/audio/sfx_seal.wav',
  VICTORY: '/assets/audio/sfx_victory.wav',
  DEFEAT: '/assets/audio/sfx_defeat.wav',
  UI_CLICK: '/assets/audio/sfx_ui_click.wav',
  UI_PRESS: '/assets/audio/sfx_ui_press.wav',
  PANEL_OPEN: '/assets/audio/sfx_panel_open.wav',
  PANEL_CLOSE: '/assets/audio/sfx_panel_close.wav',
  REWARD_COLLECT: '/assets/audio/sfx_reward.wav',
  LEVEL_SELECT: '/assets/audio/sfx_level_select.wav',
  SETTINGS_TOGGLE: '/assets/audio/sfx_settings_toggle.wav',
  RELIC_UNLOCK: '/assets/audio/sfx_reward.wav'
};

const MUSIC_URL = '/assets/audio/music_royal_kingdom.wav';

class WebSoundEngine {
  private ctx: AudioContext | null = null;
  private buffers = new Map<string, AudioBuffer>();
  private loading = new Map<string, Promise<AudioBuffer | null>>();
  private musicSource: AudioBufferSourceNode | null = null;
  private musicGain: GainNode | null = null;
  private sfxGain: GainNode | null = null;
  private unlocked = false;
  private initialized = false;
  private lastPlayTimes = new Map<SoundEffect, number>();

  private masterVolume = 0.85;
  private musicVolume = 0.7;
  private sfxVolume = 0.9;
  private musicEnabled = true;
  private sfxEnabled = true;

  private ensureContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx();
      this.musicGain = this.ctx.createGain();
      this.sfxGain = this.ctx.createGain();
      this.musicGain.connect(this.ctx.destination);
      this.sfxGain.connect(this.ctx.destination);
      this.syncGains();
    }
    return this.ctx;
  }

  private syncGains(): void {
    if (!this.ctx) return;
    const mVol = this.musicEnabled ? this.masterVolume * this.musicVolume * 0.55 : 0;
    const sVol = this.sfxEnabled ? this.masterVolume * this.sfxVolume : 0;
    if (this.musicGain) {
      this.musicGain.gain.setTargetAtTime(Math.max(0, Math.min(1, mVol)), this.ctx.currentTime, 0.04);
    }
    if (this.sfxGain) {
      this.sfxGain.gain.setTargetAtTime(Math.max(0, Math.min(1, sVol)), this.ctx.currentTime, 0.02);
    }
  }

  private async loadBuffer(url: string): Promise<AudioBuffer | null> {
    const cached = this.buffers.get(url);
    if (cached) return cached;
    const inflight = this.loading.get(url);
    if (inflight) return inflight;

    const task = (async () => {
      try {
        const ctx = this.ensureContext();
        if (!ctx) return null;
        const res = await fetch(url);
        if (!res.ok) return null;
        const arr = await res.arrayBuffer();
        const decoded = await ctx.decodeAudioData(arr);
        this.buffers.set(url, decoded);
        return decoded;
      } catch {
        return null;
      } finally {
        this.loading.delete(url);
      }
    })();

    this.loading.set(url, task);
    return task;
  }

  initGestureListeners(): () => void {
    if (this.initialized || typeof window === 'undefined') {
      return () => {};
    }
    this.initialized = true;

    const unlock = async () => {
      const ctx = this.ensureContext();
      if (!ctx) return;
      if (ctx.state === 'suspended') {
        try {
          await ctx.resume();
        } catch {
          // ignore
        }
      }
      if (!this.unlocked) {
        this.unlocked = true;
        // Preload priority gameplay SFX & music in background
        void this.startMusicIfNeeded();
        void Promise.all(Object.values(SFX_FILES).map((url) => this.loadBuffer(url)));
      }
    };

    const onVisibility = () => {
      if (!this.ctx) return;
      if (document.hidden) {
        if (this.ctx.state === 'running') {
          void this.ctx.suspend();
        }
      } else if (this.unlocked && this.ctx.state === 'suspended') {
        void this.ctx.resume().then(() => this.startMusicIfNeeded());
      }
    };

    window.addEventListener('pointerdown', unlock, { passive: true });
    window.addEventListener('keydown', unlock, { passive: true });
    document.addEventListener('visibilitychange', onVisibility);

    return () => {
      window.removeEventListener('pointerdown', unlock);
      window.removeEventListener('keydown', unlock);
      document.removeEventListener('visibilitychange', onVisibility);
    };
  }

  private async startMusicIfNeeded(): Promise<void> {
    if (!this.musicEnabled || !this.unlocked) return;
    if (this.musicSource) return;
    const ctx = this.ensureContext();
    if (!ctx || !this.musicGain) return;
    const buffer = await this.loadBuffer(MUSIC_URL);
    if (!buffer || this.musicSource || !this.musicEnabled) return;
    try {
      const src = ctx.createBufferSource();
      src.buffer = buffer;
      src.loop = true;
      src.connect(this.musicGain);
      src.start(0);
      this.musicSource = src;
    } catch {
      // ignore autoplay block until next gesture
    }
  }

  private stopMusic(): void {
    if (this.musicSource) {
      try {
        this.musicSource.stop();
        this.musicSource.disconnect();
      } catch {
        // ignore
      }
      this.musicSource = null;
    }
  }

  updateAudioConfig(config: {
    master: number;
    music: number;
    sfx: number;
    musicOn: boolean;
    sfxOn: boolean;
  }): void {
    const prevMusicOn = this.musicEnabled;
    this.masterVolume = config.master;
    this.musicVolume = config.music;
    this.sfxVolume = config.sfx;
    this.musicEnabled = config.musicOn;
    this.sfxEnabled = config.sfxOn;
    this.syncGains();

    if (!this.musicEnabled) {
      this.stopMusic();
    } else if (!prevMusicOn && this.unlocked) {
      void this.startMusicIfNeeded();
    }
  }

  play(effect: SoundEffect, pitchBoost = 1.0): void {
    if (!this.sfxEnabled) return;
    const now = performance.now();
    const prev = this.lastPlayTimes.get(effect) ?? 0;
    if (
      (effect === 'MATCH_3' || effect === 'PIECE_LAND' || effect === 'CRATE_BREAK') &&
      now - prev < 45
    ) {
      return;
    }
    this.lastPlayTimes.set(effect, now);

    const ctx = this.ensureContext();
    if (!ctx || !this.sfxGain) return;
    if (ctx.state === 'suspended') {
      void ctx.resume();
    }

    const url = SFX_FILES[effect];
    const cached = this.buffers.get(url);
    const playBuffer = (buffer: AudioBuffer | null) => {
      if (!buffer || !this.ctx || !this.sfxGain) return;
      try {
        const src = this.ctx.createBufferSource();
        src.buffer = buffer;
        const jitter = 0.94 + Math.random() * 0.12;
        const rate = Math.max(0.6, Math.min(1.6, pitchBoost * jitter));
        src.playbackRate.value = rate;
        src.connect(this.sfxGain);
        src.start(0);
      } catch {
        // ignore
      }
    };

    if (cached) {
      playBuffer(cached);
    } else {
      void this.loadBuffer(url).then((buf) => playBuffer(buf));
    }
  }
}

export const soundEngine = new WebSoundEngine();
