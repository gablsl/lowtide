import { existsSync, readFileSync } from "node:fs";
import { expect, test } from "vitest";
import manifest from "./manifest";

test("every icon exists", () => {
  const icons = manifest().icons ?? [];

  expect(icons).toHaveLength(3);
  for (const icon of icons) expect(existsSync(`public${icon.src}`), icon.src).toBe(true);
});

test("uses the color of the page", () => {
  const css = readFileSync("app/globals.css", "utf8");

  expect(css).toContain(`--color-sea: ${manifest().background_color};`);
});
