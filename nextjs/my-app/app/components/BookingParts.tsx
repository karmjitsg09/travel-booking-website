import { CABIN_NAMES, day, plural, rupees, time } from "../lib/format";
import type { Booking, BookingStatus } from "../lib/types";

const STATUS: Record<BookingStatus, { label: string; style: string }> = {
  PENDING: { label: "Waiting for payment", style: "bg-marigold-soft text-[#6b4700]" },
  CONFIRMED: { label: "Confirmed", style: "bg-good-soft text-good" },
  COMPLETED: { label: "Completed", style: "bg-mist text-peacock" },
  CANCELLED: { label: "Cancelled", style: "bg-danger-soft text-danger" },
  EXPIRED: { label: "Expired", style: "bg-[#e8ecec] text-muted" },
};

export function StatusBadge({ status }: { status: BookingStatus }) {
  return (
    <span className={`inline-block rounded-full px-3 py-1 text-sm font-semibold ${STATUS[status].style}`}>
      {STATUS[status].label}
    </span>
  );
}

// What was booked, in two or three short lines
export function BookingSummary({ booking }: { booking: Booking }) {
  if (booking.type === "FLIGHT") {
    return (
      <div>
        <p className="text-lg font-bold">
          {booking.fromCode} to {booking.toCode}
        </p>
        <p>
          {day(booking.departureTime!)}, {time(booking.departureTime!)} to {time(booking.arrivalTime!)}
        </p>
        <p className="text-muted">
          {booking.airline} {booking.flightNumber}, {CABIN_NAMES[booking.cabinType!]}, {plural(booking.seatCount, "seat")}
        </p>
      </div>
    );
  }
  return (
    <div>
      <p className="text-lg font-bold">
        {booking.hotelName}, {booking.city}
      </p>
      <p>
        {day(booking.checkIn!)} to {day(booking.checkOut!)}
      </p>
      <p className="text-muted">
        {booking.roomTypeName}, {plural(booking.roomCount, "room")}, {plural(booking.guestCount, "guest")}
      </p>
    </div>
  );
}

// Every number here comes from the backend. Nothing is added up in the browser.
export function PriceTable({ booking }: { booking: Booking }) {
  const price = booking.priceBreakdown;
  const what =
    booking.type === "FLIGHT"
      ? plural(price.quantity, "seat")
      : `${plural(price.quantity, "room")} × ${plural(price.nights, "night")}`;
  return (
    <dl className="grid grid-cols-[1fr_auto] gap-y-2 tabular-nums">
      <dt>
        {rupees(price.unitPrice)} × {what}
      </dt>
      <dd className="text-right">{rupees(price.baseAmount)}</dd>
      <dt>Taxes and fees</dt>
      <dd className="text-right">{rupees(price.taxesAndFees)}</dd>
      <dt className="border-t border-line pt-3 text-lg font-bold">Total</dt>
      <dd className="border-t border-line pt-3 text-right text-lg font-bold">{rupees(booking.totalAmount)}</dd>
    </dl>
  );
}
