import type { Metadata } from "next";
import { Suspense } from "react";
import { Loading } from "../components/Messages";
import HotelResults from "./HotelResults";

export const metadata: Metadata = { title: "Hotels" };

export default function HotelsPage() {
  return (
    <div className="page">
      <h1 className="text-3xl font-bold">Hotels</h1>
      <Suspense fallback={<Loading />}>
        <HotelResults />
      </Suspense>
    </div>
  );
}
