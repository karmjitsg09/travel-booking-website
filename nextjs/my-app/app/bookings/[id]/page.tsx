import type { Metadata } from "next";
import RequireLogin from "../../components/RequireLogin";
import BookingDetails from "./BookingDetails";

export const metadata: Metadata = { title: "Your booking" };

export default async function BookingPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return (
    <RequireLogin>
      <BookingDetails id={id} />
    </RequireLogin>
  );
}
