"use client";

import { useState } from "react";
import { BookingSummary, StatusBadge } from "../../components/BookingParts";
import { SelectField } from "../../components/Field";
import { Empty, ErrorBox, Loading } from "../../components/Messages";
import Pager from "../../components/Pager";
import { day, rupees, shownStatus, time } from "../../lib/format";
import { useApi, useNow } from "../../lib/hooks";
import type { Booking, Page } from "../../lib/types";

export default function AdminBookings() {
  const now = useNow();
  const [filters, setFilters] = useState({ status: "", type: "", page: "0" });
  const query = new URLSearchParams(Object.entries(filters).filter(([, value]) => value));
  const { data, error, reload } = useApi<Page<Booking>>(`/admin/bookings?${query}`);

  return (
    <>
      <h1 className="text-3xl font-bold">Bookings</h1>
      <div className="card my-5 grid gap-4 p-5 sm:grid-cols-2">
        <SelectField label="Status" value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value, page: "0" })}>
          <option value="">Any status</option>
          <option value="PENDING">Waiting for payment</option>
          <option value="CONFIRMED">Confirmed</option>
          <option value="COMPLETED">Completed</option>
          <option value="CANCELLED">Cancelled</option>
          <option value="EXPIRED">Expired</option>
        </SelectField>
        <SelectField label="Type" value={filters.type} onChange={(e) => setFilters({ ...filters, type: e.target.value, page: "0" })}>
          <option value="">Flights and hotels</option>
          <option value="FLIGHT">Flights</option>
          <option value="HOTEL">Hotels</option>
        </SelectField>
      </div>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading bookings…" />}
      {data && data.items.length === 0 && <Empty title="No bookings found" />}
      {data && (
        <ul className="grid gap-3">
          {data.items.map((booking) => (
            <li key={booking.id} className="card flex flex-wrap items-start justify-between gap-3 p-4">
              <div className="min-w-0">
                <p className="text-sm text-muted">
                  {booking.reference} · booked {day(booking.createdAt)}, {time(booking.createdAt)}
                </p>
                <BookingSummary booking={booking} />
              </div>
              <div className="sm:text-right">
                <StatusBadge status={shownStatus(booking, now)} />
                <p className="mt-2 font-bold tabular-nums">{rupees(booking.totalAmount)}</p>
              </div>
            </li>
          ))}
        </ul>
      )}
      {data && <Pager page={data} onChange={(page) => setFilters({ ...filters, page: String(page) })} />}
    </>
  );
}
