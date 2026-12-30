import Link from "next/link";
import { SITE_NAME } from "@/lib/site";

/** The bar at the top. Each page can put its own button in it. */
export function SiteHeader({ children }: { children?: React.ReactNode }) {
  return (
    <header className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-5 py-6 md:px-8">
      <Link href="/" className="font-serif text-3xl font-semibold leading-none tracking-tight">
        {SITE_NAME}
      </Link>
      {children}
    </header>
  );
}
