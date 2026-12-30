"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { Field, SelectField } from "../../components/Field";
import { FormError } from "../../components/Messages";
import { api, ApiError, toApiError } from "../../lib/api";
import { CABIN_NAMES, fromIndiaInput, toIndiaInput } from "../../lib/format";
import type { Flight } from "../../lib/types";

const STATUSES = ["SCHEDULED", "DELAYED", "BOARDING", "DEPARTED", "LANDED", "CANCELLED"];

// Used for both adding (no flight given) and editing.
export default function FlightForm({ flight }: { flight?: Flight }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);
  const [rows, setRows] = useState(() => (flight ? flight.cabins.map((_, i) => i) : [0]));

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const text = (name: string) => String(form.get(name) ?? "").trim();
    const body = {
      flightNumber: text("flightNumber"),
      airline: text("airline"),
      fromCode: text("fromCode"),
      fromCity: text("fromCity"),
      toCode: text("toCode"),
      toCity: text("toCity"),
      departureTime: fromIndiaInput(text("departureTime")),
      arrivalTime: fromIndiaInput(text("arrivalTime")),
      status: text("status"),
      cabins: rows.map((_, i) => ({
        type: text(`cabins[${i}].type`),
        price: text(`cabins[${i}].price`) || null,
        totalSeats: Number(text(`cabins[${i}].totalSeats`)) || 0,
      })),
    };
    setBusy(true);
    setError(null);
    try {
      await (flight ? api(`/admin/flights/${flight.id}`, "PUT", body) : api("/admin/flights", "POST", body));
      router.push("/admin/flights");
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="mt-5 grid gap-5">
      <div className="card grid gap-4 p-5 sm:grid-cols-2">
        <Field label="Flight number" name="flightNumber" defaultValue={flight?.flightNumber} error={error} />
        <Field label="Airline" name="airline" defaultValue={flight?.airline} error={error} />
        <Field label="From airport code" name="fromCode" maxLength={3} hint="3 letters, for example DEL" defaultValue={flight?.fromCode} error={error} />
        <Field label="From city" name="fromCity" defaultValue={flight?.fromCity} error={error} />
        <Field label="To airport code" name="toCode" maxLength={3} hint="3 letters, for example BOM" defaultValue={flight?.toCode} error={error} />
        <Field label="To city" name="toCity" defaultValue={flight?.toCity} error={error} />
        <Field
          label="Departure (India time)"
          name="departureTime"
          type="datetime-local"
          defaultValue={flight && toIndiaInput(flight.departureTime)}
          error={error}
        />
        <Field
          label="Arrival (India time)"
          name="arrivalTime"
          type="datetime-local"
          defaultValue={flight && toIndiaInput(flight.arrivalTime)}
          error={error}
        />
        <SelectField label="Status" name="status" defaultValue={flight?.status} error={error}>
          {STATUSES.map((status) => (
            <option key={status} value={status}>
              {status[0] + status.slice(1).toLowerCase()}
            </option>
          ))}
        </SelectField>
      </div>

      {rows.map((row, i) => (
        <fieldset key={row} className="card grid items-start gap-4 p-5 sm:grid-cols-3">
          <legend className="px-1 font-bold">Cabin {i + 1}</legend>
          <SelectField label="Type" name={`cabins[${i}].type`} defaultValue={flight?.cabins[row]?.type} error={error}>
            {Object.entries(CABIN_NAMES).map(([value, name]) => (
              <option key={value} value={value}>
                {name}
              </option>
            ))}
          </SelectField>
          <Field label="Price (₹)" name={`cabins[${i}].price`} type="number" step="0.01" defaultValue={flight?.cabins[row]?.price} error={error} />
          <Field label="Total seats" name={`cabins[${i}].totalSeats`} type="number" defaultValue={flight?.cabins[row]?.totalSeats} error={error} />
          {rows.length > 1 && (
            <button type="button" className="btn btn-plain sm:col-span-3 sm:justify-self-start" onClick={() => setRows(rows.filter((r) => r !== row))}>
              Remove cabin {i + 1}
            </button>
          )}
        </fieldset>
      ))}
      {rows.length < 3 && (
        <button type="button" className="btn btn-plain justify-self-start" onClick={() => setRows([...rows, Math.max(...rows) + 1])}>
          Add a cabin
        </button>
      )}

      <FormError error={error} />
      <button className="btn" disabled={busy}>
        {busy ? "Saving…" : flight ? "Save changes" : "Add flight"}
      </button>
    </form>
  );
}
