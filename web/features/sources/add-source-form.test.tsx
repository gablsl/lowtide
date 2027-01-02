import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { addSource } from "./actions";
import { AddSourceForm } from "./add-source-form";
import { type AddSourceResult, NEW_TOPIC } from "./types";

vi.mock("./actions", () => ({ addSource: vi.fn() }));

afterEach(cleanup);
const games = { id: 1, name: "Games", slug: "games" };
const cooking = { id: 2, name: "Cooking", slug: "cooking" };
const field = (label: string) => screen.getByLabelText(label) as HTMLInputElement;
const type = (label: string, value: string) => fireEvent.change(field(label), { target: { value } });

test("asks for the name of the topic when there is none", () => {
  render(<AddSourceForm topics={[]} />);

  expect(field("Topic").name).toBe("newTopic");
  expect(screen.queryByRole("combobox")).toBeNull();
});

test("can create a topic when the page allows it", () => {
  render(<AddSourceForm topics={[games]} canCreateTopic />);
  expect(screen.queryByLabelText("Name of the new topic")).toBeNull();

  type("Topic", NEW_TOPIC);
  expect(field("Name of the new topic").required).toBe(true);
  type("Topic", "1");
  expect(screen.queryByLabelText("Name of the new topic")).toBeNull();
});

test("keeps everything after an error", async () => {
  vi.mocked(addSource).mockResolvedValue({
    ok: false,
    message: "Couldn't open it",
    url: "food.example",
    topicId: NEW_TOPIC,
    newTopic: "Cooking",
  });
  render(<AddSourceForm topics={[games]} canCreateTopic />);
  type("Site or feed address", "food.example");
  type("Topic", NEW_TOPIC);
  type("Name of the new topic", "Cooking");
  fireEvent.click(screen.getByRole("button", { name: "Add source" }));

  expect(await screen.findByText("Couldn't open it")).toBeTruthy();
  expect(field("Site or feed address").value).toBe("food.example");
  expect(field("Topic").value).toBe(NEW_TOPIC);
  expect(field("Name of the new topic").value).toBe("Cooking");
});

test("shows a loading icon instead of the text while it adds the source", async () => {
  let finish: (result: AddSourceResult) => void = () => {};
  vi.mocked(addSource).mockReturnValue(new Promise((resolve) => (finish = resolve)));
  render(<AddSourceForm topics={[]} />);
  const button = screen.getByRole("button", { name: "Add source" }) as HTMLButtonElement;
  expect(button.querySelector("svg")).toBeNull();

  type("Site or feed address", "food.example");
  type("Topic", "Cooking");
  fireEvent.click(button);

  expect(await screen.findByText("Looking for the feed…")).toBeTruthy();
  expect(button.disabled).toBe(true);
  expect(button.querySelector("svg")).toBeTruthy();
  expect(screen.getByText("Add source").className).toBe("invisible");

  finish({ ok: true, message: "Now following", url: "", topicId: "2", newTopic: "" });
  expect(await screen.findByText("Now following")).toBeTruthy();
  expect(button.querySelector("svg")).toBeNull();
});

test("chooses the new topic for the next source", async () => {
  vi.mocked(addSource).mockResolvedValue({ ok: true, message: "Now following", url: "", topicId: "2", newTopic: "" });
  const { rerender } = render(<AddSourceForm topics={[games]} canCreateTopic />);
  type("Site or feed address", "food.example");
  type("Topic", NEW_TOPIC);
  type("Name of the new topic", "Cooking");
  rerender(<AddSourceForm topics={[cooking, games]} canCreateTopic />);
  fireEvent.click(screen.getByRole("button", { name: "Add source" }));

  expect(await screen.findByText("Now following")).toBeTruthy();
  expect(field("Topic").value).toBe("2");
  expect(screen.queryByLabelText("Name of the new topic")).toBeNull();
});
