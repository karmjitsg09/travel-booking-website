import Link from "next/link";
import { CABIN_NAMES, day, duration, rupees, time } from "../lib/format";
import type { CabinType, Flight } from "../lib/types";

export function FlightRoute({ flight }: { flight: Flight }) {
  return (
    <div className="grid grid-cols-[auto_1fr_auto] items-center gap-3 sm:gap-5">
      <div>
        <p className="text-2xl font-bold tabular-nums sm:text-3xl">{time(flight.departureTime)}</p>
        <p className="font-semibold">{flight.fromCode}</p>
        <p className="text-sm text-muted">{flight.fromCity}</p>
      </div>
      <div className="min-w-0 text-center text-sm text-muted">
        {duration(flight.durationMinutes)}
        <div aria-hidden className="my-1 flex items-center">
          <span className="size-2.5 rounded-full border-2 border-peacock" />
          <span className="flex-1 border-t-2 border-dotted border-peacock" />
          <span className="size-2.5 rounded-full bg-peacock" />
        </div>
        Non-stop
      </div>
      <div className="text-right">
        <p className="text-2xl font-bold tabular-nums sm:text-3xl">{time(flight.arrivalTime)}</p>
        {day(flight.departureTime) !== day(flight.arrivalTime) && <p className="text-sm font-semibold text-peacock">next day</p>}
        <p className="font-semibold">{flight.toCode}</p>
        <p className="text-sm text-muted">{flight.toCity}</p>
      </div>
    </div>
  );
}

export default function FlightCard({ flight, seats, cabin }: { flight: Flight; seats: number; cabin?: CabinType }) {
  const cabins = cabin ? flight.cabins.filter((c) => c.type === cabin) : flight.cabins;
  return (
    <li className="card">
      <div className="p-5">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-x-4 gap-y-1 text-sm">
          <h2 className="text-base font-bold">
            {flight.airline} <span className="font-normal text-muted">{flight.flightNumber}</span>
          </h2>
          <p className="text-muted">
            {day(flight.departureTime)}
            {flight.status === "DELAYED" && <strong className="ml-2 text-danger">Delayed</strong>}
          </p>
        </div>
        <FlightRoute flight={flight} />
      </div>
      <ul className="stub grid gap-3 p-5 sm:grid-cols-3">
        {cabins.map((c) => {
          const enough = c.availableSeats >= seats;
          const query = new URLSearchParams({ flightId: flight.id, cabin: c.type, seats: String(seats) });
          return (
            <li key={c.type} className="flex items-center justify-between gap-3 rounded-xl bg-mist p-3 sm:flex-col sm:items-stretch">
              <div>
                <p className="text-sm font-semibold">{CABIN_NAMES[c.type]}</p>
                <p className="text-xl font-bold tabular-nums">{rupees(c.price)}</p>
                <p className={`text-sm ${c.availableSeats < 10 ? "font-semibold text-danger" : "text-muted"}`}>
                  {c.availableSeats === 0 ? "Sold out" : `${c.availableSeats} seats left`}
                </p>
              </div>
              {enough ? (
                <Link
                  href={`/book/flight?${query}`}
                  className="btn"
                  aria-label={`Book ${CABIN_NAMES[c.type]} on ${flight.flightNumber}`}
                >
                  Book
                </Link>
              ) : (
                <p className="text-sm text-muted">Not enough seats</p>
              )}
            </li>
          );
        })}
      </ul>
    </li>
  );
}
