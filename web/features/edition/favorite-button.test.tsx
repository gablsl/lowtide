import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { markAsRead, setFavorite } from "./actions";
import { Highlight } from "./highlight";
import { SideStory } from "./side-story";
import { StoryCard } from "./story-card";

vi.mock("./actions", () => ({ markAsRead: vi.fn(), setFavorite: vi.fn() }));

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

const button = () => screen.getByRole("button", { name: "Favorite Title" });
const isPressed = () => button().getAttribute("aria-pressed");

beforeEach(() => {
  vi.mocked(markAsRead).mockReset();
  vi.mocked(setFavorite).mockReset().mockResolvedValue({ ok: true, message: "" });
});
afterEach(cleanup);

test.each([
  ["Highlight", Highlight],
  ["SideStory", SideStory],
  ["StoryCard", StoryCard],
])("%s has the button outside of the link", (_name, Card) => {
  render(<Card article={article} />);

  expect(button().closest("a")).toBeNull();
});

test("adds to the favorites without opening the article", async () => {
  render(<StoryCard article={article} />);
  expect(isPressed()).toBe("false");
  fireEvent.click(button());

  await vi.waitFor(() => expect(setFavorite).toHaveBeenCalledExactlyOnceWith(7, true));
  expect(markAsRead).not.toHaveBeenCalled();
});

test("removes a favorite", async () => {
  render(<StoryCard article={{ ...article, favorite: true }} />);
  expect(isPressed()).toBe("true");
  fireEvent.click(button());

  await vi.waitFor(() => expect(setFavorite).toHaveBeenCalledExactlyOnceWith(7, false));
});

test("changes at once, and goes back with a message when it fails", async () => {
  let answer!: (result: { ok: boolean; message: string }) => void;
  vi.mocked(setFavorite).mockReturnValue(new Promise((resolve) => (answer = resolve)));
  render(<StoryCard article={article} />);
  fireEvent.click(button());
  await vi.waitFor(() => expect(isPressed()).toBe("true"));

  answer({ ok: false, message: "Couldn't reach the API" });

  expect((await screen.findByRole("alert")).textContent).toBe("Couldn't reach the API");
  await vi.waitFor(() => expect(isPressed()).toBe("false"));
});

test("shows a message when there is no connection", async () => {
  vi.mocked(setFavorite).mockRejectedValue(new Error("offline"));
  render(<StoryCard article={article} />);
  fireEvent.click(button());

  expect((await screen.findByRole("alert")).textContent).toContain("Try again");
});
