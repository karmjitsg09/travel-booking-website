import type { ComponentProps } from "react";
import { useId } from "react";
import type { ApiError } from "../lib/api";

type Extra = { label: string; hint?: string; error?: ApiError | null };

// A label, a box to fill in, and the backend's own error message for that box.
// The input's name must match the backend's field name, for example travellers[0].firstName
export function Field({ label, hint, error, className = "", ...input }: ComponentProps<"input"> & Extra) {
  const id = useId();
  const message = input.name ? error?.fieldErrors[input.name] : undefined;
  return (
    <div className={`min-w-0 ${className}`}>
      <label htmlFor={id} className="mb-1 block text-sm font-semibold">
        {label}
      </label>
      <input
        id={id}
        className="input"
        aria-invalid={message ? true : undefined}
        aria-describedby={hint || message ? `${id}-help` : undefined}
        {...input}
      />
      <Help id={id} hint={hint} message={message} />
    </div>
  );
}

export function SelectField({ label, hint, error, className = "", children, ...select }: ComponentProps<"select"> & Extra) {
  const id = useId();
  const message = select.name ? error?.fieldErrors[select.name] : undefined;
  return (
    <div className={`min-w-0 ${className}`}>
      <label htmlFor={id} className="mb-1 block text-sm font-semibold">
        {label}
      </label>
      <select
        id={id}
        className="input"
        aria-invalid={message ? true : undefined}
        aria-describedby={hint || message ? `${id}-help` : undefined}
        {...select}
      >
        {children}
      </select>
      <Help id={id} hint={hint} message={message} />
    </div>
  );
}

export function TextAreaField({ label, hint, error, className = "", ...area }: ComponentProps<"textarea"> & Extra) {
  const id = useId();
  const message = area.name ? error?.fieldErrors[area.name] : undefined;
  return (
    <div className={`min-w-0 ${className}`}>
      <label htmlFor={id} className="mb-1 block text-sm font-semibold">
        {label}
      </label>
      <textarea
        id={id}
        className="input"
        rows={3}
        aria-invalid={message ? true : undefined}
        aria-describedby={hint || message ? `${id}-help` : undefined}
        {...area}
      />
      <Help id={id} hint={hint} message={message} />
    </div>
  );
}

function Help({ id, hint, message }: { id: string; hint?: string; message?: string }) {
  if (!hint && !message) return null;
  return (
    <p id={`${id}-help`} className={`mt-1 text-sm ${message ? "font-semibold text-danger" : "text-muted"}`}>
      {message || hint}
    </p>
  );
}
