"use client";

import { useState } from "react";
import { GenericCover } from "@/components/generic-cover";

type Props = { src: string | null; className?: string; loadFirst?: boolean };

export function Cover({ src, className = "", loadFirst = false }: Props) {
  const [failed, setFailed] = useState(false);

  function checkImage(image: HTMLImageElement | null) {
    if (image?.complete && image.naturalWidth === 0) setFailed(true);
  }

  return (
    <div className={`relative overflow-hidden bg-shallow transition-opacity duration-500 group-data-read:opacity-45 ${className}`}>
      {src && !failed ? (
        // eslint-disable-next-line @next/next/no-img-element
        <img
          ref={checkImage}
          src={src}
          alt=""
          loading={loadFirst ? "eager" : "lazy"}
          fetchPriority={loadFirst ? "high" : "auto"}
          referrerPolicy="no-referrer"
          onError={() => setFailed(true)}
          className="absolute inset-0 size-full object-cover transition-transform duration-700 ease-out group-hover:scale-104"
        />
      ) : (
        <GenericCover />
      )}
    </div>
  );
}
