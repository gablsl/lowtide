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

export type RefreshResult = { source: string; newArticles: number; error: string | null };

export const NEW_TOPIC = "new";

export type AddSourceResult = ActionResult & { url: string; topicId: string; newTopic: string };
