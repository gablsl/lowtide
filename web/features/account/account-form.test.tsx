import { cleanup, fireEvent, render, screen } from "@testing-library/react";
import { afterEach, expect, test, vi } from "vitest";
import { AccountForm } from "./account-form";
import { logIn } from "./actions";

vi.mock("./actions", () => ({ logIn: vi.fn(), signUp: vi.fn() }));

afterEach(cleanup);
const password = () => screen.getByLabelText("Password") as HTMLInputElement;

test("the password starts hidden, and the button shows it", () => {
  render(<AccountForm mode="log in" needsSetupCode={false} />);
  expect(password().type).toBe("password");
  fireEvent.click(screen.getByRole("button", { name: "Show password" }));

  expect(password().type).toBe("text");
});

test("tells the password manager what each form needs", () => {
  render(<AccountForm mode="log in" needsSetupCode />);
  expect(password().autocomplete).toBe("current-password");
  expect(screen.queryByLabelText(/Setup code/)).toBeNull(); // only for signing up
  cleanup();

  render(<AccountForm mode="sign up" needsSetupCode />);
  expect(password().autocomplete).toBe("new-password");
  expect(password().minLength).toBe(15);
  expect(screen.getByLabelText(/Setup code/)).toBeTruthy();
});

test("explains an error and keeps the email, but not the password", async () => {
  vi.mocked(logIn).mockResolvedValue({ message: "Wrong email or password", email: "me@example.com" });
  render(<AccountForm mode="log in" needsSetupCode={false} />);
  fireEvent.change(screen.getByLabelText("Email"), { target: { value: "me@example.com" } });
  fireEvent.change(password(), { target: { value: "wrong" } });
  fireEvent.click(screen.getByRole("button", { name: "Log in" }));

  expect((await screen.findByRole("alert")).textContent).toBe("Wrong email or password");
  expect((screen.getByLabelText("Email") as HTMLInputElement).value).toBe("me@example.com");
  expect(password().value).toBe("");
});
