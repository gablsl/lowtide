import type { RefreshResult } from "./types";

export function refreshMessage(results: RefreshResult[]): string {
  const added = results.reduce((total, result) => total + result.newArticles, 0);
  if (added === 0) return "Nothing new";
  return added === 1 ? "1 new article" : `${added} new articles`;
}
