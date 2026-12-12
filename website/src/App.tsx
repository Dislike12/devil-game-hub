import { useEffect } from 'react';
import { Navigate, Route, Routes, useLocation } from 'react-router-dom';
import { lazy, Suspense } from 'react';
import { AppShell } from './components/AppShell';
import { LoadingScreen } from './components/ui';
import { Toaster } from './components/ui';
import { useAuth } from './store/auth';
import { useGames } from './store/games';
import { useFriendsSync } from './hooks/useFriendsSync';
import { TEST_MODE } from './lib/testMode';

const Login = lazy(() => import('./screens/Login'));
const Home = lazy(() => import('./screens/Home'));
const Library = lazy(() => import('./screens/Library'));
const Favorites = lazy(() => import('./screens/Favorites'));
const Friends = lazy(() => import('./screens/Friends'));
const MyFriends = lazy(() => import('./screens/MyFriends'));
const Chat = lazy(() => import('./screens/Chat'));
const Notifications = lazy(() => import('./screens/Notifications'));
const Profile = lazy(() => import('./screens/Profile'));
const Settings = lazy(() => import('./screens/Settings'));
const Player = lazy(() => import('./screens/Player'));

function BootGate({ children }: { children: React.ReactNode }) {
  const status = useAuth((s) => s.status);
  const init = useAuth((s) => s.init);
  const loadGames = useGames((s) => s.load);

  useEffect(() => {
    init();
  }, [init]);

  useEffect(() => {
    if (status === 'signedIn') void loadGames();
  }, [status, loadGames]);

  if (status === 'loading') return <LoadingScreen message="Starting Devil Game Hub..." />;
  return <>{children}</>;
}

function RequireAuth({ children }: { children: React.ReactNode }) {
  const status = useAuth((s) => s.status);
  const location = useLocation();

  useFriendsSync();

  // TEMPORARY testing mode: guards are off until VITE_TEST_MODE is set to false.
  if (TEST_MODE) return <>{children}</>;

  if (status !== 'signedIn') {
    return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  }
  return <>{children}</>;
}

function LoginRoute() {
  const status = useAuth((s) => s.status);
  if (TEST_MODE) return <Navigate to="/" replace />;
  if (status === 'signedIn') return <Navigate to="/" replace />;
  return <Login />;
}

export default function App() {
  return (
    <BootGate>
      <Suspense fallback={<LoadingScreen />}>
        <Routes>
          <Route path="/login" element={<LoginRoute />} />

          <Route
            element={
              <RequireAuth>
                <AppShell />
              </RequireAuth>
            }
          >
            <Route path="/" element={<Home />} />
            <Route path="/library" element={<Library />} />
            <Route path="/favorites" element={<Favorites />} />
            <Route path="/friends" element={<Friends />} />
            <Route path="/friends/all" element={<MyFriends />} />
            <Route path="/notifications" element={<Notifications />} />
            <Route path="/profile" element={<Profile />} />
            <Route path="/settings" element={<Settings />} />
          </Route>

          <Route
            path="/chat/:friendUid"
            element={
              <RequireAuth>
                <Chat />
              </RequireAuth>
            }
          />
          <Route
            path="/play/:gameId"
            element={
              <RequireAuth>
                <Player />
              </RequireAuth>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Suspense>
      <Toaster />
    </BootGate>
  );
}
