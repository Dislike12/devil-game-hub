/**
 * Firebase sign-in setup check.
 *
 * The browser cannot read the Firebase console, so this module combines:
 *  - values from the .env file (what the app will actually use),
 *  - the current page address (what Firebase must authorise),
 *  - the last real sign-in error saved by the auth store.
 *
 * It then says exactly what to change and where, so a failure is never silent.
 */

import { firebaseConfig, GOOGLE_WEB_CLIENT_ID } from '../firebase';

const FAILURE_KEY = 'dgh_auth_setup_failure_v1';

export type SetupLevel = 'ok' | 'todo' | 'check';

export interface SetupAction {
  label: string;
  url: string;
}

export interface SetupItem {
  id: string;
  level: SetupLevel;
  title: string;
  detail: string;
  action?: SetupAction;
  /** Text the user can copy with one tap (for example the current domain). */
  copy?: string;
  blocking?: boolean;
}

export interface SetupReport {
  items: SetupItem[];
  todo: SetupItem[];
  ready: boolean;
  projectId: string;
  origin: string;
  host: string;
}

export interface AuthFailure {
  code: string;
  message: string;
  at: number;
  origin: string;
}

export interface LiveCheck {
  level: 'ok' | 'todo';
  title: string;
  detail: string;
  action?: SetupAction;
}

const maskKey = (key: string) =>
  key.length > 12 ? `${key.slice(0, 6)}...${key.slice(-4)}` : key;

export function consoleLink(path = ''): string {
  const projectId = firebaseConfig.projectId;
  if (!projectId) return 'https://console.firebase.google.com/';
  return `https://console.firebase.google.com/project/${projectId}/${path}`;
}

export const CONSOLE = {
  webApps: 'settings/general',
  providers: 'authentication/providers',
  domains: 'authentication/settings',
};

/* ----------------------------- saved failures ----------------------------- */

export function recordAuthFailure(code: string, message: string): void {
  try {
    const failure: AuthFailure = {
      code: code || 'unknown',
      message,
      at: Date.now(),
      origin: typeof window === 'undefined' ? '' : window.location.origin,
    };
    localStorage.setItem(FAILURE_KEY, JSON.stringify(failure));
  } catch {
    /* storage can be blocked; the check still works without it */
  }
}

