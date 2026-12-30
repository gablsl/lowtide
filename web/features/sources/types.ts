import type { ActionResult } from "@/lib/run-action";
import type { Topic } from "@/lib/topic";

export type Feed = {
  id: number;
  name: string;
  topic: Topic;
  url: string;
  enabled: boolean;
  lastCheckedAt: string | null;
  lastError: string | null;
};

/** `error` is null when the feed worked. */
export type RefreshResult = { source: string; newArticles: number; error: string | null };

/** The option of the topic list that creates one. The others have the id of a topic. */
export const NEW_TOPIC = "new";

/** What the form shows after an answer. */
export type AddSourceResult = ActionResult & { url: string; topicId: string; newTopic: string };
