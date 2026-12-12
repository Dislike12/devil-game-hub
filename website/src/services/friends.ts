import {
  collection,
  deleteDoc,
  doc,
  getDoc,
  getDocs,
  onSnapshot,
  query,
  setDoc,
  updateDoc,
  where,
  type Unsubscribe,
} from 'firebase/firestore';
import { get, off, onValue, ref, remove, set, update } from 'firebase/database';
import { db, rtdb } from '../firebase';
import type { Friend, FriendRequest } from '../types';
import { customUidFromAuthUid, timeAgo } from '../lib/platform';

/** Port of FriendsRepository.kt — same collections, same document shapes. */

type Handlers = {
  onRequests: (requests: FriendRequest[]) => void;
  onFriends: (online: Friend[], offline: Friend[]) => void;
  onError?: (message: string) => void;
};

export function subscribeFriends(
  currentUid: string,
  currentCustomUid: string,
  handlers: Handlers,
): Unsubscribe {
  const rawFriends = new Map<string, Friend>();
  const presence = new Map<string, { isOnline: boolean; gameTitle: string | null }>();
  const presenceUnsubs = new Map<string, () => void>();
  const profileUnsubs = new Map<string, Unsubscribe>();

  const emitFriends = () => {
    const online: Friend[] = [];
    const offline: Friend[] = [];
    rawFriends.forEach((friend) => {
      const live = presence.get(friend.authUid);
      const isOnline = live?.isOnline ?? false;
      const gameTitle = live?.gameTitle ?? null;
      const enriched: Friend = {
        ...friend,
        isOnline,
        currentActivity: !isOnline ? 'Offline' : gameTitle ? 'Online • In Game' : 'Online',
      };
      if (isOnline) online.push(enriched);
      else offline.push(enriched);
    });
    handlers.onFriends(online, offline);
  };

  const watchFriend = (authUid: string) => {
    if (!authUid) return;
    if (!presenceUnsubs.has(authUid)) {
      const statusRef = ref(rtdb, `status/${authUid}`);
      const unsubscribe = onValue(statusRef, (snap) => {
        const value = snap.val() as
          | { isOnline?: boolean; currentGameTitle?: string | null }
          | null;
        presence.set(authUid, {
          isOnline: Boolean(value?.isOnline),
          gameTitle: value?.currentGameTitle ?? null,
        });
        emitFriends();
      });
      presenceUnsubs.set(authUid, () => {
        off(statusRef);
        unsubscribe();
      });
    }
    if (!profileUnsubs.has(authUid)) {
      const unsub = onSnapshot(doc(db, 'users', authUid), (snap) => {
        if (!snap.exists()) return;
        const data = snap.data();
        const entry = rawFriends.get(authUid);
        if (!entry) return;
        rawFriends.set(authUid, {
          ...entry,
          name: (data.displayName as string) || entry.name,
          avatarUrl: (data.photoUrl as string) || entry.avatarUrl,
          uid: (data.customUid as string) || entry.uid,
        });
        emitFriends();
      });
      profileUnsubs.set(authUid, unsub);
    }
  };

  const unsubRequests = onSnapshot(
    query(
      collection(db, 'friendRequests'),
      where('receiverUid', '==', currentUid),
      where('status', '==', 'pending'),
    ),
    (snap) => {
      const list: FriendRequest[] = [];
      snap.forEach((d) => {
        const data = d.data();
        const createdAt = Number(data.createdAt ?? Date.now());
        list.push({
          requestId: d.id,
          senderUid: data.senderUid as string,
          senderName: (data.senderName as string) || 'Gamer',
          senderAvatarUrl: (data.senderAvatarUrl as string) || '',
          createdAt,
          timestamp: timeAgo(createdAt),
        });
      });
      list.sort((a, b) => b.createdAt - a.createdAt);
      handlers.onRequests(list);
    },
    (err) => handlers.onError?.(err.message),
  );

  const unsubFriends = onSnapshot(
    collection(db, 'friends', currentUid, 'user_friends'),
    (snap) => {
      const nextIds = new Set<string>();
      snap.forEach((d) => {
        const friendAuthUid = d.id;
        nextIds.add(friendAuthUid);
        const data = d.data();
        const name = (data.displayName as string) || (data.friendName as string) || 'Gamer';
        rawFriends.set(friendAuthUid, {
          authUid: friendAuthUid,
          uid:
            (data.customUid as string) ||
            (data.friendCustomUid as string) ||
            customUidFromAuthUid(friendAuthUid),
          name,
          avatarUrl: (data.photoUrl as string) || (data.friendAvatarUrl as string) || '',
          isOnline: false,
          currentActivity: 'Offline',
        });
        watchFriend(friendAuthUid);
      });

      // Drop listeners for removed friends (same cleanup as Android)
      presenceUnsubs.forEach((stop, uid) => {
        if (!nextIds.has(uid)) {
          stop();
          presenceUnsubs.delete(uid);
          presence.delete(uid);
        }
      });
      profileUnsubs.forEach((stop, uid) => {
        if (!nextIds.has(uid)) {
          stop();
          profileUnsubs.delete(uid);
        }
      });
      rawFriends.forEach((_, uid) => {
        if (!nextIds.has(uid)) rawFriends.delete(uid);
      });

      emitFriends();
    },
    (err) => handlers.onError?.(err.message),
  );

  void currentCustomUid; // kept for signature parity with the Android repository

  return () => {
    unsubRequests();
    unsubFriends();
    presenceUnsubs.forEach((stop) => stop());
    profileUnsubs.forEach((stop) => stop());
    presenceUnsubs.clear();
    profileUnsubs.clear();
  };
}

