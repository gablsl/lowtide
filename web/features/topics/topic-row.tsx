"use client";

import { Pencil, Trash2 } from "lucide-react";
import Link from "next/link";
import { useState, useTransition } from "react";
import { FIELD } from "@/lib/field";
import type { ActionResult } from "@/lib/run-action";
import { type Topic, topicPath } from "@/lib/topic";
import { changeTopicName, removeTopic } from "./actions";

const QUIET_BUTTON = "rounded-lg px-3 py-2 text-mist transition-colors hover:bg-shallow hover:text-foam";
const ICON_BUTTON = "rounded-lg p-2.5 text-mist transition-colors hover:bg-shallow hover:text-foam";

export function TopicRow({ topic }: { topic: Topic }) {
  const [pending, startTransition] = useTransition();
  const [renaming, setRenaming] = useState(false);
  const [error, setError] = useState("");

  function run(action: () => Promise<ActionResult>) {
    startTransition(async () => {
      const result = await action();
      setError(result.ok ? "" : result.message);
      if (result.ok) setRenaming(false);
    });
  }

  function saveName(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const name = String(new FormData(event.currentTarget).get("name"));
    run(() => changeTopicName(topic.id, name));
  }

  return (
    <li className={`py-4 ${pending ? "opacity-60" : ""}`}>
      {renaming ? (
        <form onSubmit={saveName} className="flex flex-wrap items-center gap-2 text-sm font-semibold">
          <input
            autoFocus
            name="name"
            aria-label={`New name for ${topic.name}`}
            defaultValue={topic.name}
            required
            maxLength={60}
            autoComplete="off"
            className={`min-w-0 flex-1 basis-48 text-base ${FIELD}`}
          />
          <button disabled={pending} className="rounded-lg bg-shallow px-3.5 py-2 transition-colors hover:bg-ripple">
            Save
          </button>
          <button
            type="button"
            onClick={() => {
              setRenaming(false);
              setError("");
            }}
            className={QUIET_BUTTON}
          >
            Cancel
          </button>
        </form>
      ) : (
        <div className="flex flex-wrap items-center justify-between gap-x-6 gap-y-2">
          <Link href={topicPath(topic.slug)} className="min-w-0 text-lg font-semibold break-words transition-colors hover:text-sand">
            {topic.name}
          </Link>
          <div className="ml-auto flex items-center gap-1">
            <button
              aria-label={`Rename ${topic.name}`}
              title="Rename"
              onClick={() => setRenaming(true)}
              className={ICON_BUTTON}
            >
              <Pencil aria-hidden className="size-5" />
            </button>
            <button
              disabled={pending}
              aria-label={`Delete ${topic.name}`}
              title="Delete"
              onClick={() => run(() => removeTopic(topic.id))}
              className={ICON_BUTTON}
            >
              <Trash2 aria-hidden className="size-5" />
            </button>
          </div>
        </div>
      )}
      {error && <p role="alert" className="mt-2 text-sm text-coral">{error}</p>}
    </li>
  );
}
