import type { MetadataRoute } from "next";
import { SITE_NAME } from "@/lib/site";

/** Lets the phone install the site on its home screen. The icons are in "public", made from icon.svg. */
export default function manifest(): MetadataRoute.Manifest {
  return {
    name: SITE_NAME,
    short_name: SITE_NAME,
    start_url: "/",
    display: "standalone", // opens without the bar of the browser
    // The "sea" color of globals.css, which this file can't read.
    background_color: "#10212a",
    theme_color: "#10212a",
    icons: [
      { src: "/icon-192.png", sizes: "192x192", type: "image/png" },
      { src: "/icon-512.png", sizes: "512x512", type: "image/png" },
      // Android cuts this one into its own shape, so its background goes to the corners.
      { src: "/icon-maskable-512.png", sizes: "512x512", type: "image/png", purpose: "maskable" },
    ],
  };
}
