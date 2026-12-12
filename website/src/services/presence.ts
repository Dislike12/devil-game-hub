import { doc, getDoc, updateDoc } from 'firebase/firestore';
import { off, onDisconnect, onValue, ref, remove, set, update, serverTimestamp } from 'firebase/database';
import type { User } from 'firebase/auth';
import { db, rtdb } from '../firebase';
import { TEST_MODE } from '../lib/testMode';

/**
 * Presence, ported from PresenceManager.kt.
 * The Android app keeps presence in the Asia RTDB instance at status/{uid}
 * and mirrors isOnline/lastSeen into Firestore users + publicProfiles.
 */

let connectedUnsub: (() => void) | null = null;
let currentGameTitle: string | null = null;

const statusRef = (uid: string) => ref(rtdb, `status/${uid}`);

export function startPresence(user: User) {
  // TEMPORARY testing mode: no real presence writes without a Firebase user.
  if (TEST_MODE) return;
  stopPresence();
  const uid = user.uid;
  const connectedRef = ref(rtdb, '.info/connected');

  const unsub = onValue(connectedRef, (snapshot) => {
    if (snapshot.val() !== true) return;
    const status = statusRef(uid);
    const offlineState = { isOnline: false, lastSeen: serverTimestamp(), currentGameTitle: null };

    // Arm the server-side disconnect hook first, then mark online (same order as Android).
    const hooked = onDisconnect(status);
    hooked
      .set(offlineState)
      .then(() =>
        set(status, {
          isOnline: true,
          lastSeen: serverTimestamp(),
          currentGameTitle: currentGameTitle,
        }),
      )
      .catch((err) => console.warn('[presence] RTDB set failed', err));
  });

  connectedUnsub = () => {
    unsub();
    const status = statusRef(uid);
    off(status);
    try {
      const hooked = onDisconnect(status);
      void hooked.cancel();
    } catch {
      /* ignore */
    }
  };

  void updateDoc(doc(db, 'users', uid), {
    isOnline: true,
    lastSeen: Date.now(),
    currentGameTitle: currentGameTitle,
  }).catch(() => undefined);
}

export function stopPresence() {
  connectedUnsub?.();
  connectedUnsub = null;
}

export function setPlayingGame(uid: string, gameTitle: string) {
  if (TEST_MODE) return;
  currentGameTitle = gameTitle;
  try {
    update(statusRef(uid), {
      isOnline: true,
      currentGameTitle: gameTitle,
      lastSeen: serverTimestamp(),
    }).catch(() => undefined);
  } catch {
    /* ignore */
  }
  void updateDoc(doc(db, 'users', uid), {
    isOnline: true,
    currentGameTitle: gameTitle,
    lastSeen: Date.now(),
  }).catch(() => undefined);
}

export function exitGame(uid: string) {
  if (TEST_MODE) return;
  currentGameTitle = null;
  try {
    update(statusRef(uid), {
      isOnline: true,
      currentGameTitle: null,
      lastSeen: serverTimestamp(),
    }).catch(() => undefined);
  } catch {
    /* ignore */
  }
  void updateDoc(doc(db, 'users', uid), {
    isOnline: true,
    currentGameTitle: null,
    lastSeen: Date.now(),
  }).catch(() => undefined);
}

/** Runs before sign-out so the account does not stay "online" for friends. */
export async function goOfflineOnLogout(uid: string) {
  if (TEST_MODE) return;
  try {
    const status = statusRef(uid);
    await onDisconnect(status).cancel();
    await set(status, { isOnline: false, lastSeen: serverTimestamp(), currentGameTitle: null });
  } catch {
    /* ignore */
  }
  stopPresence();
  try {
    await updateDoc(doc(db, 'users', uid), {
      isOnline: false,
      currentGameTitle: null,
      lastSeen: Date.now(),
    });
    await updateDoc(doc(db, 'publicProfiles', uid), { isOnline: false, lastSeen: Date.now() });
  } catch {
    /* ignore */
  }
}

/** Permanently removes the presence node (used by account deletion). */
export async function removePresenceNode(uid: string) {
  stopPresence();
  try {
    await remove(statusRef(uid));
  } catch {
    /* ignore */
  }
}

export async function readPresenceOnce(uid: string): Promise<boolean> {
  try {
    const snap = await getDoc(doc(db, 'users', uid));
    return snap.exists() ? Boolean(snap.data().isOnline) : false;
  } catch {
    return false;
  }
}
