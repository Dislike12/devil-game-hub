import type { Game } from '../types';
import { Icon } from './Icon';
import { usePrefs } from '../store/prefs';
import { GameThumb } from '../games/kit/GameArt';

function Stars({ rating = 0 }: { rating?: number }) {
  return (
    <span className="flex items-center gap-0.5 text-[10px] font-bold text-amber">
      <Icon name="star" size={10} filled strokeWidth={0} />
      {rating.toFixed(1)}
    </span>
  );
}

function Thumb({ game, className }: { game: Game; className: string }) {
  return <GameThumb game={game} className={className} />;
}

/** Port of GameCard.kt — used by Home and Favorites. */
export function GameCard({
  game,
  onPlay,
  onOpen,
  width,
}: {
  game: Game;
  onPlay: () => void;
  onOpen: () => void;
  width?: number;
}) {
  const favorite = usePrefs((s) => s.favoriteIds.includes(game.id));
  const toggleFavorite = usePrefs((s) => s.toggleFavorite);

  return (
    <div
      className="group relative shrink-0 overflow-hidden rounded-2xl border border-edge bg-surface"
      style={width ? { width } : undefined}
    >
      <button type="button" onClick={onOpen} className="block w-full text-left">
        <div className="relative aspect-[4/3] w-full overflow-hidden">
          <Thumb game={game} className="transition-transform duration-300 group-hover:scale-105" />
          <div className="absolute inset-0 bg-gradient-to-t from-surface via-transparent to-transparent" />
          <span className="absolute left-2 top-2 rounded-md bg-void/70 px-1.5 py-0.5 text-[9px] font-bold uppercase tracking-wide text-cyan">
            {game.category}
          </span>
          <div className="absolute bottom-1.5 left-2 right-2 flex items-center justify-between">
            <Stars rating={game.rating} />
            <span className="text-[9px] font-semibold text-white/70">
              {game.playsCount && game.playsCount > 0
                ? `${Math.round(game.playsCount / 1000)}k plays`
                : ''}
            </span>
          </div>
        </div>
        <div className="px-2 pb-1 pt-2">
          <p className="truncate text-[12.5px] font-bold text-white">{game.title}</p>
        </div>
      </button>

      <div className="flex items-center justify-between gap-1 px-2 pb-2">
        <button
          type="button"
          onClick={onPlay}
          className="flex flex-1 items-center justify-center gap-1 rounded-lg border border-purple/50 bg-purple/15 py-1 text-[10px] font-black tracking-wide text-purpleGlow"
        >
          PLAY NOW
        </button>
        <button
          type="button"
          aria-label={favorite ? 'Remove from favorites' : 'Add to favorites'}
          onClick={() => toggleFavorite(game.id)}
          className={`flex h-6 w-6 shrink-0 items-center justify-center rounded-full border ${
            favorite ? 'border-pink/60 bg-pink/20 text-pink' : 'border-edge text-muted'
          }`}
        >
          <Icon name="heart" size={12} filled={favorite} />
        </button>
      </div>
    </div>
  );
}

/** Compact 3-column card used by the Library grid (GridGameCard in the Android app). */
export function GridGameCard({
  game,
  onPlay,
  onOpen,
}: {
  game: Game;
  onPlay: () => void;
  onOpen: () => void;
}) {
  const favorite = usePrefs((s) => s.favoriteIds.includes(game.id));
  const toggleFavorite = usePrefs((s) => s.toggleFavorite);

  return (
    <div className="relative overflow-hidden rounded-xl border border-edge bg-surface">
      <button type="button" onClick={onOpen} className="block w-full">
        <div className="relative aspect-square w-full overflow-hidden">
          <Thumb game={game} className="" />
          <div className="absolute inset-0 bg-gradient-to-t from-void/90 via-transparent to-transparent" />
          <span className="absolute bottom-1 left-1 right-1 truncate text-[10px] font-bold text-white">
            {game.title}
          </span>
          <span className="absolute left-1 top-1 truncate rounded bg-void/70 px-1 py-0.5 text-[8px] font-bold uppercase tracking-wide text-cyan">
            {game.category}
          </span>
        </div>
      </button>
      <button
        type="button"
        aria-label="Favourite"
        onClick={() => toggleFavorite(game.id)}
        className={`absolute right-1 top-1 flex h-5 w-5 items-center justify-center rounded-full bg-void/60 ${
          favorite ? 'text-pink' : 'text-white/70'
        }`}
      >
        <Icon name="heart" size={11} filled={favorite} />
      </button>
      <button
        type="button"
        onClick={onPlay}
        className="w-full bg-purple/20 py-1 text-[9px] font-black tracking-wide text-purpleGlow"
      >
        PLAY
      </button>
    </div>
  );
}
