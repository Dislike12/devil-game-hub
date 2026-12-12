import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { Avatar, Dialog, NeonButton, toast } from '../components/ui';
import { Icon, type IconName } from '../components/Icon';
import { useAuth } from '../store/auth';
import { useFriends } from '../store/friends';
import { usePrefs } from '../store/prefs';
import { copyToClipboard } from '../lib/platform';

/** Port of ProfileScreen.kt. */
export default function Profile() {
  const navigate = useNavigate();
  const { user, profile, updateDisplayName, signOutUser } = useAuth();
  const online = useFriends((s) => s.online);
  const offline = useFriends((s) => s.offline);
  const prefs = usePrefs();

  const [editOpen, setEditOpen] = useState(false);
  const [nameInput, setNameInput] = useState('');
  const [logoutOpen, setLogoutOpen] = useState(false);
  const [savingName, setSavingName] = useState(false);
  const [info, setInfo] = useState<{ title: string; text: string } | null>(null);

  const name = profile?.displayName || user?.displayName || 'Gamer';
  const photoUrl = profile?.photoUrl || user?.photoURL || '';
  const uid = profile?.customUid || '—';
  const email = profile?.email || user?.email || '';

  const gamesPlayed = Object.keys(prefs.recentlyPlayedMap).length;
  const achievements = prefs.favoriteIds.length;
  const friendsCount = online.length + offline.length;
  const dayStreak = gamesPlayed > 0 ? 1 : 0;
  const level = 1 + gamesPlayed * 2;
  const currentXp = (gamesPlayed * 250) % 1000;

  const stats: { count: string; label: string; icon: IconName; color: string }[] = [
    { count: String(gamesPlayed), label: 'Games', icon: 'gamepad', color: 'text-purple' },
    { count: String(achievements), label: 'Achievements', icon: 'trophy', color: 'text-amber' },
    { count: String(friendsCount), label: 'Friends', icon: 'people', color: 'text-cyan' },
    { count: String(dayStreak), label: 'Day Streak', icon: 'flame', color: 'text-pink' },
  ];

  const menu: { icon: IconName; title: string; subtitle: string; color: string; onClick: () => void }[] = [
    {
      icon: 'gamepad',
      title: 'My Library',
      subtitle: 'Your downloaded & saved games',
      color: 'text-purple',
      onClick: () => navigate('/library'),
    },
    {
      icon: 'trophy',
      title: 'Achievements',
      subtitle: 'View your badges and rewards',
      color: 'text-amber',
      onClick: () => navigate('/favorites'),
    },
    {
      icon: 'chart',
      title: 'Game Stats',
      subtitle: 'Your gaming activity and progress',
      color: 'text-cyan',
      onClick: () =>
        setInfo({
          title: 'Game Stats',
          text: `Games opened: ${gamesPlayed}\nFavorites: ${achievements}\nLevel: ${level}\nRecently played entries: ${gamesPlayed}`,
        }),
    },
    {
      icon: 'gift',
      title: 'Rewards & Coins',
      subtitle: 'Claim rewards, daily bonus and offers',
      color: 'text-pink',
      onClick: () => toast('🎁 Daily Bonus Claimed! +250 Cyber Coins'),
    },
    {
      icon: 'shield',
      title: 'Account & Security',
      subtitle: 'Manage your account, email and security',
      color: 'text-cyan',
      onClick: () =>
        setInfo({
          title: 'Account & Security',
          text: `Email: ${email || 'Not available'}\nAuth Provider: Google Sign-In\nSecurity Status: Protected`,
        }),
    },
    {
      icon: 'settings',
      title: 'Settings',
      subtitle: 'App, download and notification preferences',
      color: 'text-purple',
      onClick: () => navigate('/settings'),
    },
    {
      icon: 'help',
      title: 'Help & Support',
      subtitle: 'Get help, report issues or contact us',
      color: 'text-pink',
      onClick: () =>
        setInfo({
          title: 'Help & Support',
          text: 'Contact Support: support@devilgamehub.com\nDiscord: discord.gg/devilgamehub',
        }),
    },
    {
      icon: 'info',
      title: 'About Devil Game Hub',
      subtitle: 'App version, terms and privacy policy',
      color: 'text-cyan',
      onClick: () =>
        setInfo({
          title: 'About Devil Game Hub',
          text: 'Devil Game Hub v1.0\nDynamic Gaming Platform\nWeb edition of the Android app',
        }),
    },
  ];

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader userName={name} photoUrl={photoUrl} onProfileClick={() => undefined} />

        <div className="flex flex-col items-center px-4 pt-3">
          <div className="relative">
            <Avatar name={name} url={photoUrl} size={110} ring />
            <button
              type="button"
              aria-label="Edit profile"
              onClick={() => {
                setNameInput(name);
                setEditOpen(true);
              }}
              className="absolute bottom-0 right-0 flex h-8 w-8 items-center justify-center rounded-full border border-cyan bg-surface text-cyan"
            >
              <Icon name="edit" size={15} />
            </button>
          </div>

          <div className="mt-3 flex items-center gap-1.5">
            <p className="text-[22px] font-black text-white">{name}</p>
            <Icon name="check-circle" size={19} className="text-blue" />
          </div>

          <button
            type="button"
            onClick={async () => {
              const ok = await copyToClipboard(uid);
              toast(ok ? 'UID copied to clipboard!' : 'Could not copy the UID');
            }}
            className="mt-1 flex items-center gap-1.5 rounded-lg px-2 py-0.5"
          >
            <span className="text-[12px] font-bold text-secondary">UID: {uid}</span>
            <Icon name="copy" size={13} className="text-secondary" />
          </button>

          <div className="mt-1 flex items-center gap-1.5">
            <span className="h-2 w-2 rounded-full bg-green" />
            <span className="text-[12px] font-bold text-green">Online</span>
          </div>
        </div>

        <div className="mx-4 mt-4 rounded-[22px] border border-purple/40 bg-surface p-4">
          <div className="flex items-center gap-3.5">
            <div className="flex h-13 w-13 flex-col items-center justify-center rounded-full border-2 border-purple bg-purple/20" style={{ width: 52, height: 52 }}>
              <Icon name="trophy" size={14} className="text-amber" />
              <span className="text-[11px] font-black text-white">Lv. {level}</span>
            </div>
            <div className="min-w-0 flex-1">
              <div className="flex items-center justify-between">
                <p className="text-[14px] font-bold text-white">
                  {level > 1 ? 'Gaming Pro' : 'Novice Gamer'}
                </p>
                <p className="text-[11px] text-secondary">{currentXp} / 1000 XP</p>
              </div>
              <div className="mt-2 h-2 w-full overflow-hidden rounded-full bg-surfaceLight">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-cyan via-purple to-pink"
                  style={{ width: `${Math.max(10, Math.min(100, currentXp / 10))}%` }}
                />
              </div>
            </div>
          </div>
        </div>

        <div className="mx-4 mt-2.5 flex gap-2.5">
          {stats.map((stat) => (
            <div
              key={stat.label}
              className="flex flex-1 flex-col items-center gap-1 rounded-[18px] border border-edge bg-surface px-1 py-3"
            >
              <Icon name={stat.icon} size={18} className={stat.color} />
              <span className="text-[16px] font-black text-white">{stat.count}</span>
              <span className="truncate text-[9.5px] text-secondary">{stat.label}</span>
            </div>
          ))}
        </div>

        <div className="mx-4 mt-3 space-y-2.5 pb-4">
          {menu.map((item) => (
            <button
              key={item.title}
              type="button"
              onClick={item.onClick}
              className="flex w-full items-center gap-3.5 rounded-[18px] border border-edge bg-surface px-3.5 py-3 text-left"
            >
              <span className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full border border-edge bg-surfaceLight ${item.color}`}>
                <Icon name={item.icon} size={19} />
              </span>
              <span className="min-w-0 flex-1">
                <span className="block text-[13.5px] font-bold text-white">{item.title}</span>
                <span className="block truncate text-[10.5px] text-secondary">{item.subtitle}</span>
              </span>
              <Icon name="chevron-right" size={14} className="text-muted" />
            </button>
          ))}

          <button
            type="button"
            onClick={() => setLogoutOpen(true)}
            className="mt-2 flex h-12 w-full items-center justify-center gap-2 rounded-2xl border border-red/60"
          >
            <Icon name="logout" size={17} className="text-red" />
            <span className="text-[13.5px] font-bold text-red">Sign Out of Account</span>
          </button>
        </div>
      </div>

      <Dialog
        open={editOpen}
        onClose={() => setEditOpen(false)}
        title="Edit Profile Name"
        footer={
          <>
            <button
              type="button"
              onClick={() => setEditOpen(false)}
              className="px-2 py-1.5 text-[12px] text-secondary"
            >
              Cancel
            </button>
            <NeonButton
              disabled={savingName || !nameInput.trim()}
              onClick={async () => {
                setSavingName(true);
                await updateDisplayName(nameInput);
                setSavingName(false);
                setEditOpen(false);
                toast('Profile Name Updated!');
              }}
            >
              Save
            </NeonButton>
          </>
        }
      >
        <input
          value={nameInput}
          onChange={(e) => setNameInput(e.target.value)}
          maxLength={40}
          className="w-full rounded-xl border border-edge bg-surfaceLight px-3 py-2.5 text-[13px] text-white outline-none focus:border-cyan"
        />
        <p className="mt-2 text-[10.5px] text-muted">
          This updates your profile name for friends in Firestore.
        </p>
      </Dialog>

      <Dialog
        open={Boolean(info)}
        onClose={() => setInfo(null)}
        title={info?.title ?? ''}
        footer={
          <button
            type="button"
            onClick={() => setInfo(null)}
            className="px-3 py-1.5 text-[12px] font-bold text-cyan"
          >
            Close
          </button>
        }
      >
        <p className="whitespace-pre-line">{info?.text}</p>
      </Dialog>

      <Dialog
        open={logoutOpen}
        onClose={() => setLogoutOpen(false)}
        title="Sign Out?"
        footer={
          <>
            <button
              type="button"
              onClick={() => setLogoutOpen(false)}
              className="px-2 py-1.5 text-[12px] text-secondary"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={async () => {
                setLogoutOpen(false);
                await signOutUser();
                navigate('/login', { replace: true });
              }}
              className="px-3 py-1.5 text-[12px] font-bold text-red"
            >
              Sign Out
            </button>
          </>
        }
      >
        Are you sure you want to sign out of Devil Game Hub? You will need to sign in with Google
        again.
      </Dialog>
    </div>
  );
}
