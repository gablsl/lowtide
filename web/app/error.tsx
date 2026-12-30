"use client";

import { QuietPage } from "@/components/quiet-page";
import { MAIN_BUTTON } from "@/lib/button";

/** For errors nobody expected. When the API is only stopped, each page already explains it. */
export default function ErrorPage({ retry }: { retry: () => void }) {
  return (
    <QuietPage
      title="This page couldn't open"
      scene="adrift"
      action={
        // "retry" asks the server for the page again. "reset" would only draw the same error.
        <button onClick={retry} className={MAIN_BUTTON}>
          Try again
        </button>
      }
    >
      Something unexpected happened while loading it. Your sources and articles didn&apos;t change.
    </QuietPage>
  );
}
