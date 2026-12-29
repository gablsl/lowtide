import { afterEach, expect, test, vi } from "vitest";
import { ApiError, api } from "./api-client";

function answer(status: number, body: object | null) {
  vi.stubGlobal("fetch", vi.fn(async () => new Response(body && JSON.stringify(body), { status })));
}
afterEach(() => {
  vi.unstubAllGlobals();
});

test("returns the content of the answer", async () => {
  answer(200, [{ id: 1 }]);

  expect(await api("/feeds")).toEqual([{ id: 1 }]);
});

test("accepts an answer without content", async () => {
  answer(204, null);

  expect(await api("/feeds/1", { method: "DELETE" })).toBeUndefined();
});

test("keeps the explanation that the API gives", async () => {
  answer(409, { detail: "You already follow this source" });

  await expect(api("/feeds")).rejects.toEqual(new ApiError("You already follow this source", 409));
});

test("doesn't show the details of an internal error", async () => {
  answer(500, { detail: "secret" });

  await expect(api("/feeds")).rejects.not.toBeInstanceOf(ApiError);
});
