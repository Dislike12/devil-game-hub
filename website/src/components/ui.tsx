import { create } from 'zustand';
import type { ReactNode } from 'react';
import { useEffect } from 'react';
import { Icon, type IconName } from './Icon';

/* ---------------------------------- Toast --------------------------------- */

interface ToastState {
  message: string | null;
  show: (message: string) => void;
  clear: () => void;
}

export const useToast = create<ToastState>((set) => ({
  message: null,
  show: (message) => set({ message }),
  clear: () => set({ message: null }),
}));

export function Toaster() {
  const message = useToast((s) => s.message);
  const clear = useToast((s) => s.clear);

  useEffect(() => {
    if (!message) return;
    const timer = window.setTimeout(clear, 2600);
    return () => window.clearTimeout(timer);
  }, [message, clear]);

  if (!message) return null;
  return (
    <div className="pointer-events-none fixed inset-x-0 bottom-28 z-[110] flex justify-center px-6">
      <div className="pointer-events-auto max-w-sm rounded-2xl border border-edge bg-surface px-4 py-2.5 text-center text-[13px] font-medium text-white shadow-lg">
        {message}
      </div>
    </div>
  );
}

export const toast = (message: string) => useToast.getState().show(message);

/* --------------------------------- Loading -------------------------------- */

export function Spinner({ size = 28 }: { size?: number }) {
  return (
    <span
      className="inline-block animate-spin rounded-full border-2 border-purple/30 border-t-cyan"
      style={{ width: size, height: size }}
    />
  );
}

export function LoadingScreen({ message = 'Loading...' }: { message?: string }) {
  return (
    <div className="flex h-full w-full flex-col items-center justify-center gap-4 bg-void">
      <Spinner size={34} />
      <p className="text-[13px] font-medium text-secondary">{message}</p>
    </div>
  );
}

export function ErrorMessage({
  message,
  onRetry,
}: {
  message: string;
  onRetry?: () => void;
}) {
  return (
    <div className="flex h-full w-full flex-col items-center justify-center gap-3 px-8 text-center">
      <div className="flex h-14 w-14 items-center justify-center rounded-full border border-red/40 bg-red/10 text-red">
        <Icon name="wifi-off" size={26} />
      </div>
      <p className="text-[14px] font-bold text-white">{message}</p>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="rounded-xl border border-cyan/60 bg-cyan/10 px-5 py-2 text-[12px] font-bold uppercase tracking-wide text-cyan"
        >
          Retry
        </button>
      )}
    </div>
  );
}

export function EmptyState({
  icon = 'search-off',
  title,
  description,
  action,
}: {
  icon?: IconName;
  title: string;
  description?: string;
  action?: ReactNode;
}) {
  return (
    <div className="flex flex-col items-center justify-center gap-2 px-8 py-12 text-center">
      <Icon name={icon} size={44} className="text-muted" />
      <p className="mt-1 text-[15px] font-bold text-white">{title}</p>
      {description && <p className="max-w-xs text-[12px] leading-relaxed text-secondary">{description}</p>}
      {action}
    </div>
  );
}

/* --------------------------------- Avatar --------------------------------- */

export function Avatar({
  name,
  url,
  size = 44,
  ring = false,
}: {
  name: string;
  url?: string;
  size?: number;
  ring?: boolean;
}) {
  const initial = (name || 'G').trim().slice(0, 1).toUpperCase();
  return (
    <div
      className={`relative shrink-0 overflow-hidden rounded-full bg-blue/90 ${ring ? 'p-[2px]' : ''}`}
      style={{ width: size, height: size }}
    >
      {ring && (
        <div className="absolute inset-0 rounded-full bg-[conic-gradient(from_180deg,#00F0FF,#A855F7,#FF007F,#00F0FF)]" />
      )}
      <div className="relative h-full w-full overflow-hidden rounded-full bg-surfaceLight">
        {url ? (
          <img
            src={url}
            alt={name}
            className="h-full w-full object-cover"
            referrerPolicy="no-referrer"
            loading="lazy"
          />
        ) : (
          <span
            className="flex h-full w-full items-center justify-center bg-[#2563EB] font-black text-white"
            style={{ fontSize: size * 0.42 }}
          >
            {initial}
          </span>
        )}
      </div>
    </div>
  );
}

