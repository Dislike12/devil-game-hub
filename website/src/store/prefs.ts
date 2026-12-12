import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { Prefs } from '../types';

export const LANGUAGES = ['English', 'Español', 'Français', 'Deutsch', '日本語', 'Português', 'हिन्दी'];
export const ACCENT_THEMES = ['Dark (Neon)', 'Cyber Pink', 'Matrix Green'];
export const DOWNLOAD_LOCATIONS = [
  'Internal Storage / DevilGameHub',
  'SD Card / Games',
  'Custom Path',
];

const defaults: Prefs = {
  isDarkMode: true,
  soundEnabled: true,
  bgMusicEnabled: true,
  language: 'English',
  autoRotateEnabled: true,
  hapticFeedbackEnabled: true,
  fastLoadingEnabled: true,
  accentTheme: 'Dark (Neon)',
  fullScreenEnabled: true,
  pushNotificationsEnabled: true,
  gameUpdatesEnabled: true,
  eventsRewardsEnabled: true,
  autoUpdateGamesEnabled: false,
  gameBoostEnabled: true,
  downloadLocation: 'Internal Storage / DevilGameHub',
  favoriteIds: [],
  mutedGameIds: [],
  recentlyPlayedMap: {},
};

interface PrefsState extends Prefs {
  set: <K extends keyof Prefs>(key: K, value: Prefs[K]) => void;
  toggleFavorite: (gameId: string) => void;
  toggleGameMute: (gameId: string) => void;
  recordGamePlay: (gameId: string) => void;
  clearHistory: () => void;
  deleteSelectedHistory: (ids: string[]) => void;
  isGameAudioMuted: (gameId: string) => boolean;
}

/** Mirror of SettingsRepository.kt, stored in localStorage instead of DataStore. */
export const usePrefs = create<PrefsState>()(
  persist(
    (set, get) => ({
      ...defaults,

      set: (key, value) => set({ [key]: value } as Partial<PrefsState>),

      toggleFavorite: (gameId) =>
        set((state) => ({
          favoriteIds: state.favoriteIds.includes(gameId)
            ? state.favoriteIds.filter((id) => id !== gameId)
            : [...state.favoriteIds, gameId],
        })),

      toggleGameMute: (gameId) =>
        set((state) => ({
          mutedGameIds: state.mutedGameIds.includes(gameId)
            ? state.mutedGameIds.filter((id) => id !== gameId)
            : [...state.mutedGameIds, gameId],
        })),

      recordGamePlay: (gameId) =>
        set((state) => ({
          recentlyPlayedMap: { ...state.recentlyPlayedMap, [gameId]: Date.now() },
        })),

      clearHistory: () => set({ recentlyPlayedMap: {} }),

      deleteSelectedHistory: (ids) =>
        set((state) => {
          const next = { ...state.recentlyPlayedMap };
          ids.forEach((id) => delete next[id]);
          return { recentlyPlayedMap: next };
        }),

      isGameAudioMuted: (gameId) => {
        const state = get();
        if (!state.bgMusicEnabled) return true;
        return state.mutedGameIds.includes(gameId);
      },
    }),
    {
      name: 'dgh_prefs_v1',
      version: 1,
      partialize: (state) => {
        const { set: _set, ...rest } = state as PrefsState & Record<string, unknown>;
        void _set;
        return rest as unknown as PrefsState;
      },
    },
  ),
);
