import { expect, test } from "vitest";
import { pageNumber } from "./page-number";

test("reads the page from the address", () => {
  expect(pageNumber("3")).toBe(3);
});

test("goes to the first page when the value makes no sense", () => {
  for (const value of [undefined, "", "0", "-1", "1.5", "abc", "99999999999", ["1", "2"]]) {
    expect(pageNumber(value)).toBe(1);
  }
});
