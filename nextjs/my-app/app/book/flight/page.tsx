import type { Metadata } from "next";
import { Suspense } from "react";
import RequireLogin from "../../components/RequireLogin";
import BookFlight from "./BookFlight";

export const metadata: Metadata = { title: "Book a flight" };

export default function BookFlightPage() {
  return (
    <RequireLogin>
      <Suspense>
        <BookFlight />
      </Suspense>
    </RequireLogin>
  );
}
