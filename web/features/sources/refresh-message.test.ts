import { expect, test } from "vitest";
import { refreshMessage } from "./refresh-message";

const result = (newArticles: number) => ({ source: "Blog", newArticles, error: null });

test("adds up the new articles of all sources", () => {
  expect(refreshMessage([])).toBe("Nothing new");
  expect(refreshMessage([result(1), result(0)])).toBe("1 new article");
  expect(refreshMessage([result(2), result(3)])).toBe("5 new articles");
});
