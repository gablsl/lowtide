import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { getFavorites } from "@/features/edition/api";
import { getTopics } from "@/features/topics/api";
import { requireLogin } from "@/lib/require-login";
import FavoritesPage from "./page";

vi.mock("next/navigation", () => ({ useRouter: () => ({ refresh: vi.fn() }) }));
vi.mock("@/lib/require-login", () => ({ requireLogin: vi.fn() }));
vi.mock("@/features/edition/api", () => ({ getFavorites: vi.fn() }));
vi.mock("@/features/topics/api", () => ({ getTopics: vi.fn() }));
vi.mock("@/features/edition/actions", () => ({ markAsRead: vi.fn(), setFavorite: vi.fn() }));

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
  favorite: true,
};

const open = (page?: string) => FavoritesPage({ searchParams: Promise.resolve({ page }) });

beforeEach(() => {
  vi.mocked(requireLogin).mockReset();
  vi.mocked(getTopics).mockResolvedValue([]);
});
afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

test("needs a login", async () => {
  vi.mocked(requireLogin).mockRejectedValue(new Error("redirect to /login"));

  await expect(open()).rejects.toThrow("redirect to /login");
});

test("shows the favorites and a link to the older ones", async () => {
  vi.mocked(getFavorites).mockResolvedValue({ articles: [article], hasOlder: true });
  render(await open());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Favorites");
  expect(screen.getByRole("button", { name: "Favorite Title" }).getAttribute("aria-pressed")).toBe("true");
  expect(screen.getByRole("link", { name: "Favorites" }).getAttribute("aria-current")).toBe("page");
  expect(screen.getByRole("link", { name: "Older articles" }).getAttribute("href")).toBe("/favorites?page=2");
  expect(screen.queryByRole("link", { name: "Newer articles" })).toBeNull();
});

test("explains the bookmark when there are no favorites", async () => {
  vi.mocked(getFavorites).mockResolvedValue({ articles: [], hasOlder: false });
  render(await open());

  expect(screen.getByText("No favorites yet")).toBeTruthy();
});

test("a page after the last one leads back to the newest", async () => {
  vi.mocked(getFavorites).mockResolvedValue({ articles: [], hasOlder: false });
  render(await open("3"));

  expect(getFavorites).toHaveBeenCalledWith(3);
  expect(screen.getByRole("link", { name: "See the newest ones" }).getAttribute("href")).toBe("/favorites");
});

test("says when the API isn't answering", async () => {
  vi.spyOn(console, "error").mockImplementation(() => {});
  vi.mocked(getFavorites).mockRejectedValue(new Error("offline"));
  render(await open());

  expect(screen.getByText("Your favorites can't load")).toBeTruthy();
});