/* ---------------------------------- Sheet --------------------------------- */

export function Sheet({
  open,
  onClose,
  title,
  children,
}: {
  open: boolean;
  onClose: () => void;
  title?: string;
  children: ReactNode;
}) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-[100] flex items-end justify-center bg-black/70" onClick={onClose}>
      <div
        className="max-h-[86dvh] w-full max-w-lg overflow-hidden rounded-t-3xl border border-edge bg-surface pb-[env(safe-area-inset-bottom)]"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="flex items-center justify-between border-b border-edge px-4 py-3">
          <p className="text-[14px] font-black uppercase tracking-wide text-white">{title}</p>
          <button
            type="button"
            aria-label="Close"
            onClick={onClose}
            className="flex h-8 w-8 items-center justify-center rounded-full bg-surfaceLight text-secondary"
          >
            <Icon name="close" size={16} />
          </button>
        </div>
        <div className="scroll-area max-h-[72dvh] px-4 py-4">{children}</div>
      </div>
    </div>
  );
}

export function Dialog({
  open,
  onClose,
  title,
  children,
  footer,
}: {
  open: boolean;
  onClose: () => void;
  title: string;
  children: ReactNode;
  footer?: ReactNode;
}) {
  if (!open) return null;
  return (
    <div className="fixed inset-0 z-[105] flex items-center justify-center bg-black/75 px-6" onClick={onClose}>
      <div
        className="w-full max-w-sm rounded-2xl border border-edge bg-surface p-4"
        onClick={(e) => e.stopPropagation()}
      >
        <p className="text-[16px] font-black text-white">{title}</p>
        <div className="mt-2 text-[13px] leading-relaxed text-secondary">{children}</div>
        {footer && <div className="mt-4 flex justify-end gap-2">{footer}</div>}
      </div>
    </div>
  );
}

/* --------------------------------- Toggle --------------------------------- */

export function Toggle({
  checked,
  onChange,
  label,
}: {
  checked: boolean;
  onChange: (value: boolean) => void;
  label?: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={() => onChange(!checked)}
      className={`relative h-6 w-11 shrink-0 rounded-full border transition-colors ${
        checked ? 'border-cyan bg-cyan/30' : 'border-edge bg-surfaceLight'
      }`}
    >
      <span
        className={`absolute top-0.5 h-4.5 w-4.5 rounded-full transition-all ${
          checked ? 'left-[22px] bg-cyan' : 'left-0.5 bg-muted'
        }`}
        style={{ height: 18, width: 18 }}
      />
    </button>
  );
}

/* -------------------------------- Buttons --------------------------------- */

export function NeonButton({
  children,
  onClick,
  variant = 'primary',
  className = '',
  disabled,
  type = 'button',
}: {
  children: ReactNode;
  onClick?: () => void;
  variant?: 'primary' | 'ghost' | 'danger';
  className?: string;
  disabled?: boolean;
  type?: 'button' | 'submit';
}) {
  const styles: Record<string, string> = {
    primary:
      'bg-gradient-to-r from-purple to-pink text-white border border-cyan/60 shadow-neon',
    ghost: 'bg-surfaceLight text-white border border-edge',
    danger: 'bg-red/15 text-red border border-red/60',
  };
  return (
    <button
      type={type}
      onClick={onClick}
      disabled={disabled}
      className={`flex h-11 items-center justify-center gap-2 rounded-2xl px-5 text-[13px] font-bold disabled:opacity-50 ${styles[variant]} ${className}`}
    >
      {children}
    </button>
  );
}

export function SectionTitle({ title, onSeeAll }: { title: string; onSeeAll?: () => void }) {
  return (
    <div className="flex w-full items-center justify-between px-4 py-1.5">
      <div className="flex items-center gap-1.5">
        <span className="h-1.5 w-1.5 rounded-sm bg-cyan" />
        <h2 className="text-[15px] font-black uppercase tracking-wide text-white">{title}</h2>
      </div>
      {onSeeAll && (
        <button
          type="button"
          onClick={onSeeAll}
          className="flex items-center gap-1 px-1 py-1 text-[12px] font-bold text-pink"
        >
          See All <Icon name="arrow-right" size={13} />
        </button>
      )}
    </div>
  );
}
