"use client";

import { useActionState } from "react";
import { FIELD } from "@/lib/field";
import { addSource } from "./actions";

export function AddSourceForm({ topics }: { topics: string[] }) {
  const [result, action, pending] = useActionState(addSource, null);

  return (
    <form action={action}>
      <div className="grid gap-5 sm:grid-cols-[2fr_1fr]">
        <label className="font-medium">
          Site or feed address
          <input name="url" defaultValue={result?.url} required inputMode="url" autoComplete="off" placeholder="github.blog" className={`mt-2 ${FIELD}`} />
        </label>
        <label className="font-medium">
          Topic
          <input name="topic" defaultValue={result?.topic} required autoComplete="off" list="topics" placeholder="Engineering" className={`mt-2 ${FIELD}`} />
        </label>
        <datalist id="topics">
          {topics.map((topic) => (
            <option key={topic} value={topic} />
          ))}
        </datalist>
      </div>
      <div className="mt-5 flex flex-wrap items-center gap-4">
        <button
          disabled={pending}
          className="rounded-lg bg-sand px-5 py-3 font-semibold text-sea transition-colors hover:bg-[#e8d0a8] disabled:opacity-60"
        >
          Add source
        </button>
        <p role="status" className={`${result?.ok === false ? "text-coral" : "text-mist"}`}>
          {pending ? "Looking for the feed…" : result?.message}
        </p>
      </div>
    </form>
  );
}
