export type Orientation = 'portrait' | 'landscape' | 'any';

/** Mirrors com.devilgamehub.data.model.Game */
export interface Game {
  id: string;
  title: string;
  description: string;
  category: string;
  thumbnailUrl: string;
  gameUrl: string;
  assetPath?: string;
  type?: string;
  isFeatured?: boolean;
  isPopular?: boolean;
  rating?: number;
  playsCount?: number;
  orientation?: Orientation | string;
  version?: number;
  tags?: string[];
  /** Extra filters this game appears under (e.g. Board + Multiplayer). */
  categories?: string[];
  /** Native games: neon accent colour, card art key and icon. */
  accent?: string;
  art?: string;
  icon?: string;
  native?: boolean;
  /** Remote-catalog only: hide a game without deleting it. */
  enabled?: boolean;
  isFavorite?: boolean;
  lastPlayedTimestamp?: number;
}

/** Mirrors com.devilgamehub.data.model.Friend */
export interface Friend {
  uid: string; // custom UID e.g. DGH84050
  authUid: string;
  name: string;
  avatarUrl: string;
  isOnline: boolean;
  currentActivity: string;
}

/** Mirrors com.devilgamehub.data.model.FriendRequest */
export interface FriendRequest {
  requestId: string;
  senderUid: string;
  senderName: string;
  senderAvatarUrl: string;
  timestamp: string;
  createdAt: number;
}

/** Mirrors com.devilgamehub.data.model.ChatMessage */
export interface ChatMessage {
  messageId: string;
  senderUid: string;
  senderName: string;
  text: string;
  timestamp: number;
  isSeen: boolean;
}

export interface UserProfile {
  uid: string;
  customUid: string;
  displayName: string;
  email: string;
  photoUrl: string;
}

export type NotificationType =
  | 'FRIEND_REQUEST'
  | 'GAME_UPDATE'
  | 'DAILY_REWARD'
  | 'NEW_EVENT'
  | 'LEADERBOARD_UPDATE'
  | 'ANNOUNCEMENT';

export type NotificationCategory = 'ALL' | 'FRIENDS' | 'GAMES' | 'UPDATES' | 'SYSTEM';

/** Mirrors com.devilgamehub.data.model.AppNotification */
export interface AppNotification {
  id: string;
  title: string;
  message: string;
  subtitle?: string;
  timestamp: string;
  type: NotificationType;
  category: NotificationCategory;
  isRead: boolean;
  actionText?: string;
  gameId?: string;
  senderUid?: string;
}

export interface Prefs {
  isDarkMode: boolean;
  soundEnabled: boolean;
  bgMusicEnabled: boolean;
  language: string;
  autoRotateEnabled: boolean;
  hapticFeedbackEnabled: boolean;
  fastLoadingEnabled: boolean;
  accentTheme: string;
  fullScreenEnabled: boolean;
  pushNotificationsEnabled: boolean;
  gameUpdatesEnabled: boolean;
  eventsRewardsEnabled: boolean;
  autoUpdateGamesEnabled: boolean;
  gameBoostEnabled: boolean;
  downloadLocation: string;
  favoriteIds: string[];
  mutedGameIds: string[];
  recentlyPlayedMap: Record<string, number>;
}

/** Mirrors com.devilgamehub.data.model.Category */
export interface Category {
  id: string;
  name: string;
  iconName: string;
  colorHex: string;
}
