"use client";

import { Trash2 } from "lucide-react";
import { useState, useTransition } from "react";
import type { ActionResult } from "@/lib/run-action";
import type { Topic } from "@/lib/topic";
import { moveSource, removeSource, setSourceEnabled } from "./actions";
import type { Feed } from "./types";

export function SourceRow({ feed, topics, checked }: { feed: Feed; topics: Topic[]; checked: string }) {
  const [pending, startTransition] = useTransition();
  const [confirming, setConfirming] = useState(false);
  const [error, setError] = useState("");

  function run(action: () => Promise<ActionResult>) {
    startTransition(async () => {
      const result = await action();
      setError(result.ok ? "" : result.message);
    });
  }

  return (
    <li className={`flex flex-wrap items-center justify-between gap-x-6 gap-y-3 py-5 ${pending ? "opacity-60" : ""}`}>
      <div className="min-w-0 flex-1 basis-40">
        <p className={`text-lg font-semibold ${feed.enabled ? "" : "text-mist"}`}>{feed.name}</p>
        <div className="mt-1 flex flex-wrap items-center gap-x-4 text-sm text-mist">
          <select
            aria-label={`Topic of ${feed.name}`}
            value={feed.topic.id}
            onChange={(event) => {
              const topicId = Number(event.target.value);
              run(() => moveSource(feed.id, topicId));
            }}
            className="-ml-1 max-w-full rounded bg-sea py-1 text-sand"
          >
            {topics.map((topic) => (
              <option key={topic.id} value={topic.id}>
                {topic.name}
              </option>
            ))}
          </select>
          <span>{feed.enabled ? checked : "Paused"}</span>
        </div>
        {feed.enabled && feed.lastError && (
          <p className="mt-1 text-sm break-words text-coral">Last check failed: {feed.lastError}</p>
        )}
        {error && <p role="alert" className="mt-1 text-sm text-coral">{error}</p>}
      </div>

      {confirming ? (
        <div className="flex items-center gap-2 text-sm font-semibold">
          <button
            autoFocus
            disabled={pending}
            onClick={() => run(() => removeSource(feed.id))}
            className="rounded-lg bg-coral/15 px-3.5 py-2 text-coral transition-colors hover:bg-coral/25"
          >
            Remove source and its articles
          </button>
          <button onClick={() => setConfirming(false)} className="rounded-lg px-3 py-2 text-mist transition-colors hover:bg-shallow hover:text-foam">
            Keep
          </button>
        </div>
      ) : (
        <div className="ml-auto flex items-center gap-4">
          <button
            onClick={() => setConfirming(true)}
            aria-label={`Remove ${feed.name}`}
            title="Remove"
            className="rounded-lg p-2.5 text-mist transition-colors hover:bg-shallow hover:text-foam"
          >
            <Trash2 aria-hidden className="size-5" />
          </button>
          <button
            role="switch"
            aria-checked={feed.enabled}
            aria-label={`Follow ${feed.name}`}
            disabled={pending}
            onClick={() => run(() => setSourceEnabled(feed.id, !feed.enabled))}
            className={`flex h-7 w-12 items-center rounded-full p-1 transition-colors ${
              feed.enabled ? "bg-sand" : "bg-ripple"
            }`}
          >
            <span
              className={`size-5 rounded-full bg-sea transition-transform ${feed.enabled ? "translate-x-5" : ""}`}
            />
          </button>
        </div>
      )}
    </li>
  );
}
