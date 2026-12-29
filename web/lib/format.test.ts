import { afterEach, beforeEach, expect, test, vi } from "vitest";
import { fullDate, timeAgo } from "./format";

beforeEach(() => {
  vi.useFakeTimers();
  vi.setSystemTime("2026-12-29T12:00:00Z");
});
afterEach(() => {
  vi.useRealTimers();
});

test.each([
  ["2026-12-29T11:30:00Z", "Just now"],
  ["2026-12-29T07:00:00Z", "5h ago"],
  ["2026-12-28T10:00:00Z", "Yesterday"],
  ["2026-12-25T12:00:00Z", "4 days ago"],
  ["2026-11-20T12:00:00Z", "Nov 20, 2026"],
])("%s is %s", (date, expected) => {
  expect(timeAgo(date)).toBe(expected);
});

test("the full date uses the reader's time zone, not UTC", () => {
  expect(fullDate("2026-12-29T01:00:00Z")).toBe("December 28, 2026");
});
