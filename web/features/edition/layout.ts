import type { Article } from "./types";

const BESIDE = 3;

export type EditionLayout = { highlight: Article; beside: Article[]; below: Article[] };

export function layOut(articles: Article[]): EditionLayout | null {
  const [highlight, ...others] = articles;
  if (!highlight) return null;
  return { highlight, beside: others.slice(0, BESIDE), below: others.slice(BESIDE) };
}
