import type { Booking, BookingStatus, CabinType } from "./types";

const INDIA = "Asia/Kolkata";

export function rupees(amount: number): string {
  return new Intl.NumberFormat("en-IN", {
    style: "currency",
    currency: "INR",
    minimumFractionDigits: Number.isInteger(amount) ? 0 : 2,
    maximumFractionDigits: 2,
  }).format(amount);
}

export function time(iso: string): string {
  return new Intl.DateTimeFormat("en-GB", { timeZone: INDIA, hour: "2-digit", minute: "2-digit" }).format(new Date(iso));
}

// Works for a full time ("2027-01-05T06:00:00Z") and for a plain day ("2027-01-05").
export function day(iso: string): string {
  const date = new Date(iso.length === 10 ? `${iso}T12:00:00+05:30` : iso);
  return new Intl.DateTimeFormat("en-GB", {
    timeZone: INDIA,
    weekday: "short",
    day: "numeric",
    month: "short",
    year: "numeric",
  }).format(date);
}

export function duration(minutes: number): string {
  const hours = Math.floor(minutes / 60);
  return `${hours ? `${hours}h ` : ""}${minutes % 60}m`;
}

export function todayInIndia(): string {
  return new Intl.DateTimeFormat("en-CA", { timeZone: INDIA }).format(new Date());
}

export function addDays(isoDay: string, days: number): string {
  if (!isoDay) return "";
  const date = new Date(`${isoDay}T00:00:00Z`);
  if (Number.isNaN(date.getTime())) return "";
  date.setUTCDate(date.getUTCDate() + days);
  return date.toISOString().slice(0, 10);
}

// For <input type="datetime-local">, which has no time zone. We always mean India time.
export function toIndiaInput(iso: string): string {
  return new Intl.DateTimeFormat("sv-SE", { timeZone: INDIA, dateStyle: "short", timeStyle: "short" })
    .format(new Date(iso))
    .replace(" ", "T");
}

export function fromIndiaInput(value: string): string | null {
  return value ? new Date(`${value}:00+05:30`).toISOString() : null;
}

export const CABIN_NAMES: Record<CabinType, string> = {
  ECONOMY: "Economy",
  PREMIUM_ECONOMY: "Premium economy",
  BUSINESS: "Business",
};

export function plural(count: number, word: string): string {
  return `${count} ${word}${count === 1 ? "" : "s"}`;
}

// The backend marks unpaid bookings as expired every 30 seconds. This shows it straight away.
export function shownStatus(booking: Booking, nowSeconds: number): BookingStatus {
  const holdEnded = nowSeconds > 0 && Date.parse(booking.holdExpiresAt) / 1000 <= nowSeconds;
  return booking.status === "PENDING" && holdEnded ? "EXPIRED" : booking.status;
}
