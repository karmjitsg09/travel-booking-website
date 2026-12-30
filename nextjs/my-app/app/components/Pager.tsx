import type { Page } from "../lib/types";

export default function Pager({ page, onChange }: { page: Page<unknown>; onChange: (page: number) => void }) {
  if (page.totalPages <= 1) return null;
  return (
    <nav aria-label="Pages" className="mt-6 flex items-center justify-between gap-3">
      <button type="button" className="btn btn-plain" disabled={page.page === 0} onClick={() => onChange(page.page - 1)}>
        Previous
      </button>
      <p className="text-sm text-muted">
        Page {page.page + 1} of {page.totalPages}
      </p>
      <button
        type="button"
        className="btn btn-plain"
        disabled={page.page + 1 >= page.totalPages}
        onClick={() => onChange(page.page + 1)}
      >
        Next
      </button>
    </nav>
  );
}
