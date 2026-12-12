import type { Game } from '../types';
import { Sheet, NeonButton } from './ui';
import { Icon } from './Icon';
import { usePrefs } from '../store/prefs';
import { resolveGameUrl } from '../services/games';
import { GameThumb } from '../games/kit/GameArt';

/** Port of GameDetailBottomSheet.kt. */
export function GameDetailSheet({
  game,
  onClose,
  onPlay,
}: {
  game: Game | null;
  onClose: () => void;
  onPlay: (game: Game) => void;
}) {
  const favorite = usePrefs((s) => (game ? s.favoriteIds.includes(game.id) : false));
  const toggleFavorite = usePrefs((s) => s.toggleFavorite);

  return (
    <Sheet open={Boolean(game)} onClose={onClose} title={game?.title}>
      {game && (
        <div className="space-y-4">
          <div className="relative h-40 w-full overflow-hidden rounded-2xl border border-purple/40">
            <GameThumb game={game} />
            <span className="absolute left-2 top-2 rounded-md bg-purple/85 px-2 py-0.5 text-[10px] font-bold text-white">
              ★ Featured
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-3 text-[11px] font-semibold text-secondary">
            <span className="flex items-center gap-1 text-amber">
              <Icon name="star" size={12} filled strokeWidth={0} /> {game.rating?.toFixed(1)}
            </span>
            <span className="flex items-center gap-1">
              <Icon name="chart" size={12} /> {game.playsCount?.toLocaleString() ?? 0} plays
            </span>
            <span className="rounded-md border border-edge px-1.5 py-0.5 uppercase">{game.category}</span>
            <span className="rounded-md border border-edge px-1.5 py-0.5">v{game.version ?? 1}</span>
          </div>

          <div>
            <p className="mb-1.5 flex items-center gap-1.5 text-[11px] font-black uppercase tracking-wider text-cyan">
              <Icon name="info" size={13} /> About the game
            </p>
            <p className="text-[12.5px] leading-relaxed text-secondary">
              {game.description || 'No description available.'}
            </p>
          </div>

          {game.tags && game.tags.length > 0 && (
            <div className="flex flex-wrap gap-1.5">
              {game.tags.map((tag) => (
                <span
                  key={tag}
                  className="rounded-lg border border-edge bg-surfaceLight px-2 py-1 text-[10px] font-semibold text-purpleGlow"
                >
                  #{tag}
                </span>
              ))}
            </div>
          )}

          {!game.native && !resolveGameUrl(game) && (
            <p className="rounded-xl border border-amber/40 bg-amber/10 p-3 text-[11px] text-amber">
              This game has no launch URL in the catalog yet. Add a gameUrl on the host to enable it.
            </p>
          )}

          <div className="flex gap-2 pb-2">
            <NeonButton className="flex-1" onClick={() => onPlay(game)}>
              <Icon name="gamepad" size={16} /> LAUNCH GAME
            </NeonButton>
            <button
              type="button"
              onClick={() => toggleFavorite(game.id)}
              aria-label="Toggle favourite"
              className={`flex h-11 w-12 items-center justify-center rounded-2xl border ${
                favorite ? 'border-pink/60 bg-pink/15 text-pink' : 'border-edge bg-surfaceLight text-secondary'
              }`}
            >
              <Icon name="heart" size={18} filled={favorite} />
            </button>
          </div>
        </div>
      )}
    </Sheet>
  );
}
