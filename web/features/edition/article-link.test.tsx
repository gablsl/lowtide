import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { markAsRead } from "./actions";
import { StoryCard } from "./story-card";

vi.mock("./actions", () => ({ markAsRead: vi.fn() }));

const article = {
  id: 7,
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

beforeEach(() => {
  vi.mocked(markAsRead).mockReset().mockResolvedValue();
});
afterEach(cleanup);

test("opening an article marks it as read", () => {
  render(<StoryCard article={article} />);
  fireEvent.click(screen.getByRole("link"));

  expect(markAsRead).toHaveBeenCalledExactlyOnceWith(7);
  expect(screen.queryByText("Read")).toBeNull();
});

test("the middle button opens it too, but the right one doesn't", () => {
  render(<StoryCard article={article} />);
  fireEvent(screen.getByRole("link"), new MouseEvent("auxclick", { bubbles: true, button: 2 }));
  expect(markAsRead).not.toHaveBeenCalled();

  fireEvent(screen.getByRole("link"), new MouseEvent("auxclick", { bubbles: true, button: 1 }));
  expect(markAsRead).toHaveBeenCalledExactlyOnceWith(7);
});

test("a read article says so, and isn't marked again", () => {
  render(<StoryCard article={{ ...article, read: true }} />);
  fireEvent.click(screen.getByRole("link"));

  expect(screen.getByText("Read")).toBeTruthy();
  expect(markAsRead).not.toHaveBeenCalled();
});
