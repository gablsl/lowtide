"use client";

import { RefreshCw } from "lucide-react";
import { useActionState } from "react";
import { checkNow } from "@/app/settings/actions";

export function CheckNowButton() {
  const [result, action, pending] = useActionState(checkNow, null);

  return (
    <form action={action} className="flex items-center gap-4">
      <button
        disabled={pending}
        className="flex shrink-0 items-center gap-2 rounded-lg bg-shallow px-5 py-3 font-semibold transition-colors hover:bg-ripple disabled:opacity-60"
      >
        <RefreshCw aria-hidden className={`size-4 ${pending ? "motion-safe:animate-spin" : ""}`} />
        Check now
      </button>
      <p role="status" className={`${result?.ok === false ? "text-coral" : "text-mist"}`}>
        {pending ? "Looking for articles…" : result?.message}
      </p>
    </form>
  );
}
