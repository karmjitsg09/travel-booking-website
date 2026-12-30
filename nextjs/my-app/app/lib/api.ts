// The only file that talks to the backend.
import { clearSession, getToken } from "./session";
import { API_URL } from "./site";

export class ApiError extends Error {
  constructor(
    message: string,
    public status: number,
    public fieldErrors: Record<string, string> = {},
  ) {
    super(message);
  }
}

// These work without logging in, so the token is not sent to them.
const PUBLIC_PATHS = /^\/(flights|hotels|user\/login|user\/signup)/;

export async function api<T>(path: string, method = "GET", body?: unknown): Promise<T> {
  const headers: Record<string, string> = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const isPublic = PUBLIC_PATHS.test(path);
  const token = isPublic ? null : getToken();
  if (token) headers.Authorization = `Bearer ${token}`;

  let response: Response;
  try {
    response = await fetch(API_URL + path, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
      cache: "no-store",
    });
  } catch {
    throw new ApiError("We could not reach the server. Check your connection and try again.", 0);
  }

  const data = await response.json().catch(() => null);
  if (response.ok) return data as T;

  // The login has expired. Protected pages see this and send the user to the login page.
  if (response.status === 401 && !isPublic) clearSession();
  throw new ApiError(
    data?.message || "Something went wrong. Please try again.",
    response.status,
    data?.fieldErrors || {},
  );
}

// Turns any thrown error into an ApiError, so pages can always show a message.
export function toApiError(error: unknown): ApiError {
  return error instanceof ApiError ? error : new ApiError("Something went wrong. Please try again.", 0);
}
