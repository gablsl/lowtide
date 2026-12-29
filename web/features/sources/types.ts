export type Feed = {
  id: number;
  name: string;
  topic: string;
  url: string;
  enabled: boolean;
  lastCheckedAt: string | null;
  lastError: string | null;
};

/** `error` is null when the feed worked. */
export type RefreshResult = { source: string; newArticles: number; error: string | null };
