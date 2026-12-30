"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { addDays } from "../lib/format";
import { useToday } from "../lib/hooks";
import { AIRPORTS } from "../lib/site";
import { Field, SelectField } from "./Field";

// allowAny is for the results page: an empty choice there means "show everything".
type Props = { allowAny?: boolean; from?: string; to?: string; date?: string; passengers?: string; cabin?: string };

export default function FlightSearchForm(props: Props) {
  const router = useRouter();
  const today = useToday();
  const [from, setFrom] = useState(props.from || (props.allowAny ? "" : "DEL"));
  const [to, setTo] = useState(props.to || (props.allowAny ? "" : "BOM"));
  const [pickedDate, setPickedDate] = useState(props.date || "");
  const [passengers, setPassengers] = useState(props.passengers || "1");
  const date = pickedDate || (props.allowAny ? "" : addDays(today, 7));

  function submit(event: React.FormEvent) {
    event.preventDefault();
    const query = new URLSearchParams({ passengers });
    if (from) query.set("from", from);
    if (to) query.set("to", to);
    if (date) query.set("date", date);
    if (props.cabin) query.set("cabin", props.cabin);
    router.push(`/flights?${query}`);
  }

  // An airport from the address bar that is not in our list still has to be shown.
  const options = (selected: string) => {
    const known = !selected || AIRPORTS.some((airport) => airport.code === selected);
    return (
      <>
        {props.allowAny && <option value="">Any city</option>}
        {!known && <option value={selected}>{selected}</option>}
        {AIRPORTS.map((airport) => (
          <option key={airport.code} value={airport.code}>
            {airport.city} ({airport.code})
          </option>
        ))}
      </>
    );
  };

  return (
    <form onSubmit={submit} className="grid items-end gap-4 sm:grid-cols-2 lg:grid-cols-[1.2fr_1.2fr_1fr_0.8fr_auto]">
      <SelectField label="From" value={from} onChange={(e) => setFrom(e.target.value)}>
        {options(from)}
      </SelectField>
      <SelectField label="To" value={to} onChange={(e) => setTo(e.target.value)}>
        {options(to)}
      </SelectField>
      <Field
        label={props.allowAny ? "Travel date (empty: any)" : "Travel date"}
        type="date"
        min={today}
        value={date}
        onChange={(e) => setPickedDate(e.target.value)}
      />
      <SelectField label="Passengers" value={passengers} onChange={(e) => setPassengers(e.target.value)}>
        {[1, 2, 3, 4, 5, 6, 7, 8, 9].map((n) => (
          <option key={n}>{n}</option>
        ))}
      </SelectField>
      <button className="btn btn-accent sm:col-span-2 lg:col-span-1">Search flights</button>
    </form>
  );
}
