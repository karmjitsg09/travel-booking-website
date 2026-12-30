"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { FlightRoute } from "../../components/FlightCard";
import { Empty, ErrorBox, FormError, Loading } from "../../components/Messages";
import TravellerFields, { readTravellers } from "../../components/TravellerFields";
import { CABIN_NAMES, day, plural, rupees } from "../../lib/format";
import { useApi } from "../../lib/hooks";
import type { Flight } from "../../lib/types";
import { useBooking } from "../../lib/useBooking";

export default function BookFlight() {
  const params = useSearchParams();
  const flightId = params.get("flightId");
  const seats = Math.min(Math.max(Number(params.get("seats")) || 1, 1), 9);
  const { data: flight, error: loadError, reload } = useApi<Flight>(
    flightId ? `/flights/${encodeURIComponent(flightId)}` : null,
  );
  const { book, busy, error } = useBooking();
  const cabin = flight?.cabins.find((c) => c.type === params.get("cabin"));

  function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const travellers = readTravellers(new FormData(event.currentTarget), seats);
    book("/bookings/flights", { flightId, cabinType: cabin?.type, seatCount: seats, travellers });
  }

  if (loadError) return <div className="page"><ErrorBox error={loadError} onRetry={reload} /></div>;
  if (flightId && !flight) return <div className="page"><Loading text="Loading flight…" /></div>;
  if (!flight || !cabin) {
    return (
      <div className="page">
        <Empty title="Choose a flight first">
          <Link href="/flights" className="link">Search flights</Link>
        </Empty>
      </div>
    );
  }

  return (
    <div className="page max-w-3xl">
      <h1 className="text-3xl font-bold">Who is flying?</h1>
      <section aria-label="Your flight" className="card mt-5 p-5">
        <p className="mb-4 flex flex-wrap justify-between gap-2">
          <strong>
            {flight.airline} {flight.flightNumber}
          </strong>
          <span className="text-muted">{day(flight.departureTime)}</span>
        </p>
        <FlightRoute flight={flight} />
        <p className="mt-4 border-t border-line pt-4">
          {CABIN_NAMES[cabin.type]}, {plural(seats, "seat")}. <strong>{rupees(cabin.price)}</strong> each, before taxes
          and fees.
        </p>
      </section>

      <form onSubmit={submit} noValidate className="mt-6 grid gap-5">
        <TravellerFields count={seats} error={error} />
        <FormError error={error} />
        <p className="text-muted">You’ll see the full price next. Your seats are then held for 10 minutes.</p>
        <button className="btn btn-accent" disabled={busy}>
          {busy ? "Holding your seats…" : "Hold seats and see price"}
        </button>
      </form>
    </div>
  );
}
