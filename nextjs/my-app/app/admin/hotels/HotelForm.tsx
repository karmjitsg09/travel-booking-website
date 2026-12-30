"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { Field, SelectField, TextAreaField } from "../../components/Field";
import { FormError } from "../../components/Messages";
import { api, ApiError, toApiError } from "../../lib/api";
import type { Hotel } from "../../lib/types";

// Used for both adding (no hotel given) and editing.
export default function HotelForm({ hotel }: { hotel?: Hotel }) {
  const router = useRouter();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<ApiError | null>(null);
  const [rows, setRows] = useState(() => (hotel ? hotel.roomTypes.map((_, i) => i) : [0]));

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const text = (name: string) => String(form.get(name) ?? "").trim();
    const list = (name: string) => text(name).split(/[,\n]/).map((item) => item.trim()).filter(Boolean);
    const body = {
      name: text("name"),
      city: text("city"),
      address: text("address"),
      description: text("description"),
      starRating: Number(text("starRating")),
      amenities: list("amenities"),
      images: list("images"),
      roomTypes: rows.map((_, i) => ({
        name: text(`roomTypes[${i}].name`),
        pricePerNight: text(`roomTypes[${i}].pricePerNight`) || null,
        capacity: Number(text(`roomTypes[${i}].capacity`)) || 0,
        totalRooms: Number(text(`roomTypes[${i}].totalRooms`)) || 0,
        images: list(`roomTypes[${i}].images`),
      })),
    };
    setBusy(true);
    setError(null);
    try {
      await (hotel ? api(`/admin/hotels/${hotel.id}`, "PUT", body) : api("/admin/hotels", "POST", body));
      router.push("/admin/hotels");
    } catch (e) {
      setError(toApiError(e));
      setBusy(false);
    }
  }

  return (
    <form onSubmit={submit} noValidate className="mt-5 grid gap-5">
      <div className="card grid gap-4 p-5 sm:grid-cols-2">
        <Field label="Name" name="name" defaultValue={hotel?.name} error={error} />
        <Field label="City" name="city" defaultValue={hotel?.city} error={error} />
        <Field label="Address" name="address" defaultValue={hotel?.address} error={error} className="sm:col-span-2" />
        <TextAreaField label="Description" name="description" defaultValue={hotel?.description ?? ""} error={error} className="sm:col-span-2" />
        <SelectField label="Stars" name="starRating" defaultValue={hotel?.starRating ?? 3} error={error}>
          {[1, 2, 3, 4, 5].map((n) => (
            <option key={n}>{n}</option>
          ))}
        </SelectField>
        <Field label="Amenities" name="amenities" hint="Separate with commas" defaultValue={hotel?.amenities.join(", ")} error={error} />
        <TextAreaField
          label="Pictures"
          name="images"
          hint="One address on each line, for example /images/hotels/beach.svg"
          defaultValue={hotel?.images.join("\n")}
          error={error}
          className="sm:col-span-2"
        />
      </div>

      {rows.map((row, i) => {
        const room = hotel?.roomTypes[row];
        return (
          <fieldset key={row} className="card grid items-start gap-4 p-5 sm:grid-cols-2">
            <legend className="px-1 font-bold">Room type {i + 1}</legend>
            <Field label="Room name" name={`roomTypes[${i}].name`} defaultValue={room?.name} error={error} />
            <Field label="Price each night (₹)" name={`roomTypes[${i}].pricePerNight`} type="number" step="0.01" defaultValue={room?.pricePerNight} error={error} />
            <Field label="Guests in a room" name={`roomTypes[${i}].capacity`} type="number" defaultValue={room?.capacity} error={error} />
            <Field label="Number of rooms" name={`roomTypes[${i}].totalRooms`} type="number" defaultValue={room?.totalRooms} error={error} />
            <Field label="Room picture (optional)" name={`roomTypes[${i}].images`} defaultValue={room?.images?.join(", ")} error={error} className="sm:col-span-2" />
            {rows.length > 1 && (
              <button type="button" className="btn btn-plain justify-self-start" onClick={() => setRows(rows.filter((r) => r !== row))}>
                Remove room type {i + 1}
              </button>
            )}
          </fieldset>
        );
      })}
      <button type="button" className="btn btn-plain justify-self-start" onClick={() => setRows([...rows, Math.max(...rows) + 1])}>
        Add a room type
      </button>

      <FormError error={error} />
      <button className="btn" disabled={busy}>
        {busy ? "Saving…" : hotel ? "Save changes" : "Add hotel"}
      </button>
    </form>
  );
}
