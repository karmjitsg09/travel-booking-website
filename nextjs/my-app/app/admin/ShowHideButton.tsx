"use client";

import { useState } from "react";
import { api, toApiError } from "../lib/api";

type Props<T> = { path: string; name: string; active: boolean; onDone: (updated: T) => void };

// Hidden flights and hotels are not deleted. Visitors just stop seeing them.
export default function ShowHideButton<T>({ path, name, active, onDone }: Props<T>) {
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  async function change() {
    setBusy(true);
    setMessage("");
    try {
      onDone(await api<T>(`${path}/${active ? "deactivate" : "activate"}`, "PATCH"));
    } catch (e) {
      setMessage(toApiError(e).message);
    }
    setBusy(false);
  }

  return (
    <>
      <button type="button" className="btn btn-plain" onClick={change} disabled={busy} aria-label={`${active ? "Hide" : "Show"} ${name}`}>
        {busy ? "Saving…" : active ? "Hide" : "Show"}
      </button>
      {message && <p role="alert" className="text-sm font-semibold text-danger">{message}</p>}
    </>
  );
}
