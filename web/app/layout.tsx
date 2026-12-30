import type { Metadata, Viewport } from "next";
import "@fontsource-variable/newsreader/opsz.css";
import "@fontsource-variable/schibsted-grotesk";
import { SITE_NAME } from "@/lib/site";
import "./globals.css";

export const metadata: Metadata = {
  title: { default: SITE_NAME, template: `%s - ${SITE_NAME}` },
  description: "Only the subjects I chose.",
};

/** The bar at the top of the phone gets the "sea" color of globals.css. */
export const viewport: Viewport = { themeColor: "#10212a" };

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body className="bg-sea font-sans text-foam antialiased">{children}</body>
    </html>
  );
}