export function readAuthFailure(): AuthFailure | null {
  try {
    const raw = localStorage.getItem(FAILURE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as AuthFailure;
    if (!parsed || typeof parsed.code !== 'string') return null;
    return parsed;
  } catch {
    return null;
  }
}

export function clearAuthFailure(): void {
  try {
    localStorage.removeItem(FAILURE_KEY);
  } catch {
    /* ignore */
  }
}

function fixForFailure(failure: AuthFailure): { detail: string; action?: SetupAction } {
  const code = failure.code;
  if (code === 'auth/unauthorized-domain') {
    return {
      detail: `Firebase blocked sign-in from ${failure.origin || 'this site'}. Open Authentication → Settings → Authorized domains, add this exact host, then reload.`,
      action: { label: 'Open Authorized domains', url: consoleLink(CONSOLE.domains) },
    };
  }
  if (code === 'auth/operation-not-allowed' || code === 'auth/configuration-not-found') {
    return {
      detail:
        'Google is not enabled as a sign-in provider for this project, or it is disabled for web apps. Turn Google on for this project.',
      action: { label: 'Open Sign-in method', url: consoleLink(CONSOLE.providers) },
    };
  }
  if (
    code === 'auth/invalid-api-key' ||
    code === 'auth/app-not-authorized' ||
    code === 'auth/invalid-app-credential' ||
    code === 'auth/invalid-api-key-length'
  ) {
    return {
      detail:
        'The API key or the Web App ID does not match the Firebase project. Copy both values again from Project settings → General → Your apps.',
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
    };
  }
  if (code === 'auth/popup-blocked' || code === 'auth/cancelled-popup-request') {
    return {
      detail:
        'The browser blocked the Google popup. Allow popups for this site, or open the site in a normal browser tab.',
    };
  }
  if (code === 'auth/network-request-failed') {
    return {
      detail: 'The browser could not reach Firebase. Check the connection, a proxy, or a content blocker.',
    };
  }
  return {
    detail: `Firebase returned "${failure.message || code}". Check the console items below, then try again.`,
  };
}

/* -------------------------------- the check -------------------------------- */

export function checkFirebaseSetup(): SetupReport {
  const projectId = (firebaseConfig.projectId ?? '') as string;
  const apiKey = (firebaseConfig.apiKey ?? '') as string;
  const appId = (firebaseConfig.appId ?? '') as string;
  const authDomain = (firebaseConfig.authDomain ?? '') as string;
  const databaseURL = (firebaseConfig.databaseURL ?? '') as string;
  const storageBucket = (firebaseConfig.storageBucket ?? '') as string;
  const senderId = (firebaseConfig.messagingSenderId ?? '') as string;
  const origin = typeof window === 'undefined' ? '' : window.location.origin;
  const host = typeof window === 'undefined' ? '' : window.location.hostname;

  const items: SetupItem[] = [];

  const failure = readAuthFailure();
  if (failure) {
    const fix = fixForFailure(failure);
    items.push({
      id: 'last-failure',
      level: 'todo',
      title: `Last sign-in failed: ${failure.code}`,
      detail: fix.detail,
      action: fix.action,
      blocking: true,
    });
  }

  /* project */
  if (!projectId) {
    items.push({
      id: 'project',
      level: 'todo',
      title: 'Project ID is missing',
      detail: 'Add VITE_FIREBASE_PROJECT_ID=devil-game-hub to website/.env, then restart the dev server.',
      blocking: true,
    });
  } else {
    items.push({
      id: 'project',
      level: 'ok',
      title: `Project: ${projectId}`,
      detail: 'VITE_FIREBASE_PROJECT_ID is set.',
    });
  }

  /* api key */
  if (!apiKey) {
    items.push({
      id: 'api-key',
      level: 'todo',
      title: 'Web API key is missing',
      detail:
        'Copy the Web API key from Project settings → General → Your apps into VITE_FIREBASE_API_KEY, then restart the dev server.',
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
      blocking: true,
    });
  } else if (!/^AIza[0-9A-Za-z_-]{20,}$/.test(apiKey)) {
    items.push({
      id: 'api-key',
      level: 'check',
      title: 'Web API key looks unusual',
      detail: `Value: ${maskKey(apiKey)}. A Firebase web key starts with "AIza". Copy it again from Project settings → General.`,
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
    });
  } else {
    items.push({
      id: 'api-key',
      level: 'ok',
      title: 'Web API key is set',
      detail: `Value: ${maskKey(apiKey)}.`,
    });
  }

  /* web app id */
  if (!appId) {
    items.push({
      id: 'app-id',
      level: 'todo',
      title: 'VITE_FIREBASE_APP_ID is empty (this stops sign-in)',
      detail:
        'Project settings → General → Your apps → Add app → Web. Copy the "appId" value (1:553954180567:web:...), put it in website/.env, then stop and start npm run dev. Vite reads .env only at start.',
      action: { label: 'Register a Web App', url: consoleLink(CONSOLE.webApps) },
      blocking: true,
    });
  } else if (!/^1:\d+:(web|android|ios):[0-9a-f]+$/i.test(appId)) {
    items.push({
      id: 'app-id',
      level: 'check',
      title: 'Web App ID format looks wrong',
      detail: `Value starts with "${appId.slice(0, 14)}...". It must look like 1:553954180567:web:abc123. Copy it from Project settings → General.`,
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
    });
  } else if (senderId && /^1:(\d+):/.test(appId) && appId.split(':')[1] !== senderId) {
    items.push({
      id: 'app-id',
      level: 'check',
      title: 'Web App ID belongs to another project',
      detail: `The appId sender is ${appId.split(':')[1]}, but VITE_FIREBASE_MESSAGING_SENDER_ID is ${senderId}. Use the appId of the "${projectId}" project.`,
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
    });
  } else {
    items.push({
      id: 'app-id',
      level: 'ok',
      title: 'Web App ID is set',
      detail: `appId: ${appId.slice(0, 18)}...`,
    });
  }

  /* auth domain */
  if (!authDomain) {
    items.push({
      id: 'auth-domain',
      level: 'todo',
      title: 'Auth domain is missing',
      detail:
        'Add VITE_FIREBASE_AUTH_DOMAIN=<project-id>.firebaseapp.com to website/.env, then restart the dev server.',
      blocking: true,
    });
  } else if (!authDomain.includes(projectId || 'firebaseapp.com')) {
    items.push({
      id: 'auth-domain',
      level: 'check',
      title: 'Auth domain does not match the project',
      detail: `VITE_FIREBASE_AUTH_DOMAIN is "${authDomain}". For project "${projectId}" it is normally "${projectId}.firebaseapp.com".`,
      action: { label: 'Open Authentication', url: consoleLink(CONSOLE.domains) },
    });
  } else {
    items.push({
      id: 'auth-domain',
      level: 'ok',
      title: `Auth domain: ${authDomain}`,
      detail: 'VITE_FIREBASE_AUTH_DOMAIN is set and matches the project.',
    });
  }

  /* realtime database */
  if (!databaseURL) {
    items.push({
      id: 'database',
      level: 'todo',
      title: 'Realtime Database URL is missing',
      detail:
        'Presence, the online status of friends and the Ludo room chat use the Realtime Database. Add VITE_FIREBASE_DATABASE_URL, then restart the dev server.',
      blocking: true,
    });
  } else {
    items.push({
      id: 'database',
      level: 'ok',
      title: 'Realtime Database is set',
      detail: databaseURL,
    });
  }

  /* storage bucket (not needed for sign-in) */
  items.push(
    storageBucket
      ? {
          id: 'storage',
          level: 'ok',
          title: 'Storage bucket is set',
          detail: storageBucket,
        }
      : {
          id: 'storage',
          level: 'check',
          title: 'Storage bucket is not set',
          detail:
            'Sign-in still works. Add VITE_FIREBASE_STORAGE_BUCKET if you later upload files such as avatars.',
        },
  );

  /* google web client id (WebView redirect flow) */
  items.push(
    GOOGLE_WEB_CLIENT_ID
      ? {
          id: 'client-id',
          level: 'ok',
          title: 'Google Web client ID is set',
          detail: `${GOOGLE_WEB_CLIENT_ID.slice(0, 24)}...`,
        }
      : {
          id: 'client-id',
          level: 'check',
          title: 'Google Web client ID is not set',
          detail:
            'Needed only for sign-in inside an Android WebView wrapper. Add VITE_GOOGLE_WEB_CLIENT_ID.',
        },
  );

  /* the domain the browser runs on */
  if (!host) {
    items.push({
      id: 'domain',
      level: 'check',
      title: 'Cannot read the page address',
      detail: 'Open the site in a browser tab to check the domain.',
    });
  } else if (host === 'localhost') {
    items.push({
      id: 'domain',
      level: 'ok',
      title: 'Domain: localhost (allowed by default)',
      detail:
        'Firebase allows "localhost" without extra setup. The Google popup closes back to this address.',
    });
  } else if (host === '127.0.0.1' || host === '[::1]') {
    items.push({
      id: 'domain',
      level: 'todo',
      title: 'Dev server uses 127.0.0.1, Firebase allows "localhost"',
      detail:
        'Firebase authorises "localhost", not "127.0.0.1". Open http://localhost:5173 instead, or add 127.0.0.1 to Authorized domains.',
      action: { label: 'Open Authorized domains', url: consoleLink(CONSOLE.domains) },
      copy: host,
      blocking: true,
    });
  } else {
    const blockedByFailure = failure?.code === 'auth/unauthorized-domain';
    items.push({
      id: 'domain',
      level: blockedByFailure ? 'todo' : 'check',
      title: blockedByFailure
        ? `Domain not authorised: ${host}`
        : `Confirm this domain is authorised: ${host}`,
      detail: blockedByFailure
        ? 'Firebase rejected this site. Authentication → Settings → Authorized domains → Add domain → paste the host, then reload.'
        : 'Sign-in works only on domains in Authentication → Settings → Authorized domains. The browser cannot read that list, so confirm this host there.',
      action: { label: 'Open Authorized domains', url: consoleLink(CONSOLE.domains) },
      copy: host,
      blocking: blockedByFailure,
    });
  }

  const todo = items.filter((item) => item.level === 'todo');
  return {
    items,
    todo,
    ready: todo.length === 0,
    projectId,
    origin,
    host,
  };
}

/* ------------------------------- live probe -------------------------------- */

const withTimeout = async (url: string, body: unknown, ms = 9000): Promise<Response> => {
  const controller = new AbortController();
  const timer = window.setTimeout(() => controller.abort(), ms);
  try {
    return await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
      signal: controller.signal,
    });
  } finally {
    window.clearTimeout(timer);
  }
};

