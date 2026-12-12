# DEVIL GAME HUB — Migration Report

Android project audited: `app/src/main/java/com/devilgamehub/**` (81 Kotlin files), plus
`assets/games.json`, `assets/games/*`, `app/google-services.json`, `app/build.gradle.kts`.
New code lives only in `website/`. No Android file was modified or deleted.

## Backend reused (unchanged)

Firebase project `devil-game-hub`, Asia RTDB
`https://devil-game-hub-default-rtdb.asia-southeast1.firebasedatabase.app`.

Firestore paths read/written by the web app, identical to the Android app:

| Path | Purpose |
| --- | --- |
| `users/{authUid}` | profile, `customUid`, presence mirror |
| `publicProfiles/{authUid}` | public name/photo/presence |
| `users_by_custom_uid/{customUid}` | UID lookup for friend requests |
| `friendRequests/{senderUid}_{receiverUid}` | pending / accepted / rejected |
| `friends/{authUid}/user_friends/{friendAuthUid}` | friend list |
| `friendships/{a}_{b}` | accepted friendship record |
| `conversations/{sortedUids}` + `/messages/{msgId}` | app-wide chat (authoritative) |

Realtime Database paths:

| Path | Purpose |
| --- | --- |
| `status/{authUid}` | `isOnline`, `currentGameTitle`, `lastSeen` + `onDisconnect` |
| `friend_requests/{receiver}/{sender}` | request mirror |
| `friends/{uid}/{friendUid}` | friend mirror |
| `chats/{conversationId}/messages/{msgId}` | chat mirror / offline fallback |
| `ludo_room_chats/{roomId}` | Ludo room chat |

Custom UID logic is preserved exactly: `/^DGH/` + last 6 characters of the auth UID in
upper case, or the stored `customUid` when present.

## Feature matrix

| Android screen / feature | Web equivalent | Status |
| --- | --- | --- |
| `LoginScreen` + `LoginViewModel` + `GoogleAuthManager` | `src/screens/Login.tsx`, `src/store/auth.ts` | Migrated. Google sign-in (popup on web, redirect in WebView), session restore, logout, 3-step post-login animation |
| `HomeScreen` (header, featured carousel, recently played, popular grid, detail sheet) | `src/screens/Home.tsx` | Migrated |
| `LibraryScreen` (search, sort, shortcuts, categories, featured banner, 3-col grid, empty state) | `src/screens/Library.tsx` | Migrated |
| `LibraryViewModel` sort/filter | `src/screens/Library.tsx` | Migrated |
| `FavoritesScreen` + `FavoritesViewModel` | `src/screens/Favorites.tsx` | Migrated (favorites + recently played) |
| `FriendsScreen` (search, online/offline, add friend, invite, requests, accept/reject, sent confirmation) | `src/screens/Friends.tsx` | Migrated |
| `MyFriendsScreen` | `src/screens/MyFriends.tsx` | Migrated |
| `FriendsRepository` (custom UID, presence listeners, profile listeners) | `src/services/friends.ts` | Migrated |
| `PresenceManager` (RTDB presence, onDisconnect, game title, logout offline) | `src/services/presence.ts` | Migrated |
| `ChatScreen` + `ChatViewModel` + `ChatRepository` (real-time messages, seen ticks, select, copy, delete for me/everyone) | `src/screens/Chat.tsx`, `src/services/chat.ts` | Migrated |
| `NotificationsScreen` + `NotificationsViewModel` | `src/screens/Notifications.tsx`, `src/store/notifications.ts` | Migrated with caveats (below) |
| `ProfileScreen` + `ProfileViewModel` (avatar, UID copy, level/XP, stats, 8 menu items, edit name, sign out) | `src/screens/Profile.tsx` | Migrated |
| `SettingsScreen` + `SettingsViewModel` (account, appearance, notifications, gameplay, clear cache, delete account, about, help, logout) | `src/screens/Settings.tsx`, `src/store/prefs.ts` | Migrated |
| `AuthRepository.deleteAccount` (profiles, requests, friendships, friend lists, conversations, RTDB nodes, auth user) | `src/store/auth.ts` + `src/services/friends.ts` | Migrated; re-auth handled by asking the user to sign in again |
| `GameRepository` + `LocalGameProvider` + `games.json` | `src/services/games.ts`, `src/store/games.ts`, `public/games.json` | Migrated and extended with a remote catalog |
| `GamePlayerScreen` + `CustomWebView` | `src/screens/Player.tsx` | Migrated to an iframe with loading, error, reload, mute, orientation, external open |
| `GameDetailBottomSheet` | `src/components/GameDetailSheet.tsx` | Migrated |
| `LudoMenuScreen` | `src/games/ludo/LudoMenu.tsx` | Migrated |
| `LudoOnlineSelectionScreen` | `src/games/ludo/LudoOnline.tsx` | Migrated (see honesty note) |
| `LudoPlayWithFriendsScreen` | `src/games/ludo/LudoFriends.tsx` | Migrated |
| `LudoGameScreen` + `LudoViewModel` + `LudoGameEngine` (rules, dice, capture, bonus roll, winner) | `src/games/ludo/LudoGame.tsx`, `engine.ts`, `LudoBoard.tsx` | Migrated (rules are a line-by-line port) |
| `LudoRoomChatRepository` | `src/games/ludo/roomChat.ts` | Migrated, without the seeded fake messages |

