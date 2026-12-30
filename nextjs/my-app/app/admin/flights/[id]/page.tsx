"use client";

import { use } from "react";
import { ErrorBox, Loading } from "../../../components/Messages";
import { useApi } from "../../../lib/hooks";
import type { Flight } from "../../../lib/types";
import FlightForm from "../FlightForm";

export default function EditFlightPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const { data, error, reload } = useApi<Flight>(`/flights/${encodeURIComponent(id)}`);
  return (
    <div className="max-w-3xl">
      <h1 className="text-3xl font-bold">Edit flight</h1>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading flight…" />}
      {data && <FlightForm flight={data} />}
    </div>
  );
}
