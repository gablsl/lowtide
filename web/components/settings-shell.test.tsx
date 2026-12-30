import { cleanup, render, screen } from "@testing-library/react";
import { afterEach, expect, test } from "vitest";
import { SettingsShell } from "./settings-shell";

afterEach(cleanup);

test("has a link to each section", () => {
  render(<SettingsShell current="Topics">Content</SettingsShell>);

  expect(screen.getByRole("link", { name: "Sources" }).getAttribute("href")).toBe("/settings/sources");
  expect(screen.getByRole("link", { name: "Topics" }).getAttribute("href")).toBe("/settings/topics");
  expect(screen.getByRole("link", { name: "Account" }).getAttribute("href")).toBe("/settings/account");
});

test("has a link to the home page", () => {
  render(<SettingsShell current="Topics">Content</SettingsShell>);

  expect(screen.getByRole("link", { name: "Home" }).getAttribute("href")).toBe("/");
});

test("marks only the current section, and uses its name as the title", () => {
  render(<SettingsShell current="Topics">Content</SettingsShell>);

  expect(screen.getByRole("link", { current: "page" }).textContent).toBe("Topics");
  expect(screen.getByRole("heading", { level: 1 }).textContent).toBe("Topics");
});
