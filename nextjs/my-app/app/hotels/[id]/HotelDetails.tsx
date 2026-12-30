"use client";

import Link from "next/link";
import { Field, SelectField } from "../../components/Field";
import { Stars } from "../../components/HotelCard";
import HotelPicture from "../../components/HotelPicture";
import { ErrorBox, Loading } from "../../components/Messages";
import { addDays, day, plural, rupees } from "../../lib/format";
import { useApi, useToday } from "../../lib/hooks";
import type { Hotel, Page, RoomType } from "../../lib/types";
import { useFilters } from "../../lib/useFilters";

export default function HotelDetails({ id }: { id: string }) {
  const { get, setFilters } = useFilters();
  const today = useToday();
  const checkIn = get("checkIn") || addDays(today, 7);
  const checkOut = get("checkOut") > checkIn ? get("checkOut") : addDays(checkIn, 2);
  const guests = Math.min(Math.max(Number(get("guests")) || 2, 1), 30);
  const rooms = Math.min(Math.max(Number(get("rooms")) || 1, 1), 10);

  const { data: hotel, error, reload } = useApi<Hotel>(`/hotels/${encodeURIComponent(id)}`);

  // Searching with dates leaves out full rooms, so it tells us which rooms are free.
  const freeQuery = hotel && today ? new URLSearchParams({ city: hotel.city, checkIn, checkOut, size: "50" }) : null;
  const free = useApi<Page<Hotel>>(freeQuery ? `/hotels?${freeQuery}` : null);
  const freeRooms = free.data?.items.find((item) => item.id === id)?.roomTypes.map((room) => room.name) ?? [];

  if (error) return <ErrorBox error={error} onRetry={reload} />;
  if (!hotel) return <Loading text="Loading hotel…" />;

  function roomAction(room: RoomType) {
    if (free.error) return <p className="text-sm text-danger">Choose different dates</p>;
    if (!free.data) return <p className="text-sm text-muted">Checking dates…</p>;
    if (!freeRooms.includes(room.name)) return <p className="font-semibold text-danger">Full on these dates</p>;
    if (guests > room.capacity * rooms) {
      return <p className="text-sm font-semibold text-danger">Too small for {plural(guests, "guest")}. Add another room.</p>;
    }
    const query = new URLSearchParams({
      hotelId: id,
      room: room.name,
      checkIn,
      checkOut,
      rooms: String(rooms),
      guests: String(guests),
    });
    return (
      <Link href={`/book/hotel?${query}`} className="btn" aria-label={`Book ${room.name}`}>
        Book
      </Link>
    );
  }

  return (
    <>
      <Stars count={hotel.starRating} />
      <h1 className="text-3xl font-bold">{hotel.name}</h1>
      <p className="text-muted">
        {hotel.address}
      </p>
      <HotelPicture src={hotel.images[0]} alt={`Drawing of ${hotel.name}`} className="mt-5 h-56 w-full rounded-2xl sm:h-80" />
      {hotel.description && <p className="mt-5 max-w-prose">{hotel.description}</p>}
      <ul className="mt-4 flex flex-wrap gap-2">
        {hotel.amenities.map((name) => (
          <li key={name} className="rounded-full border border-line bg-white px-3 py-1 text-sm">
            {name}
          </li>
        ))}
      </ul>

      <h2 className="mt-8 text-2xl font-bold">Choose your dates</h2>
      <div className="card mt-3 grid gap-4 p-5 sm:grid-cols-2 lg:grid-cols-4">
        <Field
          label="Check-in"
          type="date"
          min={today}
          value={checkIn}
          onChange={(e) => e.target.value && setFilters({ checkIn: e.target.value }, true)}
        />
        <Field
          label="Check-out"
          type="date"
          min={addDays(checkIn, 1)}
          max={addDays(checkIn, 30)}
          value={checkOut}
          onChange={(e) => e.target.value && setFilters({ checkOut: e.target.value }, true)}
        />
        <SelectField label="Guests" value={guests} onChange={(e) => setFilters({ guests: e.target.value }, true)}>
          {Array.from({ length: 30 }, (_, i) => (
            <option key={i}>{i + 1}</option>
          ))}
        </SelectField>
        <SelectField label="Rooms" value={rooms} onChange={(e) => setFilters({ rooms: e.target.value }, true)}>
          {Array.from({ length: 10 }, (_, i) => (
            <option key={i}>{i + 1}</option>
          ))}
        </SelectField>
      </div>

      <h2 className="mt-8 text-2xl font-bold">Rooms</h2>
      {today && (
        <p className="text-muted">
          {day(checkIn)} to {day(checkOut)}
        </p>
      )}
      {free.error && (
        <div className="mt-3">
          <ErrorBox error={free.error} />
        </div>
      )}
      <ul className="mt-3 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        {hotel.roomTypes.map((room) => (
          <li key={room.name} className="card flex flex-col overflow-hidden">
            <HotelPicture src={room.images?.[0]} alt={`Drawing of the ${room.name} room`} className="h-40 w-full" />
            <div className="flex flex-1 flex-col gap-3 p-5">
              <div>
                <h3 className="text-lg font-bold">{room.name}</h3>
                <p className="text-sm text-muted">Fits up to {plural(room.capacity, "guest")}</p>
              </div>
              <p>
                <strong className="text-xl tabular-nums">{rupees(room.pricePerNight)}</strong>{" "}
                <span className="text-sm text-muted">a room, each night</span>
              </p>
              <div className="mt-auto grid">{roomAction(room)}</div>
            </div>
          </li>
        ))}
      </ul>
    </>
  );
}
