import Link from "next/link";
import { rupees } from "../lib/format";
import type { Hotel } from "../lib/types";
import HotelPicture from "./HotelPicture";

export function Stars({ count }: { count: number }) {
  return (
    <span role="img" aria-label={`${count} star hotel`} className="text-[#8a5a00]">
      {"★".repeat(count)}
    </span>
  );
}

// query carries the chosen dates and guests to the hotel page
export default function HotelCard({ hotel, query = "" }: { hotel: Hotel; query?: string }) {
  return (
    <li className="card flex flex-col overflow-hidden">
      <HotelPicture src={hotel.images[0]} alt="" className="h-44 w-full" />
      <div className="flex flex-1 flex-col p-5">
        <Stars count={hotel.starRating} />
        <h2 className="text-lg font-bold">{hotel.name}</h2>
        <p className="text-sm text-muted">{hotel.address}</p>
        <p className="mt-2 text-sm">{hotel.amenities.slice(0, 3).join(" · ")}</p>
        <div className="mt-auto flex flex-wrap items-end justify-between gap-3 pt-4">
          <p>
            <span className="text-sm text-muted">From</span>
            <br />
            <strong className="text-xl tabular-nums">{rupees(hotel.lowestPrice)}</strong>{" "}
            <span className="text-sm text-muted">a night</span>
          </p>
          <Link href={`/hotels/${hotel.id}${query}`} className="btn" aria-label={`See rooms at ${hotel.name}`}>
            See rooms
          </Link>
        </div>
      </div>
    </li>
  );
}
