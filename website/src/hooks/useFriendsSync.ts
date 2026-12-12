import { useEffect } from 'react';
import { useAuth } from '../store/auth';
import { useFriends } from '../store/friends';
import { subscribeFriends } from '../services/friends';
import { TEST_MODE } from '../lib/testMode';

let activeUnsub: (() => void) | null = null;

/** Keeps the friends + presence state live for the whole signed-in session. */
export function useFriendsSync() {
  const status = useAuth((s) => s.status);
  const uid = useAuth((s) => s.user?.uid);
  const customUid = useAuth((s) => s.profile?.customUid);

  useEffect(() => {
    // TEMPORARY testing mode: no Firebase listeners without a real user.
    if (TEST_MODE) {
      useFriends.getState().setLoading(false);
      return;
    }
    if (status !== 'signedIn' || !uid || !customUid) return;
    const store = useFriends.getState();
    store.setLoading(true);
    store.setError(null);

    activeUnsub?.();
    const unsub = subscribeFriends(uid, customUid, {
      onRequests: (requests) => useFriends.getState().setRequests(requests),
      onFriends: (online, offline) => {
        const state = useFriends.getState();
        state.setOnline(online);
        state.setOffline(offline);
        state.setLoading(false);
      },
      onError: (message) => {
        const state = useFriends.getState();
        state.setError(message);
        state.setLoading(false);
      },
    });
    activeUnsub = unsub;

    return () => {
      unsub();
      if (activeUnsub === unsub) activeUnsub = null;
      useFriends.getState().reset();
    };
  }, [status, uid, customUid]);
}
