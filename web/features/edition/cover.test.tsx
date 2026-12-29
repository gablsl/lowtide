import { fireEvent, render } from "@testing-library/react";
import { expect, test } from "vitest";
import { Cover } from "./cover";

test("shows the image of the article", () => {
  const { container } = render(<Cover src="https://example.com/a.png" />);

  expect(container.querySelector("img")?.getAttribute("src")).toBe("https://example.com/a.png");
});

test("shows the generic cover when there is no image", () => {
  const { container } = render(<Cover src={null} />);

  expect(container.querySelector("img")).toBeNull();
  expect(container.querySelector("svg")).not.toBeNull();
});

test("shows the generic cover when the image fails to load", () => {
  const { container } = render(<Cover src="https://example.com/broken.png" />);
  fireEvent.error(container.querySelector("img")!);

  expect(container.querySelector("img")).toBeNull();
  expect(container.querySelector("svg")).not.toBeNull();
});

test("waits to load an image, unless it is the main one", () => {
  const lazy = render(<Cover src="https://example.com/a.png" />).container.querySelector("img");
  const main = render(<Cover loadFirst src="https://example.com/a.png" />).container.querySelector("img");

  expect(lazy?.getAttribute("loading")).toBe("lazy");
  expect(main?.getAttribute("loading")).toBe("eager");
  expect(main?.getAttribute("fetchpriority")).toBe("high");
});
