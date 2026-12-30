"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useState } from "react";
import { clearSession, useSession } from "../lib/session";
import { SITE_NAME } from "../lib/site";

export default function Header() {
  const [open, setOpen] = useState(false);
  const { ready, session } = useSession();
  const pathname = usePathname();
  const close = () => setOpen(false);

  const links = [
    { href: "/flights", label: "Flights" },
    { href: "/hotels", label: "Hotels" },
  ];
  if (session) links.push({ href: "/trips", label: "My trips" }, { href: "/profile", label: "Profile" });
  if (session?.user.role === "ADMIN") links.push({ href: "/admin", label: "Admin" });

  function logOut() {
    clearSession();
    window.location.assign("/"); // a full reload also clears any private data on the page
  }

  return (
    <header className="border-b border-line bg-white">
      <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-x-6 px-4 py-3 sm:px-6">
        <Link href="/" onClick={close} className="text-xl font-extrabold tracking-tight text-peacock">
          {SITE_NAME}
        </Link>
        <button
          type="button"
          className="btn btn-plain md:hidden"
          aria-expanded={open}
          aria-controls="site-menu"
          onClick={() => setOpen(!open)}
        >
          {open ? "Close" : "Menu"}
        </button>
        <nav
          id="site-menu"
          aria-label="Main"
          className={`${open ? "flex" : "hidden"} w-full flex-col gap-1 pt-3 md:flex md:w-auto md:flex-row md:items-center md:gap-2 md:pt-0`}
        >
          {links.map((link) => {
            const current = pathname === link.href || pathname.startsWith(`${link.href}/`);
            return (
              <Link
                key={link.href}
                href={link.href}
                onClick={close}
                aria-current={current ? "page" : undefined}
                className={`rounded-lg px-3 py-2.5 font-medium hover:bg-mist ${current ? "bg-marigold-soft" : ""}`}
              >
                {link.label}
              </Link>
            );
          })}
          {ready && session && (
            <button type="button" onClick={logOut} className="btn btn-plain">
              Log out
            </button>
          )}
          {ready && !session && (
            <>
              <Link href="/login" onClick={close} className="btn btn-plain">
                Log in
              </Link>
              <Link href="/signup" onClick={close} className="btn">
                Sign up
              </Link>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}
