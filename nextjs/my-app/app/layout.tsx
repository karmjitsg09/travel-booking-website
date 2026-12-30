import type { Metadata } from "next";
import { Anek_Latin } from "next/font/google";
import "./globals.css";
import Footer from "./components/Footer";
import Header from "./components/Header";
import { SITE_NAME } from "./lib/site";

const anek = Anek_Latin({ variable: "--font-anek", subsets: ["latin"] });

export const metadata: Metadata = {
  title: { default: `${SITE_NAME}: flights and hotels in India`, template: `%s | ${SITE_NAME}` },
  description: "Search flights and hotels across India, book your seats or rooms and keep all your trips in one place.",
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="en" className={`${anek.variable} h-full antialiased`}>
      <body className="flex min-h-full flex-col font-sans">
        <a href="#main" className="btn btn-accent sr-only z-50 focus:not-sr-only focus:absolute focus:m-2">
          Skip to content
        </a>
        <Header />
        <main id="main" className="flex-1">
          {children}
        </main>
        <Footer />
      </body>
    </html>
  );
}
