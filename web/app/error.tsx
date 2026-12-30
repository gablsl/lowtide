"use client";

import { QuietPage } from "@/components/quiet-page";
import { MAIN_BUTTON } from "@/lib/button";

export default function ErrorPage({ retry }: { retry: () => void }) {
  return (
    <QuietPage
      title="This page couldn't open"
      scene="adrift"
      action={
        <button onClick={retry} className={MAIN_BUTTON}>
          Try again
        </button>
      }
    >
      Something unexpected happened while loading it. Your sources and articles didn&apos;t change.
    </QuietPage>
  );
}
