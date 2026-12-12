import { Suspense, useEffect } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { BottomNav } from './BottomNav';
import { LoadingScreen } from './ui';
import { TEST_MODE } from '../lib/testMode';

/**
 * Full-screen mobile shell: the window never scrolls, only inner scroll areas.
 * Android back navigation maps to the browser history stack.
 */
export function AppShell() {
  const location = useLocation();

  useEffect(() => {
    // Keep the scroll container at the top on screen change, like Compose navigation.
    document.querySelectorAll('.scroll-area').forEach((el) => {
      el.scrollTop = 0;
    });
  }, [location.pathname]);

  return (
    <div className="flex h-[100dvh] w-full flex-col overflow-hidden bg-void">
      {TEST_MODE && (
        <div className="shrink-0 border-b border-amber/40 bg-amber/10 px-3 py-1 text-center text-[9px] font-bold tracking-wide text-amber">
          TEST MODE · login is off · account, friends and chat data need a real login
        </div>
      )}
      <div className="min-h-0 flex-1">
        <Suspense fallback={<LoadingScreen />}>
          <Outlet />
        </Suspense>
      </div>
      <BottomNav />
    </div>
  );
}
