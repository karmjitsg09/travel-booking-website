import { SITE_NAME } from "../lib/site";

export default function Footer() {
  return (
    <footer className="mt-12 border-t border-line bg-white">
      <div className="mx-auto max-w-6xl px-4 py-6 text-sm text-muted sm:px-6">
        <p className="font-semibold text-ink">{SITE_NAME}</p>
        <p>A student internship project. The airlines, hotels and prices are made up, and no real tickets are sold.</p>
      </div>
    </footer>
  );
}
