"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { Field } from "../components/Field";
import { FormError } from "../components/Messages";
import { api, ApiError, toApiError } from "../lib/api";
import { safeNext, saveSession } from "../lib/session";
import type { LoginResult } from "../lib/types";

export default function LoginForm() {
  const router = useRouter();
  const next = safeNext(useSearchParams().get("next"));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setBusy(true);
    setError(null);
    try {
      saveSession(
        await api<LoginResult>("/user/login", "POST", { email: form.get("email"), password: form.get("password") }),
      );
      router.replace(next);
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
    }
  }

  return (
    <div className="page max-w-md">
      <h1 className="text-3xl font-bold">Log in</h1>
      {next !== "/" && <p className="mt-2 text-muted">Log in to continue. We’ll take you back to where you were.</p>}
      <form onSubmit={submit} noValidate className="card mt-6 grid gap-4 p-5">
        <FormError error={error} />
        <Field label="Email" name="email" type="email" autoComplete="email" error={error} />
        <Field label="Password" name="password" type="password" autoComplete="current-password" error={error} />
        <button className="btn" disabled={busy}>
          {busy ? "Logging in…" : "Log in"}
        </button>
      </form>
      <p className="mt-4">
        New here?{" "}
        <Link className="link" href={`/signup?next=${encodeURIComponent(next)}`}>
          Create an account
        </Link>
      </p>
    </div>
  );
}
