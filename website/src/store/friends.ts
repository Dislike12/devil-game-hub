import { create } from 'zustand';
import type { Friend, FriendRequest } from '../types';
import { useNotifications } from './notifications';

interface FriendsState {
  online: Friend[];
  offline: Friend[];
  requests: FriendRequest[];
  loading: boolean;
  error: string | null;
  setOnline: (friends: Friend[]) => void;
  setOffline: (friends: Friend[]) => void;
  setRequests: (requests: FriendRequest[]) => void;
  setError: (message: string | null) => void;
  setLoading: (loading: boolean) => void;
  reset: () => void;
  all: () => Friend[];
  find: (uidOrAuthUid: string) => Friend | undefined;
}

/** Port of FriendsRepository state flows. */
export const useFriends = create<FriendsState>((set, get) => ({
  online: [],
  offline: [],
  requests: [],
  loading: true,
  error: null,

  setOnline: (friends) => set({ online: friends }),
  setOffline: (friends) => set({ offline: friends }),

  setRequests: (requests) => {
    set({ requests });
    const notify = useNotifications.getState();
    requests.forEach((req) => {
      notify.add({
        id: `friend_request_${req.requestId}`,
        title: 'New Friend Request',
        message: `${req.senderName} wants to be your friend`,
        subtitle: req.timestamp,
        timestamp: req.timestamp,
        type: 'FRIEND_REQUEST',
        category: 'FRIENDS',
        isRead: false,
        actionText: 'View Request',
        senderUid: req.senderUid,
      });
    });
  },

  setError: (error) => set({ error }),
  setLoading: (loading) => set({ loading }),
  reset: () => set({ online: [], offline: [], requests: [], loading: true, error: null }),

  all: () => [...get().online, ...get().offline],

  find: (uidOrAuthUid) => {
    const key = uidOrAuthUid.toLowerCase();
    return [...get().online, ...get().offline].find(
      (f) => f.uid.toLowerCase() === key || f.authUid.toLowerCase() === key,
    );
  },
}));
