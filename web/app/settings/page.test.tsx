import { render, screen } from "@testing-library/react";
import { expect, test, vi } from "vitest";
import { getFeeds } from "@/features/sources/api";
import { getTopics } from "@/features/topics/api";
import SettingsPage from "./page";

vi.mock("@/lib/require-login", () => ({ requireLogin: vi.fn() }));
vi.mock("@/features/account/actions", () => ({ logOut: vi.fn() }));
vi.mock("@/features/sources/api", () => ({ getFeeds: vi.fn() }));
vi.mock("@/features/topics/api", () => ({ getTopics: vi.fn() }));
vi.mock("@/features/sources/actions", () => ({ addSource: vi.fn(), checkNow: vi.fn() }));
vi.mock("@/features/topics/actions", () => ({ addTopic: vi.fn() }));
// The real redirect also stops the page by throwing.
vi.mock("next/navigation", () => ({
  useRouter: vi.fn(),
  redirect: (path: string) => {
    throw new Error(`redirect to ${path}`);
  },
}));

const topic = { id: 1, name: "Games", slug: "games" };

test("goes to the welcome page while there are no sources", async () => {
  vi.mocked(getFeeds).mockResolvedValue([]);
  vi.mocked(getTopics).mockResolvedValue([topic]);

  await expect(SettingsPage()).rejects.toThrow("redirect to /");
});

test("opens when there is a source", async () => {
  const feed = { id: 1, name: "Blog", topic, url: "https://example.com/feed", enabled: true, lastCheckedAt: null, lastError: null };
  vi.mocked(getFeeds).mockResolvedValue([feed]);
  vi.mocked(getTopics).mockResolvedValue([topic]);
  render(await SettingsPage());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Settings");
});
