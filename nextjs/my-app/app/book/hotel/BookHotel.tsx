"use client";

import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { Empty, ErrorBox, FormError, Loading } from "../../components/Messages";
import TravellerFields, { readTravellers } from "../../components/TravellerFields";
import { day, plural, rupees } from "../../lib/format";
import { useApi } from "../../lib/hooks";
import type { Hotel } from "../../lib/types";
import { useBooking } from "../../lib/useBooking";

export default function BookHotel() {
  const params = useSearchParams();
  const hotelId = params.get("hotelId");
  const checkIn = params.get("checkIn");
  const checkOut = params.get("checkOut");
  const roomCount = Math.min(Math.max(Number(params.get("rooms")) || 1, 1), 10);
  const guests = Math.min(Math.max(Number(params.get("guests")) || 1, 1), 30);
  const { data: hotel, error: loadError, reload } = useApi<Hotel>(
    hotelId ? `/hotels/${encodeURIComponent(hotelId)}` : null,
  );
  const { book, busy, error } = useBooking();
  const room = hotel?.roomTypes.find((r) => r.name === params.get("room"));
  const isDay = (value: string | null) => /^\d{4}-\d{2}-\d{2}$/.test(value ?? "");

  function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const travellers = readTravellers(new FormData(event.currentTarget), guests);
    book("/bookings/hotels", { hotelId, roomTypeName: room?.name, checkIn, checkOut, roomCount, travellers });
  }

  if (loadError) return <div className="page"><ErrorBox error={loadError} onRetry={reload} /></div>;
  if (hotelId && !hotel) return <div className="page"><Loading text="Loading hotel…" /></div>;
  if (!hotel || !room || !isDay(checkIn) || !isDay(checkOut)) {
    return (
      <div className="page">
        <Empty title="Choose a room first">
          <Link href="/hotels" className="link">Search hotels</Link>
        </Empty>
      </div>
    );
  }

  return (
    <div className="page max-w-3xl">
      <h1 className="text-3xl font-bold">Who is staying?</h1>
      <section aria-label="Your stay" className="card mt-5 p-5">
        <h2 className="text-lg font-bold">{hotel.name}</h2>
        <p className="text-muted">
          {day(checkIn!)} to {day(checkOut!)}
        </p>
        <p className="mt-4 border-t border-line pt-4">
          {room.name}, {plural(roomCount, "room")}, {plural(guests, "guest")}. <strong>{rupees(room.pricePerNight)}</strong>{" "}
          a room each night, before taxes and fees.
        </p>
      </section>

      <form onSubmit={submit} noValidate className="mt-6 grid gap-5">
        <TravellerFields count={guests} error={error} />
        <FormError error={error} />
        <p className="text-muted">You’ll see the full price next. Your rooms are then held for 10 minutes.</p>
        <button className="btn btn-accent" disabled={busy}>
          {busy ? "Holding your rooms…" : "Hold rooms and see price"}
        </button>
      </form>
    </div>
  );
}
