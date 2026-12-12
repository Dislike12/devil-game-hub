import { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { Avatar, Dialog, EmptyState, NeonButton, Sheet, Spinner, toast } from '../components/ui';
import { Icon } from '../components/Icon';
import { useAuth } from '../store/auth';
import { useFriends } from '../store/friends';
import { acceptFriendRequest, rejectFriendRequest, sendFriendRequest } from '../services/friends';
import { copyToClipboard } from '../lib/platform';
import type { Friend } from '../types';

type Tab = 'ALL' | 'ONLINE' | 'OFFLINE';

export default function Friends() {
  const navigate = useNavigate();
  const { user, profile } = useAuth();
  const { online, offline, requests, loading, error } = useFriends();
  const [tab, setTab] = useState<Tab>('ALL');
  const [query, setQuery] = useState('');
  const [addOpen, setAddOpen] = useState(false);
  const [requestsOpen, setRequestsOpen] = useState(false);
  const [inviteOpen, setInviteOpen] = useState(false);
  const [targetUid, setTargetUid] = useState('');
  const [sending, setSending] = useState(false);
  const [formError, setFormError] = useState<string | null>(null);
  const [sentTo, setSentTo] = useState<string | null>(null);
  const [offlineExpanded, setOfflineExpanded] = useState(false);

  const filtered = useMemo(() => {
    const list = tab === 'ALL' ? [...online, ...offline] : tab === 'ONLINE' ? online : offline;
    const q = query.trim().toLowerCase();
    if (!q) return list;
    return list.filter((f) => f.name.toLowerCase().includes(q) || f.uid.toLowerCase().includes(q));
  }, [tab, query, online, offline]);

  const filteredOnline = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return online;
    return online.filter((f) => f.name.toLowerCase().includes(q) || f.uid.toLowerCase().includes(q));
  }, [online, query]);

  const filteredOffline = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return offline;
    return offline.filter((f) => f.name.toLowerCase().includes(q) || f.uid.toLowerCase().includes(q));
  }, [offline, query]);

  const inviteLink = `https://devilgamehub.com/invite/${profile?.customUid ?? 'DGH00000'}`;

  async function handleSend() {
    if (!user || !profile || sending) return;
    setSending(true);
    setFormError(null);
    const result = await sendFriendRequest(user, profile.customUid, targetUid);
    setSending(false);
    if (result.ok) {
      setSentTo(result.customUid);
      setTargetUid('');
    } else {
      setFormError(result.error);
    }
  }

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader onProfileClick={() => navigate('/profile')} />

        <div className="mx-4 mt-3 rounded-[22px] border border-cyan/40 bg-gradient-to-br from-[#0C2430] to-[#0D0B1A] p-4">
          <div className="flex items-center gap-2">
            <span className="flex h-9 w-9 items-center justify-center rounded-full bg-cyan/15 text-cyan">
              <Icon name="people" size={19} />
            </span>
            <div>
              <p className="text-[20px] font-black text-white">Friends</p>
              <p className="text-[11px] text-secondary">Connect, play and compete together!</p>
            </div>
          </div>
          <div className="mt-3 flex items-center justify-between rounded-xl border border-edge bg-void/50 px-3 py-2">
            <div>
              <p className="text-[9px] font-bold uppercase tracking-widest text-muted">Your UID</p>
              <p className="text-[14px] font-black text-cyan">{profile?.customUid ?? '—'}</p>
            </div>
            <button
              type="button"
              onClick={async () => {
                const ok = await copyToClipboard(profile?.customUid ?? '');
                toast(ok ? 'UID copied to clipboard' : 'Could not copy the UID');
              }}
              className="flex items-center gap-1 rounded-lg border border-cyan/50 px-2.5 py-1.5 text-[10.5px] font-bold text-cyan"
            >
              <Icon name="copy" size={12} /> Copy
            </button>
          </div>
        </div>

        <div className="mx-4 mt-3 grid grid-cols-3 gap-2">
          <button
            type="button"
            onClick={() => setAddOpen(true)}
            className="flex flex-col items-center gap-1 rounded-2xl border border-purple/50 bg-purple/15 py-2.5 text-[11px] font-bold text-purpleGlow"
          >
            <Icon name="plus" size={17} /> Add Friend
          </button>
          <button
            type="button"
            onClick={() => setRequestsOpen(true)}
            className="relative flex flex-col items-center gap-1 rounded-2xl border border-edge bg-surface py-2.5 text-[11px] font-bold text-white"
          >
            <Icon name="bell" size={17} className="text-pink" /> Requests
            {requests.length > 0 && (
              <span className="absolute right-2 top-1.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-red px-1 text-[9px] font-black text-white">
                {requests.length}
              </span>
            )}
          </button>
          <button
            type="button"
            onClick={() => setInviteOpen(true)}
            className="flex flex-col items-center gap-1 rounded-2xl border border-edge bg-surface py-2.5 text-[11px] font-bold text-white"
          >
            <Icon name="send" size={17} className="text-cyan" /> Invite
          </button>
        </div>

        <div className="mx-4 mt-3 flex items-center gap-2 rounded-2xl border border-edge bg-surface px-3">
          <Icon name="search" size={17} className="text-secondary" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search friends by name or ID..."
            className="min-w-0 flex-1 bg-transparent py-2.5 text-[13px] text-white outline-none"
          />
        </div>

        <div className="mx-4 mt-2 flex gap-2">
          {(
            [
              ['ALL', 'All'],
              ['ONLINE', `Online (${online.length})`],
              ['OFFLINE', `Offline (${offline.length})`],
            ] as [Tab, string][]
          ).map(([value, label]) => (
            <button
              key={value}
              type="button"
              onClick={() => setTab(value)}
              className={`flex-1 rounded-xl border px-2 py-1.5 text-[11px] font-bold ${
                tab === value ? 'border-cyan bg-cyan/15 text-cyan' : 'border-edge bg-surface text-secondary'
              }`}
            >
              {label}
            </button>
          ))}
        </div>

        {requests.length > 0 && (
          <div className="mt-3">
            <div className="flex items-center justify-between px-4">
              <p className="text-[12px] font-black uppercase tracking-wide text-white">
                Incoming Requests ({requests.length})
              </p>
              <button
                type="button"
                onClick={() => setRequestsOpen(true)}
                className="text-[11px] font-bold text-cyan"
              >
                View all
              </button>
            </div>
            <div className="mt-1.5 space-y-2 px-4">
              {requests.slice(0, 2).map((req) => (
                <div
                  key={req.requestId}
                  className="flex items-center gap-2.5 rounded-2xl border border-edge bg-surface p-2.5"
                >
                  <Avatar name={req.senderName} url={req.senderAvatarUrl} size={38} />
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-[12.5px] font-bold text-white">{req.senderName}</p>
                    <p className="text-[10px] text-secondary">Wants to be your friend · {req.timestamp}</p>
                  </div>
                  <button
                    type="button"
                    onClick={async () => {
                      if (!user || !profile) return;
                      try {
                        await acceptFriendRequest(user, profile.customUid, req.senderUid);
                        toast('Friend request accepted');
                      } catch (err) {
                        toast(err instanceof Error ? err.message : 'Could not accept request');
                      }
                    }}
                    className="rounded-lg border border-green/50 bg-green/10 px-2 py-1 text-[10px] font-bold text-green"
                  >
                    Accept
                  </button>
                  <button
                    type="button"
                    onClick={async () => {
                      if (!user) return;
                      await rejectFriendRequest(req.senderUid, user.uid);
                      toast('Friend request rejected');
                    }}
                    className="rounded-lg border border-red/50 bg-red/10 px-2 py-1 text-[10px] font-bold text-red"
                  >
                    Reject
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {error && (
          <div className="mx-4 mt-3 rounded-xl border border-red/40 bg-red/10 p-3 text-[11px] leading-relaxed text-red">
            {error}
          </div>
        )}

        <div className="mt-3">
          {loading ? (
            <div className="flex items-center justify-center py-10">
              <Spinner />
            </div>
          ) : filtered.length === 0 ? (
            <EmptyState
              icon="users"
              title={query ? 'No Friends Found' : 'No Friends Yet'}
              description={
                query
                  ? 'Try a different name or UID.'
                  : "Tap 'Add Friend' to connect with players using their unique UID!"
              }
            />
          ) : (
            <div className="space-y-2 px-4 pb-2">
              {tab === 'ALL' ? (
                <>
                  {filteredOnline.length > 0 && (
                    <p className="px-1 pt-1 text-[11px] font-black uppercase tracking-wide text-green">
                      Online Friends ({filteredOnline.length})
                    </p>
                  )}
                  {filteredOnline.map((friend) => (
                    <FriendRow
                      key={friend.authUid}
                      friend={friend}
                      onChat={() => navigate(`/chat/${friend.authUid}`)}
                      onPlay={() => navigate('/ludo')}
                    />
                  ))}

                  {filteredOffline.length > 0 && (
                    <div className="flex items-center justify-between px-1 pt-2">
                      <p className="text-[11px] font-black uppercase tracking-wide text-muted">
                        Offline Friends ({filteredOffline.length})
                      </p>
                      {filteredOffline.length > 3 && (
                        <button
                          type="button"
                          onClick={() => setOfflineExpanded((v) => !v)}
                          className="text-[10px] font-bold text-cyan"
                        >
                          {offlineExpanded ? 'Hide' : 'See All'}
                        </button>
                      )}
                    </div>
                  )}
                  {(offlineExpanded ? filteredOffline : filteredOffline.slice(0, 3)).map((friend) => (
                    <FriendRow
                      key={friend.authUid}
                      friend={friend}
                      onChat={() => navigate(`/chat/${friend.authUid}`)}
                      onPlay={() => navigate('/ludo')}
                    />
                  ))}
                </>
              ) : (
                filtered.map((friend) => (
                  <FriendRow
                    key={friend.authUid}
                    friend={friend}
                    onChat={() => navigate(`/chat/${friend.authUid}`)}
                    onPlay={() => navigate('/ludo')}
                  />
                ))
              )}
            </div>
          )}
        </div>

        <div className="px-4 pb-4">
          <button
            type="button"
            onClick={() => navigate('/friends/all')}
            className="mt-2 flex w-full items-center justify-between rounded-2xl border border-edge bg-surface px-4 py-3 text-[12.5px] font-bold text-white"
          >
            <span className="flex items-center gap-2">
              <Icon name="users" size={16} className="text-cyan" /> My Friends
            </span>
            <Icon name="chevron-right" size={15} className="text-muted" />
          </button>
        </div>

        {/* Add friend sheet */}
        <Sheet open={addOpen} onClose={() => { setAddOpen(false); setFormError(null); setSentTo(null); }} title="Add New Friend">
          {sentTo ? (
            <div className="space-y-3 text-center">
              <div className="mx-auto flex h-14 w-14 items-center justify-center rounded-full border border-green/50 bg-green/10 text-green">
                <Icon name="check-circle" size={26} />
              </div>
              <p className="text-[15px] font-black text-white">Friend Request Sent!</p>
              <p className="text-[12px] text-secondary">Request sent to UID: {sentTo}</p>
              <p className="text-[11px] text-muted">Waiting for their approval.</p>
              <NeonButton
                className="w-full"
                onClick={() => {
                  setSentTo(null);
                  setAddOpen(false);
                }}
              >
                OK
              </NeonButton>
            </div>
          ) : (
            <div className="space-y-3">
              <p className="text-[12px] text-secondary">
                Enter username or player UID (e.g. DGH7QBE2)
              </p>
              <input
                value={targetUid}
                onChange={(e) => setTargetUid(e.target.value)}
                placeholder="Player Name / UID (DGH...)"
                className="w-full rounded-xl border border-edge bg-surfaceLight px-3 py-2.5 text-[13px] text-white outline-none focus:border-cyan"
              />
              {formError && (
                <p className="rounded-xl border border-red/40 bg-red/10 p-2.5 text-[11px] text-red">
                  {formError}
                </p>
              )}
              <NeonButton className="w-full" onClick={() => void handleSend()} disabled={sending}>
                {sending ? <Spinner size={16} /> : 'Send Request'}
              </NeonButton>
            </div>
          )}
        </Sheet>

        {/* Requests sheet */}
        <Sheet open={requestsOpen} onClose={() => setRequestsOpen(false)} title="Friend Requests">
          <p className="mb-2 text-[11.5px] text-secondary">People who want to be your friend</p>
          {requests.length === 0 ? (
            <EmptyState
              icon="bell"
              title="No Pending Requests"
              description="Incoming friend requests will appear here in real time."
            />
          ) : (
            <div className="space-y-2">
              {requests.map((req) => (
                <div
                  key={req.requestId}
                  className="flex items-center gap-2.5 rounded-2xl border border-edge bg-surfaceLight p-2.5"
                >
                  <Avatar name={req.senderName} url={req.senderAvatarUrl} size={40} />
                  <div className="min-w-0 flex-1">
                    <p className="truncate text-[12.5px] font-bold text-white">{req.senderName}</p>
                    <p className="text-[10px] text-secondary">{req.timestamp}</p>
                  </div>
                  <button
                    type="button"
                    onClick={async () => {
                      if (!user || !profile) return;
                      try {
                        await acceptFriendRequest(user, profile.customUid, req.senderUid);
                        toast('Friend request accepted');
                      } catch (err) {
                        toast(err instanceof Error ? err.message : 'Could not accept request');
                      }
                    }}
                    className="rounded-lg border border-green/50 bg-green/10 px-2.5 py-1.5 text-[10px] font-bold text-green"
                  >
                    Accept
                  </button>
                  <button
                    type="button"
                    onClick={async () => {
                      if (!user) return;
                      await rejectFriendRequest(req.senderUid, user.uid);
                      toast('Friend request rejected');
                    }}
                    className="rounded-lg border border-red/50 bg-red/10 px-2.5 py-1.5 text-[10px] font-bold text-red"
                  >
                    Reject
                  </button>
                </div>
              ))}
            </div>
          )}
        </Sheet>

        {/* Invite sheet */}
        <Dialog
          open={inviteOpen}
          onClose={() => setInviteOpen(false)}
          title="Invite Friends"
          footer={
            <>
              <button
                type="button"
                onClick={() => setInviteOpen(false)}
                className="px-3 py-1.5 text-[12px] font-medium text-secondary"
              >
                Close
              </button>
              <NeonButton
                onClick={async () => {
                  const ok = await copyToClipboard(inviteLink);
                  toast(ok ? 'Invite link copied' : 'Could not copy the link');
                }}
              >
                Copy Link
              </NeonButton>
            </>
          }
        >
          Share your unique player link with friends to play together in Devil Game Hub!
          <p className="mt-2 break-all font-bold text-cyan">{inviteLink}</p>
        </Dialog>
      </div>
    </div>
  );
}

function FriendRow({
  friend,
  onChat,
  onPlay,
}: {
  friend: Friend;
  onChat: () => void;
  onPlay: () => void;
}) {
  return (
    <div className="flex items-center gap-2.5 rounded-2xl border border-edge bg-surface p-2.5">
      <div className="relative">
        <Avatar name={friend.name} url={friend.avatarUrl} size={42} />
        <span
          className={`absolute -bottom-0.5 -right-0.5 h-3 w-3 rounded-full border-2 border-surface ${
            friend.isOnline ? 'bg-green' : 'bg-muted'
          }`}
        />
      </div>
      <div className="min-w-0 flex-1">
        <p className="truncate text-[12.5px] font-bold text-white">{friend.name}</p>
        <p
          className={`truncate text-[10px] ${friend.isOnline ? 'text-green' : 'text-muted'}`}
        >
          {friend.currentActivity}
        </p>
        <p className="truncate text-[9.5px] text-muted">UID: {friend.uid}</p>
      </div>
      <button
        type="button"
        onClick={onChat}
        aria-label={`Chat with ${friend.name}`}
        className="flex h-9 w-9 items-center justify-center rounded-xl border border-cyan/40 bg-cyan/10 text-cyan"
      >
        <Icon name="message" size={16} />
      </button>
      <button
        type="button"
        onClick={onPlay}
        className="rounded-xl border border-purple/50 bg-purple/15 px-2.5 py-2 text-[10px] font-bold text-purpleGlow"
      >
        Play Together
      </button>
    </div>
  );
}
