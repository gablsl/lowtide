import "server-only";
import { api } from "@/lib/api-client";
import type { Article } from "./types";

export async function getEdition(): Promise<Article[]> {
  const edition = await api<{ articles: Article[] }>("/edition");
  return edition.articles;
}
