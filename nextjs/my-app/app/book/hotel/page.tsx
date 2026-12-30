import type { Metadata } from "next";
import { Suspense } from "react";
import RequireLogin from "../../components/RequireLogin";
import BookHotel from "./BookHotel";

export const metadata: Metadata = { title: "Book a hotel" };

export default function BookHotelPage() {
  return (
    <RequireLogin>
      <Suspense>
        <BookHotel />
      </Suspense>
    </RequireLogin>
  );
}
