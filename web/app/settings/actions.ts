"use server";

import { revalidatePath } from "next/cache";
import { ApiError, addFeed, deleteFeed, refreshFeeds, setFeedEnabled } from "@/lib/api";

export type ActionResult = { ok: boolean; message: string };

/** Runs the action, updates the pages, and turns any error into a message. */
async function run(action: () => Promise<string>): Promise<ActionResult> {
  try {
    const message = await action();
    revalidatePath("/", "layout");
    return { ok: true, message };
  } catch (error) {
    if (error instanceof ApiError) return { ok: false, message: error.message };
    return { ok: false, message: "Couldn't reach the API. Is it running?" };
  }
}

export async function checkNow(): Promise<ActionResult> {
  return run(async () => {
    const results = await refreshFeeds();
    const added = results.reduce((total, result) => total + result.newArticles, 0);
    if (added === 0) return "Nothing new";
    return added === 1 ? "1 new article" : `${added} new articles`;
  });
}

export type AddSourceResult = ActionResult & { url: string; topic: string };

export async function addSource(_previous: AddSourceResult | null, form: FormData): Promise<AddSourceResult> {
  const url = String(form.get("url"));
  const topic = String(form.get("topic"));
  const result = await run(async () => `Now following ${(await addFeed(url, topic)).name}`);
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
    await deleteFeed(id);
    return "";
  });
}
