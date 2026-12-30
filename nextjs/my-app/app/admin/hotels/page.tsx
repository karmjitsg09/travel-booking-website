"use client";

import Link from "next/link";
import { useState } from "react";
import { Field } from "../../components/Field";
import { Empty, ErrorBox, Loading } from "../../components/Messages";
import Pager from "../../components/Pager";
import { plural, rupees } from "../../lib/format";
import { useApi } from "../../lib/hooks";
import type { Hotel, Page } from "../../lib/types";
import ShowHideButton from "../ShowHideButton";

export default function AdminHotels() {
  const [filters, setFilters] = useState({ city: "", page: "0" });
  const query = new URLSearchParams(Object.entries(filters).filter(([, value]) => value));
  const { data, error, reload, setData } = useApi<Page<Hotel>>(`/hotels?${query}`);

  function search(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFilters({ city: String(new FormData(event.currentTarget).get("city")).trim(), page: "0" });
  }

  function replace(updated: Hotel) {
    if (data) setData({ ...data, items: data.items.map((h) => (h.id === updated.id ? updated : h)) });
  }

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="text-3xl font-bold">Hotels</h1>
        <Link href="/admin/hotels/new" className="btn">Add a hotel</Link>
      </div>
      <form onSubmit={search} className="card mt-5 flex flex-wrap items-end gap-4 p-5">
        <Field label="City" name="city" className="flex-1" />
        <button className="btn">Search</button>
      </form>
      <p className="my-4 text-sm text-muted">
        This list has hotels that visitors can see. A hotel you hide stays here until you leave this page.
      </p>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading hotels…" />}
      {data && data.items.length === 0 && <Empty title="No hotels found" />}
      {data && (
        <ul className="grid gap-3">
          {data.items.map((hotel) => (
            <li key={hotel.id} className="card flex flex-wrap items-center justify-between gap-3 p-4">
              <div>
                <p className="font-bold">
                  {hotel.name}, {hotel.city}
                  {!hotel.active && <span className="ml-2 rounded-full bg-[#e8ecec] px-2 py-0.5 text-sm text-muted">Hidden</span>}
                </p>
                <p className="text-sm text-muted">
                  {plural(hotel.starRating, "star")} · from {rupees(hotel.lowestPrice)} · {plural(hotel.roomTypes.length, "room type")}
                </p>
              </div>
              <div className="flex flex-wrap items-center gap-2">
                {hotel.active && (
                  <Link href={`/admin/hotels/${hotel.id}`} className="btn btn-plain" aria-label={`Edit ${hotel.name}`}>
                    Edit
                  </Link>
                )}
                <ShowHideButton<Hotel> path={`/admin/hotels/${hotel.id}`} name={hotel.name} active={hotel.active} onDone={replace} />
              </div>
            </li>
          ))}
        </ul>
      )}
      {data && <Pager page={data} onChange={(page) => setFilters({ ...filters, page: String(page) })} />}
    </>
  );
}
