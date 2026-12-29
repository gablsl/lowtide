"use client";

import { useState } from "react";
import { GenericCover } from "@/components/generic-cover";

type Props = { src: string | null; className?: string };

/** Covers are made wide (about 16:9), so the frame has the same shape and nothing important is cut. */
export function Cover({ src, className = "" }: Props) {
  const [failed, setFailed] = useState(false);

  // The image can fail before React is ready to hear about it, so we also check when it appears.
  function checkImage(image: HTMLImageElement | null) {
    if (image?.complete && image.naturalWidth === 0) setFailed(true);
  }

  return (
    <div className={`relative overflow-hidden bg-shallow ${className}`}>
      {src && !failed ? (
        // A plain <img>, because next/image needs every site listed in the config.
        // eslint-disable-next-line @next/next/no-img-element
        <img
          ref={checkImage}
          src={src}
          alt=""
          loading="lazy"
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
