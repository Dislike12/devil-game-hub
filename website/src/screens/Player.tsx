import { Suspense, useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Icon } from '../components/Icon';
import { NeonButton } from '../components/ui';
import { useGames } from '../store/games';
import { usePrefs } from '../store/prefs';
import { useAuth } from '../store/auth';
import { resolveGameUrl } from '../services/games';
import { exitGame, setPlayingGame } from '../services/presence';
import { TEST_MODE } from '../lib/testMode';
import { LoadingScreen } from '../components/ui';
import { NATIVE_COMPONENTS, NATIVE_MAP } from '../games/registry';

/** Port of GamePlayerScreen.kt + CustomWebView.kt (iframe based on the web). */
export default function Player() {
  const { gameId = '' } = useParams();
  const navigate = useNavigate();
  const games = useGames((s) => s.games);
  const status = useGames((s) => s.status);
  const load = useGames((s) => s.load);
  const uid = useAuth((s) => s.user?.uid);
  const prefs = usePrefs();
  const recordPlay = usePrefs((s) => s.recordGamePlay);

  const game = useMemo(
    () => games.find((g) => g.id.toLowerCase() === gameId.toLowerCase()),
    [games, gameId],
  );

  const url = game ? resolveGameUrl(game) : '';
  const [progress, setProgress] = useState(8);
  const [frameLoaded, setFrameLoaded] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [reloadKey, setReloadKey] = useState(0);
  const [landscape, setLandscape] = useState(false);
  const cssMute = usePrefs((s) => (game ? s.mutedGameIds.includes(game.id) : false));
  const frameRef = useRef<HTMLIFrameElement | null>(null);

  useEffect(() => {
    void load();
  }, [load]);

  useEffect(() => {
    if (game) recordPlay(game.id);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [game?.id]);

  useEffect(() => {
    if (!game || !uid || TEST_MODE) return;
    setPlayingGame(uid, game.title);
    return () => {
      if (!TEST_MODE) exitGame(uid);
    };
  }, [game, uid]);

  useEffect(() => {
    if (status !== 'ready' || !game || !url) return;
    if (game.orientation === 'landscape' && prefs.autoRotateEnabled) setLandscape(true);
    if (game.orientation === 'portrait' && prefs.autoRotateEnabled) setLandscape(false);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [status, game?.id, url]);

  useEffect(() => {
    if (!frameLoaded) return;
    setProgress(85);
    const timer = window.setTimeout(() => setProgress(100), 350);
    return () => window.clearTimeout(timer);
  }, [frameLoaded]);

  useEffect(() => {
    setFrameLoaded(false);
    setProgress(8);
    setError(null);
  }, [reloadKey]);

  async function toggleOrientation() {
    const next = !landscape;
    setLandscape(next);
    if (!prefs.autoRotateEnabled) return;
    try {
      if (next) {
        await document.documentElement.requestFullscreen?.();
        const orientation = screen.orientation as ScreenOrientation & {
          lock?: (o: string) => Promise<void>;
        };
        await orientation?.lock?.('landscape');
      } else {
        const orientation = screen.orientation as ScreenOrientation & {
          unlock?: () => void;
        };
        orientation?.unlock?.();
        if (document.fullscreenElement) await document.exitFullscreen();
      }
    } catch {
      toastUnsupported();
    }
  }

  // Native games are bundled React builds, so they run full screen with no iframe.
  const NativeGame = NATIVE_COMPONENTS[gameId];
  const nativeMeta = NATIVE_MAP[gameId];
  if (NativeGame && nativeMeta) {
    return (
      <Suspense fallback={<LoadingScreen message={`Loading ${nativeMeta.title}...`} />}>
        <NativeGame meta={nativeMeta} />
      </Suspense>
    );
  }

  if (status === 'loading' || status === 'idle') {
    return <Centered icon="gamepad" title="Loading game..." />;
  }

  if (!game) {
    return (
      <Centered
        icon="search-off"
        title="Game not found"
        text="This game is not in the catalog any more."
        action={
          <NeonButton onClick={() => navigate('/library')}>
            <Icon name="grid" size={15} /> Open Library
          </NeonButton>
        }
      />
    );
  }

  if (!url) {
    return (
      <Centered
        icon="wifi-off"
        title="Game has no launch URL"
        text="Add a gameUrl to this entry in the game catalog to launch it."
        action={<NeonButton onClick={() => navigate(-1)}>Go Back</NeonButton>}
      />
    );
  }

  return (
    <div className="flex h-[100dvh] w-full flex-col overflow-hidden bg-void">
      <header className="safe-top flex shrink-0 items-center gap-2 border-b border-edge bg-surface px-2.5 py-2">
        <button
          type="button"
          onClick={() => navigate(-1)}
          aria-label="Back"
          className="flex h-9 w-9 items-center justify-center rounded-full bg-void/60 text-white"
        >
          <Icon name="arrow-left" size={17} />
        </button>
        <div className="min-w-0 flex-1">
          <p className="truncate text-[12.5px] font-bold text-white">{game.title}</p>
          <p className="truncate text-[9.5px] text-secondary">
            {game.category} · v{game.version ?? 1}
          </p>
        </div>
        <IconButton label="Mute game" active={cssMute} onClick={() => prefs.toggleGameMute(game.id)}>
          <Icon name={cssMute ? 'mute' : 'volume'} size={16} />
        </IconButton>
        <IconButton label="Change orientation" active={landscape} onClick={() => void toggleOrientation()}>
          <Icon name="rotate" size={16} />
        </IconButton>
        <IconButton label="Reload game" onClick={() => setReloadKey((k) => k + 1)}>
          <Icon name="refresh" size={16} />
        </IconButton>
        <a
          href={url}
          target="_blank"
          rel="noopener noreferrer"
          aria-label="Open game in a new tab"
          className="flex h-9 w-9 items-center justify-center rounded-full bg-void/60 text-secondary"
        >
          <Icon name="external" size={16} />
        </a>
      </header>

      <div className={`relative min-h-0 flex-1 ${landscape ? 'bg-black' : ''}`}>
        {progress < 100 && (
          <div className="absolute inset-0 z-10 flex flex-col items-center justify-center gap-3 bg-void">
            <div className="relative flex h-16 w-16 items-center justify-center">
              <span className="absolute inset-0 animate-pulseGlow rounded-full bg-purple/25 blur-lg" />
              <Icon name="gamepad" size={30} className="relative text-cyan" />
            </div>
            <p className="text-[13px] font-bold text-white">Loading {game.title}...</p>
            <div className="h-1.5 w-48 overflow-hidden rounded-full bg-surfaceLight">
              <div
                className="h-full rounded-full bg-gradient-to-r from-cyan to-purple transition-all duration-300"
                style={{ width: `${progress}%` }}
              />
            </div>
          </div>
        )}

        {error ? (
          <Centered
            icon="wifi-off"
            title="Could not load this game"
            text={error}
            action={
              <div className="flex gap-2">
                <NeonButton variant="ghost" onClick={() => setReloadKey((k) => k + 1)}>
                  Retry
                </NeonButton>
                <NeonButton onClick={() => window.open(url, '_blank', 'noopener')}>
                  Open in new tab
                </NeonButton>
              </div>
            }
          />
        ) : (
          <iframe
            key={reloadKey}
            ref={frameRef}
            src={url}
            title={game.title}
            onLoad={() => setFrameLoaded(true)}
            className="h-full w-full border-0 bg-black"
            sandbox="allow-scripts allow-same-origin allow-forms allow-popups allow-popups-to-escape-sandbox allow-pointer-lock allow-orientation-lock allow-modals"
            allow="fullscreen; autoplay; microphone; camera; gamepad; accelerometer; gyroscope"
            referrerPolicy="no-referrer-when-downgrade"
          />
        )}
      </div>

      <div className="safe-bottom shrink-0 border-t border-edge bg-surface px-3 py-1.5 text-center text-[9.5px] text-muted">
        If the game does not appear, the host may block embedding.{' '}
        <button type="button" className="text-cyan underline" onClick={() => window.open(url, '_blank', 'noopener')}>
          Open it in a new tab
        </button>
      </div>
    </div>
  );
}

function IconButton({
  children,
  label,
  onClick,
  active,
}: {
  children: React.ReactNode;
  label: string;
  onClick: () => void;
  active?: boolean;
}) {
  return (
    <button
      type="button"
      aria-label={label}
      onClick={onClick}
      className={`flex h-9 w-9 items-center justify-center rounded-full bg-void/60 ${
        active ? 'text-cyan' : 'text-secondary'
      }`}
    >
      {children}
    </button>
  );
}

function Centered({
  icon,
  title,
  text,
  action,
}: {
  icon: 'gamepad' | 'search-off' | 'wifi-off';
  title: string;
  text?: string;
  action?: React.ReactNode;
}) {
  return (
    <div className="flex h-[100dvh] w-full flex-col items-center justify-center gap-3 bg-void px-7 text-center">
      <Icon name={icon} size={40} className="text-cyan" />
      <p className="text-[16px] font-black text-white">{title}</p>
      {text && <p className="max-w-sm text-[12px] leading-relaxed text-secondary">{text}</p>}
      {action}
    </div>
  );
}

function toastUnsupported() {
  // Orientation lock is not available in every browser or WebView.
  console.info('[player] orientation lock is not supported here');
}
