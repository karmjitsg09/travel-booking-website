import type { Metadata } from "next";
import RequireLogin from "../components/RequireLogin";
import Trips from "./Trips";

export const metadata: Metadata = { title: "My trips" };

export default function TripsPage() {
  return (
    <RequireLogin>
      <Trips />
    </RequireLogin>
  );
}
