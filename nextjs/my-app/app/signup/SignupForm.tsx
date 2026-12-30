"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { useState } from "react";
import { Field } from "../components/Field";
import { FormError } from "../components/Messages";
import { api, ApiError, toApiError } from "../lib/api";
import { safeNext, saveSession } from "../lib/session";
import type { LoginResult, User } from "../lib/types";

export default function SignupForm() {
  const router = useRouter();
  const next = safeNext(useSearchParams().get("next"));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = Object.fromEntries(new FormData(event.currentTarget));
    setBusy(true);
    setError(null);
    try {
      await api<User>("/user/signup", "POST", form);
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
      return;
    }
    try {
      // The account exists now, so log in straight away.
      saveSession(await api<LoginResult>("/user/login", "POST", { email: form.email, password: form.password }));
      router.replace(next);
    } catch {
      router.replace(`/login?next=${encodeURIComponent(next)}`);
    }
  }

  return (
    <div className="page max-w-md">
      <h1 className="text-3xl font-bold">Create your account</h1>
      <form onSubmit={submit} noValidate className="card mt-6 grid gap-4 p-5">
        <FormError error={error} />
        <Field label="First name" name="firstname" autoComplete="given-name" error={error} />
        <Field label="Last name (optional)" name="lastname" autoComplete="family-name" error={error} />
        <Field label="Email" name="email" type="email" autoComplete="email" error={error} />
        <Field label="Phone number (optional)" name="phoneNumber" type="tel" autoComplete="tel" error={error} />
        <Field
          label="Password"
          name="password"
          type="password"
          autoComplete="new-password"
          hint="Use at least 8 characters."
          error={error}
        />
        <button className="btn" disabled={busy}>
          {busy ? "Creating your account…" : "Create account"}
        </button>
      </form>
      <p className="mt-4">
        Already have an account?{" "}
        <Link className="link" href={`/login?next=${encodeURIComponent(next)}`}>
          Log in
        </Link>
      </p>
    </div>
  );
}
