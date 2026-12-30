// @vitest-environment node
import { NextRequest } from "next/server";
import { expect, test } from "vitest";
import { LOGIN_COOKIE } from "./lib/login-cookie";
import { proxy } from "./proxy";

function visit(path: string, cookie?: string) {
  const headers = cookie ? { cookie: `${cookie}=token` } : undefined;
  return proxy(new NextRequest(`http://localhost:3000${path}`, { headers })).headers.get("location");
}

test("without a login, every page goes to the login page", () => {
  for (const path of ["/", "/settings", "/topics/games", "/a-new-page", "/login/other", "/icon.svg/x"]) {
    expect(visit(path), path).toBe("http://localhost:3000/login");
  }
});

test("the login page and the icons are open", () => {
  for (const path of ["/login", "/manifest.webmanifest", "/icon-192.png", "/_next/static/a.js"]) {
    expect(visit(path), path).toBeNull();
  }
});

test("only the login cookie opens the pages", () => {
  expect(visit("/", LOGIN_COOKIE)).toBeNull();
  expect(visit("/", "other")).toBe("http://localhost:3000/login");
});

test("a button goes on to its action, but a page can't pretend to be one", () => {
  const send = (method: string) =>
    proxy(new NextRequest("http://localhost:3000/settings", { method, headers: { "next-action": "id" } }));

  expect(send("POST").headers.get("location")).toBeNull();
  expect(send("GET").headers.get("location")).toBe("http://localhost:3000/login");
});
