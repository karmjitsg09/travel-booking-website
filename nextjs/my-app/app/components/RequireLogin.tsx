"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect } from "react";
import { useSession } from "../lib/session";
import { Empty, Loading } from "./Messages";

// Wrap a page in this to make it private. It remembers the page, so login can return to it.
export default function RequireLogin({ admin = false, children }: { admin?: boolean; children: React.ReactNode }) {
  const { ready, session } = useSession();
  const router = useRouter();

  useEffect(() => {
    if (ready && !session) {
      const here = window.location.pathname + window.location.search;
      router.replace(`/login?next=${encodeURIComponent(here)}`);
    }
  }, [ready, session, router]);

  if (!session) return <div className="page"><Loading text="Checking your login…" /></div>;
  if (admin && session.user.role !== "ADMIN") {
    return (
      <div className="page">
        <Empty title="This area is for admins">
          <Link href="/" className="link">Go to the home page</Link>
        </Empty>
      </div>
    );
  }
  return children;
}
