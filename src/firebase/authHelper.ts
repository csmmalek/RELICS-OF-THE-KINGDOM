import {
  GoogleAuthProvider,
  onAuthStateChanged,
  signInWithPopup,
  signOut,
  User
} from 'firebase/auth';
import { auth } from './firebaseClient';

export const DEVELOPER_EMAILS = new Set([
  'zmalqpgg7777@gmail.com',
  'zmalqpgg77@gmail.com'
]);

export function isDeveloperUser(user: User | null): boolean {
  if (!user || !user.emailVerified || !user.email) return false;
  return DEVELOPER_EMAILS.has(user.email.trim().toLowerCase());
}

export function subscribeAuthState(callback: (user: User | null) => void): () => void {
  return onAuthStateChanged(auth, callback);
}

export async function signInWithGooglePopup(): Promise<User> {
  const provider = new GoogleAuthProvider();
  provider.setCustomParameters({ prompt: 'select_account' });
  const result = await signInWithPopup(auth, provider);
  return result.user;
}

export async function signOutUser(): Promise<void> {
  await signOut(auth);
}
