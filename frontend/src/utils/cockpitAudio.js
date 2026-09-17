/**
 * Subtle Cockpit Audio Synthesizer (Web Audio API)
 * Zero external audio files required — synthesizes realistic avionics tones and atmospheric soundscapes.
 */
class CockpitAudioSynthesizer {
  constructor() {
    this.ctx = null;
    this.muted = true; // Muted by default for polite UX
  }

  init() {
    if (!this.ctx && typeof window !== 'undefined') {
      const AudioContext = window.AudioContext || window.webkitAudioContext;
      if (AudioContext) {
        this.ctx = new AudioContext();
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume();
    }
  }

  toggleMute() {
    this.init();
    this.muted = !this.muted;
    if (!this.muted) {
      this.playBeep(880, 0.08, 'sine', 0.1);
    }
    return !this.muted;
  }

  isMuted() {
    return this.muted;
  }

  // Play subtle tactical click / beep
  playBeep(freq = 600, duration = 0.05, type = 'sine', vol = 0.08) {
    if (this.muted) return;
    this.init();
    if (!this.ctx) return;

    try {
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();

      osc.type = type;
      osc.frequency.setValueAtTime(freq, this.ctx.currentTime);

      gain.gain.setValueAtTime(vol, this.ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, this.ctx.currentTime + duration);

      osc.connect(gain);
      gain.connect(this.ctx.destination);

      osc.start();
      osc.stop(this.ctx.currentTime + duration);
    } catch (e) {
      // Audio context might be blocked by browser autoplay policy
    }
  }

  // Play caution chime (two-tone alert)
  playCautionAlert() {
    if (this.muted) return;
    this.init();
    this.playBeep(700, 0.12, 'triangle', 0.12);
    setTimeout(() => this.playBeep(520, 0.18, 'triangle', 0.12), 140);
  }

  // Play danger master warning (tri-tone chime)
  playWarningAlert() {
    if (this.muted) return;
    this.init();
    this.playBeep(980, 0.09, 'sawtooth', 0.15);
    setTimeout(() => this.playBeep(980, 0.09, 'sawtooth', 0.15), 110);
    setTimeout(() => this.playBeep(980, 0.14, 'sawtooth', 0.15), 220);
  }

  // Play evaluation success chime
  playSuccessChime() {
    if (this.muted) return;
    this.init();
    this.playBeep(523.25, 0.08, 'sine', 0.08); // C5
    setTimeout(() => this.playBeep(659.25, 0.08, 'sine', 0.08), 80); // E5
    setTimeout(() => this.playBeep(783.99, 0.15, 'sine', 0.1), 160); // G5
  }
}

export const cockpitAudio = new CockpitAudioSynthesizer();
