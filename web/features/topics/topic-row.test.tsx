import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { changeTopicName, removeTopic } from "./actions";
import { TopicRow } from "./topic-row";

vi.mock("./actions", () => ({ changeTopicName: vi.fn(), removeTopic: vi.fn() }));

const topic = { id: 1, name: "Games", slug: "games" };

afterEach(cleanup);

test("explains why a topic can't be deleted", async () => {
  vi.mocked(removeTopic).mockResolvedValue({ ok: false, message: "This topic still has sources" });
  render(<TopicRow topic={topic} />);
  fireEvent.click(screen.getByRole("button", { name: "Delete Games" }));

  expect((await screen.findByRole("alert")).textContent).toBe("This topic still has sources");
});

test("keeps the typed name when it is refused", async () => {
  vi.mocked(changeTopicName).mockResolvedValue({ ok: false, message: "You already have it" });
  render(<TopicRow topic={topic} />);
  fireEvent.click(screen.getByRole("button", { name: "Rename Games" }));
  const field = screen.getByRole("textbox", { name: "New name for Games" }) as HTMLInputElement;
  fireEvent.change(field, { target: { value: "Travel" } });
  fireEvent.click(screen.getByRole("button", { name: "Save" }));

  await screen.findByRole("alert");
  expect(changeTopicName).toHaveBeenCalledWith(1, "Travel");
  expect(field.value).toBe("Travel");
});
