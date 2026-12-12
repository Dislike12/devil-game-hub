/**
 * TEMPORARY testing mode.
 *
 * Set VITE_TEST_MODE=true in website/.env to skip the login screen and browse
 * every screen without a Google account. Set it to false (or delete the line)
 * and restart the dev server to restore the normal login.
 *
 * Nothing is deleted, and no Firebase data is created: real reads and writes
 * still need a signed-in Firebase user. Screens show their empty states.
 */

import type { User } from 'firebase/auth';
import type { UserProfile } from '../types';

export const TEST_MODE = import.meta.env.VITE_TEST_MODE === 'true';

export const TEST_UID = 'test_mode_local_user';

export const TEST_PROFILE: UserProfile = {
  uid: TEST_UID,
  customUid: 'DGHTEST1',
  displayName: 'Test Player',
  email: 'test-mode@local.invalid',
  photoUrl: '',
};

/** Shape-compatible user object for components that read user.uid / user.displayName. */
export const TEST_USER = {
  uid: TEST_UID,
  displayName: TEST_PROFILE.displayName,
  email: TEST_PROFILE.email,
  emailVerified: false,
  isAnonymous: true,
  phoneNumber: null,
  photoURL: null,
  providerId: 'test-mode',
  providerData: [],
  refreshToken: '',
  tenantId: null,
  metadata: { creationTime: '', lastSignInTime: '' },
  delete: async () => undefined,
  getIdToken: async () => 'test-mode-token',
  getIdTokenResult: async () => ({
    token: 'test-mode-token',
    claims: {},
    authTime: '',
    issuedAtTime: '',
    expirationTime: '',
    signInProvider: null,
    signInSecondFactor: null,
  }),
  reload: async () => undefined,
  toJSON: () => ({ uid: TEST_UID }),
} as unknown as User;

if (TEST_MODE && typeof console !== 'undefined') {
  console.warn(
    '[test-mode] Login is OFF. Real Firebase reads and writes still need a signed-in user. ' +
      'Set VITE_TEST_MODE=false in website/.env to restore login.',
  );
}
