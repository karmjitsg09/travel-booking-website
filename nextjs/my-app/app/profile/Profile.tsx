"use client";

import Link from "next/link";
import { ErrorBox, Loading } from "../components/Messages";
import { useApi } from "../lib/hooks";
import type { User } from "../lib/types";

export default function Profile() {
  const { data: user, error, reload } = useApi<User>("/user/me");
  if (error) return <div className="page"><ErrorBox error={error} onRetry={reload} /></div>;
  if (!user) return <div className="page"><Loading text="Loading your profile…" /></div>;

  const rows = [
    ["Name", [user.firstname, user.lastname].filter(Boolean).join(" ")],
    ["Email", user.email],
    ["Phone", user.phoneNumber || "Not added"],
    ["Account type", user.role === "ADMIN" ? "Admin" : "Traveller"],
  ];
  return (
    <div className="page max-w-2xl">
      <h1 className="text-3xl font-bold">Your profile</h1>
      <dl className="card mt-5 divide-y divide-line px-5">
        {rows.map(([name, value]) => (
          <div key={name} className="grid gap-1 py-4 sm:grid-cols-[10rem_1fr]">
            <dt className="text-muted">{name}</dt>
            <dd className="font-semibold wrap-anywhere">{value}</dd>
          </div>
        ))}
      </dl>
      <Link href="/trips" className="btn mt-5">
        My trips
      </Link>
    </div>
  );
}
