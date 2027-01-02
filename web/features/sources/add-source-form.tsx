"use client";

import { LoaderCircle } from "lucide-react";
import { useActionState, useState } from "react";
import { FIELD } from "@/lib/field";
import type { Topic } from "@/lib/topic";
import { addSource } from "./actions";
import { type AddSourceResult, NEW_TOPIC } from "./types";

type Props = { topics: Topic[]; canCreateTopic?: boolean };

export function AddSourceForm({ topics, canCreateTopic = false }: Props) {
  const [topicId, setTopicId] = useState("");
  const [result, action, pending] = useActionState(async (previous: AddSourceResult | null, form: FormData) => {
    const next = await addSource(previous, form);
    setTopicId(next.topicId);
    return next;
  }, null);
  const hasTopics = topics.length > 0;

  return (
    <form action={action}>
      <div className="grid gap-5 sm:grid-cols-[2fr_1fr]">
        <label className="font-medium">
          Site or feed address
          <input name="url" defaultValue={result?.url} required inputMode="url" autoComplete="off" placeholder="github.blog" className={`mt-2 ${FIELD}`} />
        </label>
        {hasTopics && (
          <label className="font-medium">
            Topic
            <select
              key={result?.topicId}
              name="topicId"
              defaultValue={result?.topicId ?? ""}
              onChange={(event) => setTopicId(event.target.value)}
              required
              className={`mt-2 ${FIELD}`}
            >
              <option value="" disabled>
                Choose a topic
              </option>
              {topics.map((topic) => (
                <option key={topic.id} value={topic.id}>
                  {topic.name}
                </option>
              ))}
              {canCreateTopic && <option value={NEW_TOPIC}>New topic…</option>}
            </select>
          </label>
        )}
        {(!hasTopics || topicId === NEW_TOPIC) && (
          <label className={`font-medium ${hasTopics ? "sm:col-span-2" : ""}`}>
            {hasTopics ? "Name of the new topic" : "Topic"}
            <input name="newTopic" defaultValue={result?.newTopic} required maxLength={60} autoComplete="off" placeholder="Games" className={`mt-2 ${FIELD}`} />
          </label>
        )}
      </div>
      <div className="mt-5 flex flex-wrap items-center gap-4">
        <button
          disabled={pending}
          aria-label="Add source"
          className="relative rounded-lg bg-sand px-5 py-3 font-semibold text-sea transition-colors hover:bg-[#e8d0a8] disabled:opacity-60"
        >
          <span className={pending ? "invisible" : ""}>Add source</span>
          {pending && <LoaderCircle aria-hidden className="absolute inset-0 m-auto size-5 motion-safe:animate-spin" />}
        </button>
        <p role="status" className={`${result?.ok === false ? "text-coral" : "text-mist"}`}>
          {pending ? "Looking for the feed…" : result?.message}
        </p>
      </div>
    </form>
  );
}
