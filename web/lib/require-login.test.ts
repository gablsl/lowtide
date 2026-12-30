import { beforeEach, expect, test, vi } from "vitest";
import { ApiError, api } from "./api-client";
import { requireLogin } from "./require-login";
import { runAction } from "./run-action";

vi.mock("next/cache", () => ({ revalidatePath: vi.fn() }));
vi.mock("next/navigation", () => ({
  redirect: (path: string) => {
    throw new Error(`redirect to ${path}`);
  },
}));
vi.mock("./api-client", async (original) => ({ ...(await original<object>()), api: vi.fn() }));
vi.mock("next/headers", () => ({ cookies: vi.fn() }));

beforeEach(() => {
  vi.spyOn(console, "error").mockImplementation(() => {});
});

test("a login that ended goes to the login page", async () => {
  vi.mocked(api).mockRejectedValue(new ApiError("Log in first", 401));

  await expect(requireLogin()).rejects.toThrow("redirect to /login");
});

test("lets the page explain when the API is stopped", async () => {
  vi.mocked(api).mockRejectedValue(new Error("offline"));

  await expect(requireLogin()).resolves.toBeUndefined();
});

test("a button pressed after the login ended also goes to the login page", async () => {
  await expect(runAction(() => Promise.reject(new ApiError("Log in first", 401)))).rejects.toThrow("redirect to /login");
});
