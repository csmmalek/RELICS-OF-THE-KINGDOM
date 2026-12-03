class HapticService {
  enabled = true;

  private buzz(pattern: number | number[]): void {
    if (!this.enabled || typeof navigator === 'undefined' || typeof navigator.vibrate !== 'function') {
      return;
    }
    try {
      navigator.vibrate(pattern);
    } catch {
      // ignore unsupported browser gesture restrictions
    }
  }

  tap(): void {
    this.buzz(14);
  }

  match(): void {
    this.buzz(26);
  }

  specialBlast(): void {
    this.buzz([18, 22, 42]);
  }

  invalid(): void {
    this.buzz([20, 30, 20]);
  }

  victory(): void {
    this.buzz([28, 35, 45, 35, 65]);
  }
}

export const haptics = new HapticService();
