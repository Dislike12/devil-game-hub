/**
 * Browser notifications. Only used when the Notification API exists AND the
 * user granted permission. No service worker is registered, so this covers
 * foreground alerts only — it does not claim background push support.
 */
export function browserNotificationsSupported(): boolean {
  return typeof window !== 'undefined' && 'Notification' in window;
}

export function notificationPermission(): NotificationPermission | 'unsupported' {
  if (!browserNotificationsSupported()) return 'unsupported';
  return Notification.permission;
}

export async function requestNotificationPermission(): Promise<boolean> {
  if (!browserNotificationsSupported()) return false;
  try {
    const result = await Notification.requestPermission();
    return result === 'granted';
  } catch {
    return false;
  }
}

export function showBrowserNotification(title: string, body: string) {
  if (!browserNotificationsSupported() || Notification.permission !== 'granted') return;
  try {
    new Notification(title, { body, tag: title + body });
  } catch {
    /* some WebViews block the constructor */
  }
}
