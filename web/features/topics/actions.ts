"use server";

import { type ActionResult, runAction } from "@/lib/run-action";
import { createTopic, deleteTopic, renameTopic } from "./api";

export type AddTopicResult = ActionResult & { name: string };

export async function addTopic(_previous: AddTopicResult | null, form: FormData): Promise<AddTopicResult> {
  const name = String(form.get("name"));
  const result = await runAction(async () => `${(await createTopic(name)).name} is ready for its sources`);
  return { ...result, name: result.ok ? "" : name };
}

export async function changeTopicName(id: number, name: string): Promise<ActionResult> {
  return runAction(async () => {
    await renameTopic(id, name);
    return "";
  });
}

export async function removeTopic(id: number): Promise<ActionResult> {
  return runAction(async () => {
    await deleteTopic(id);
    return "";
  });
}
