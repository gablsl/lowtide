import type { Metadata } from "next";
import Link from "next/link";
import { QuietPage } from "@/components/quiet-page";
import { MAIN_BUTTON } from "@/lib/button";

export const metadata: Metadata = { title: "Page not found" };

export default function NotFound() {
  return (
    <QuietPage
      title="This page doesn't exist"
      scene="ashore"
      action={
        <Link href="/" className={MAIN_BUTTON}>
          Go to today&apos;s articles
        </Link>
      }
    >
      The address may be wrong, or the page may have moved.
    </QuietPage>
  );
}
