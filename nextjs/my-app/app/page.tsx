import Link from "next/link";
import HotelPicks from "./components/HotelPicks";
import SearchTabs from "./components/SearchTabs";

const ROUTES = [
  { from: "DEL", to: "GOI", label: "Delhi to Goa", time: "2h 35m" },
  { from: "BOM", to: "BLR", label: "Mumbai to Bengaluru", time: "1h 45m" },
  { from: "MAA", to: "CCU", label: "Chennai to Kolkata", time: "2h 20m" },
  { from: "HYD", to: "DEL", label: "Hyderabad to Delhi", time: "2h 15m" },
];

export default function Home() {
  return (
    <>
      <section className="bg-peacock text-white">
        <div className="mx-auto max-w-6xl px-4 pb-12 pt-10 sm:px-6 sm:pt-14">
          <h1 className="max-w-2xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">
            Lunch in Delhi, sunset in Goa.
          </h1>
          <p className="mb-8 mt-3 max-w-xl text-lg">
            Search flights and hotels across India. We hold your seats or rooms for 10 minutes while you pay.
          </p>
          <SearchTabs />
        </div>
      </section>

      <div className="page">
        <h2 className="text-2xl font-bold">Direct flights</h2>
        <ul className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {ROUTES.map((route) => (
            <li key={route.label}>
              <Link
                href={`/flights?from=${route.from}&to=${route.to}`}
                className="card block border-l-4 border-l-marigold p-4 hover:border-peacock"
              >
                <strong className="block">{route.label}</strong>
                <span className="text-sm text-muted">{route.time} non-stop</span>
              </Link>
            </li>
          ))}
        </ul>

        <h2 className="mb-4 mt-10 text-2xl font-bold">Top-rated stays</h2>
        <HotelPicks />
      </div>
    </>
  );
}
