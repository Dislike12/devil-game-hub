import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Dialog, Spinner, Toggle, toast } from '../components/ui';
import { Icon, type IconName } from '../components/Icon';
import { SetupCheckSheet } from '../components/SetupCheck';
import { usePrefs, ACCENT_THEMES, DOWNLOAD_LOCATIONS, LANGUAGES } from '../store/prefs';
import { useAuth } from '../store/auth';

/** Port of SettingsScreen.kt. */
export default function Settings() {
  const navigate = useNavigate();
  const prefs = usePrefs();
  const { user, profile, signOutUser, deleteAccount, busy, error, clearError } = useAuth();

  const [picker, setPicker] = useState<'theme' | 'language' | 'location' | null>(null);
  const [logoutOpen, setLogoutOpen] = useState(false);
  const [deleteStep, setDeleteStep] = useState<0 | 1 | 2>(0);
  const [setupOpen, setSetupOpen] = useState(false);
  const [info, setInfo] = useState<{ title: string; text: string } | null>(null);

  const pickerOptions =
    picker === 'theme' ? ACCENT_THEMES : picker === 'language' ? LANGUAGES : DOWNLOAD_LOCATIONS;
  const pickerValue =
    picker === 'theme' ? prefs.accentTheme : picker === 'language' ? prefs.language : prefs.downloadLocation;

  function applyPick(value: string) {
    if (picker === 'theme') prefs.set('accentTheme', value);
    if (picker === 'language') prefs.set('language', value);
    if (picker === 'location') prefs.set('downloadLocation', value);
    setPicker(null);
    toast('Preference saved');
  }

  return (
    <div className="flex h-full flex-col bg-void">
      <header className="glass-header safe-top sticky top-0 z-30 flex items-center gap-3 px-3 pb-3 pt-3">
        <button
          type="button"
          onClick={() => navigate(-1)}
          aria-label="Back"
          className="flex h-10 w-10 items-center justify-center rounded-full border border-pink/60 bg-surface text-white"
        >
          <Icon name="arrow-left" size={18} />
        </button>
        <div className="min-w-0 flex-1">
          <p className="text-[18px] font-black text-white">Settings</p>
          <p className="truncate text-[10.5px] text-secondary">Customize your experience</p>
        </div>
        <GlassHeaderPill />
      </header>

      <div className="scroll-area flex-1 space-y-3 px-4 pb-6 pt-3">
        <Section title="Account">
          <Row
            title="Edit Profile"
            subtitle="Change your name, photo and bio"
            icon="edit"
            color="text-purple"
            onClick={() => navigate('/profile')}
          />
          <Row
            title="Account & Security"
            subtitle="Google account, email and security"
            icon="shield"
            color="text-cyan"
            onClick={() =>
              setInfo({
                title: 'Account & Security',
                text: `Email: ${profile?.email || user?.email || 'Not available'}\nUID: ${profile?.customUid || '—'}\nAuth Provider: Google Sign-In\nSecurity Status: Protected`,
              })
            }
          />
          <Row
            title="Privacy"
            subtitle="Control your data and visibility"
            icon="info"
            color="text-blue"
            onClick={() =>
              setInfo({
                title: 'Privacy',
                text: 'Your profile name, avatar and online status are visible to friends in Devil Game Hub. Messages are stored in your Firebase project and are visible to both participants of a conversation.',
              })
            }
          />
        </Section>

        <Section title="Appearance">
          <Row title="Theme" subtitle={prefs.accentTheme} icon="star" color="text-purple" onClick={() => setPicker('theme')} />
          <Row title="App Language" subtitle={prefs.language} icon="info" color="text-cyan" onClick={() => setPicker('language')} />
          <Row
            title="Download Location"
            subtitle={prefs.downloadLocation}
            icon="phone"
            color="text-green"
            onClick={() => setPicker('location')}
          />
          <SwitchRow
            title="Auto Rotate Games"
            subtitle="Match a game's preferred orientation"
            checked={prefs.autoRotateEnabled}
            onChange={(v) => prefs.set('autoRotateEnabled', v)}
          />
          <SwitchRow
            title="Sound Effects"
            subtitle="In-game sound effects"
            checked={prefs.soundEnabled}
            onChange={(v) => prefs.set('soundEnabled', v)}
          />
          <SwitchRow
            title="Background Music"
            subtitle="Music in supported games"
            checked={prefs.bgMusicEnabled}
            onChange={(v) => prefs.set('bgMusicEnabled', v)}
          />
          <SwitchRow
            title="Haptic Feedback"
            subtitle="Vibration on supported devices"
            checked={prefs.hapticFeedbackEnabled}
            onChange={(v) => prefs.set('hapticFeedbackEnabled', v)}
          />
        </Section>

        <Section title="Notifications">
          <SwitchRow
            title="Push Notifications"
            subtitle="Get game updates, rewards and friend requests"
            checked={prefs.pushNotificationsEnabled}
            onChange={(v) => prefs.set('pushNotificationsEnabled', v)}
          />
          <SwitchRow
            title="Game Updates"
            subtitle="Notify when a game update is available"
            checked={prefs.gameUpdatesEnabled}
            onChange={(v) => prefs.set('gameUpdatesEnabled', v)}
          />
          <SwitchRow
            title="Events & Rewards"
            subtitle="Get notified about events and daily rewards"
            checked={prefs.eventsRewardsEnabled}
            onChange={(v) => prefs.set('eventsRewardsEnabled', v)}
          />
        </Section>

        <Section title="Gameplay">
          <SwitchRow
            title="Fast Loading"
            subtitle="Show the loader until a game reports ready"
            checked={prefs.fastLoadingEnabled}
            onChange={(v) => prefs.set('fastLoadingEnabled', v)}
          />
          <SwitchRow
            title="Auto Update Games"
            subtitle="Automatically refresh the hosted game catalog"
            checked={prefs.autoUpdateGamesEnabled}
            onChange={(v) => prefs.set('autoUpdateGamesEnabled', v)}
          />
          <SwitchRow
            title="Game Boost"
            subtitle="Improve game performance and stability"
            checked={prefs.gameBoostEnabled}
            onChange={(v) => prefs.set('gameBoostEnabled', v)}
          />
          <Row
            title="Clear Cache"
            subtitle="Free up space and remove the cached game catalog"
            icon="trash"
            color="text-amber"
            onClick={() => {
              try {
                localStorage.removeItem('dgh_games_cache_v1');
              } catch {
                /* ignore */
              }
              toast('Cache cleared');
            }}
          />
        </Section>

        <Section title="About">
          <Row
            title="About Devil Game Hub"
            subtitle="App version, terms and privacy policy"
            icon="info"
            color="text-cyan"
            onClick={() =>
              setInfo({
                title: 'About Devil Game Hub',
                text: 'Devil Game Hub v1.0\nDynamic Gaming Platform\nWeb edition of the Android application',
              })
            }
          />
          <Row
            title="Firebase Setup Check"
            subtitle="Find missing sign-in settings"
            icon="shield"
            color="text-amber"
            onClick={() => setSetupOpen(true)}
          />
          <Row
            title="Help & Support"
            subtitle="Get help, report issues or contact us"
            icon="help"
            color="text-pink"
            onClick={() =>
              setInfo({
                title: 'Help & Support',
                text: 'Contact Support: support@devilgamehub.com\nDiscord: discord.gg/devilgamehub',
              })
            }
          />
        </Section>

        <Section title="Danger Zone">
          <Row
            title="Delete My Account"
            subtitle="Permanently remove your profile and all data"
            icon="trash"
            color="text-red"
            onClick={() => setDeleteStep(1)}
          />
          <button
            type="button"
            onClick={() => setLogoutOpen(true)}
            className="mt-1 flex w-full items-center justify-center gap-2 rounded-xl border border-red/50 py-2.5 text-[12px] font-bold text-red"
          >
            <Icon name="logout" size={15} /> Log Out
          </button>
        </Section>

        {error && (
          <div className="rounded-xl border border-red/40 bg-red/10 p-3 text-[11px] leading-relaxed text-red">
            {error}
            <button type="button" onClick={clearError} className="ml-2 underline">
              dismiss
            </button>
          </div>
        )}
      </div>

      <Dialog
        open={picker !== null}
        onClose={() => setPicker(null)}
        title={
          picker === 'theme'
            ? 'Select Theme'
            : picker === 'language'
              ? 'Select App Language'
              : 'Select Download Location'
        }
        footer={
          <button type="button" onClick={() => setPicker(null)} className="px-3 py-1.5 text-[12px] text-cyan">
            Close
          </button>
        }
      >
        <div className="space-y-1.5">
          {pickerOptions.map((option) => (
            <button
              key={option}
              type="button"
              onClick={() => applyPick(option)}
              className={`flex w-full items-center justify-between rounded-xl border px-3 py-2.5 text-[12px] ${
                pickerValue === option
                  ? 'border-cyan bg-cyan/10 text-cyan'
                  : 'border-edge bg-surfaceLight text-white'
              }`}
            >
              {option}
              {pickerValue === option && <Icon name="check-circle" size={15} />}
            </button>
          ))}
        </div>
      </Dialog>

      <Dialog open={Boolean(info)} onClose={() => setInfo(null)} title={info?.title ?? ''}>
        <p className="whitespace-pre-line">{info?.text}</p>
      </Dialog>

      <SetupCheckSheet open={setupOpen} onClose={() => setSetupOpen(false)} />

      <Dialog
        open={logoutOpen}
        onClose={() => setLogoutOpen(false)}
        title="Sign Out?"
        footer={
          <>
            <button type="button" onClick={() => setLogoutOpen(false)} className="px-2 py-1.5 text-[12px] text-secondary">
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

      <Dialog
        open={deleteStep === 1}
        onClose={() => setDeleteStep(0)}
        title="Permanently Delete Account?"
        footer={
          <>
            <button type="button" onClick={() => setDeleteStep(0)} className="px-2 py-1.5 text-[12px] text-secondary">
              Cancel
            </button>
            <button
              type="button"
              onClick={() => setDeleteStep(2)}
              className="rounded-lg bg-red px-3 py-1.5 text-[12px] font-bold text-white"
            >
              I Understand
            </button>
          </>
        }
      >
        Deleting your Devil Game Hub account is permanent. Your profile, friends list, friend
        requests, messages and presence data are removed.
      </Dialog>

      <Dialog
        open={deleteStep === 2}
        onClose={() => setDeleteStep(0)}
        title="Final Confirmation"
        footer={
          <>
            <button type="button" onClick={() => setDeleteStep(0)} className="px-2 py-1.5 text-[12px] text-secondary">
              Cancel
            </button>
            <button
              type="button"
              disabled={busy}
              onClick={async () => {
                await deleteAccount();
                const state = useAuth.getState();
                if (state.status === 'signedOut') {
                  setDeleteStep(0);
                  navigate('/login', { replace: true });
                } else {
                  setDeleteStep(0);
                }
              }}
              className="flex items-center gap-2 rounded-lg bg-red px-3 py-1.5 text-[12px] font-bold text-white disabled:opacity-60"
            >
              {busy ? <Spinner size={14} /> : 'Delete My Account'}
            </button>
          </>
        }
      >
        This action is permanent and irreversible. Tapping 'Delete My Account' will permanently wipe
        your profile and data from Firebase.
      </Dialog>
    </div>
  );
}

function GlassHeaderPill() {
  return (
    <span className="flex h-9 w-9 items-center justify-center rounded-full border border-edge bg-surface text-cyan">
      <Icon name="settings" size={17} />
    </span>
  );
}

function Section({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <section className="rounded-2xl border border-edge bg-surface p-3">
      <p className="mb-2 px-1 text-[10px] font-black uppercase tracking-[0.16em] text-cyan">
        {title}
      </p>
      <div className="space-y-1.5">{children}</div>
    </section>
  );
}

function Row({
  title,
  subtitle,
  icon,
  color,
  onClick,
}: {
  title: string;
  subtitle?: string;
  icon: IconName;
  color: string;
  onClick?: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="flex w-full items-center gap-3 rounded-xl bg-surfaceLight/60 px-2.5 py-2.5 text-left"
    >
      <span className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-void/50 ${color}`}>
        <Icon name={icon} size={16} />
      </span>
      <span className="min-w-0 flex-1">
        <span className="block text-[12.5px] font-bold text-white">{title}</span>
        {subtitle && <span className="block truncate text-[10px] text-secondary">{subtitle}</span>}
      </span>
      <Icon name="chevron-right" size={13} className="text-muted" />
    </button>
  );
}

function SwitchRow({
  title,
  subtitle,
  checked,
  onChange,
}: {
  title: string;
  subtitle?: string;
  checked: boolean;
  onChange: (value: boolean) => void;
}) {
  return (
    <div className="flex items-center gap-3 rounded-xl bg-surfaceLight/60 px-2.5 py-2.5">
      <div className="min-w-0 flex-1">
        <p className="text-[12.5px] font-bold text-white">{title}</p>
        {subtitle && <p className="text-[10px] text-secondary">{subtitle}</p>}
      </div>
      <Toggle checked={checked} onChange={onChange} label={title} />
    </div>
  );
}
