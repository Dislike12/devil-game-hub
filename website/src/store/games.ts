import { create } from 'zustand';
import type { Game } from '../types';
import { loadGameCatalog } from '../services/games';

interface GamesState {
  status: 'idle' | 'loading' | 'ready' | 'error';
  games: Game[];
  error: string | null;
  offlineFallback: boolean;
  load: (force?: boolean) => Promise<void>;
  refresh: () => Promise<void>;
  byId: (id: string) => Game | undefined;
}

let inFlight: Promise<void> | null = null;

export const useGames = create<GamesState>((set, get) => ({
  status: 'idle',
  games: [],
  error: null,
  offlineFallback: false,

  load: async (force = false) => {
    if (!force && (get().status === 'ready' || get().status === 'loading')) {
      if (inFlight) return inFlight;
      return;
    }
    set({ status: 'loading', error: null });
    inFlight = loadGameCatalog().then((result) => {
      // An empty catalog is a valid state: the games are added one by one.
      set({
        status: 'ready',
        games: result.games,
        error: result.games.length === 0 ? null : result.error ?? null,
        offlineFallback: result.offlineFallback,
      });
      inFlight = null;
    });
    return inFlight;
  },

  refresh: () => get().load(true),

  byId: (id) => get().games.find((g) => g.id.toLowerCase() === id.toLowerCase()),
}));
