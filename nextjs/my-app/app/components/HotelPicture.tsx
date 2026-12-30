"use client";

import Image from "next/image";
import { useState } from "react";

const SPARE = "/images/hotels/city.svg";

// Admins can type any picture address, so a broken one falls back to a drawing.
export default function HotelPicture({ src, alt, className = "" }: { src?: string; alt: string; className?: string }) {
  const [failed, setFailed] = useState(false);
  const usable = src && !failed && /^(\/(?!\/)|https:\/\/)/.test(src);
  return (
    <Image
      src={usable ? src : SPARE}
      alt={alt}
      width={800}
      height={500}
      unoptimized
      onError={() => setFailed(true)}
      className={`object-cover ${className}`}
    />
  );
}
