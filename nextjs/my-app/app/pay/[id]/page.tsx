import type { Metadata } from "next";
import RequireLogin from "../../components/RequireLogin";
import PayBooking from "./PayBooking";

export const metadata: Metadata = { title: "Payment" };

export default async function PayPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  return (
    <RequireLogin>
      <PayBooking id={id} />
    </RequireLogin>
  );
}