function friendlyError(err: unknown): string {
  const message = err instanceof Error ? err.message : String(err);
  if (/permission|insufficient/i.test(message)) {
    return 'Firebase Permission Denied. Please check the Firestore rules in the Firebase Console.';
  }
  if (/network|offline|unavailable/i.test(message)) {
    return 'Network error. Check your internet connection and try again.';
  }
  return message || 'Failed to send friend request.';
}

export async function sendFriendRequest(
  current: { uid: string; displayName: string | null; email: string | null; photoURL: string | null },
  currentCustomUid: string,
  targetQuery: string,
): Promise<{ ok: true; customUid: string } | { ok: false; error: string }> {
  const clean = targetQuery.trim();
  if (!clean) return { ok: false, error: 'Please enter a valid player UID or username.' };

  try {
    const upper = clean.toUpperCase();
    const normalized = upper.startsWith('DGH') ? upper : `DGH${upper}`;

    let targetUid: string | null = null;
    let targetCustomUid: string | null = null;

    const byCustom = await getDoc(doc(db, 'users_by_custom_uid', normalized));
    if (byCustom.exists()) {
      targetUid = (byCustom.data().uid as string) ?? null;
      targetCustomUid = normalized;
    }

    if (!targetUid) {
      const snap = await getDocs(
        query(collection(db, 'users'), where('customUid', '==', normalized)),
      );
      if (!snap.empty) {
        targetUid = snap.docs[0].id;
        targetCustomUid = (snap.docs[0].data().customUid as string) ?? normalized;
      }
    }

    if (!targetUid) {
      const direct = await getDoc(doc(db, 'users', clean));
      if (direct.exists()) {
        targetUid = clean;
        targetCustomUid =
          (direct.data().customUid as string) ?? customUidFromAuthUid(clean);
      }
    }

    if (!targetUid) {
      return { ok: false, error: `Player '${targetQuery}' not found in Devil Game Hub database.` };
    }
    if (targetUid === current.uid) {
      return { ok: false, error: 'You cannot send a friend request to yourself.' };
    }

    const alreadyFriend = await getDoc(doc(db, 'friends', current.uid, 'user_friends', targetUid));
    if (alreadyFriend.exists()) {
      return { ok: false, error: 'You are already friends with this player.' };
    }

    const reqDocId = `${current.uid}_${targetUid}`;
    const existingReq = await getDoc(doc(db, 'friendRequests', reqDocId));
    if (existingReq.exists() && existingReq.data().status === 'pending') {
      return { ok: false, error: 'Friend request already sent and pending approval.' };
    }

    const now = Date.now();
    const reqDoc = {
      requestId: reqDocId,
      senderUid: current.uid,
      senderCustomUid: currentCustomUid,
      senderName: current.displayName?.trim() || 'Gamer',
      senderAvatarUrl: current.photoURL || '',
      receiverUid: targetUid,
      receiverCustomUid: targetCustomUid ?? 'DGH_TARGET',
      status: 'pending',
      createdAt: now,
      updatedAt: now,
      timestamp: now,
    };

    await setDoc(doc(db, 'friendRequests', reqDocId), reqDoc);
    try {
      await set(ref(rtdb, `friend_requests/${targetUid}/${current.uid}`), reqDoc);
    } catch {
      /* RTDB mirror is best effort, as in the Android app */
    }

    return { ok: true, customUid: targetCustomUid ?? customUidFromAuthUid(targetUid) };
  } catch (err) {
    return { ok: false, error: friendlyError(err) };
  }
}

