"use client";

import Link from "next/link";
import { useState } from "react";
import { BookingSummary, StatusBadge } from "../components/BookingParts";
import { Empty, ErrorBox, Loading } from "../components/Messages";
import Pager from "../components/Pager";
import { rupees, shownStatus } from "../lib/format";
import { useApi, useNow } from "../lib/hooks";
import type { Booking, Page } from "../lib/types";

export default function Trips() {
  const now = useNow();
  const [pageNumber, setPageNumber] = useState(0);
  const { data, error, reload } = useApi<Page<Booking>>(`/bookings?page=${pageNumber}&size=10`);

  return (
    <div className="page max-w-3xl">
      <h1 className="mb-5 text-3xl font-bold">My trips</h1>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading your trips…" />}
      {data && data.items.length === 0 && (
        <Empty title="No trips yet">
          <p>Your flight and hotel bookings will show up here.</p>
          <Link href="/" className="btn mt-4">Plan a trip</Link>
        </Empty>
      )}
      {data && (
        <ul className="grid gap-4">
          {data.items.map((booking) => {
            const status = shownStatus(booking, now);
            return (
              <li key={booking.id} className="card p-5">
                <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
                  <p className="text-sm text-muted">
                    {booking.type === "FLIGHT" ? "Flight" : "Hotel"} · {booking.reference}
                  </p>
                  <StatusBadge status={status} />
                </div>
                <BookingSummary booking={booking} />
                <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
                  <strong className="text-lg tabular-nums">{rupees(booking.totalAmount)}</strong>
                  <div className="flex flex-wrap gap-2">
                    {status === "PENDING" && (
                      <Link href={`/pay/${booking.id}`} className="btn btn-accent" aria-label={`Pay for ${booking.reference}`}>
                        Pay now
                      </Link>
                    )}
                    <Link href={`/bookings/${booking.id}`} className="btn btn-plain" aria-label={`See details of ${booking.reference}`}>
                      Details
                    </Link>
                  </div>
                </div>
              </li>
            );
          })}
        </ul>
      )}
      {data && <Pager page={data} onChange={setPageNumber} />}
    </div>
  );
}
