import type { Metadata } from "next";
import RequireLogin from "../components/RequireLogin";
import Profile from "./Profile";

export const metadata: Metadata = { title: "Profile" };

export default function ProfilePage() {
  return (
    <RequireLogin>
      <Profile />
    </RequireLogin>
  );
}