## Honest limitations found in the original app

1. **Notifications had no data source.** `NotificationRepository` starts with an empty list
   and nothing in the Android app ever adds an item, so the screen was always in its empty
   state. On the web the list is persisted in `localStorage`, and a
   `FRIEND_REQUEST` notification (an existing type that was unused) is created for each live
   incoming request. Unread state is not synced between devices.
2. **Ludo "Play Online" was not networked.** `LudoViewModel` creates a local engine state;
   bots fill the other seats. The web build reproduces exactly that and says so on the
   selection screen. No fake online lobby was invented.
3. **Ludo room chat is not a real room system.** The Android repository listens to
   `ludo_room_chats/{roomId}` but always seeds four hardcoded messages
   (`populateDefaultRoomMessages`) instead of using real room membership. The web version
   uses the same RTDB path with real messages only — no seeded dummy data.
4. **The Ludo board renders only four yards and the dice** (`LudoBoard.kt` has no track).
   That visual is reproduced; a pawn-status row under the board was added so every move is
   visible and playable.
5. **"Play with Friends" was local, not networked** — friends are added to the same device
   game. Preserved.
6. **`getOrCreateSequentialCustomUid` is not sequential** — it derives `DGH` + last 6 chars.
   The web port keeps that behaviour so existing users keep their IDs.
7. **The Android login animation is 9 seconds long** by design (3 × 3 s). The web keeps the
   three named steps and checkmarks but shortens the hold to about 1.6 s total.
8. **Leaving a chat deletes seen messages** (`deleteChatMessagesOnExit`). This is existing
   behaviour and is preserved; it runs only on the in-app back button, never on a page
   refresh, and it is the reason messages can disappear after a conversation ends.

## Behavioural notes / small safe changes

- Profile writes use `setDoc(..., { merge: true })` instead of `set()`, so a web login does
  not wipe extra Firestore fields. All field names and values are unchanged.
- The game catalog adds `enabled`; a disabled game is filtered out of the library.
- `game_ludo` in `public/games.json` points to the in-app `/ludo` route; `Player` redirects
  there instead of framing it.
- Browser notifications use the Notification API with explicit permission and say so in the
  UI. No service worker or push subscription is claimed.

## Not verified (needs your Firebase project and a device)

- Real Google sign-in, Firestore/RTDB reads and writes, rules, and friend flows must be
  checked with your Firebase project. There is no test account in this environment.
- Third-party iframe embedding may be refused by the host's security headers.
- Android WebView packaging is not part of this repository; the notes above and the README
  describe what the wrapper must do.
