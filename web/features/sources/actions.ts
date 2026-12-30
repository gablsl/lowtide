"use server";

import { type ActionResult, runAction } from "@/lib/run-action";
import { followFeed, moveFeed, refreshFeeds, setFeedEnabled, unfollowFeed } from "./api";
import { refreshMessage } from "./refresh-message";
import { type AddSourceResult, NEW_TOPIC } from "./types";

export async function checkNow(): Promise<ActionResult> {
  return runAction(async () => refreshMessage(await refreshFeeds()));
}

export async function addSource(_previous: AddSourceResult | null, form: FormData): Promise<AddSourceResult> {
  const url = String(form.get("url"));
  const newTopic = String(form.get("newTopic") ?? "");
  let topicId = String(form.get("topicId") ?? NEW_TOPIC); // without any topic, the form has no list
  const result = await runAction(async () => {
    const feed = await followFeed(url, topicId === NEW_TOPIC ? { newTopic } : { topicId: Number(topicId) });
    topicId = String(feed.topic.id);
    return `Now following ${feed.name}. Its articles are in ${feed.topic.name}.`;
  });
  // React clears the form after an action, so we send back what should stay there.
  // The topic always stays, because it's common to add many sources to the same one.
  return { ...result, url: result.ok ? "" : url, topicId, newTopic: result.ok ? "" : newTopic };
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
