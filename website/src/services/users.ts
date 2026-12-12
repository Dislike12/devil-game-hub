import { doc, getDoc, serverTimestamp, setDoc } from 'firebase/firestore';
import type { User } from 'firebase/auth';
import { db } from '../firebase';
import type { UserProfile } from '../types';
import { customUidFromAuthUid } from '../lib/platform';

/**
 * Same documents the Android app writes in FriendsRepository.syncUserToFirebase:
 *   users/{uid}, publicProfiles/{uid}, users_by_custom_uid/{customUid}
 * Uses merge:true so existing fields (bio, etc.) are not wiped by a web login.
 */
export async function resolveCustomUid(uid: string): Promise<string> {
  try {
    const snap = await getDoc(doc(db, 'users', uid));
    const existing = snap.exists() ? (snap.data().customUid as string | undefined) : undefined;
    if (existing && existing.trim()) return existing;
  } catch {
    /* offline or rules block — fall back to derived UID like the Android app */
  }
  return customUidFromAuthUid(uid);
}

export async function syncUserProfile(user: User): Promise<UserProfile> {
  const customUid = await resolveCustomUid(user.uid);
  const name = user.displayName?.trim() || user.email?.split('@')[0] || 'Gamer';
  const email = user.email || '';
  const photoUrl = user.photoURL || '';
  const now = Date.now();

  const profile: UserProfile = { uid: user.uid, customUid, displayName: name, email, photoUrl };

  try {
    await setDoc(
      doc(db, 'users', user.uid),
      {
        uid: user.uid,
        customUid,
        displayName: name,
        email,
        photoUrl,
        isOnline: true,
        lastSeen: now,
        createdAt: now,
      },
      { merge: true },
    );
    await setDoc(
      doc(db, 'publicProfiles', user.uid),
      { uid: user.uid, customUid, displayName: name, photoUrl, isOnline: true, lastSeen: now },
      { merge: true },
    );
    await setDoc(
      doc(db, 'users_by_custom_uid', customUid),
      { uid: user.uid, customUid, displayName: name, photoUrl },
      { merge: true },
    );
  } catch (err) {
    console.warn('[users] profile sync failed (kept local profile)', err);
  }

  return profile;
}

export async function updateDisplayNameDocs(user: User, newName: string, customUid: string) {
  const name = newName.trim();
  if (!name) return;
  const payload = { displayName: name };
  try {
    await setDoc(doc(db, 'users', user.uid), payload, { merge: true });
    await setDoc(doc(db, 'publicProfiles', user.uid), payload, { merge: true });
    await setDoc(doc(db, 'users_by_custom_uid', customUid), payload, { merge: true });
    await setDoc(doc(db, 'users', user.uid), { updatedAt: serverTimestamp() }, { merge: true });
  } catch (err) {
    console.warn('[users] display name update failed', err);
  }
}