export async function acceptFriendRequest(
  current: { uid: string; displayName: string | null; photoURL: string | null },
  currentCustomUid: string,
  senderUid: string,
): Promise<void> {
  let senderName = 'Gamer';
  let senderAvatarUrl = '';
  let senderCustomUid = customUidFromAuthUid(senderUid);

  try {
    const senderDoc = await getDoc(doc(db, 'users', senderUid));
    if (senderDoc.exists()) {
      const data = senderDoc.data();
      senderName = (data.displayName as string) || 'Gamer';
      senderAvatarUrl = (data.photoUrl as string) || '';
      senderCustomUid = (data.customUid as string) || customUidFromAuthUid(senderUid);
    }
  } catch {
    /* ignore */
  }

  const now = Date.now();
  const friendshipId = current.uid < senderUid ? `${current.uid}_${senderUid}` : `${senderUid}_${current.uid}`;

  await setDoc(doc(db, 'friendships', friendshipId), {
    friendshipId,
    user1Uid: current.uid < senderUid ? current.uid : senderUid,
    user2Uid: current.uid < senderUid ? senderUid : current.uid,
    createdAt: now,
  });

  const friendDataForMe = {
    uid: senderUid,
    friendUid: senderUid,
    customUid: senderCustomUid,
    friendCustomUid: senderCustomUid,
    displayName: senderName,
    friendName: senderName,
    photoUrl: senderAvatarUrl,
    friendAvatarUrl: senderAvatarUrl,
    isOnline: true,
    addedAt: now,
  };

  const friendDataForSender = {
    uid: current.uid,
    friendUid: current.uid,
    customUid: currentCustomUid,
    friendCustomUid: currentCustomUid,
    displayName: current.displayName || 'Gamer',
    friendName: current.displayName || 'Gamer',
    photoUrl: current.photoURL || '',
    friendAvatarUrl: current.photoURL || '',
    isOnline: true,
    addedAt: now,
  };

  await setDoc(doc(db, 'friends', current.uid, 'user_friends', senderUid), friendDataForMe);
  await setDoc(doc(db, 'friends', senderUid, 'user_friends', current.uid), friendDataForSender);

  const reqId = `${senderUid}_${current.uid}`;
  try {
    await updateDoc(doc(db, 'friendRequests', reqId), { status: 'accepted', updatedAt: now });
  } catch {
    await setDoc(doc(db, 'friendRequests', reqId), { status: 'accepted', updatedAt: now }, { merge: true });
  }

  try {
    await update(ref(rtdb), {
      [`friends/${current.uid}/${senderUid}`]: friendDataForMe,
      [`friends/${senderUid}/${current.uid}`]: friendDataForSender,
      [`friend_requests/${current.uid}/${senderUid}`]: null,
    });
  } catch {
    /* ignore */
  }
}

export async function rejectFriendRequest(senderUid: string, currentUid: string): Promise<void> {
  const reqId = `${senderUid}_${currentUid}`;
  const now = Date.now();
  try {
    await updateDoc(doc(db, 'friendRequests', reqId), { status: 'rejected', updatedAt: now });
  } catch {
    /* missing request — nothing to reject */
  }
  try {
    await remove(ref(rtdb, `friend_requests/${currentUid}/${senderUid}`));
  } catch {
    /* ignore */
  }
}

/** Used by account deletion to mirror AuthRepository.deleteAccount cleanup. */
export async function deleteFriendshipData(uid: string, customUid: string): Promise<void> {
  const convs = await getDocs(
    query(collection(db, 'conversations'), where('participantUids', 'array-contains', uid)),
  );
  for (const conv of convs.docs) {
    const msgs = await getDocs(collection(db, 'conversations', conv.id, 'messages'));
    for (const m of msgs.docs) await removeDoc(m.ref.path);
    await removeDoc(conv.ref.path);
  }
  const sent = await getDocs(query(collection(db, 'friendRequests'), where('senderUid', '==', uid)));
  for (const d of sent.docs) await removeDoc(d.ref.path);
  const received = await getDocs(
    query(collection(db, 'friendRequests'), where('receiverUid', '==', uid)),
  );
  for (const d of received.docs) await removeDoc(d.ref.path);

  const fs1 = await getDocs(query(collection(db, 'friendships'), where('user1Uid', '==', uid)));
  for (const d of fs1.docs) await removeDoc(d.ref.path);
  const fs2 = await getDocs(query(collection(db, 'friendships'), where('user2Uid', '==', uid)));
  for (const d of fs2.docs) await removeDoc(d.ref.path);

  const myFriends = await getDocs(collection(db, 'friends', uid, 'user_friends'));
  for (const d of myFriends.docs) {
    await removeDoc(`friends/${d.id}/user_friends/${uid}`);
    await removeDoc(d.ref.path);
  }
  await removeDoc(`friends/${uid}`);

  await removeDoc(`users/${uid}`);
  await removeDoc(`publicProfiles/${uid}`);
  await removeDoc(`users_by_custom_uid/${customUid}`);
}

async function removeDoc(path: string) {
  try {
    await deleteDoc(doc(db, path));
  } catch {
    /* ignore individual failures, same as the Android cleanup */
  }
}

export async function readRtDbOnce(path: string) {
  try {
    return await get(ref(rtdb, path));
  } catch {
    return null;
  }
}
