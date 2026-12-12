import {
  collection,
  deleteDoc,
  doc,
  getDocs,
  onSnapshot,
  orderBy,
  query,
  setDoc,
  updateDoc,
  where,
  type Unsubscribe,
} from 'firebase/firestore';
import { off, onValue, ref, remove, set, update } from 'firebase/database';
import { db, rtdb } from '../firebase';
import type { ChatMessage } from '../types';

/** Port of ChatRepository.kt — Firestore is authoritative, RTDB is the mirror. */

export const conversationId = (a: string, b: string) => (a < b ? `${a}_${b}` : `${b}_${a}`);

export function listenToMessages(
  currentUid: string,
  friendAuthUid: string,
  onMessages: (messages: ChatMessage[]) => void,
): Unsubscribe {
  const chatId = conversationId(currentUid, friendAuthUid);
  let firestoreMessages: ChatMessage[] = [];
  let rtdbMessages: ChatMessage[] = [];
  let firestoreReady = false;
  let markedSeen = false;

  const emit = () => {
    const list = firestoreMessages.length > 0 ? firestoreMessages : rtdbMessages;
    onMessages(list);
  };

  const unsubFirestore = onSnapshot(
    query(
      collection(db, 'conversations', chatId, 'messages'),
      orderBy('sentAt'),
    ),
    (snap) => {
      firestoreReady = true;
      const list: ChatMessage[] = [];
      snap.forEach((d) => {
        const data = d.data();
        if (data[`deletedFor_${currentUid}`] === true) return;
        const sentAt = Number(data.sentAt ?? data.timestamp ?? Date.now());
        list.push({
          messageId: d.id,
          senderUid: (data.senderUid as string) || '',
          senderName: (data.senderName as string) || 'Gamer',
          text: (data.text as string) || '',
          timestamp: sentAt,
          isSeen: Boolean(data.seen ?? data.isSeen),
        });
      });
      firestoreMessages = list;
      emit();

      if (!markedSeen && list.some((m) => m.senderUid !== currentUid && !m.isSeen)) {
        markedSeen = true;
        void markMessagesAsSeen(chatId, currentUid);
      }
    },
    (err) => console.warn('[chat] Firestore listener error', err.message),
  );

  const rtdbMessagesRef = ref(rtdb, `chats/${chatId}/messages`);
  const unsubRtdb = onValue(rtdbMessagesRef, (snap) => {
    if (firestoreReady && firestoreMessages.length > 0) return;
    const list: ChatMessage[] = [];
    snap.forEach((child) => {
      const data = child.val() as Record<string, unknown>;
      if (!data) return;
      if (data[`deletedFor_${currentUid}`] === true) return;
      list.push({
        messageId: child.key || '',
        senderUid: (data.senderUid as string) || '',
        senderName: (data.senderName as string) || 'Gamer',
        text: (data.text as string) || '',
        timestamp: Number(data.sentAt ?? data.timestamp ?? Date.now()),
        isSeen: Boolean(data.seen ?? data.isSeen),
      });
    });
    rtdbMessages = list.sort((a, b) => a.timestamp - b.timestamp);
    emit();
  });

  return () => {
    unsubFirestore();
    off(rtdbMessagesRef);
    unsubRtdb();
  };
}

export async function sendMessage(
  current: { uid: string; displayName: string | null },
  friendAuthUid: string,
  rawText: string,
): Promise<void> {
  const text = rawText.trim();
  if (!text) throw new Error('Message is empty');

  const chatId = conversationId(current.uid, friendAuthUid);
  const msgId = `msg_${Date.now()}_${Math.floor(1000 + Math.random() * 9000)}`;
  const now = Date.now();

  const msg = {
    messageId: msgId,
    senderUid: current.uid,
    receiverUid: friendAuthUid,
    senderName: current.displayName?.trim() || 'Gamer',
    text,
    sentAt: now,
    timestamp: now,
    seen: false,
    isSeen: false,
    seenAt: 0,
  };

  const conversation = {
    conversationId: chatId,
    participantUids: [current.uid, friendAuthUid],
    createdAt: now,
    updatedAt: now,
    lastMessage: text,
    lastMessageAt: now,
    lastMessageSenderUid: current.uid,
  };

  await setDoc(doc(db, 'conversations', chatId), conversation, { merge: true });
  await setDoc(doc(db, 'conversations', chatId, 'messages', msgId), msg);

  try {
    await set(ref(rtdb, `chats/${chatId}/messages/${msgId}`), msg);
  } catch (err) {
    console.warn('[chat] RTDB mirror write failed', err);
  }
}

