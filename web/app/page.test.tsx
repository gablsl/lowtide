import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { getEdition } from "@/features/edition/api";
import { getFeeds } from "@/features/sources/api";
import HomePage from "./page";

vi.mock("@/features/edition/api", () => ({ getEdition: vi.fn() }));
vi.mock("@/features/sources/api", () => ({ getFeeds: vi.fn() }));

const feed = {
  id: 1,
  name: "Blog",
  topic: "Engineering",
  url: "https://example.com/feed",
  enabled: true,
  lastCheckedAt: null,
  lastError: null,
};

afterEach(() => {
  cleanup();
  vi.restoreAllMocks();
});

test("welcomes the reader when there are no sources", async () => {
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockResolvedValue([]);
  render(await HomePage());

  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Welcome to Lowtide");
  expect(screen.getByRole("button", { name: "Add source" })).toBeTruthy();
  expect(screen.queryByText("No articles yet")).toBeNull();
});

test("doesn't show the welcome when there is a source without articles", async () => {
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockResolvedValue([feed]);
  render(await HomePage());

  expect(screen.getByText("No articles yet")).toBeTruthy();
  expect(screen.queryByText("Welcome to Lowtide")).toBeNull();
});

test("doesn't show the welcome when the API isn't answering", async () => {
  vi.spyOn(console, "error").mockImplementation(() => {});
  vi.mocked(getEdition).mockResolvedValue([]);
  vi.mocked(getFeeds).mockRejectedValue(new Error("offline"));
  render(await HomePage());

  expect(screen.getByText("The API isn't answering")).toBeTruthy();
  expect(screen.queryByText("Welcome to Lowtide")).toBeNull();
});
