"use client";

import { useState } from "react";
import FlightSearchForm from "./FlightSearchForm";
import HotelSearchForm from "./HotelSearchForm";

export default function SearchTabs() {
  const [tab, setTab] = useState<"flights" | "hotels">("flights");
  const style = (name: string) =>
    `min-h-11 cursor-pointer rounded-t-xl px-5 py-2 font-semibold ${
      tab === name ? "bg-white text-ink" : "bg-peacock-dark text-white hover:underline"
    }`;

  return (
    <section aria-label="Search">
      <div className="flex gap-1">
        <button type="button" aria-pressed={tab === "flights"} className={style("flights")} onClick={() => setTab("flights")}>
          Flights
        </button>
        <button type="button" aria-pressed={tab === "hotels"} className={style("hotels")} onClick={() => setTab("hotels")}>
          Hotels
        </button>
      </div>
      <div className="rounded-2xl rounded-tl-none bg-white p-5 text-ink shadow-lg">
        {tab === "flights" ? <FlightSearchForm /> : <HotelSearchForm />}
      </div>
    </section>
  );
}