async function markMessagesAsSeen(chatId: string, currentUid: string) {
  const now = Date.now();
  try {
    const snap = await getDocs(
      query(
        collection(db, 'conversations', chatId, 'messages'),
        where('senderUid', '!=', currentUid),
      ),
    );
    for (const d of snap.docs) {
      if (d.data().seen === true) continue;
      await updateDoc(d.ref, { seen: true, isSeen: true, seenAt: now });
    }
  } catch (err) {
    console.warn('[chat] mark as seen failed', err);
  }
  try {
    const messagesRef = ref(rtdb, `chats/${chatId}/messages`);
    const snap = await new Promise<Record<string, Record<string, unknown>> | null>((resolve) => {
      onValue(messagesRef, (s) => resolve(s.val()), { onlyOnce: true });
    });
    if (!snap) return;
    const updates: Record<string, unknown> = {};
    Object.entries(snap).forEach(([key, value]) => {
      if (value && value.senderUid !== currentUid) {
        updates[`${key}/seen`] = true;
        updates[`${key}/isSeen`] = true;
        updates[`${key}/seenAt`] = now;
      }
    });
    if (Object.keys(updates).length) await update(messagesRef, updates);
  } catch {
    /* ignore */
  }
}

export async function deleteMessagesForEveryone(
  currentUid: string,
  friendAuthUid: string,
  ids: string[],
): Promise<void> {
  const chatId = conversationId(currentUid, friendAuthUid);
  for (const id of ids) {
    try {
      await deleteDoc(doc(db, 'conversations', chatId, 'messages', id));
    } catch {
      /* ignore */
    }
    try {
      await remove(ref(rtdb, `chats/${chatId}/messages/${id}`));
    } catch {
      /* ignore */
    }
  }
}

export async function deleteMessagesForMe(
  currentUid: string,
  friendAuthUid: string,
  ids: string[],
): Promise<void> {
  const chatId = conversationId(currentUid, friendAuthUid);
  for (const id of ids) {
    try {
      await updateDoc(doc(db, 'conversations', chatId, 'messages', id), {
        [`deletedFor_${currentUid}`]: true,
      });
    } catch {
      /* ignore */
    }
    try {
      await set(ref(rtdb, `chats/${chatId}/messages/${id}/deletedFor_${currentUid}`), true);
    } catch {
      /* ignore */
    }
  }
}

/**
 * Port of deleteChatMessagesOnExit: seen messages are removed when the user
 * leaves the chat. Kept because it is existing app behaviour — see MIGRATION_REPORT.md.
 */
export async function deleteSeenMessagesOnExit(
  currentUid: string,
  friendAuthUid: string,
  messages: ChatMessage[],
): Promise<void> {
  const chatId = conversationId(currentUid, friendAuthUid);
  const seen = messages.filter((m) => m.isSeen);
  for (const msg of seen) {
    try {
      await deleteDoc(doc(db, 'conversations', chatId, 'messages', msg.messageId));
    } catch {
      /* ignore */
    }
    try {
      await remove(ref(rtdb, `chats/${chatId}/messages/${msg.messageId}`));
    } catch {
      /* ignore */
    }
  }
  if (messages.filter((m) => !m.isSeen).length === 0 && messages.length > 0) {
    try {
      await deleteDoc(doc(db, 'conversations', chatId));
      await remove(ref(rtdb, `chats/${chatId}`));
    } catch {
      /* ignore */
    }
  }
}
