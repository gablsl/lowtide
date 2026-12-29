"use client";

import { useState } from "react";
import { GenericCover } from "@/components/generic-cover";

type Props = { src: string | null; className?: string; loadFirst?: boolean };

/** Covers are made wide (about 16:9), so the frame has the same shape and nothing important is cut. */
export function Cover({ src, className = "", loadFirst = false }: Props) {
  const [failed, setFailed] = useState(false);

  // The image can fail before React is ready to hear about it, so we also check when it appears.
  function checkImage(image: HTMLImageElement | null) {
    if (image?.complete && image.naturalWidth === 0) setFailed(true);
  }

  return (
    <div className={`relative overflow-hidden bg-shallow transition-opacity duration-500 group-data-read:opacity-45 ${className}`}>
      {src && !failed ? (
        // A plain <img>, because next/image needs every site listed in the config.
        // eslint-disable-next-line @next/next/no-img-element
        <img
          ref={checkImage}
          src={src}
          alt=""
          // The main image is always on the screen, so waiting to load it would only make the page look slow.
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
