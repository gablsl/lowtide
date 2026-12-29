import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, expect, test } from "vitest";
import { TopicNav } from "./topic-nav";

const topics = [{ id: 1, name: "Video games", slug: "video-games" }];

afterEach(cleanup);

test("has a link to today and to each topic", () => {
  render(<TopicNav topics={topics} current={null} />);

  expect(screen.getByRole("link", { name: "Today" }).getAttribute("href")).toBe("/");
  expect(screen.getByRole("link", { name: "Video games" }).getAttribute("href")).toBe("/topics/video-games");
});

test("marks only the current page", () => {
  render(<TopicNav topics={topics} current="video-games" />);

  expect(screen.getByRole("link", { name: "Video games" }).getAttribute("aria-current")).toBe("page");
  expect(screen.getByRole("link", { name: "Today" }).getAttribute("aria-current")).toBeNull();
});
