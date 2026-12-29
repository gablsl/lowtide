"use server";

import { type ActionResult, runAction } from "@/lib/run-action";
import { followFeed, moveFeed, refreshFeeds, setFeedEnabled, unfollowFeed } from "./api";
import { refreshMessage } from "./refresh-message";

export async function checkNow(): Promise<ActionResult> {
  return runAction(async () => refreshMessage(await refreshFeeds()));
}

export type AddSourceResult = ActionResult & { url: string; topicId: string };

export async function addSource(_previous: AddSourceResult | null, form: FormData): Promise<AddSourceResult> {
  const url = String(form.get("url"));
  const topicId = String(form.get("topicId"));
  const result = await runAction(async () => {
    const feed = await followFeed(url, Number(topicId));
    return `Now following ${feed.name}. Its articles are in ${feed.topic.name}.`;
  });
  // React clears the form after an action, so we send back what should stay there.
  // The topic always stays, because it's common to add many sources to the same one.
  return { ...result, url: result.ok ? "" : url, topicId };
}

export async function moveSource(id: number, topicId: number): Promise<ActionResult> {
  return runAction(async () => {
    await moveFeed(id, topicId);
    return "";
  });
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
