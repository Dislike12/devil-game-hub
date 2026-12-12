import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { GameCard } from '../components/GameCard';
import { GameDetailSheet } from '../components/GameDetailSheet';
import { SectionTitle, LoadingScreen, ErrorMessage, EmptyState } from '../components/ui';
import { Icon } from '../components/Icon';
import { useGames } from '../store/games';
import { usePrefs } from '../store/prefs';
import { useAuth } from '../store/auth';
import { playRoute } from '../games/registry';
import { GameThumb } from '../games/kit/GameArt';
import type { Game } from '../types';

export default function Home() {
  const navigate = useNavigate();
  const games = useGames((s) => s.games);
  const status = useGames((s) => s.status);
  const error = useGames((s) => s.error);
  const refresh = useGames((s) => s.refresh);
  const prefs = usePrefs();
  const profile = useAuth((s) => s.profile);
  const [detail, setDetail] = useState<Game | null>(null);

  useEffect(() => {
    void useGames.getState().load();
  }, []);

  const featured = useMemo(() => games.filter((g) => g.isFeatured).slice(0, 5), [games]);
  const popular = useMemo(
    () => games.filter((g) => g.isPopular).slice(0, 8),
    [games],
  );

  const recentlyPlayed = useMemo(
    () =>
      Object.entries(prefs.recentlyPlayedMap)
        .sort((a, b) => b[1] - a[1])
        .map(([id]) => games.find((g) => g.id === id))
        .filter((g): g is Game => Boolean(g))
        .slice(0, 8),
    [prefs.recentlyPlayedMap, games],
  );

  const openGame = (game: Game) => {
    navigate(playRoute(game));
  };

  const play = (game: Game) => {
    prefs.recordGamePlay(game.id);
    openGame(game);
  };

  if (status === 'loading' || status === 'idle') return <LoadingScreen message="Loading Games..." />;
  if (status === 'error') return <ErrorMessage message={error ?? 'Unable to load games.'} onRetry={() => void refresh()} />;

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader userName={profile?.displayName} onProfileClick={() => navigate('/profile')} />

        {featured.length > 0 && (
          <div className="scroll-x mt-3 flex snap-x snap-mandatory gap-3 px-4 pb-1">
            {featured.map((game) => (
              <button
                key={game.id}
                type="button"
                onClick={() => setDetail(game)}
                className="relative h-[168px] w-[268px] shrink-0 snap-center overflow-hidden rounded-2xl border border-purple/40 text-left"
              >
                <GameThumb game={game} />
                <div className="absolute inset-0 bg-gradient-to-t from-void via-void/40 to-transparent" />
                <span className="absolute left-2.5 top-2.5 rounded-md bg-purple/85 px-2 py-0.5 text-[9.5px] font-bold text-white">
                  ★ Featured · {game.category}
                </span>
                <div className="absolute inset-x-3 bottom-2.5">
                  <p className="truncate text-[15px] font-black text-white">{game.title}</p>
                  <div className="mt-1.5 flex items-center justify-between">
                    <span className="flex items-center gap-1 text-[10px] font-bold text-amber">
                      <Icon name="star" size={10} filled strokeWidth={0} /> {game.rating?.toFixed(1)}
                    </span>
                    <span
                      role="button"
                      tabIndex={0}
                      onClick={(e) => {
                        e.stopPropagation();
                        play(game);
                      }}
                      onKeyDown={(e) => {
                        if (e.key === 'Enter') {
                          e.stopPropagation();
                          play(game);
                        }
                      }}
                      className="flex items-center gap-1 rounded-lg border border-cyan/60 bg-void/70 px-2.5 py-1 text-[10px] font-black tracking-wide text-cyan"
                    >
                      <Icon name="gamepad" size={11} /> PLAY NOW
                    </span>
                  </div>
                </div>
              </button>
            ))}
          </div>
        )}

        <div className="mt-3">
          <SectionTitle title="Recently Played" onSeeAll={() => navigate('/favorites')} />
          {recentlyPlayed.length > 0 ? (
            <div className="scroll-x flex gap-3 px-4 pb-1">
              {recentlyPlayed.map((game) => (
                <GameCard
                  key={game.id}
                  game={game}
                  width={168}
                  onOpen={() => setDetail(game)}
                  onPlay={() => play(game)}
                />
              ))}
            </div>
          ) : (
            <div className="mx-4 rounded-2xl border border-edge bg-surface p-4 text-center text-[12px] text-secondary">
              No games played recently. Tap any game to start playing!
            </div>
          )}
        </div>

        <div className="mt-4">
          <SectionTitle title="Popular Games" onSeeAll={() => navigate('/library')} />
          {popular.length === 0 ? (
            <EmptyState
              icon="gamepad"
              title="No games yet"
              description="New games are on the way. They will appear here as soon as they are added."
            />
          ) : (
            <div className="grid grid-cols-2 gap-3 px-4 pb-4">
              {popular.map((game) => (
                <GameCard
                  key={game.id}
                  game={game}
                  onOpen={() => setDetail(game)}
                  onPlay={() => play(game)}
                />
              ))}
            </div>
          )}
        </div>

        <GameDetailSheet game={detail} onClose={() => setDetail(null)} onPlay={play} />
      </div>
    </div>
  );
}
