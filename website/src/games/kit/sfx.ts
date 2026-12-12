import { usePrefs } from '../../store/prefs';

/**
 * Small WebAudio sound engine. No audio files are shipped, so every effect is
 * synthesised. It stays silent when the player turns sound off in Settings or
 * presses the mute button in a game.
 */

let ctx: AudioContext | null = null;
let muted = false;
const listeners = new Set<(muted: boolean) => void>();

function audio(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  if (!ctx) {
    const Ctor = window.AudioContext || (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!Ctor) return null;
    ctx = new Ctor();
  }
  if (ctx.state === 'suspended') void ctx.resume();
  return ctx;
}

function allowed() {
  if (muted) return false;
  try {
    return usePrefs.getState().soundEnabled !== false;
  } catch {
    return true;
  }
}

export function isSfxMuted() {
  return muted || !allowed();
}

export function setSfxMuted(value: boolean) {
  muted = value;
  listeners.forEach((fn) => fn(value));
}

export function subscribeSfx(fn: (muted: boolean) => void) {
  listeners.add(fn);
  return () => listeners.delete(fn);
}

interface ToneOptions {
  freq: number;
  to?: number;
  dur?: number;
  type?: OscillatorType;
  gain?: number;
  delay?: number;
}

export function tone({ freq, to, dur = 0.09, type = 'square', gain = 0.05, delay = 0 }: ToneOptions) {
  if (!allowed()) return;
  const ac = audio();
  if (!ac) return;
  const start = ac.currentTime + delay;
  const osc = ac.createOscillator();
  const amp = ac.createGain();
  osc.type = type;
  osc.frequency.setValueAtTime(freq, start);
  if (to) osc.frequency.exponentialRampToValueAtTime(Math.max(30, to), start + dur);
  amp.gain.setValueAtTime(0.0001, start);
  amp.gain.exponentialRampToValueAtTime(gain, start + 0.012);
  amp.gain.exponentialRampToValueAtTime(0.0001, start + dur);
  osc.connect(amp).connect(ac.destination);
  osc.start(start);
  osc.stop(start + dur + 0.02);
}

function noise(dur = 0.16, gain = 0.06) {
  if (!allowed()) return;
  const ac = audio();
  if (!ac) return;
  const size = Math.floor(ac.sampleRate * dur);
  const buffer = ac.createBuffer(1, size, ac.sampleRate);
  const data = buffer.getChannelData(0);
  for (let i = 0; i < size; i += 1) data[i] = (Math.random() * 2 - 1) * (1 - i / size);
  const src = ac.createBufferSource();
  src.buffer = buffer;
  const amp = ac.createGain();
  amp.gain.value = gain;
  const filter = ac.createBiquadFilter();
  filter.type = 'lowpass';
  filter.frequency.value = 1400;
  src.connect(filter).connect(amp).connect(ac.destination);
  src.start();
}

export const sfx = {
  tap: () => tone({ freq: 620, dur: 0.05, type: 'triangle', gain: 0.04 }),
  move: () => tone({ freq: 340, to: 420, dur: 0.06, type: 'triangle', gain: 0.035 }),
  select: () => tone({ freq: 520, to: 780, dur: 0.08, type: 'sine', gain: 0.05 }),
  merge: (level = 0) => tone({ freq: 300 + level * 45, to: 520 + level * 60, dur: 0.1, type: 'sine', gain: 0.06 }),
  score: () => tone({ freq: 760, to: 980, dur: 0.07, type: 'square', gain: 0.035 }),
  shoot: () => tone({ freq: 900, to: 420, dur: 0.06, type: 'sawtooth', gain: 0.03 }),
  hit: () => tone({ freq: 180, to: 90, dur: 0.1, type: 'square', gain: 0.05 }),
  bounce: () => tone({ freq: 420, to: 560, dur: 0.045, type: 'square', gain: 0.03 }),
  brick: () => tone({ freq: 660, to: 320, dur: 0.06, type: 'triangle', gain: 0.04 }),
  explode: () => {
    noise(0.22, 0.07);
    tone({ freq: 130, to: 50, dur: 0.22, type: 'sawtooth', gain: 0.05 });
  },
  clear: () => {
    [660, 880, 1100].forEach((f, i) => tone({ freq: f, dur: 0.09, delay: i * 0.07, type: 'triangle', gain: 0.045 }));
  },
  coin: () => {
    tone({ freq: 880, dur: 0.06, type: 'square', gain: 0.04 });
    tone({ freq: 1320, dur: 0.09, delay: 0.06, type: 'square', gain: 0.035 });
  },
  win: () => {
    [523, 659, 784, 1046].forEach((f, i) => tone({ freq: f, dur: 0.16, delay: i * 0.11, type: 'triangle', gain: 0.05 }));
  },
  lose: () => {
    [392, 330, 262, 196].forEach((f, i) => tone({ freq: f, dur: 0.18, delay: i * 0.12, type: 'sawtooth', gain: 0.04 }));
  },
  level: () => {
    [440, 587, 740].forEach((f, i) => tone({ freq: f, dur: 0.12, delay: i * 0.08, type: 'square', gain: 0.04 }));
  },
};
