import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import ErrorPage from "./error";
import NotFound from "./not-found";

afterEach(cleanup);

test("a wrong address has a way back home", () => {
  render(<NotFound />);

  expect(screen.getByRole("link", { name: "Go to today's articles" }).getAttribute("href")).toBe("/");
});

test("after an error, the button loads the page again", () => {
  const retry = vi.fn();
  render(<ErrorPage retry={retry} />);
  fireEvent.click(screen.getByRole("button", { name: "Try again" }));

  expect(retry).toHaveBeenCalledOnce();
});
