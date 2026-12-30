"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";

// Filters live in the page address, so the Back button and shared links keep them.
export function useFilters() {
  const params = useSearchParams();
  const router = useRouter();
  const pathname = usePathname();

  // stay = true keeps the scroll position and adds nothing to the Back button
  function setFilters(changes: Record<string, string>, stay = false) {
    const next = new URLSearchParams(params);
    next.delete("page"); // a new filter starts again from the first page
    for (const [name, value] of Object.entries(changes)) {
      if (value) next.set(name, value);
      else next.delete(name);
    }
    if (stay) router.replace(`${pathname}?${next}`, { scroll: false });
    else router.push(`${pathname}?${next}`);
  }

  // Copies only the named filters into a query for the backend.
  function pick(names: string[]) {
    const query = new URLSearchParams();
    for (const name of names) {
      const value = params.get(name);
      if (value) query.set(name, value);
    }
    return query;
  }

  return { get: (name: string) => params.get(name) || "", setFilters, pick };
}
