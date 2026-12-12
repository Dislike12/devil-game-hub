import type { ComponentType, LazyExoticComponent } from 'react';
import type { IconName } from '../components/Icon';
import type { GameArtKind } from './kit/GameArt';
import type { Game, Orientation } from '../types';

/**
 * Central catalog of the bundled games.
 *
 * The catalog is empty on purpose. Old games were removed so each new game can
 * be added on its own.
 *
 * To add a game:
 * 1. Make a folder for it: src/games/<category>/<Name>.tsx
 *    (use the shared kit in src/games/kit for the frame, start panel, sound
 *    and high scores).
 * 2. Add one entry to NATIVE_GAMES below.
 * 3. Add one lazy import to NATIVE_COMPONENTS with the same id.
 * Nothing else needs a change: the library, search, filters, Home, Favorites
 * and the player screen all read from this file.
 */

export interface NativeGameMeta {
  id: string;
  title: string;
  category: string;
  categories: string[];
  description: string;
  icon: IconName;
  accent: string;
  art: GameArtKind;
  orientation: Orientation;
  instructions: string[];
  controls: [string, string][];
  tags: string[];
  rating: number;
  playsCount: number;
  featured?: boolean;
  /** Games that live on their own route instead of the player wrapper. */
  route?: string;
}

export type NativeGameProps = { meta: NativeGameMeta };

export const NATIVE_GAMES: NativeGameMeta[] = [];

export const NATIVE_MAP: Record<string, NativeGameMeta> = Object.fromEntries(
  NATIVE_GAMES.map((meta) => [meta.id, meta]),
);

export const NATIVE_COMPONENTS: Record<string, LazyExoticComponent<ComponentType<NativeGameProps>>> = {};

/** Catalog entries for the bundled games, merged into the game library. */
export function nativeCatalogGames(): Game[] {
  return NATIVE_GAMES.map((meta) => ({
    id: meta.id,
    title: meta.title,
    description: meta.description,
    category: meta.category,
    categories: meta.categories,
    thumbnailUrl: '',
    gameUrl: meta.route ?? `/play/${meta.id}`,
    type: 'native',
    isFeatured: Boolean(meta.featured),
    isPopular: true,
    rating: meta.rating,
    playsCount: meta.playsCount,
    orientation: meta.orientation,
    version: 2,
    tags: meta.tags,
    accent: meta.accent,
    art: meta.art,
    icon: meta.icon,
    native: true,
    enabled: true,
  }));
}

export const playRoute = (game: Game): string => {
  const meta = NATIVE_MAP[game.id];
  if (meta?.route) return meta.route;
  return `/play/${encodeURIComponent(game.id)}`;
};
