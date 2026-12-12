import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { AppNotification, NotificationCategory } from '../types';
import { showBrowserNotification } from '../lib/browserNotify';
import { usePrefs } from './prefs';

interface NotificationState {
  items: AppNotification[];
  add: (notification: AppNotification) => void;
  markAsRead: (id: string) => void;
  markAllAsRead: () => void;
  remove: (id: string) => { item: AppNotification; index: number } | null;
  restore: (item: AppNotification, index: number) => void;
  clearAll: () => void;
  unreadCount: () => number;
  filtered: (category: NotificationCategory) => AppNotification[];
}

/** Port of NotificationRepository.kt, persisted so unread status survives a reload. */
export const useNotifications = create<NotificationState>()(
  persist(
    (set, get) => ({
      items: [],

      add: (notification) =>
        set((state) => {
          if (state.items.some((n) => n.id === notification.id)) return state;
          if (usePrefs.getState().pushNotificationsEnabled) {
            showBrowserNotification(notification.title, notification.message);
          }
          return { items: [notification, ...state.items] };
        }),

      markAsRead: (id) =>
        set((state) => ({
          items: state.items.map((n) => (n.id === id ? { ...n, isRead: true } : n)),
        })),

      markAllAsRead: () =>
        set((state) => ({ items: state.items.map((n) => ({ ...n, isRead: true })) })),

      remove: (id) => {
        const items = get().items;
        const index = items.findIndex((n) => n.id === id);
        if (index === -1) return null;
        const item = items[index];
        set({ items: items.filter((n) => n.id !== id) });
        return { item, index };
      },

      restore: (item, index) =>
        set((state) => {
          const next = [...state.items];
          next.splice(Math.max(0, Math.min(index, next.length)), 0, item);
          return { items: next };
        }),

      clearAll: () => set({ items: [] }),

      unreadCount: () => get().items.filter((n) => !n.isRead).length,

      filtered: (category) => {
        const items = get().items;
        return category === 'ALL' ? items : items.filter((n) => n.category === category);
      },
    }),
    { name: 'dgh_notifications_v1', version: 1 },
  ),
);
