"use client";

import { useApi } from "../lib/hooks";
import type { Hotel, Page } from "../lib/types";
import HotelCard from "./HotelCard";
import { Empty, ErrorBox, Loading } from "./Messages";

export default function HotelPicks() {
  const { data, error, reload } = useApi<Page<Hotel>>("/hotels?sort=stars&size=3");
  if (error) return <ErrorBox error={error} onRetry={reload} />;
  if (!data) return <Loading text="Loading hotels…" />;
  if (data.items.length === 0) return <Empty title="No hotels yet" />;
  return (
    <ul className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
      {data.items.map((hotel) => (
        <HotelCard key={hotel.id} hotel={hotel} />
      ))}
    </ul>
  );
}
