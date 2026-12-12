# DEVIL GAME HUB — Web Edition

Mobile-first web conversion of the existing DEVIL GAME HUB Android app (Jetpack Compose,
Firebase Auth + Firestore + Realtime Database). It uses the **same Firebase project**
(`devil-game-hub`) and the same collections and document shapes.

## Run

```bash
cd website
npm install
npm run dev      # http://127.0.0.1:5173
npm run build    # production build into dist/
npm run preview  # preview the production build
```

## Temporary test mode (login off)

`VITE_TEST_MODE=true` in `website/.env` skips the login screen and lets you open every
screen without a Google account. A thin amber bar marks every screen. The test session is
local (`DGHTEST1`); it is not a Firebase user.

Restore the login: set `VITE_TEST_MODE=false` (or delete the line), then restart
`npm run dev`. No authentication code was removed.

In test mode, Firestore and Realtime Database rules still apply. Screens that read real
user data show empty states or a permission error: friends, chats, friend requests, live
presence, profile writes, account deletion, and Ludo room chat.

## Configuration

All configuration is read from environment variables (see `.env.example`). `.env` is
committed with public client values taken from `app/google-services.json`; these are
client identifiers, not secrets. Never add service-account keys or admin credentials.

| Variable | Purpose |
| --- | --- |
| `VITE_FIREBASE_API_KEY` | Web API key of the existing Firebase project |
| `VITE_FIREBASE_AUTH_DOMAIN` | `<project>.firebaseapp.com` |
| `VITE_FIREBASE_PROJECT_ID` | `devil-game-hub` |
| `VITE_FIREBASE_STORAGE_BUCKET` | Storage bucket |
| `VITE_FIREBASE_MESSAGING_SENDER_ID` | Sender id (`553954180567`) |
| `VITE_FIREBASE_APP_ID` | **Add this**: register a Web App in Firebase Console → Project settings → Your apps |
| `VITE_FIREBASE_DATABASE_URL` | Asia Realtime Database URL used by the Android app |
| `VITE_GAME_CATALOG_URL` | Optional remote game catalog (Cloudflare Pages or any static host) |
| `VITE_GOOGLE_WEB_CLIENT_ID` | Google OAuth Web client id (already present in the Android config) |

### Firebase console steps for web sign-in

1. Register a **Web App** in the same Firebase project and copy its `appId` into `.env`.
2. Authentication → Sign-in method → **Google** must be enabled (it already is for Android).
3. Authentication → Settings → **Authorized domains**: add your Cloudflare Pages domain
   (`<project>.pages.dev`) and `localhost` for development. `localhost` is allowed by default.
4. Make sure Firestore/RTDB rules allow signed-in users to read and write the paths listed
   in `MIGRATION_REPORT.md`. Do **not** relax rules to "allow all"; use the existing
   authenticated-user rules.

### Setup check

The login screen has a **Firebase setup check**. It lists every missing value in `.env` and
every console step, with a button that opens the correct Firebase console page. It also
saves the last real sign-in error and shows what to fix. Use **Run live check** to send one
request to Firebase: it tests the API key and the Google provider without signing in.
The check never reads secrets and never changes your project.

## Game catalog and remote hosting

The library is not hardcoded. It loads a JSON catalog:

- `VITE_GAME_CATALOG_URL` when set (for example `https://games.example.com/catalog.json`).
- otherwise the bundled `public/games.json`.
- on network failure it falls back to the last cached catalog in `localStorage`.

Catalog entry:

```json
{
  "id": "game_id", "title": "Title", "description": "...",
  "category": "Arcade", "thumbnailUrl": "https://...",
  "gameUrl": "https://hosted-game.example.com/index.html",
  "type": "html5", "isFeatured": true, "isPopular": true,
  "rating": 4.8, "playsCount": 12000,
  "orientation": "portrait", "version": 1,
  "tags": ["Arcade"], "enabled": true
}
```

Games hosted on Cloudflare Pages work the same way: publish the game, put its public URL
in `gameUrl`, and add or update the catalog. No rebuild of the app is needed.
Bundled first-party games live in `public/games/<name>/index.html` and use a relative
`gameUrl`. `assetPath` from the Android catalog is also supported.

Note: some third-party hosts send `X-Frame-Options`/CSP headers that block embedding in a
browser iframe. The player shows an "Open it in a new tab" fallback for those games.

## Cloudflare deployment

Cloudflare account id: `7df79c9183226f48f57683dc3dee499b`.

### Option A — Workers with static assets (config is in the repo)

The root `wrangler.jsonc` serves `website/dist` and sends unknown paths to the SPA
fallback. Deploy from the repository root:

```bash
cd website && npm ci && npm run build
cd .. && npx wrangler deploy
```

To build on every push, connect the repository in the Cloudflare dashboard →
Workers & Pages → Create → Workers → Connect to Git. Use:

- Root directory: `/`
- Build command: `cd website && npm ci && npm run build`
- Deploy command: `npx wrangler deploy`

### Option B — Pages (build settings are in the dashboard)

1. Push the repository to Git.
2. Cloudflare Pages → Create project → connect the repository.
3. Build command: `npm run build`, build output directory: `dist`, root directory: `website`.
4. Add the `VITE_*` variables under Settings → Environment variables.
5. `public/_redirects` already contains the SPA fallback (`/*  /index.html  200`).

Do not run both options for the same hostname. Pick one project.

## Android WebView notes

- Sign-in automatically uses `signInWithRedirect` inside a WebView (`; wv)` user agent),
  because popups are not supported there. The Android wrapper must keep the same WebView
  instance for the redirect to return, allow third-party cookies for the auth domain, and
  use a custom scheme or `WebViewClient` that keeps Firebase auth URLs inside the WebView.
- Back navigation uses the browser history stack, so the Android back button should call
  `webView.canGoBack() ? webView.goBack() : super.onBackPressed()`.
- The app never reloads on orientation change (dynamic viewport units, no fixed heights).
- `screen.orientation.lock()` is attempted for landscape games and silently skipped when
  the WebView does not support it.
- Microphone/camera/gamepad permissions are requested through the `allow` attribute on the
  game frame; the Android wrapper must forward `onPermissionRequest` in its `WebChromeClient`.

## Project structure

```
website/
  public/games.json        bundled game catalog
  public/games/             first-party hosted games (copied from Android assets)
  src/firebase.ts          Firebase initialisation (env driven)
  src/services/            users, friends, presence, chat, games
  src/store/               auth, prefs, friends, notifications, games (Zustand)
  src/screens/             auth, home, library, favorites, friends, chat,
                           notifications, profile, settings, player
  src/games/ludo/          isolated Ludo module (engine, board, menus, room chat)
  src/components/          shared UI (header, bottom nav, cards, sheets)
  MIGRATION_REPORT.md      feature-by-feature conversion report
```
