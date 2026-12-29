import "server-only";
import { cache } from "react";
import { api } from "@/lib/api-client";
import type { Topic } from "@/lib/topic";
import type { Article } from "./types";

export async function getEdition(): Promise<Article[]> {
  const edition = await api<{ articles: Article[] }>("/edition");
  return edition.articles;
}

export type TopicPage = { topic: Topic; articles: Article[]; hasOlder: boolean };

export const setArticleRead = (id: number) =>
  api<void>(`/articles/${id}`, { method: "PATCH", body: { read: true } });

/** "cache" because the title and the content of the page both need it, and one request is enough. */
export const getTopicPage = cache((slug: string, page: number) =>
  api<TopicPage>(`/topics/${encodeURIComponent(slug)}/articles?page=${page}`),
);
