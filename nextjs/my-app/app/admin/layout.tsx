import type { Metadata } from "next";
import RequireLogin from "../components/RequireLogin";
import AdminNav from "./AdminNav";

export const metadata: Metadata = { title: "Admin" };

// Covers every page under /admin. The backend also refuses anyone who is not an admin.
export default function AdminLayout({ children }: { children: React.ReactNode }) {
  return (
    <RequireLogin admin>
      <div className="page">
        <AdminNav />
        {children}
      </div>
    </RequireLogin>
  );
}
