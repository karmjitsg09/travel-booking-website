"use client";

import { useRouter } from "next/navigation";
import { useRef, useState } from "react";
import { api, ApiError, toApiError } from "./api";
import type { Booking } from "./types";

// Sends a new booking to the backend, then opens its payment page.
export function useBooking() {
  const router = useRouter();
  const sending = useRef(false); // changes at once, so a very fast double click cannot book twice
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  async function book(path: string, body: unknown) {
    if (sending.current) return;
    sending.current = true;
    setBusy(true);
    setError(null);
    try {
      const booking = await api<Booking>(path, "POST", body);
      // replace, not push: pressing Back must not book the same seats twice
      router.replace(`/pay/${booking.id}`);
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
      sending.current = false;
    }
  }

  return { book, busy, error };
}
