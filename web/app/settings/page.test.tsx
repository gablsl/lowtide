import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { getFeeds } from "@/features/sources/api";
import { getTopics } from "@/features/topics/api";
import { requireLogin } from "@/lib/require-login";
import AccountSettingsPage from "./account/page";
import SettingsPage from "./page";
import SourceSettingsPage from "./sources/page";
import TopicSettingsPage from "./topics/page";

vi.mock("@/lib/require-login", () => ({ requireLogin: vi.fn() }));
vi.mock("@/features/account/actions", () => ({ logOut: vi.fn() }));
vi.mock("@/features/sources/api", () => ({ getFeeds: vi.fn() }));
vi.mock("@/features/topics/api", () => ({ getTopics: vi.fn() }));
vi.mock("@/features/sources/actions", () => ({ addSource: vi.fn(), checkNow: vi.fn() }));
vi.mock("@/features/topics/actions", () => ({ addTopic: vi.fn() }));
vi.mock("next/navigation", () => ({
  useRouter: vi.fn(),
  redirect: (path: string) => {
    throw new Error(`redirect to ${path}`);
  },
}));

const topic = { id: 1, name: "Games", slug: "games" };
const feed = { id: 1, name: "Blog", topic, url: "https://example.com/feed", enabled: true, lastCheckedAt: null, lastError: null };

beforeEach(() => {
  vi.mocked(requireLogin).mockReset();
  vi.mocked(getFeeds).mockResolvedValue([feed]);
  vi.mocked(getTopics).mockResolvedValue([topic]);
});

afterEach(cleanup);

test("the settings address opens the sources", async () => {
  await expect(SettingsPage()).rejects.toThrow("redirect to /settings/sources");
});

test.each([
  ["Settings", SettingsPage],
  ["Sources", SourceSettingsPage],
  ["Topics", TopicSettingsPage],
  ["Account", AccountSettingsPage],
])("%s needs a login", async (_name, Page) => {
  vi.mocked(requireLogin).mockRejectedValue(new Error("redirect to /login"));

  await expect(Page()).rejects.toThrow("redirect to /login");
});

test.each([
  ["Sources", SourceSettingsPage],
  ["Topics", TopicSettingsPage],
])("%s goes to the welcome page while there are no sources", async (_name, Page) => {
  vi.mocked(getFeeds).mockResolvedValue([]);

  await expect(Page()).rejects.toThrow(/^redirect to \/$/);
});

test("Sources shows the sources and the button to check them", async () => {
  render(await SourceSettingsPage());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Sources");
  expect(screen.getByRole("switch", { name: "Follow Blog" })).toBeTruthy();
  expect(screen.getByRole("button", { name: "Check now" })).toBeTruthy();
});

test("Sources only offers the topics that exist", async () => {
  render(await SourceSettingsPage());

  expect(screen.getAllByRole("option", { name: "Games" }).length).toBeGreaterThan(0);
  expect(screen.queryByRole("option", { name: "New topic…" })).toBeNull();
});

test("Topics shows the topics", async () => {
  render(await TopicSettingsPage());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Topics");
  expect(screen.getByRole("link", { name: "Games" })).toBeTruthy();
});

test("Account opens without asking for the sources", async () => {
  vi.mocked(getFeeds).mockClear();
  render(await AccountSettingsPage());

  expect(screen.getByRole("button", { name: "Log out" })).toBeTruthy();
  expect(getFeeds).not.toHaveBeenCalled();
});
