"use client";

import { use } from "react";
import { ErrorBox, Loading } from "../../../components/Messages";
import { useApi } from "../../../lib/hooks";
import type { Hotel } from "../../../lib/types";
import HotelForm from "../HotelForm";

export default function EditHotelPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params);
  const { data, error, reload } = useApi<Hotel>(`/hotels/${encodeURIComponent(id)}`);
  return (
    <div className="max-w-3xl">
      <h1 className="text-3xl font-bold">Edit hotel</h1>
      {error && <ErrorBox error={error} onRetry={reload} />}
      {!error && !data && <Loading text="Loading hotel…" />}
      {data && <HotelForm hotel={data} />}
    </div>
  );
}
