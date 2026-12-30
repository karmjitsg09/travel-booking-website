"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { addDays } from "../lib/format";
import { useToday } from "../lib/hooks";
import { HOTEL_CITIES } from "../lib/site";
import { Field, SelectField } from "./Field";

// allowAny is for the results page: an empty choice there means "show everything".
type Props = { allowAny?: boolean; city?: string; checkIn?: string; checkOut?: string; guests?: string };

export default function HotelSearchForm(props: Props) {
  const router = useRouter();
  const today = useToday();
  const [city, setCity] = useState(props.city || (props.allowAny ? "" : "Goa"));
  const [pickedIn, setPickedIn] = useState(props.checkIn || "");
  const [pickedOut, setPickedOut] = useState(props.checkOut || "");
  const [guests, setGuests] = useState(props.guests || "2");
  const checkIn = pickedIn || (props.allowAny ? "" : addDays(today, 7));
  // Moving check-in past check-out moves check-out too.
  const checkOut = checkIn && pickedOut > checkIn ? pickedOut : addDays(checkIn, 2);
  const known = !city || HOTEL_CITIES.includes(city);

  function submit(event: React.FormEvent) {
    event.preventDefault();
    const query = new URLSearchParams({ guests });
    if (city) query.set("city", city);
    if (checkIn) {
      query.set("checkIn", checkIn);
      query.set("checkOut", checkOut);
    }
    router.push(`/hotels?${query}`);
  }

  return (
    <form onSubmit={submit} className="grid items-end gap-4 sm:grid-cols-2 lg:grid-cols-[1.2fr_1fr_1fr_0.8fr_auto]">
      <SelectField label="City" value={city} onChange={(e) => setCity(e.target.value)}>
        {props.allowAny && <option value="">Any city</option>}
        {!known && <option>{city}</option>}
        {HOTEL_CITIES.map((name) => (
          <option key={name}>{name}</option>
        ))}
      </SelectField>
      <Field
        label="Check-in"
        type="date"
        min={today}
        value={checkIn}
        onChange={(e) => setPickedIn(e.target.value)}
      />
      <Field
        label="Check-out"
        type="date"
        disabled={!checkIn}
        min={addDays(checkIn, 1)}
        max={addDays(checkIn, 30)}
        value={checkOut}
        onChange={(e) => setPickedOut(e.target.value)}
      />
      <SelectField label="Guests in a room" value={guests} onChange={(e) => setGuests(e.target.value)}>
        {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((n) => (
          <option key={n}>{n}</option>
        ))}
      </SelectField>
      <button className="btn btn-accent sm:col-span-2 lg:col-span-1">Search hotels</button>
    </form>
  );
}
