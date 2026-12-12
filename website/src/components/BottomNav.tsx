import { NavLink, useLocation } from 'react-router-dom';
import { Icon, type IconName } from './Icon';
import { useNotifications } from '../store/notifications';

const items: { to: string; label: string; icon: IconName }[] = [
  { to: '/', label: 'Home', icon: 'home' },
  { to: '/friends', label: 'Friends', icon: 'people' },
  { to: '/library', label: 'Games', icon: 'gamepad' },
  { to: '/notifications', label: 'Alerts', icon: 'bell' },
  { to: '/profile', label: 'Profile', icon: 'person' },
];

/** Port of BottomNavBar.kt: pill bar with an elevated central Games button. */
export function BottomNav() {
  const location = useLocation();
  const unread = useNotifications((s) => s.items.filter((n) => !n.isRead).length);

  return (
    <nav className="safe-bottom shrink-0 px-4 pb-1.5 pt-1">
      <div className="relative mx-auto h-[58px] w-full max-w-lg">
        <div className="absolute inset-0 rounded-[29px] border border-edge bg-surface" />
        <div className="relative flex h-full items-center justify-around px-1">
          {items.map((item) => {
            if (item.to === '/library') {
              return <span key={item.to} className="w-[54px]" aria-hidden="true" />;
            }
            const active =
              item.to === '/'
                ? location.pathname === '/'
                : location.pathname.startsWith(item.to);
            return (
              <NavLink
                key={item.to}
                to={item.to}
                className="flex flex-1 flex-col items-center justify-center gap-0.5 py-1"
              >
                <span className="relative">
                  <Icon
                    name={item.icon}
                    size={20}
                    className={active ? 'text-cyan' : 'text-muted'}
                  />
                  {item.to === '/notifications' && unread > 0 && (
                    <span className="absolute -right-1 -top-0.5 h-[7px] w-[7px] rounded-full bg-red" />
                  )}
                </span>
                <span
                  className={`text-[10px] ${active ? 'font-bold text-white' : 'font-medium text-muted'}`}
                >
                  {item.label}
                </span>
              </NavLink>
            );
          })}
        </div>

        <NavLink
          to="/library"
          aria-label="Games library"
          className="absolute bottom-[-6px] left-1/2 flex h-[54px] w-[54px] -translate-x-1/2 items-center justify-center rounded-full border-2 border-cyan bg-gradient-to-br from-purple to-pink shadow-[0_0_18px_rgba(255,0,127,0.55)]"
        >
          <Icon name="gamepad" size={25} className="text-white" />
        </NavLink>
      </div>
    </nav>
  );
}
