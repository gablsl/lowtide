import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { getEdition } from "@/features/edition/api";
import { getFeeds } from "@/features/sources/api";
import { getTopics } from "@/features/topics/api";
import HomePage from "./page";

// Only a real Next.js page has a router.
vi.mock("next/navigation", () => ({ useRouter: () => ({ refresh: vi.fn() }) }));
vi.mock("@/lib/require-login", () => ({ requireLogin: vi.fn() }));
vi.mock("@/features/account/actions", () => ({ logOut: vi.fn() }));
vi.mock("@/features/edition/api", () => ({ getEdition: vi.fn() }));
vi.mock("@/features/sources/api", () => ({ getFeeds: vi.fn() }));
vi.mock("@/features/topics/api", () => ({ getTopics: vi.fn() }));
vi.mock("@/features/edition/actions", () => ({ markAsRead: vi.fn() }));
// The forms import the actions, and the actions import code that only runs on the server.
vi.mock("@/features/topics/actions", () => ({ addTopic: vi.fn() }));
vi.mock("@/features/sources/actions", () => ({ addSource: vi.fn() }));

const topic = { id: 1, name: "Engineering", slug: "engineering" };

const feed = {
  id: 1,
  name: "Blog",
  topic,
  url: "https://example.com/feed",
  enabled: true,
  lastCheckedAt: null,
  lastError: null,
};

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

test("asks for a topic first when there is nothing yet", async () => {
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockResolvedValue([]);
  vi.mocked(getTopics).mockResolvedValue([]);
  render(await HomePage());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Welcome to Lowtide");
  expect(screen.getByRole("button", { name: "Create topic" })).toBeTruthy();
  expect(screen.queryByRole("button", { name: "Add source" })).toBeNull();
  expect(screen.queryByRole("link", { name: "Settings" })).toBeNull();
  expect(screen.queryByText("No articles yet")).toBeNull();
});

test("asks for a source when there is a topic", async () => {
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockResolvedValue([]);
  vi.mocked(getTopics).mockResolvedValue([topic]);
  render(await HomePage());

  expect(screen.getByRole("button", { name: "Add source" })).toBeTruthy();
  expect(screen.getByRole("option", { name: "Engineering" })).toBeTruthy();
});

test("doesn't show the welcome when there is a source without articles", async () => {
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockResolvedValue([feed]);
  vi.mocked(getTopics).mockResolvedValue([topic]);
  render(await HomePage());

  expect(screen.getByText("No articles yet")).toBeTruthy();
  expect(screen.queryByText("Welcome to Lowtide")).toBeNull();
});

test("doesn't show the welcome when the API isn't answering", async () => {
  vi.spyOn(console, "error").mockImplementation(() => {});
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockRejectedValue(new Error("offline"));
  vi.mocked(getTopics).mockResolvedValue([topic]);
  render(await HomePage());

  expect(screen.getByText("Today's articles can't load")).toBeTruthy();
  expect(screen.getByRole("button", { name: "Try again" })).toBeTruthy();
  expect(screen.queryByText("Welcome to Lowtide")).toBeNull();
});
