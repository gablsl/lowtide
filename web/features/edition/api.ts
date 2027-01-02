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

export const setArticleFavorite = (id: number, favorite: boolean) =>
  api<void>(`/articles/${id}`, { method: "PATCH", body: { favorite } });

export const getFavorites = (page: number) =>
  api<{ articles: Article[]; hasOlder: boolean }>(`/favorites?page=${page}`);

export const getTopicPage = cache((slug: string, page: number) =>
  api<TopicPage>(`/topics/${encodeURIComponent(slug)}/articles?page=${page}`),
);
