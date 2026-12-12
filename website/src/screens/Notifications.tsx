import { useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { GlassHeader } from '../components/GlassHeader';
import { Dialog, EmptyState, toast } from '../components/ui';
import { Icon, type IconName } from '../components/Icon';
import { useNotifications } from '../store/notifications';
import { useAuth } from '../store/auth';
import { acceptFriendRequest, rejectFriendRequest } from '../services/friends';
import { useFriends } from '../store/friends';
import {
  notificationPermission,
  requestNotificationPermission,
} from '../lib/browserNotify';
import type { AppNotification, NotificationCategory, NotificationType } from '../types';

const CATEGORIES: { id: NotificationCategory; label: string }[] = [
  { id: 'ALL', label: 'All' },
  { id: 'FRIENDS', label: 'Friends' },
  { id: 'GAMES', label: 'Games' },
  { id: 'UPDATES', label: 'Updates' },
  { id: 'SYSTEM', label: 'System' },
];

const TYPE_ICON: Record<NotificationType, { icon: IconName; color: string }> = {
  FRIEND_REQUEST: { icon: 'people', color: 'text-cyan' },
  GAME_UPDATE: { icon: 'refresh', color: 'text-purpleGlow' },
  DAILY_REWARD: { icon: 'gift', color: 'text-amber' },
  NEW_EVENT: { icon: 'trophy', color: 'text-pink' },
  LEADERBOARD_UPDATE: { icon: 'chart', color: 'text-green' },
  ANNOUNCEMENT: { icon: 'bell', color: 'text-blue' },
};

/** Port of NotificationsScreen.kt. */
export default function Notifications() {
  const navigate = useNavigate();
  const { user, profile } = useAuth();
  const items = useNotifications((s) => s.items);
  const markAsRead = useNotifications((s) => s.markAsRead);
  const remove = useNotifications((s) => s.remove);
  const restore = useNotifications((s) => s.restore);
  const clearAll = useNotifications((s) => s.clearAll);
  const requests = useFriends((s) => s.requests);
  const [category, setCategory] = useState<NotificationCategory>('ALL');
  const [undoItem, setUndoItem] = useState<AppNotification | null>(null);
  const [clearOpen, setClearOpen] = useState(false);
  const [permission, setPermission] = useState(notificationPermission());

  const filtered = useMemo(
    () => (category === 'ALL' ? items : items.filter((n) => n.category === category)),
    [items, category],
  );

  const unread = items.filter((n) => !n.isRead).length;

  useEffect(() => {
    if (!undoItem) return;
    const timer = window.setTimeout(() => setUndoItem(null), 4000);
    return () => window.clearTimeout(timer);
  }, [undoItem]);

  function handleDelete(item: AppNotification) {
    const result = remove(item.id);
    if (result) setUndoItem(result.item);
  }

  function handleOpen(item: AppNotification) {
    markAsRead(item.id);
    if (item.senderUid) {
      navigate('/friends');
      return;
    }
    if (item.gameId) {
      navigate(`/play/${item.gameId}`);
    }
  }

  return (
    <div className="flex h-full flex-col bg-void">
      <div className="scroll-area flex-1">
        <GlassHeader onProfileClick={() => navigate('/profile')} />

        <div className="mx-4 mt-3 rounded-[22px] border border-amber/40 bg-gradient-to-br from-[#2A1F05] to-[#140D1F] p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-[20px] font-black text-white">Notifications</p>
              <p className="text-[11px] text-secondary">
                Stay updated with your games, friends and events!
              </p>
            </div>
            <span className="flex h-10 w-10 items-center justify-center rounded-full bg-amber/20 text-amber">
              <Icon name="bell" size={20} />
            </span>
          </div>
          <div className="mt-3 flex items-center gap-2 text-[10.5px] font-semibold">
            <span className="rounded-lg bg-void/60 px-2 py-1 text-cyan">{unread} unread</span>
            <span className="rounded-lg bg-void/60 px-2 py-1 text-secondary">{items.length} total</span>
            {items.some((n) => !n.isRead) && (
              <button
                type="button"
                onClick={() => useNotifications.getState().markAllAsRead()}
                className="rounded-lg border border-cyan/40 px-2 py-1 text-cyan"
              >
                Mark all read
              </button>
            )}
            <button
              type="button"
              onClick={async () => {
                if (permission === 'unsupported') {
                  toast('Browser notifications are not available here');
                  return;
                }
                if (permission === 'granted') {
                  toast('Browser alerts are already enabled');
                  return;
                }
                const granted = await requestNotificationPermission();
                setPermission(notificationPermission());
                toast(granted ? 'Browser alerts enabled' : 'Browser alerts were not allowed');
              }}
              className="ml-auto rounded-lg border border-edge px-2 py-1 text-secondary"
            >
              {permission === 'granted' ? 'Alerts on' : 'Enable alerts'}
            </button>
          </div>
        </div>

        <div className="scroll-x mt-3 flex gap-2 px-4 pb-1">
          {CATEGORIES.map((cat) => (
            <button
              key={cat.id}
              type="button"
              onClick={() => setCategory(cat.id)}
              className={`shrink-0 rounded-full border px-3.5 py-1.5 text-[11px] font-bold ${
                category === cat.id
                  ? 'border-cyan bg-cyan/15 text-cyan'
                  : 'border-edge bg-surface text-secondary'
              }`}
            >
              {cat.label}
            </button>
          ))}
        </div>

        {filtered.length === 0 ? (
          <EmptyState
            icon="bell"
            title="No Notifications"
            description="You're all caught up! Check back later."
          />
        ) : (
          <div className="mt-3 space-y-2 px-4 pb-4">
            {filtered.map((item) => {
              const meta = TYPE_ICON[item.type] ?? TYPE_ICON.ANNOUNCEMENT;
              const isRequest =
                item.type === 'FRIEND_REQUEST' &&
                requests.some((r) => r.senderUid === item.senderUid);
              return (
                <div
                  key={item.id}
                  className={`rounded-2xl border p-3 ${
                    item.isRead ? 'border-edge bg-surface' : 'border-cyan/40 bg-cyan/[0.06]'
                  }`}
                >
                  <button
                    type="button"
                    onClick={() => handleOpen(item)}
                    className="flex w-full items-start gap-2.5 text-left"
                  >
                    <span
                      className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-surfaceLight ${meta.color}`}
                    >
                      <Icon name={meta.icon} size={17} />
                    </span>
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-1.5">
                        <p className="truncate text-[12.5px] font-bold text-white">{item.title}</p>
                        {!item.isRead && <span className="h-1.5 w-1.5 shrink-0 rounded-full bg-red" />}
                      </div>
                      <p className="mt-0.5 text-[11.5px] leading-snug text-secondary">{item.message}</p>
                      <p className="mt-1 text-[9.5px] text-muted">
                        {item.subtitle ? `${item.subtitle} · ` : ''}
                        {item.timestamp}
                      </p>
                    </div>
                  </button>

                  <div className="mt-2 flex items-center justify-end gap-2">
                    {isRequest && (
                      <>
                        <button
                          type="button"
                          onClick={async () => {
                            if (!user || !profile || !item.senderUid) return;
                            try {
                              await acceptFriendRequest(user, profile.customUid, item.senderUid);
                              markAsRead(item.id);
                              toast('Friend request accepted');
                            } catch (err) {
                              toast(err instanceof Error ? err.message : 'Could not accept request');
                            }
                          }}
                          className="rounded-lg border border-green/50 bg-green/10 px-2.5 py-1 text-[10px] font-bold text-green"
                        >
                          Accept
                        </button>
                        <button
                          type="button"
                          onClick={async () => {
                            if (!user || !item.senderUid) return;
                            await rejectFriendRequest(item.senderUid, user.uid);
                            markAsRead(item.id);
                            toast('Friend request rejected');
                          }}
                          className="rounded-lg border border-red/50 bg-red/10 px-2.5 py-1 text-[10px] font-bold text-red"
                        >
                          Reject
                        </button>
                      </>
                    )}
                    <button
                      type="button"
                      onClick={() => handleDelete(item)}
                      className="rounded-lg border border-edge px-2.5 py-1 text-[10px] font-bold text-secondary"
                    >
                      Delete
                    </button>
                  </div>
                </div>
              );
            })}

            <button
              type="button"
              onClick={() => setClearOpen(true)}
              className="mt-1 w-full rounded-xl border border-red/40 bg-red/10 py-2.5 text-[11.5px] font-bold text-red"
            >
              Clear All Notifications
            </button>
          </div>
        )}
      </div>

      {undoItem && (
        <div className="pointer-events-none absolute inset-x-0 bottom-24 z-40 flex justify-center px-6">
          <div className="pointer-events-auto flex items-center gap-3 rounded-xl border border-edge bg-surface px-4 py-2.5 text-[12px] text-white shadow-lg">
            Notification deleted
            <button
              type="button"
              onClick={() => {
                restore(undoItem, 0);
                setUndoItem(null);
              }}
              className="font-bold text-cyan"
            >
              UNDO
            </button>
          </div>
        </div>
      )}

      <Dialog
        open={clearOpen}
        onClose={() => setClearOpen(false)}
        title="Clear All Notifications?"
        footer={
          <>
            <button
              type="button"
              onClick={() => setClearOpen(false)}
              className="px-2 py-1.5 text-[12px] text-secondary"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={() => {
                clearAll();
                setClearOpen(false);
                toast('All notifications cleared');
              }}
              className="rounded-lg px-3 py-1.5 text-[12px] font-bold text-red"
            >
              Clear All
            </button>
          </>
        }
      >
        Are you sure you want to delete all notifications? This action cannot be undone.
      </Dialog>
    </div>
  );
}