/**
 * Ask Firebase Identity Toolkit for a Google auth URI. A reply proves three
 * things at once: the API key is valid, the project exists, and Google is an
 * enabled provider. It creates no user and needs no sign-in.
 */
export async function runLiveCheck(): Promise<LiveCheck[]> {
  const apiKey = (firebaseConfig.apiKey ?? '') as string;
  const origin = typeof window === 'undefined' ? '' : window.location.origin;
  const results: LiveCheck[] = [];

  if (!apiKey) {
    return [
      {
        level: 'todo',
        title: 'No API key to test',
        detail: 'Add VITE_FIREBASE_API_KEY to website/.env and restart the dev server.',
      },
    ];
  }

  let response: Response;
  try {
    response = await withTimeout(
      `https://identitytoolkit.googleapis.com/v1/accounts:createAuthUri?key=${encodeURIComponent(apiKey)}`,
      { continueUri: `${origin}/`, providerId: 'google.com' },
    );
  } catch {
    return [
      {
        level: 'todo',
        title: 'Live check could not reach Firebase',
        detail:
          'The request failed before Firebase answered. Check the internet connection, a proxy, or an ad blocker, then run the check again.',
      },
    ];
  }

  let payload: { authUri?: string; error?: { message?: string } } = {};
  try {
    payload = (await response.json()) as typeof payload;
  } catch {
    payload = {};
  }

  if (response.ok && payload.authUri) {
    results.push({
      level: 'ok',
      title: 'Firebase accepted the API key',
      detail: 'The project answered and Google sign-in is enabled as a provider.',
    });
    const client = /client_id=([^&]+)/.exec(payload.authUri)?.[1];
    if (client && GOOGLE_WEB_CLIENT_ID && client !== GOOGLE_WEB_CLIENT_ID) {
      results.push({
        level: 'todo',
        title: 'OAuth client ID does not match',
        detail: `Firebase uses ${client}, but VITE_GOOGLE_WEB_CLIENT_ID is ${GOOGLE_WEB_CLIENT_ID}. Update the .env value so the WebView redirect returns to this project.`,
      });
    }
    results.push({
      level: 'ok',
      title: 'Next step: try Google sign-in',
      detail: `Press "Continue with Google". If Firebase still refuses, it will report the reason here (most often an unlisted domain: ${origin}).`,
    });
    return results;
  }

  const message = payload.error?.message ?? `HTTP ${response.status}`;

  if (/API key not valid|API_KEY_INVALID|invalid.*api.*key/i.test(message)) {
    results.push({
      level: 'todo',
      title: 'Firebase rejected the API key',
      detail: `Firebase said: "${message}". Copy the Web API key again from Project settings → General → Your apps, update VITE_FIREBASE_API_KEY, restart the dev server.`,
      action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
    });
    return results;
  }

  if (/OPERATION_NOT_ALLOWED|operation-not-allowed/i.test(message)) {
    results.push({
      level: 'todo',
      title: 'Google sign-in is turned off',
      detail:
        'The project exists but the Google provider is disabled. Authentication → Sign-in method → Google → Enable → Save.',
      action: { label: 'Open Sign-in method', url: consoleLink(CONSOLE.providers) },
    });
    return results;
  }

  if (/INVALID_CONTINUE_URI|UNAUTHORIZED_DOMAIN|unauthori[sz]ed/i.test(message)) {
    results.push({
      level: 'todo',
      title: 'Firebase rejected this site address',
      detail: `Firebase said: "${message}". Add ${origin} under Authentication → Settings → Authorized domains, then reload.`,
      action: { label: 'Open Authorized domains', url: consoleLink(CONSOLE.domains) },
    });
    return results;
  }

  results.push({
    level: 'todo',
    title: 'Firebase returned an error',
    detail: `Firebase said: "${message}". Check the API key and the project ID in website/.env.`,
    action: { label: 'Open Project settings', url: consoleLink(CONSOLE.webApps) },
  });
  return results;
}
