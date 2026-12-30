import type { Metadata } from "next";
import { Suspense } from "react";
import { Loading } from "../../components/Messages";
import HotelDetails from "./HotelDetails";

export const metadata: Metadata = { title: "Hotel details" };

export default async function HotelPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return (
    <div className="page">
      <Suspense fallback={<Loading />}>
        <HotelDetails id={id} />
      </Suspense>
    </div>
  );
}
