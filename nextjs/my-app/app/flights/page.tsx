import type { Metadata } from "next";
import { Suspense } from "react";
import { Loading } from "../components/Messages";
import FlightResults from "./FlightResults";

export const metadata: Metadata = { title: "Flights" };

export default function FlightsPage() {
  return (
    <div className="page">
      <h1 className="text-3xl font-bold">Flights</h1>
      <Suspense fallback={<Loading />}>
        <FlightResults />
      </Suspense>
    </div>
  );
}
