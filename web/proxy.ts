import { type NextRequest, NextResponse } from "next/server";
import { LOGIN_COOKIE } from "@/lib/login-cookie";

/** The phone and the browser ask for these without the login. They have nothing private. */
const OPEN = new Set([
  "/login",
  "/manifest.webmanifest",
  "/favicon.ico",
  "/icon.svg",
  "/apple-icon.png",
  "/icon-192.png",
  "/icon-512.png",
  "/icon-maskable-512.png",
]);

/**
 * Runs before every page, so a new page starts closed. It only looks if there is a cookie:
 * the API is what checks it, on every request.
 */
export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;
  const isOpen = OPEN.has(pathname) || pathname.startsWith("/_next/"); // the scripts and styles of the page
  // A button pressed after the login ended. Next.js can't follow a redirect from here, so it goes on:
  // the API refuses it, and then the action itself sends the person to the login page.
  const isAction = request.method === "POST" && request.headers.has("next-action");
  if (isOpen || isAction || request.cookies.has(LOGIN_COOKIE)) return NextResponse.next();
  return NextResponse.redirect(new URL("/login", request.url));
}
