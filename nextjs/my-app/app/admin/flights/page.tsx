"use client";

import Link from "next/link";
import { useState } from "react";
import { Field, SelectField } from "../../components/Field";
import { Empty, ErrorBox, Loading } from "../../components/Messages";
import Pager from "../../components/Pager";
import { day, rupees, time } from "../../lib/format";
import { useApi } from "../../lib/hooks";
import type { Flight, Page } from "../../lib/types";
import ShowHideButton from "../ShowHideButton";

export default function AdminFlights() {
  const [filters, setFilters] = useState({ from: "", to: "", date: "", sort: "departure", page: "0" });
  const [typed, setTyped] = useState({ from: "", to: "" });
  const query = new URLSearchParams(Object.entries(filters).filter(([, value]) => value));
  const { data, error, reload, setData } = useApi<Page<Flight>>(`/flights?${query}`);

  function search(event: React.FormEvent) {
    event.preventDefault();
    setFilters({ ...filters, ...typed, page: "0" });
  }

  function replace(updated: Flight) {
    if (data) setData({ ...data, items: data.items.map((f) => (f.id === updated.id ? updated : f)) });
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-3xl font-bold">Flights</h1>
        <Link href="/admin/flights/new" className="btn">Add a flight</Link>
      </div>
      <form onSubmit={search} className="card mt-5 grid items-end gap-4 p-5 sm:grid-cols-2 lg:grid-cols-5">
        <Field label="From (airport code)" maxLength={3} value={typed.from} onChange={(e) => setTyped({ ...typed, from: e.target.value })} />
        <Field label="To (airport code)" maxLength={3} value={typed.to} onChange={(e) => setTyped({ ...typed, to: e.target.value })} />
        <Field label="Date" type="date" value={filters.date} onChange={(e) => setFilters({ ...filters, date: e.target.value, page: "0" })} />
        <SelectField label="Sort by" value={filters.sort} onChange={(e) => setFilters({ ...filters, sort: e.target.value, page: "0" })}>
          <option value="departure">Departure time</option>
          <option value="price_asc">Lowest price</option>
          <option value="price_desc">Highest price</option>
        </SelectField>
        <button className="btn">Search</button>
      </form>
      <p className="my-4 text-sm text-muted">
        This list has upcoming flights that visitors can see. A flight you hide stays here until you leave this page.
      </p>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading flights…" />}
      {data && data.items.length === 0 && <Empty title="No flights found" />}
      {data && (
        <ul className="grid gap-3">
          {data.items.map((flight) => (
            <li key={flight.id} className="card flex flex-wrap items-center justify-between gap-3 p-4">
              <div>
                <p className="font-bold">
                  {flight.flightNumber} {flight.fromCode} to {flight.toCode}
                  {!flight.active && <span className="ml-2 rounded-full bg-[#e8ecec] px-2 py-0.5 text-sm text-muted">Hidden</span>}
                </p>
                <p className="text-sm text-muted">
                  {day(flight.departureTime)}, {time(flight.departureTime)} · from {rupees(flight.basePrice)} ·{" "}
                  {flight.availableSeats} of {flight.totalSeats} seats left
                </p>
              </div>
              <div className="flex flex-wrap items-center gap-2">
                {flight.active && (
                  <Link href={`/admin/flights/${flight.id}`} className="btn btn-plain" aria-label={`Edit ${flight.flightNumber}`}>
                    Edit
                  </Link>
                )}
                <ShowHideButton<Flight> path={`/admin/flights/${flight.id}`} name={flight.flightNumber} active={flight.active} onDone={replace} />
              </div>
            </li>
          ))}
        </ul>
      )}
      {data && <Pager page={data} onChange={(page) => setFilters({ ...filters, page: String(page) })} />}
    </>
  );
}
