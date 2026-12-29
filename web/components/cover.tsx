"use client";

import { useState } from "react";

type Props = { src: string | null; source: string; className?: string };

/** The article image, or a plain cover with the source's initial when there is none. */
export function Cover({ src, source, className = "" }: Props) {
  const [failed, setFailed] = useState(false);

  // The image can fail before React is ready to hear about it, so we also check when it appears.
  function checkImage(image: HTMLImageElement | null) {
    if (image?.complete && image.naturalWidth === 0) setFailed(true);
  }

  return (
    <div className={`@container overflow-hidden bg-shallow ${className}`}>
      {src && !failed ? (
        // A plain <img>, because next/image needs every site listed in the config.
        <img
          ref={checkImage}
          src={src}
          alt=""
          loading="lazy"
          referrerPolicy="no-referrer"
          onError={() => setFailed(true)}
          className="size-full object-cover transition-transform duration-700 ease-out group-hover:scale-104"
        />
      ) : (
        <div aria-hidden className="flex size-full items-center justify-center">
          <span className="font-serif text-[40cqw] leading-none text-ripple">{source[0]}</span>
        </div>
      )}
    </div>
  );
}
