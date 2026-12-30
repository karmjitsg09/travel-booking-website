"use client";

import { useMemo, useSyncExternalStore } from "react";
import type { LoginResult, User } from "./types";

// The login token is kept in localStorage, so the user stays logged in after a refresh.
// Risk: any harmful script running on this site could read it. React escapes text for us,
// we never insert raw HTML, and the token stops working after 24 hours.
// An httpOnly cookie is safer, but needs extra backend work.
const KEY = "travel_session";
const CHANGED = "travel_session_changed";

export type Session = { token: string; expiresAt: number; user: User };

function readRaw(): string {
  const raw = localStorage.getItem(KEY);
  if (!raw) return "";
  try {
    const session = JSON.parse(raw) as Session;
    return session.token && session.user && session.expiresAt > Date.now() ? raw : "";
  } catch {
    return "";
  }
}

export function getToken(): string | null {
  const raw = readRaw();
  return raw ? (JSON.parse(raw) as Session).token : null;
}

export function saveSession(login: LoginResult) {
  const session: Session = {
    token: login.token,
    expiresAt: Date.now() + login.expiresInSeconds * 1000,
    user: login.user,
  };
  localStorage.setItem(KEY, JSON.stringify(session));
  window.dispatchEvent(new Event(CHANGED));
}

export function clearSession() {
  localStorage.removeItem(KEY);
  window.dispatchEvent(new Event(CHANGED));
}

function subscribe(onChange: () => void) {
  window.addEventListener(CHANGED, onChange); // this tab
  window.addEventListener("storage", onChange); // other tabs
  return () => {
    window.removeEventListener(CHANGED, onChange);
    window.removeEventListener("storage", onChange);
  };
}

// ready is false on the server and for the first moment in the browser.
// The role here only decides which links to show. The backend checks the real role.
export function useSession(): { ready: boolean; session: Session | null } {
  const raw = useSyncExternalStore<string | null>(subscribe, readRaw, () => null);
  const session = useMemo(() => (raw ? (JSON.parse(raw) as Session) : null), [raw]);
  return { ready: raw !== null, session };
}

// Only go back to pages on this site, never to an address on another website.
export function safeNext(next: string | null): string {
  return next && /^\/(?![/\\])/.test(next) && !/[\t\r\n]/.test(next) ? next : "/";
}
