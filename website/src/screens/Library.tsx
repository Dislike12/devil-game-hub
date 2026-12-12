import { useEffect, useMemo, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { GridGameCard } from '../components/GameCard';
import { GameDetailSheet } from '../components/GameDetailSheet';
import { LoadingScreen, EmptyState, SectionTitle } from '../components/ui';
import { Icon, type IconName } from '../components/Icon';
import { GameThumb } from '../games/kit/GameArt';
import { useGames } from '../store/games';
import { usePrefs } from '../store/prefs';
import { playRoute } from '../games/registry';
import type { Category, Game } from '../types';

const CATEGORIES: Category[] = [
  { id: 'all', name: 'All Games', iconName: 'grid', colorHex: '#A855F7' },
  { id: 'Action', name: 'Action', iconName: 'flame', colorHex: '#FF0055' },
  { id: 'Arcade', name: 'Arcade', iconName: 'gamepad', colorHex: '#00F0FF' },
  { id: 'Puzzle', name: 'Puzzle', iconName: 'grid', colorHex: '#C084FC' },
  { id: 'Racing', name: 'Racing', iconName: 'rotate', colorHex: '#00F0FF' },
  { id: 'Retro', name: 'Retro', iconName: 'gamepad', colorHex: '#00FF66' },
  { id: 'Sports', name: 'Sports', iconName: 'trophy', colorHex: '#22C55E' },
  { id: 'Strategy', name: 'Strategy', iconName: 'shield', colorHex: '#EC4899' },
  { id: 'Board', name: 'Board', iconName: 'dice', colorHex: '#FFD700' },
  { id: 'Multiplayer', name: 'Multiplayer', iconName: 'users', colorHex: '#38BDF8' },
  { id: 'Casual', name: 'Casual', iconName: 'heart', colorHex: '#FFB800' },
];

const CATEGORY_ICON: Record<string, IconName> = {
  Action: 'flame',
  Arcade: 'gamepad',
  Puzzle: 'grid',
  Racing: 'rotate',
  Retro: 'gamepad',
  Sports: 'trophy',
  Strategy: 'shield',
  Board: 'dice',
  Multiplayer: 'users',
  Casual: 'heart',
};

type Sort = 'POPULAR' | 'RATING' | 'TITLE_AZ';

const SHORTCUTS: { label: string; icon: IconName; tint: string }[] = [
  { label: 'Trending', icon: 'flame', tint: 'text-cyan' },
  { label: 'Popular', icon: 'star', tint: 'text-purple' },
  { label: 'Multiplayer', icon: 'users', tint: 'text-pink' },
  { label: 'Offline', icon: 'wifi-off', tint: 'text-green' },
  { label: 'Events', icon: 'trophy', tint: 'text-amber' },
  { label: 'All Games', icon: 'grid', tint: 'text-white' },
];

const categoriesOf = (game: Game) => (game.categories?.length ? game.categories : [game.category]);

export default function Library() {
  const navigate = useNavigate();
  const [params, setParams] = useSearchParams();
  const games = useGames((s) => s.games);
  const status = useGames((s) => s.status);
  const refresh = useGames((s) => s.refresh);
  const recordPlay = usePrefs((s) => s.recordGamePlay);
  const recentMap = usePrefs((s) => s.recentlyPlayedMap);

  const [query, setQuery] = useState('');
  const [category, setCategory] = useState(params.get('categoryId') || 'all');
  const [sort, setSort] = useState<Sort>('POPULAR');
  const [shortcut, setShortcut] = useState('Trending');
  const [sortOpen, setSortOpen] = useState(false);
  const [detail, setDetail] = useState<Game | null>(null);

  useEffect(() => {
    void useGames.getState().load();
  }, []);

  useEffect(() => {
    const incoming = params.get('categoryId');
    if (incoming) setCategory(incoming);
  }, [params]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    let list = games.filter((g) => {
      const matchesCategory =
        category === 'all' ||
        categoriesOf(g).some((c) => c.toLowerCase() === category.toLowerCase());
      const matchesQuery =
        !q ||
        g.title.toLowerCase().includes(q) ||
        g.category.toLowerCase().includes(q) ||
        g.description.toLowerCase().includes(q) ||
        (g.tags || []).some((t) => t.toLowerCase().includes(q));
      return matchesCategory && matchesQuery;
    });

    if (shortcut === 'Multiplayer') {
      list = list.filter((g) => (g.tags || []).some((t) => /multiplayer|friends|2 player/i.test(t)));
    } else if (shortcut === 'Offline') {
      list = list.filter((g) => (g.tags || []).some((t) => /offline/i.test(t)));
    }

    const sorted = [...list];
    if (sort === 'RATING') sorted.sort((a, b) => (b.rating ?? 0) - (a.rating ?? 0));
    else if (sort === 'TITLE_AZ') sorted.sort((a, b) => a.title.localeCompare(b.title));
    else sorted.sort((a, b) => (b.playsCount ?? 0) - (a.playsCount ?? 0));
    return sorted;
  }, [games, category, query, sort, shortcut]);

  const featured = useMemo(
    () => games.filter((g) => g.isFeatured)[0] ?? games[0],
    [games],
  );

  const recent = useMemo(
    () =>
      Object.entries(recentMap)
        .sort((a, b) => b[1] - a[1])
        .map(([id]) => games.find((g) => g.id === id))
        .filter((g): g is Game => Boolean(g))
        .slice(0, 8),
    [recentMap, games],
  );

  const play = (game: Game) => {
    recordPlay(game.id);
    navigate(playRoute(game));
  };

  if (status === 'loading' || status === 'idle') return <LoadingScreen message="Loading Games..." />;

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader onProfileClick={() => navigate('/profile')} />

        <div className="mx-4 mt-3 overflow-hidden rounded-[22px] border border-purple/40 bg-gradient-to-br from-[#1E1035] to-[#0F0B1C] p-4">
          <div className="flex items-center justify-between">
            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <span className="flex h-9 w-9 items-center justify-center rounded-full bg-purple/25 text-purple">
                  <Icon name="gamepad" size={20} />
                </span>
                <p className="text-[22px] font-black text-white">Games</p>
              </div>
              <p className="mt-1 text-[11px] text-secondary">
                Explore, Play and Collect Your Favorite Games!
              </p>
            </div>
            <div className="relative h-12 w-12">
              <span className="absolute inset-0 rounded-full bg-cyan/20 blur-md" />
              <span className="absolute inset-1 rounded-full border-2 border-pink/70" />
              <span className="absolute inset-3 rounded-full border-2 border-cyan/70" />
            </div>
          </div>
        </div>

        <div className="mx-4 mt-3 flex items-center gap-2 rounded-2xl border border-edge bg-surface px-3 py-1.5">
          <Icon name="search" size={18} className="text-secondary" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search games, categories or tags..."
            className="min-w-0 flex-1 bg-transparent py-1.5 text-[13px] text-white outline-none"
          />
          <button
            type="button"
            onClick={() => setSortOpen((v) => !v)}
            className="flex h-8 w-8 items-center justify-center rounded-xl border border-edge bg-surfaceLight text-cyan"
            aria-label="Sort games"
          >
            <Icon name="tune" size={16} />
          </button>
        </div>

        {sortOpen && (
          <div className="mx-4 mt-2 flex gap-2">
            {(
              [
                ['POPULAR', 'Popularity'],
                ['RATING', 'Rating'],
                ['TITLE_AZ', 'Title A-Z'],
              ] as [Sort, string][]
            ).map(([value, label]) => (
              <button
                key={value}
                type="button"
                onClick={() => {
                  setSort(value);
                  setSortOpen(false);
                }}
                className={`flex-1 rounded-xl border px-2 py-1.5 text-[11px] font-bold ${
                  sort === value ? 'border-cyan bg-cyan/15 text-cyan' : 'border-edge bg-surface text-secondary'
                }`}
              >
                {label}
              </button>
            ))}
          </div>
        )}

        <div className="scroll-x mt-3 flex gap-2 px-4 pb-1">
          {SHORTCUTS.map((item) => {
            const active = shortcut === item.label;
            return (
              <button
                key={item.label}
                type="button"
                onClick={() => {
                  setShortcut(item.label);
                  if (item.label === 'All Games') {
                    setCategory('all');
                    setParams({});
                  }
                  if (item.label === 'Popular') setSort('POPULAR');
                }}
                className={`flex shrink-0 flex-col items-center gap-1 rounded-2xl border px-3.5 py-2 ${
                  active ? 'border-cyan bg-cyan/10' : 'border-edge bg-surface'
                }`}
              >
                <Icon name={item.icon} size={18} className={active ? 'text-cyan' : item.tint} />
                <span className={`text-[10.5px] font-semibold ${active ? 'text-cyan' : 'text-white'}`}>
                  {item.label}
                </span>
              </button>
            );
          })}
        </div>

        {featured && (
          <button
            type="button"
            onClick={() => setDetail(featured)}
            className="relative mx-4 mt-3 block h-[160px] w-[calc(100%-2rem)] overflow-hidden rounded-[22px] border border-purple/50 text-left"
          >
            <GameThumb game={featured} />
            <div className="absolute inset-0 bg-gradient-to-t from-void via-void/40 to-transparent" />
            <span className="absolute left-3 top-3 rounded-lg bg-purple/85 px-2 py-0.5 text-[10px] font-bold text-white">
              ★ Featured · {featured.category}
            </span>
            <div className="absolute inset-x-3 bottom-3 flex items-end justify-between gap-2">
              <div className="min-w-0">
                <p className="truncate text-[16px] font-black text-white">{featured.title}</p>
                <p className="truncate text-[10px] text-secondary">{featured.description}</p>
              </div>
              <span
                role="button"
                tabIndex={0}
                onClick={(e) => {
                  e.stopPropagation();
                  play(featured);
                }}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.stopPropagation();
                    play(featured);
                  }
                }}
                className="shrink-0 rounded-xl border border-cyan/60 bg-void/70 px-3 py-1.5 text-[10px] font-black tracking-wide text-cyan"
              >
                PLAY NOW
              </span>
            </div>
          </button>
        )}

        <div className="mt-4">
          <SectionTitle title="Game Categories" onSeeAll={() => setCategory('all')} />
          <div className="scroll-x flex gap-2.5 px-4 pb-1">
            {CATEGORIES.filter((c) => c.id !== 'all').map((cat) => {
              const active = category.toLowerCase() === cat.id.toLowerCase();
              return (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => setCategory(active ? 'all' : cat.id)}
                  className={`flex w-[74px] shrink-0 flex-col items-center gap-1.5 rounded-2xl border px-2 py-2.5 ${
                    active ? 'border-cyan bg-cyan/10' : 'border-edge bg-surface'
                  }`}
                >
                  <span
                    className="flex h-9 w-9 items-center justify-center rounded-full"
                    style={{ backgroundColor: `${cat.colorHex}22`, color: cat.colorHex }}
                  >
                    <Icon name={CATEGORY_ICON[cat.name] ?? 'gamepad'} size={18} />
                  </span>
                  <span className="text-[10px] font-semibold text-white">{cat.name}</span>
                </button>
              );
            })}
          </div>
        </div>

        {recent.length > 0 && (
          <div className="mt-3">
            <SectionTitle title="Recently Played" onSeeAll={() => navigate('/favorites')} />
            <div className="scroll-x flex gap-2.5 px-4 pb-1">
              {recent.map((game) => (
                <button
                  key={game.id}
                  type="button"
                  onClick={() => play(game)}
                  className="w-[118px] shrink-0 overflow-hidden rounded-xl border border-edge bg-surface text-left"
                >
                  <div className="relative aspect-[4/3] w-full">
                    <GameThumb game={game} />
                  </div>
                  <p className="truncate px-1.5 py-1 text-[10px] font-bold text-white">{game.title}</p>
                </button>
              ))}
            </div>
          </div>
        )}

        <div className="mt-4 flex items-center justify-between px-4">
          <div className="flex items-center gap-1.5">
            <Icon name="gamepad" size={17} className="text-cyan" />
            <p className="text-[15px] font-black text-white">
              {category === 'all' ? 'All Games' : `${category} Games`} ({filtered.length})
            </p>
          </div>
          <button
            type="button"
            onClick={() => setSortOpen((v) => !v)}
            className="flex items-center gap-1 rounded-lg border border-edge bg-surface px-2.5 py-1.5 text-[11px] font-bold text-secondary"
          >
            Sort:{' '}
            {sort === 'POPULAR' ? 'Popular' : sort === 'RATING' ? 'Rating' : 'Title'}
            <Icon name="chevron-right" size={12} />
          </button>
        </div>

        {filtered.length === 0 ? (
          <EmptyState
            title={games.length === 0 ? 'No Games Yet' : 'No Games Found'}
            description={
              games.length === 0
                ? 'The games were removed. New games will show here as they are added.'
                : 'Try adjusting your search terms or category filter.'
            }
          />
        ) : (
          <div className="mt-2 grid grid-cols-3 gap-2.5 px-4 pb-4">
            {filtered.map((game) => (
              <GridGameCard
                key={game.id}
                game={game}
                onOpen={() => setDetail(game)}
                onPlay={() => play(game)}
              />
            ))}
          </div>
        )}

        {status === 'error' && (
          <div className="mx-4 mb-4 rounded-xl border border-red/40 bg-red/10 p-3 text-[11px] text-red">
            Could not refresh the catalog.{' '}
            <button type="button" className="underline" onClick={() => void refresh()}>
              Retry
            </button>
          </div>
        )}

        <GameDetailSheet game={detail} onClose={() => setDetail(null)} onPlay={play} />
      </div>
    </div>
  );
}
