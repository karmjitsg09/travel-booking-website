import type { ApiError } from "../lib/api";

export function Loading({ text = "Loading…" }: { text?: string }) {
  return (
    <div role="status" className="flex items-center gap-3 py-10 text-muted">
      <span
        aria-hidden
        className="size-5 animate-spin rounded-full border-2 border-line border-t-peacock motion-reduce:animate-none"
      />
      {text}
    </div>
  );
}

export function ErrorBox({ error, onRetry }: { error: ApiError; onRetry?: () => void }) {
  return (
    <div role="alert" className="rounded-xl border border-danger bg-danger-soft p-4 text-danger">
      <p className="font-semibold">{error.message}</p>
      {onRetry && (
        <button type="button" onClick={onRetry} className="btn btn-plain mt-3">
          Try again
        </button>
      )}
    </div>
  );
}

export function Empty({ title, children }: { title: string; children?: React.ReactNode }) {
  return (
    <div className="card p-6">
      <h2 className="text-lg font-bold">{title}</h2>
      {children && <div className="mt-2 text-muted">{children}</div>}
    </div>
  );
}

// Shown above a form when the backend refuses it.
export function FormError({ error }: { error: ApiError | null }) {
  if (!error) return null;
  const hasFields = Object.keys(error.fieldErrors).length > 0;
  return (
    <p role="alert" className="rounded-lg border border-danger bg-danger-soft p-3 font-semibold text-danger">
      {hasFields ? "Please fix the fields marked in red." : error.message}
    </p>
  );
}
