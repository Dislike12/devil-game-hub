import { useNavigate } from 'react-router-dom';
import { Avatar } from './ui';
import { Icon } from './Icon';
import { useAuth } from '../store/auth';

/** Port of GlassHeader.kt: DEVIL GAME HUB wordmark, subtitle and profile avatar. */
export function GlassHeader({
  userName,
  subtitle = 'DYNAMIC GAME PLATFORM',
  photoUrl,
  onProfileClick,
  right,
}: {
  userName?: string;
  subtitle?: string;
  photoUrl?: string;
  onProfileClick?: () => void;
  right?: React.ReactNode;
}) {
  const navigate = useNavigate();
  const profile = useAuth((s) => s.profile);
  const name = userName || profile?.displayName || 'Gamer';
  const photo = photoUrl ?? profile?.photoUrl ?? '';

  return (
    <header className="glass-header safe-top sticky top-0 z-30 flex items-center justify-between gap-2 px-4 pb-3 pt-3">
      <div className="flex min-w-0 items-center gap-2.5">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-purple/60 bg-gradient-to-br from-purple/40 to-pink/20 text-cyan">
          <Icon name="gamepad" size={22} />
        </div>
        <div className="min-w-0">
          <p className="flex items-baseline gap-1 text-[15px] font-black leading-none">
            <span className="text-white">DEVIL</span>
            <span className="neon-text">GAME HUB</span>
          </p>
          <p className="mt-1 truncate text-[9px] font-bold uppercase tracking-[0.2em] text-secondary">
            {subtitle}
          </p>
        </div>
      </div>

      <div className="flex items-center gap-2">
        {right}
        <button
          type="button"
          onClick={onProfileClick ?? (() => navigate('/profile'))}
          className="relative"
          aria-label="Open profile"
        >
          <Avatar name={name} url={photo} size={36} />
          <span className="absolute -bottom-0.5 -right-0.5 h-2.5 w-2.5 rounded-full border-2 border-void bg-green" />
        </button>
      </div>
    </header>
  );
}
