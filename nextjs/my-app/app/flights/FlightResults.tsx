"use client";

import { SelectField } from "../components/Field";
import FlightCard from "../components/FlightCard";
import FlightSearchForm from "../components/FlightSearchForm";
import FilterPanel from "../components/FilterPanel";
import { Empty, ErrorBox, Loading } from "../components/Messages";
import Pager from "../components/Pager";
import PriceFilter from "../components/PriceFilter";
import { CABIN_NAMES, plural } from "../lib/format";
import { useApi } from "../lib/hooks";
import type { CabinType, Flight, Page } from "../lib/types";
import { useFilters } from "../lib/useFilters";

const FILTERS = ["from", "to", "date", "passengers", "cabin", "minPrice", "maxPrice", "sort", "page"];

export default function FlightResults() {
  const { get, setFilters, pick } = useFilters();
  const query = pick(FILTERS).toString();
  const { data, error, reload } = useApi<Page<Flight>>(`/flights?${query}`);
  const hasFilters = Boolean(get("cabin") || get("minPrice") || get("maxPrice"));

  return (
    <>
      <div className="card mt-5 p-5">
        <FlightSearchForm
          key={query}
          allowAny
          from={get("from")}
          to={get("to")}
          date={get("date")}
          passengers={get("passengers")}
          cabin={get("cabin")}
        />
      </div>

      <div className="mt-6 grid items-start gap-6 lg:grid-cols-[16rem_1fr]">
        <FilterPanel>
          <SelectField label="Sort by" value={get("sort")} onChange={(e) => setFilters({ sort: e.target.value })}>
            <option value="">Departure time</option>
            <option value="price_asc">Lowest price</option>
            <option value="price_desc">Highest price</option>
          </SelectField>
          <SelectField label="Cabin" value={get("cabin")} onChange={(e) => setFilters({ cabin: e.target.value })}>
            <option value="">Any cabin</option>
            {Object.entries(CABIN_NAMES).map(([value, name]) => (
              <option key={value} value={value}>
                {name}
              </option>
            ))}
          </SelectField>
          <PriceFilter min={get("minPrice")} max={get("maxPrice")} onApply={setFilters} />
          {hasFilters && (
            <button
              type="button"
              className="btn btn-plain"
              onClick={() => setFilters({ cabin: "", minPrice: "", maxPrice: "" })}
            >
              Clear filters
            </button>
          )}
        </FilterPanel>

        <section aria-label="Results" className="min-w-0">
          {error && <ErrorBox error={error} onRetry={reload} />}
          {!error && !data && <Loading text="Finding flights…" />}
          {data && data.items.length === 0 && (
            <Empty title="No flights match this search">
              Try another date{hasFilters && ", or clear the filters"}. Not every pair of cities has a direct flight.
            </Empty>
          )}
          {data && data.items.length > 0 && (
            <>
              <p role="status" className="mb-3 text-muted">
                {plural(data.totalItems, "flight")} found. Times are in India time.
              </p>
              <ul className="grid gap-5">
                {data.items.map((flight) => (
                  <FlightCard
                    key={flight.id}
                    flight={flight}
                    seats={Number(get("passengers")) || 1}
                    cabin={(get("cabin") as CabinType) || undefined}
                  />
                ))}
              </ul>
              <Pager page={data} onChange={(page) => setFilters({ page: String(page) })} />
            </>
          )}
        </section>
      </div>
    </>
  );
}
