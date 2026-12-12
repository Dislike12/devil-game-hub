import { useEffect, useState, type ReactNode } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Icon } from '../../components/Icon';
import { isSfxMuted, setSfxMuted, sfx, subscribeSfx } from './sfx';
import type { NativeGameMeta } from '../registry';

/* ------------------------------ shared shell ------------------------------ */

export function SfxButton() {
  const [muted, setMuted] = useState(() => isSfxMuted());
  useEffect(() => {
    const unsubscribe = subscribeSfx(() => setMuted(isSfxMuted()));
    return () => {
      unsubscribe();
    };
  }, []);
  return (
    <IconBtn
      label={muted ? 'Turn sound on' : 'Turn sound off'}
      onClick={() => {
        const next = !muted;
        setSfxMuted(next);
        if (!next) sfx.tap();
      }}
    >
      <Icon name={muted ? 'mute' : 'volume'} size={16} />
    </IconBtn>
  );
}

export function IconBtn({
  children,
  label,
  onClick,
  active,
  disabled,
}: {
  children: ReactNode;
  label: string;
  onClick: () => void;
  active?: boolean;
  disabled?: boolean;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      title={label}
      onClick={onClick}
      disabled={disabled}
      className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full border transition-colors disabled:opacity-40 ${
        active ? 'border-cyan/70 bg-cyan/15 text-cyan' : 'border-edge/80 bg-void/60 text-white/80'
      }`}
    >
      {children}
    </button>
  );
}

/** Full-screen game chrome: safe areas, back out, pause, restart, sound. */
export function GameFrame({
  meta,
  onPause,
  paused,
  onRestart,
  right,
  hud,
  children,
  footer,
}: {
  meta: NativeGameMeta;
  onPause?: () => void;
  paused?: boolean;
  onRestart?: () => void;
  right?: ReactNode;
  hud?: ReactNode;
  children: ReactNode;
  footer?: ReactNode;
}) {
  const navigate = useNavigate();
  const [params] = useSearchParams();

  useEffect(() => {
    // Android hardware back closes the game instead of leaving a stray overlay.
    const onKey = (event: KeyboardEvent) => {
      if (event.key === 'Escape' && onPause) onPause();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [onPause]);

  return (
    <div
      className="relative flex h-[100dvh] w-full flex-col overflow-hidden bg-void"
      style={{ touchAction: 'manipulation' }}
    >
      <div
        className="pointer-events-none absolute inset-x-0 top-0 h-40 opacity-50"
        style={{ background: `radial-gradient(70% 100% at 50% 0%, ${meta.accent}33 0%, transparent 70%)` }}
      />
      <header className="safe-top relative z-20 flex shrink-0 items-center gap-2 border-b border-edge/70 bg-void/80 px-2.5 py-2 backdrop-blur">
        <button
          type="button"
          aria-label="Back to library"
          onClick={() => navigate(params.get('from') === 'home' ? '/' : '/library')}
          className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full border border-edge bg-surface text-white"
        >
          <Icon name="arrow-left" size={17} />
        </button>
        <div className="min-w-0 flex-1">
          <p className="truncate text-[13px] font-black tracking-wide text-white">{meta.title}</p>
          <p className="truncate text-[9.5px] uppercase tracking-[0.16em]" style={{ color: meta.accent }}>
            {meta.category}
          </p>
        </div>
        {right}
        {onRestart && (
          <IconBtn label="Restart game" onClick={onRestart}>
            <Icon name="refresh" size={16} />
          </IconBtn>
        )}
        {onPause && (
          <IconBtn label={paused ? 'Resume game' : 'Pause game'} active={paused} onClick={onPause}>
            <Icon name={paused ? 'arrow-right' : 'clock'} size={16} />
          </IconBtn>
        )}
        <SfxButton />
      </header>

      {hud && <div className="relative z-10 shrink-0 border-b border-edge/50 bg-surface/40">{hud}</div>}

      <div className="relative z-0 mx-auto min-h-0 w-full max-w-[720px] flex-1">{children}</div>
      {footer}
    </div>
  );
}

/* --------------------------------- overlays -------------------------------- */

export function Panel({ children, className = '' }: { children: ReactNode; className?: string }) {
  return (
    <div
      className={`pointer-events-auto w-full max-w-md overflow-hidden rounded-3xl border border-edge bg-surface/95 p-4 shadow-[0_0_40px_rgba(168,85,247,0.18)] backdrop-blur ${className}`}
    >
      {children}
    </div>
  );
}

/** Start screen: name, how to play, controls, best score and the start button. */
export function StartPanel({
  meta,
  best,
  onStart,
  children,
  startLabel = 'START GAME',
}: {
  meta: NativeGameMeta;
  best: number;
  onStart: () => void;
  children?: ReactNode;
  startLabel?: string;
}) {
  return (
    <div className="absolute inset-0 z-30 flex items-center justify-center overflow-y-auto bg-void/80 px-4 py-5 backdrop-blur-sm">
      <Panel>
        <div className="flex items-center gap-3">
          <span
            className="flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl border"
            style={{ borderColor: `${meta.accent}99`, background: `${meta.accent}22`, color: meta.accent }}
          >
            <Icon name={meta.icon} size={22} />
          </span>
          <div className="min-w-0">
            <p className="text-[19px] font-black leading-tight text-white">{meta.title}</p>
            <p className="text-[10px] font-bold uppercase tracking-[0.18em]" style={{ color: meta.accent }}>
              {meta.category} · Devil Game Hub
            </p>
          </div>
        </div>

        <p className="mt-3 text-[12px] leading-relaxed text-secondary">{meta.description}</p>

        <div className="mt-3 rounded-2xl border border-edge bg-void/50 p-3">
          <p className="mb-1.5 flex items-center gap-1.5 text-[10px] font-black uppercase tracking-wider text-cyan">
            <Icon name="info" size={12} /> How to play
          </p>
          <ol className="space-y-1">
            {meta.instructions.map((line, index) => (
              <li key={line} className="flex gap-2 text-[11.5px] leading-snug text-secondary">
                <span className="font-black text-white/40">{index + 1}.</span>
                <span>{line}</span>
              </li>
            ))}
          </ol>
        </div>

        <div className="mt-3 grid grid-cols-2 gap-1.5">
          {meta.controls.map(([key, action]) => (
            <div key={key + action} className="flex items-center gap-1.5 rounded-lg border border-edge/70 bg-surfaceLight/60 px-2 py-1.5">
              <span className="shrink-0 rounded border border-edge bg-void px-1.5 py-0.5 text-[9px] font-black text-white">{key}</span>
              <span className="truncate text-[10px] text-secondary">{action}</span>
            </div>
          ))}
        </div>

        {best > 0 && (
          <p className="mt-3 flex items-center justify-center gap-1.5 text-[11px] font-bold text-amber">
            <Icon name="trophy" size={13} /> Best score: {best.toLocaleString()}
          </p>
        )}

        {children}

        <button
          type="button"
          onClick={onStart}
          className="mt-4 flex h-12 w-full items-center justify-center gap-2 rounded-2xl border border-cyan/60 bg-gradient-to-r from-purple to-pink text-[13px] font-black tracking-widest text-white shadow-neon"
        >
          <Icon name="gamepad" size={18} /> {startLabel}
        </button>
      </Panel>
    </div>
  );
}

/** Pause overlay with resume and restart. */
export function PausePanel({ onResume, onRestart }: { onResume: () => void; onRestart: () => void }) {
  return (
    <div className="pointer-events-none absolute inset-0 z-30 flex items-center justify-center bg-void/75 px-5 backdrop-blur-sm">
      <Panel className="pointer-events-auto max-w-xs text-center">
        <p className="text-[18px] font-black text-white">PAUSED</p>
        <p className="mt-1 text-[11.5px] text-secondary">The game is waiting for you.</p>
        <div className="mt-4 flex gap-2">
          <button
            type="button"
            onClick={onRestart}
            className="flex h-11 flex-1 items-center justify-center gap-1.5 rounded-xl border border-edge bg-surfaceLight text-[12px] font-bold text-white"
          >
            <Icon name="refresh" size={14} /> Restart
          </button>
          <button
            type="button"
            onClick={onResume}
            className="flex h-11 flex-1 items-center justify-center gap-1.5 rounded-xl border border-cyan/60 bg-gradient-to-r from-purple to-pink text-[12px] font-black text-white"
          >
            <Icon name="gamepad" size={14} /> Resume
          </button>
        </div>
      </Panel>
    </div>
  );
}

/** End screen: result, final score, best and next actions. */
export function ResultPanel({
  meta,
  win,
  title,
  message,
  score,
  best,
  onRestart,
  onExit,
  actionLabel = 'PLAY AGAIN',
  children,
}: {
  meta: NativeGameMeta;
  win: boolean;
  title: string;
  message?: string;
  score?: number;
  best?: number;
  onRestart: () => void;
  onExit: () => void;
  actionLabel?: string;
  children?: ReactNode;
}) {
  return (
    <div className="absolute inset-0 z-30 flex items-center justify-center overflow-y-auto bg-void/85 px-5 py-6 backdrop-blur-sm">
      <Panel className="max-w-sm text-center">
        <span
          className={`mx-auto flex h-14 w-14 items-center justify-center rounded-full border ${
            win ? 'border-green/70 bg-green/15 text-green' : 'border-pink/70 bg-pink/15 text-pink'
          }`}
        >
          <Icon name={win ? 'trophy' : 'refresh'} size={26} />
        </span>
        <p className="mt-2 text-[20px] font-black text-white">{title}</p>
        {message && <p className="mt-1 text-[12px] leading-relaxed text-secondary">{message}</p>}

        {score !== undefined && (
          <div className="mt-4 grid grid-cols-2 gap-2">
            <div className="rounded-xl border border-edge bg-void/60 px-3 py-2">
              <p className="text-[9px] font-bold uppercase tracking-wider text-muted">Score</p>
              <p className="text-[18px] font-black text-cyan">{score.toLocaleString()}</p>
            </div>
            <div className="rounded-xl border border-edge bg-void/60 px-3 py-2">
              <p className="text-[9px] font-bold uppercase tracking-wider text-muted">Best</p>
              <p className="text-[18px] font-black text-amber">{(best ?? 0).toLocaleString()}</p>
            </div>
          </div>
        )}

        {children}

        <div className="mt-4 flex gap-2">
          <button
            type="button"
            onClick={onExit}
            className="flex h-11 flex-1 items-center justify-center gap-1.5 rounded-xl border border-edge bg-surfaceLight text-[12px] font-bold text-white"
          >
            <Icon name="grid" size={14} /> Library
          </button>
          <button
            type="button"
            onClick={onRestart}
            className="flex h-11 flex-[1.4] items-center justify-center gap-1.5 rounded-xl border border-cyan/60 bg-gradient-to-r from-purple to-pink text-[12px] font-black text-white"
          >
            <Icon name="refresh" size={14} /> {actionLabel}
          </button>
        </div>
        <p className="mt-2 text-[9px] uppercase tracking-[0.2em] text-muted">{meta.title} · Devil Game Hub</p>
      </Panel>
    </div>
  );
}

/* ------------------------------------ HUD ---------------------------------- */

export function Stat({ label, value, tone = 'text-white' }: { label: string; value: ReactNode; tone?: string }) {
  return (
    <div className="min-w-0 flex-1 rounded-xl border border-edge/70 bg-void/50 px-2 py-1 text-center">
      <p className="text-[8.5px] font-bold uppercase tracking-[0.14em] text-muted">{label}</p>
      <p className={`truncate text-[13px] font-black ${tone}`}>{value}</p>
    </div>
  );
}

export function HudRow({ children }: { children: ReactNode }) {
  return <div className="flex gap-1.5 px-2.5 py-1.5">{children}</div>;
}

/** Large touch button used by the canvas games. */
export function PadButton({
  children,
  label,
  onPress,
  onRelease,
  className = '',
}: {
  children: ReactNode;
  label: string;
  onPress: () => void;
  onRelease?: () => void;
  className?: string;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      onPointerDown={(event) => {
        event.preventDefault();
        onPress();
      }}
      onPointerUp={onRelease}
      onPointerLeave={onRelease}
      onPointerCancel={onRelease}
      onContextMenu={(event) => event.preventDefault()}
      className={`flex select-none items-center justify-center rounded-2xl border border-edge bg-surface/90 text-white shadow-[0_0_18px_rgba(0,240,255,0.12)] active:border-cyan active:bg-cyan/20 ${className}`}
      style={{ touchAction: 'none' }}
    >
      {children}
    </button>
  );
}
