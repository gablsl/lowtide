"use server";

import { revalidatePath } from "next/cache";
import { ApiError } from "@/lib/api-client";
import { followFeed, refreshFeeds, setFeedEnabled, unfollowFeed } from "./api";
import { refreshMessage } from "./refresh-message";

export type ActionResult = { ok: boolean; message: string };

/** Runs the action, updates the pages, and turns any error into a message. */
async function run(action: () => Promise<string>): Promise<ActionResult> {
  try {
    const message = await action();
    revalidatePath("/", "layout");
    return { ok: true, message };
  } catch (error) {
    if (error instanceof ApiError) return { ok: false, message: error.message };
    console.error("A settings action failed", error);
    return { ok: false, message: "Couldn't reach the API. Try again in a moment." };
  }
}

export async function checkNow(): Promise<ActionResult> {
  return run(async () => refreshMessage(await refreshFeeds()));
}

export type AddSourceResult = ActionResult & { url: string; topic: string };

export async function addSource(_previous: AddSourceResult | null, form: FormData): Promise<AddSourceResult> {
  const url = String(form.get("url"));
  const topic = String(form.get("topic"));
  const result = await run(async () => `Now following ${(await followFeed(url, topic)).name}`);
  // React clears the form after an action. On an error, we send the values back so they stay there.
  return result.ok ? { ...result, url: "", topic: "" } : { ...result, url, topic };
}

export async function setSourceEnabled(id: number, enabled: boolean): Promise<ActionResult> {
  return run(async () => {
    await setFeedEnabled(id, enabled);
    return "";
  });
}

export async function removeSource(id: number): Promise<ActionResult> {
  return run(async () => {
    await unfollowFeed(id);
    return "";
  });
}
