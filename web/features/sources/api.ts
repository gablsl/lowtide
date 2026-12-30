import "server-only";
import { api } from "@/lib/api-client";
import type { Feed, RefreshResult } from "./types";

export const getFeeds = () => api<Feed[]>("/feeds");

export const followFeed = (url: string, topic: { topicId: number } | { newTopic: string }) =>
  api<Feed>("/feeds", { method: "POST", body: { url, ...topic } });

export const setFeedEnabled = (id: number, enabled: boolean) =>
  api<Feed>(`/feeds/${id}`, { method: "PATCH", body: { enabled } });

export const moveFeed = (id: number, topicId: number) =>
  api<Feed>(`/feeds/${id}`, { method: "PATCH", body: { topicId } });

export const unfollowFeed = (id: number) => api<void>(`/feeds/${id}`, { method: "DELETE" });

export const refreshFeeds = () => api<RefreshResult[]>("/feeds/refresh", { method: "POST" });
