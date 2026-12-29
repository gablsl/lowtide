import { expect, test } from "vitest";
import { layOut } from "./layout";
import type { Article } from "./types";

const articles = (total: number) => Array.from({ length: total }, (_, id) => ({ id }) as Article);
const ids = (list: Article[]) => list.map((article) => article.id);

test("puts 1 article in the highlight, 3 beside it and the others below", () => {
  const layout = layOut(articles(10))!;

  expect(layout.highlight.id).toBe(0);
  expect(ids(layout.beside)).toEqual([1, 2, 3]);
  expect(ids(layout.below)).toEqual([4, 5, 6, 7, 8, 9]);
});

test("works with few articles", () => {
  expect(layOut(articles(1))).toEqual({ highlight: { id: 0 }, beside: [], below: [] });
  expect(layOut([])).toBeNull();
});
