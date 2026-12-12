import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { GameCard } from '../components/GameCard';
import { GameDetailSheet } from '../components/GameDetailSheet';
import { EmptyState } from '../components/ui';
import { Icon } from '../components/Icon';
import { useGames } from '../store/games';
import { usePrefs } from '../store/prefs';
import { playRoute } from '../games/registry';
import type { Game } from '../types';

/** Port of FavoritesScreen.kt — favorites plus recently played, from local preferences. */
export default function Favorites() {
  const navigate = useNavigate();
  const games = useGames((s) => s.games);
  const prefs = usePrefs();
  const [detail, setDetail] = useState<Game | null>(null);
  const [tab, setTab] = useState<'favorites' | 'recent'>('favorites');

  useEffect(() => {
    void useGames.getState().load();
  }, []);

  const favorites = useMemo(
    () => games.filter((g) => prefs.favoriteIds.includes(g.id)),
    [games, prefs.favoriteIds],
  );

  const recent = useMemo(
    () =>
      Object.entries(prefs.recentlyPlayedMap)
        .sort((a, b) => b[1] - a[1])
        .map(([id]) => games.find((g) => g.id === id))
        .filter((g): g is Game => Boolean(g)),
    [games, prefs.recentlyPlayedMap],
  );

  const list = tab === 'favorites' ? favorites : recent;

  const play = (game: Game) => {
    prefs.recordGamePlay(game.id);
    navigate(playRoute(game));
  };

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader onProfileClick={() => navigate('/profile')} />

        <div className="mx-4 mt-3 overflow-hidden rounded-[22px] border border-pink/40 bg-gradient-to-br from-[#2A0A1E] to-[#120B1C] p-4">
          <div className="flex items-center gap-2">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-pink/20 text-pink">
              <Icon name="heart" size={19} filled />
            </span>
            <div>
              <p className="text-[20px] font-black text-white">Favorites</p>
              <p className="text-[11px] text-secondary">Your saved and recently played games</p>
            </div>
          </div>
        </div>

        <div className="mx-4 mt-3 flex gap-2">
          {(
            [
              ['favorites', `Favorites (${favorites.length})`],
              ['recent', `Recently Played (${recent.length})`],
            ] as const
          ).map(([value, label]) => (
            <button
              key={value}
              type="button"
              onClick={() => setTab(value)}
              className={`flex-1 rounded-xl border px-2 py-2 text-[11.5px] font-bold ${
                tab === value ? 'border-cyan bg-cyan/15 text-cyan' : 'border-edge bg-surface text-secondary'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        {list.length === 0 ? (
          <EmptyState
            icon="heart"
            title={tab === 'favorites' ? 'No Favorites Yet' : 'Nothing Played Yet'}
            description={
              tab === 'favorites'
                ? 'Tap the heart on any game to save it here for quick access.'
                : 'Games you open will show up here.'
            }
          />
        ) : (
          <div className="mt-3 grid grid-cols-2 gap-3 px-4 pb-4">
            {list.map((game) => (
              <GameCard
                key={game.id}
                game={game}
                onOpen={() => setDetail(game)}
                onPlay={() => play(game)}
              />
            ))}
          </div>
        )}

        {(prefs.favoriteIds.length > 0 || recent.length > 0) && (
          <div className="px-4 pb-6">
            {tab === 'recent' && (
              <button
                type="button"
                onClick={() => prefs.clearHistory()}
                className="w-full rounded-xl border border-red/50 bg-red/10 py-2.5 text-[12px] font-bold text-red"
              >
                Clear Play History
              </button>
            )}
          </div>
        )}

        <GameDetailSheet game={detail} onClose={() => setDetail(null)} onPlay={play} />
      </div>
    </div>
  );
}
