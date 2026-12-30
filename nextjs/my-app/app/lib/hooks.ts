"use client";

import { useCallback, useEffect, useState, useSyncExternalStore } from "react";
import { api, ApiError, toApiError } from "./api";
import { todayInIndia } from "./format";

type Result<T> = { key: string; data?: T; error?: ApiError };

// Loads data from the backend. Pass null to wait (for example until dates are chosen).
export function useApi<T>(path: string | null) {
  const [attempt, setAttempt] = useState(0);
  const [result, setResult] = useState<Result<T> | null>(null);
  const key = `${path}#${attempt}`;

  useEffect(() => {
    if (path === null) return;
    let ignore = false; // an old, slow answer must not replace a newer one
    api<T>(path)
      .then((data) => !ignore && setResult({ key, data }))
      .catch((error) => !ignore && setResult({ key, error: toApiError(error) }));
    return () => {
      ignore = true;
    };
  }, [path, key]);

  const current = result?.key === key ? result : null;
  const reload = useCallback(() => setAttempt((n) => n + 1), []);
  const setData = (data: T) => setResult({ key, data });
  return { data: current?.data, error: current?.error, loading: path !== null && !current, reload, setData };
}

const noUpdates = () => () => {};

// Today's date in India. Empty on the server, so the page never shows the day it was built.
export function useToday(): string {
  return useSyncExternalStore(noUpdates, () => todayInIndia(), () => "");
}

function everySecond(onChange: () => void) {
  const timer = setInterval(onChange, 1000);
  return () => clearInterval(timer);
}

// The current time in seconds, updated every second. 0 on the server.
export function useNow(): number {
  return useSyncExternalStore(everySecond, () => Math.floor(Date.now() / 1000), () => 0);
}
