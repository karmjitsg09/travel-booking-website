"use client";

import { SelectField } from "../components/Field";
import HotelCard from "../components/HotelCard";
import HotelSearchForm from "../components/HotelSearchForm";
import FilterPanel from "../components/FilterPanel";
import { Empty, ErrorBox, Loading } from "../components/Messages";
import Pager from "../components/Pager";
import PriceFilter from "../components/PriceFilter";
import { plural } from "../lib/format";
import { useApi } from "../lib/hooks";
import type { Hotel, Page } from "../lib/types";
import { useFilters } from "../lib/useFilters";

const FILTERS = ["city", "checkIn", "checkOut", "guests", "minPrice", "maxPrice", "stars", "sort", "page"];

export default function HotelResults() {
  const { get, setFilters, pick } = useFilters();
  const query = pick(FILTERS).toString();
  const { data, error, reload } = useApi<Page<Hotel>>(`/hotels?${query}`);
  const hasFilters = Boolean(get("stars") || get("minPrice") || get("maxPrice"));

  return (
    <>
      <div className="card mt-5 p-5">
        <HotelSearchForm
          key={query}
          allowAny
          city={get("city")}
          checkIn={get("checkIn")}
          checkOut={get("checkOut")}
          guests={get("guests")}
        />
      </div>

      <div className="mt-6 grid items-start gap-6 lg:grid-cols-[16rem_1fr]">
        <FilterPanel>
          <SelectField label="Sort by" value={get("sort")} onChange={(e) => setFilters({ sort: e.target.value })}>
            <option value="">Lowest price</option>
            <option value="price_desc">Highest price</option>
            <option value="stars">Most stars</option>
          </SelectField>
          <SelectField label="Stars" value={get("stars")} onChange={(e) => setFilters({ stars: e.target.value })}>
            <option value="">Any</option>
            {[5, 4, 3, 2, 1].map((n) => (
              <option key={n} value={n}>
                {plural(n, "star")}
              </option>
            ))}
          </SelectField>
          <PriceFilter min={get("minPrice")} max={get("maxPrice")} onApply={setFilters} />
          {hasFilters && (
            <button
              type="button"
              className="btn btn-plain"
              onClick={() => setFilters({ stars: "", minPrice: "", maxPrice: "" })}
            >
              Clear filters
            </button>
          )}
        </FilterPanel>

        <section aria-label="Results" className="min-w-0">
          {error && <ErrorBox error={error} onRetry={reload} />}
          {!error && !data && <Loading text="Finding hotels…" />}
          {data && data.items.length === 0 && (
            <Empty title="No hotels match this search">
              Try other dates, fewer guests in a room{hasFilters && ", or clear the filters"}.
            </Empty>
          )}
          {data && data.items.length > 0 && (
            <>
              <p role="status" className="mb-3 text-muted">
                {plural(data.totalItems, "hotel")} found{get("checkIn") && " with free rooms on your dates"}.
              </p>
              <ul className="grid gap-5 sm:grid-cols-2">
                {data.items.map((hotel) => (
                  <HotelCard key={hotel.id} hotel={hotel} query={`?${pick(["checkIn", "checkOut", "guests"])}`} />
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
