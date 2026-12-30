"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

const LINKS = [
  { href: "/admin/flights", label: "Flights" },
  { href: "/admin/hotels", label: "Hotels" },
  { href: "/admin/bookings", label: "Bookings" },
];

export default function AdminNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="Admin" className="mb-6 flex flex-wrap items-center gap-2">
      <strong className="mr-2">Admin</strong>
      {LINKS.map((link) => (
        <Link
          key={link.href}
          href={link.href}
          aria-current={pathname.startsWith(link.href) ? "page" : undefined}
          className={`btn btn-plain ${pathname.startsWith(link.href) ? "border-peacock bg-marigold-soft" : ""}`}
        >
          {link.label}
        </Link>
      ))}
    </nav>
  );
}
