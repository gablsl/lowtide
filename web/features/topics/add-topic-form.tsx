"use client";

import { useActionState } from "react";
import { FIELD } from "@/lib/field";
import { addTopic } from "./actions";

export function AddTopicForm() {
  const [result, action, pending] = useActionState(addTopic, null);

  return (
    <form action={action}>
      <label className="font-medium">
        Topic name
        <input name="name" defaultValue={result?.name} required maxLength={60} autoComplete="off" placeholder="Games" className={`mt-2 ${FIELD}`} />
      </label>
      <div className="mt-5 flex flex-wrap items-center gap-4">
        <button
          disabled={pending}
          className="rounded-lg bg-sand px-5 py-3 font-semibold text-sea transition-colors hover:bg-[#e8d0a8] disabled:opacity-60"
        >
          Create topic
        </button>
        <p role="status" className={result?.ok === false ? "text-coral" : "text-mist"}>
          {result?.message}
        </p>
      </div>
    </form>
  );
}
