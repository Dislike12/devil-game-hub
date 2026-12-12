import { initializeApp, type FirebaseApp } from 'firebase/app';
import {
  browserLocalPersistence,
  getAuth,
  setPersistence,
  type Auth,
} from 'firebase/auth';
import { getFirestore, type Firestore } from 'firebase/firestore';
import { getDatabase, type Database } from 'firebase/database';

const env = import.meta.env;

export const firebaseConfig = {
  apiKey: env.VITE_FIREBASE_API_KEY,
  authDomain: env.VITE_FIREBASE_AUTH_DOMAIN,
  projectId: env.VITE_FIREBASE_PROJECT_ID,
  storageBucket: env.VITE_FIREBASE_STORAGE_BUCKET,
  messagingSenderId: env.VITE_FIREBASE_MESSAGING_SENDER_ID,
  appId: env.VITE_FIREBASE_APP_ID || undefined,
  databaseURL: env.VITE_FIREBASE_DATABASE_URL,
};

export const firebaseConfigured = Boolean(
  firebaseConfig.apiKey && firebaseConfig.projectId && firebaseConfig.databaseURL,
);

let app: FirebaseApp | null = null;
let authInstance: Auth | null = null;
let firestoreInstance: Firestore | null = null;
let databaseInstance: Database | null = null;

if (firebaseConfigured) {
  try {
    app = initializeApp(firebaseConfig);
    authInstance = getAuth(app);
    firestoreInstance = getFirestore(app);
    databaseInstance = getDatabase(app, firebaseConfig.databaseURL);
    // Keeps the session across reloads inside a WebView too.
    setPersistence(authInstance, browserLocalPersistence).catch(() => undefined);
  } catch (err) {
    console.error('[firebase] initialisation failed', err);
  }
} else {
  console.error('[firebase] Missing configuration. Copy .env.example to .env and fill the values.');
}

export const auth = authInstance as Auth;
export const db = firestoreInstance as Firestore;
export const rtdb = databaseInstance as Database;

export const GOOGLE_WEB_CLIENT_ID = env.VITE_GOOGLE_WEB_CLIENT_ID as string | undefined;
export const GAME_CATALOG_URL = (env.VITE_GAME_CATALOG_URL as string | undefined) || '';
