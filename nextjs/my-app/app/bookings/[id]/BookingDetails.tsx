"use client";

import Link from "next/link";
import { BookingSummary, PriceTable, StatusBadge } from "../../components/BookingParts";
import { ErrorBox, Loading } from "../../components/Messages";
import { day, shownStatus, time } from "../../lib/format";
import { useApi, useNow } from "../../lib/hooks";
import type { Booking } from "../../lib/types";

const HEADINGS = {
  PENDING: "Your booking is waiting for payment",
  CONFIRMED: "Your booking is confirmed",
  COMPLETED: "This trip is complete",
  CANCELLED: "This booking was cancelled",
  EXPIRED: "This booking expired",
};

export default function BookingDetails({ id }: { id: string }) {
  const now = useNow();
  const { data: booking, error, reload } = useApi<Booking>(`/bookings/${encodeURIComponent(id)}`);
  if (error) return <div className="page"><ErrorBox error={error} onRetry={reload} /></div>;
  if (!booking || !now) return <div className="page"><Loading text="Loading your booking…" /></div>;
  const status = shownStatus(booking, now);

  return (
    <div className="page max-w-2xl">
      <h1 className="text-3xl font-bold">{HEADINGS[status]}</h1>
      <div className="card mt-5">
        <div className="p-5">
          <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
            <p className="font-semibold">{booking.reference}</p>
            <StatusBadge status={status} />
          </div>
          <BookingSummary booking={booking} />
          <h2 className="mt-5 font-bold">{booking.type === "FLIGHT" ? "Travellers" : "Guests"}</h2>
          <ul>
            {booking.travellers.map((person, i) => (
              <li key={i} className="break-words">
                {[person.firstName, person.lastName].filter(Boolean).join(" ")}, age {person.age}
              </li>
            ))}
          </ul>
        </div>
        <div className="stub p-5">
          <PriceTable booking={booking} />
          {booking.paidAt && (
            <p className="mt-4 text-sm text-muted">
              Paid on {day(booking.paidAt)} at {time(booking.paidAt)}
              {booking.paymentMode === "DEMO" ? " with a demo payment" : " with a Razorpay test payment"}.
            </p>
          )}
        </div>
      </div>
      <div className="mt-5 flex flex-wrap gap-3">
        {status === "PENDING" && (
          <Link href={`/pay/${booking.id}`} className="btn btn-accent">
            Pay now
          </Link>
        )}
        <Link href="/trips" className="btn btn-plain">
          My trips
        </Link>
      </div>
    </div>
  );
}
