"use client";

import { useRouter } from "next/navigation";
import { useTransition } from "react";
import { MAIN_BUTTON } from "@/lib/button";
import { QuietPage } from "./quiet-page";

/** The page works but the API doesn't, which is normal for a few seconds after starting. */
export function ApiDown({ title, isPrivate }: { title: string; isPrivate?: boolean }) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();

  return (
    <QuietPage
      title={title}
      scene="adrift"
      isPrivate={isPrivate}
      action={
        <button disabled={pending} onClick={() => startTransition(() => router.refresh())} className={MAIN_BUTTON}>
          {pending ? "Trying again…" : "Try again"}
        </button>
      }
    >
      The API isn&apos;t answering. It can take a few seconds to start, so wait a moment and try again.
    </QuietPage>
  );
}
