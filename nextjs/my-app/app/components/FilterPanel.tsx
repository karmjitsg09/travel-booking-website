"use client";

import { useState } from "react";

// Always open on large screens. On phones it stays closed, so results are easy to reach.
export default function FilterPanel({ children }: { children: React.ReactNode }) {
  const [open, setOpen] = useState(false);
  return (
    <section aria-label="Filters">
      <button
        type="button"
        className="btn btn-plain w-full lg:hidden"
        aria-expanded={open}
        aria-controls="filters"
        onClick={() => setOpen(!open)}
      >
        {open ? "Hide sorting and filters" : "Sort and filter"}
      </button>
      <div id="filters" className={`card mt-3 gap-4 p-5 lg:mt-0 lg:grid ${open ? "grid" : "hidden"}`}>
        {children}
      </div>
    </section>
  );
}
