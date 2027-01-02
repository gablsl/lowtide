import { render } from "@testing-library/react";
import { expect, test } from "vitest";
import { ArticleMeta } from "./article-text";

test("the date can be read by programs, and shows in full when you point at it", () => {
  const article = {
    id: 1,
    source: "Blog",
    topic: "Kotlin",
    title: "Title",
    url: "https://example.com/a",
    excerpt: "",
    imageUrl: null,
    publishedAt: "2026-12-24T12:00:00Z",
    read: false,
    favorite: false,
  };
  const time = render(<ArticleMeta article={article} />).container.querySelector("time");

  expect(time?.getAttribute("datetime")).toBe("2026-12-24T12:00:00Z");
  expect(time?.getAttribute("title")).toBe("December 24, 2026");
});
