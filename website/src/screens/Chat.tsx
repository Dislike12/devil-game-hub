import { useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Avatar, Dialog, NeonButton, Spinner, toast } from '../components/ui';
import { Icon } from '../components/Icon';
import { useAuth } from '../store/auth';
import { useFriends } from '../store/friends';
import {
  deleteMessagesForEveryone,
  deleteMessagesForMe,
  deleteSeenMessagesOnExit,
  listenToMessages,
  sendMessage,
} from '../services/chat';
import { formatTime } from '../lib/platform';
import type { ChatMessage } from '../types';

/** Port of ChatScreen.kt + ChatViewModel.kt. */
export default function Chat() {
  const { friendUid = '' } = useParams();
  const navigate = useNavigate();
  const user = useAuth((s) => s.user);
  const friend = useFriends((s) => s.find(friendUid));
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [loading, setLoading] = useState(true);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [selected, setSelected] = useState<Set<string>>(new Set());
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const bottomRef = useRef<HTMLDivElement | null>(null);
  const messagesRef = useRef<ChatMessage[]>([]);
  const lastSentRef = useRef<{ text: string; at: number } | null>(null);
  const holdTimer = useRef<number | null>(null);

  const friendAuthUid = friend?.authUid || friendUid;
  const friendName = friend?.name || 'Player';

  useEffect(() => {
    messagesRef.current = messages;
  }, [messages]);

  useEffect(() => {
    if (!user) return;
    setLoading(true);
    const unsub = listenToMessages(user.uid, friendAuthUid, (list) => {
      setMessages(list);
      setLoading(false);
    });
    const timeout = window.setTimeout(() => setLoading(false), 8000);
    return () => {
      unsub();
      window.clearTimeout(timeout);
    };
  }, [user, friendAuthUid]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ block: 'end' });
  }, [messages.length]);

  const grouped = useMemo(() => messages, [messages]);
  const selectionMode = selected.size > 0;

  async function handleSend() {
    const text = input.trim();
    if (!text || !user || sending) return;
    // Guard against double submits (double tap / repeated Enter).
    const last = lastSentRef.current;
    if (last && last.text === text && Date.now() - last.at < 800) return;

    setSending(true);
    setError(null);
    setInput('');
    lastSentRef.current = { text, at: Date.now() };
    try {
      await sendMessage(user, friendAuthUid, text);
    } catch (err) {
      setInput(text);
      const raw = err instanceof Error ? err.message : '';
      setError(
        /permission|insufficient/i.test(raw)
          ? 'This player is not signed in to Firebase. Messages need a real login. Set VITE_TEST_MODE=false to chat.'
          : raw || 'Failed to send message.',
      );
    } finally {
      setSending(false);
    }
  }

  function toggleSelect(id: string) {
    setSelected((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  }

  async function handleDelete(forEveryone: boolean) {
    if (!user) return;
    const ids = [...selected];
    setSelected(new Set());
    setConfirmDelete(false);
    try {
      if (forEveryone) await deleteMessagesForEveryone(user.uid, friendAuthUid, ids);
      else await deleteMessagesForMe(user.uid, friendAuthUid, ids);
      toast(forEveryone ? 'Deleted for everyone' : 'Deleted for you');
    } catch (err) {
      toast(err instanceof Error ? err.message : 'Delete failed');
    }
  }

  async function handleBack() {
    if (user) {
      // Existing behaviour: seen messages are cleared when leaving the chat.
      await deleteSeenMessagesOnExit(user.uid, friendAuthUid, messagesRef.current);
    }
    navigate(-1);
  }

  return (
    <div className="flex h-[100dvh] w-full flex-col bg-void">
      <header className="glass-header safe-top flex shrink-0 items-center gap-2 px-3 pb-2.5 pt-2.5">
        {selectionMode ? (
          <>
            <button
              type="button"
              onClick={() => setSelected(new Set())}
              aria-label="Cancel selection"
              className="flex h-9 w-9 items-center justify-center rounded-full bg-surface text-white"
            >
              <Icon name="close" size={17} />
            </button>
            <p className="flex-1 text-[13px] font-bold text-white">{selected.size} selected</p>
            <button
              type="button"
              onClick={async () => {
                const text = messages
                  .filter((m) => selected.has(m.messageId))
                  .map((m) => m.text)
                  .join('\n');
                try {
                  await navigator.clipboard.writeText(text);
                  toast('Copied');
                } catch {
                  toast('Could not copy');
                }
                setSelected(new Set());
              }}
              className="rounded-lg border border-edge bg-surface px-3 py-1.5 text-[11px] font-bold text-white"
            >
              Copy
            </button>
            <button
              type="button"
              onClick={() => setConfirmDelete(true)}
              className="rounded-lg border border-red/50 bg-red/10 px-3 py-1.5 text-[11px] font-bold text-red"
            >
              Delete
            </button>
          </>
        ) : (
          <>
            <button
              type="button"
              onClick={() => void handleBack()}
              aria-label="Back"
              className="flex h-9 w-9 items-center justify-center rounded-full border border-cyan/50 bg-surface text-white"
            >
              <Icon name="arrow-left" size={17} />
            </button>
            <Avatar name={friendName} url={friend?.avatarUrl} size={36} />
            <div className="min-w-0 flex-1">
              <p className="truncate text-[13.5px] font-bold text-white">{friendName}</p>
              <p className={`text-[10px] ${friend?.isOnline ? 'text-green' : 'text-muted'}`}>
                {friend?.currentActivity ?? 'Offline'}
              </p>
            </div>
            <span className="rounded-lg border border-edge px-2 py-1 text-[9px] font-bold uppercase text-muted">
              UID {friend?.uid ?? '—'}
            </span>
          </>
        )}
      </header>

      <div className="scroll-area flex-1 px-3 py-2">
        {loading ? (
          <div className="flex h-full items-center justify-center">
            <Spinner />
          </div>
        ) : grouped.length === 0 ? (
          <div className="flex h-full flex-col items-center justify-center gap-1 px-6 text-center">
            <Icon name="message" size={40} className="text-muted" />
            <p className="text-[14px] font-bold text-white">No messages yet</p>
            <p className="text-[11.5px] text-secondary">Start a conversation with {friendName}!</p>
          </div>
        ) : (
          <>
            <div className="my-2 flex items-center gap-2">
              <span className="h-px flex-1 bg-edge" />
              <span className="text-[10px] font-bold uppercase tracking-wider text-muted">Today</span>
              <span className="h-px flex-1 bg-edge" />
            </div>
            <div className="space-y-1.5">
              {grouped.map((msg) => {
                const mine = msg.senderUid === user?.uid;
                const isSelected = selected.has(msg.messageId);
                return (
                  <div key={msg.messageId} className={`flex ${mine ? 'justify-end' : 'justify-start'}`}>
                    <button
                      type="button"
                      onClick={() => selectionMode && toggleSelect(msg.messageId)}
                      onContextMenu={(e) => {
                        e.preventDefault();
                        toggleSelect(msg.messageId);
                      }}
                      onPointerDown={() => {
                        holdTimer.current = window.setTimeout(() => toggleSelect(msg.messageId), 450);
                      }}
                      onPointerUp={() => {
                        if (holdTimer.current) window.clearTimeout(holdTimer.current);
                      }}
                      onPointerLeave={() => {
                        if (holdTimer.current) window.clearTimeout(holdTimer.current);
                      }}
                      className={`max-w-[80%] rounded-2xl px-3 py-2 text-left ${
                        isSelected
                          ? 'border border-cyan bg-cyan/20'
                          : mine
                            ? 'rounded-br-sm border border-purple/40 bg-purple/25'
                            : 'rounded-bl-sm border border-edge bg-surface'
                      }`}
                    >
                      {!mine && (
                        <p className="mb-0.5 text-[10px] font-bold text-cyan">{msg.senderName}</p>
                      )}
                      <p className="whitespace-pre-wrap break-words text-[13px] leading-snug text-white">
                        {msg.text}
                      </p>
                      <p className="mt-1 flex items-center justify-end gap-1 text-[9px] text-muted">
                        {formatTime(msg.timestamp)}
                        {mine && (
                          <span className={msg.isSeen ? 'text-cyan' : 'text-muted'}>
                            {msg.isSeen ? '✓✓' : '✓'}
                          </span>
                        )}
                      </p>
                    </button>
                  </div>
                );
              })}
            </div>
          </>
        )}
        <div ref={bottomRef} />
      </div>

      {error && (
        <p className="px-3 pb-1 text-[10.5px] text-red">{error}</p>
      )}

      <div className="safe-bottom shrink-0 border-t border-edge bg-surface px-3 pb-2 pt-2">
        <form
          className="flex items-center gap-2"
          onSubmit={(e) => {
            e.preventDefault();
            void handleSend();
          }}
        >
          <input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            placeholder="Type a message..."
            enterKeyHint="send"
            className="min-w-0 flex-1 rounded-2xl border border-edge bg-surfaceLight px-3.5 py-2.5 text-[13.5px] text-white outline-none focus:border-cyan"
          />
          <button
            type="submit"
            disabled={sending || !input.trim()}
            aria-label="Send message"
            className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-gradient-to-br from-purple to-pink text-white disabled:opacity-40"
          >
            {sending ? <Spinner size={16} /> : <Icon name="send" size={17} />}
          </button>
        </form>
      </div>

      <Dialog
        open={confirmDelete}
        onClose={() => setConfirmDelete(false)}
        title={`Delete ${selected.size} message(s)?`}
        footer={
          <>
            <button
              type="button"
              onClick={() => setConfirmDelete(false)}
              className="px-2 py-1.5 text-[12px] text-secondary"
            >
              Cancel
            </button>
            <NeonButton variant="danger" onClick={() => void handleDelete(false)}>
              Delete for Me
            </NeonButton>
            <NeonButton variant="danger" onClick={() => void handleDelete(true)}>
              Delete for Everyone
            </NeonButton>
          </>
        }
      >
        Choose deletion option for selected messages. Deleting for everyone removes the messages
        from Firestore and the Realtime Database for both players.
      </Dialog>
    </div>
  );
}
