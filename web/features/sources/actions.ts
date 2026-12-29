"use server";

import { type ActionResult, runAction } from "@/lib/run-action";
import { followFeed, refreshFeeds, setFeedEnabled, unfollowFeed } from "./api";
import { refreshMessage } from "./refresh-message";

export async function checkNow(): Promise<ActionResult> {
  return runAction(async () => refreshMessage(await refreshFeeds()));
}

export type AddSourceResult = ActionResult & { url: string; topic: string };

export async function addSource(_previous: AddSourceResult | null, form: FormData): Promise<AddSourceResult> {
  const url = String(form.get("url"));
  const topic = String(form.get("topic"));
  const result = await runAction(async () => `Now following ${(await followFeed(url, topic)).name}`);
  // React clears the form after an action. On an error, we send the values back so they stay there.
  return result.ok ? { ...result, url: "", topic: "" } : { ...result, url, topic };
}

export async function setSourceEnabled(id: number, enabled: boolean): Promise<ActionResult> {
  return runAction(async () => {
    await setFeedEnabled(id, enabled);
    return "";
  });
}

export async function removeSource(id: number): Promise<ActionResult> {
  return runAction(async () => {
    await unfollowFeed(id);
    return "";
  });
}
