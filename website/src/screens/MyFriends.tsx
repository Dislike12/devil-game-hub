import { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Avatar, EmptyState, Spinner } from '../components/ui';
import { Icon } from '../components/Icon';
import { useFriends } from '../store/friends';

/** Port of MyFriendsScreen.kt. */
export default function MyFriends() {
  const navigate = useNavigate();
  const { online, offline, loading } = useFriends();
  const [query, setQuery] = useState('');

  const list = useMemo(() => {
    const all = [...online, ...offline];
    const q = query.trim().toLowerCase();
    if (!q) return all;
    return all.filter((f) => f.name.toLowerCase().includes(q) || f.uid.toLowerCase().includes(q));
  }, [online, offline, query]);

  return (
    <div className="flex h-full flex-col bg-void">
      <header className="glass-header safe-top sticky top-0 z-30 flex items-center gap-3 px-3 pb-3 pt-3">
        <button
          type="button"
          onClick={() => navigate(-1)}
          aria-label="Back"
          className="flex h-10 w-10 items-center justify-center rounded-full border border-pink/60 bg-surface text-white"
        >
          <Icon name="arrow-left" size={18} />
        </button>
        <div>
          <p className="text-[16px] font-black text-white">My Friends</p>
          <p className="text-[10.5px] text-secondary">All your gaming friends in one place!</p>
        </div>
      </header>

      <div className="scroll-area flex-1">
        <div className="mx-4 mt-3 flex items-center gap-2 rounded-2xl border border-edge bg-surface px-3">
          <Icon name="search" size={17} className="text-secondary" />
          <input
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search friends by name or UID..."
            className="min-w-0 flex-1 bg-transparent py-2.5 text-[13px] text-white outline-none"
          />
        </div>

        {loading ? (
          <div className="flex justify-center py-10">
            <Spinner />
          </div>
        ) : list.length === 0 ? (
          <EmptyState
            icon="users"
            title="No Friends Found"
            description="Add players using their unique UID to connect and play together!"
          />
        ) : (
          <div className="mt-3 space-y-2 px-4 pb-6">
            {list.map((friend) => (
              <button
                key={friend.authUid}
                type="button"
                onClick={() => navigate(`/chat/${friend.authUid}`)}
                className="flex w-full items-center gap-3 rounded-2xl border border-edge bg-surface p-3 text-left"
              >
                <div className="relative">
                  <Avatar name={friend.name} url={friend.avatarUrl} size={42} />
                  <span
                    className={`absolute -bottom-0.5 -right-0.5 h-3 w-3 rounded-full border-2 border-surface ${
                      friend.isOnline ? 'bg-green' : 'bg-muted'
                    }`}
                  />
                </div>
                <div className="min-w-0 flex-1">
                  <p className="truncate text-[13px] font-bold text-white">{friend.name}</p>
                  <p className={`text-[10.5px] ${friend.isOnline ? 'text-green' : 'text-muted'}`}>
                    {friend.currentActivity}
                  </p>
                </div>
                <Icon name="message" size={17} className="text-cyan" />
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
