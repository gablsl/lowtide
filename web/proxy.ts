import { type NextRequest, NextResponse } from "next/server";
import { LOGIN_COOKIE } from "@/lib/login-cookie";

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

export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl;
  const isOpen = OPEN.has(pathname) || pathname.startsWith("/_next/");
  const isAction = request.method === "POST" && request.headers.has("next-action");
  if (isOpen || isAction || request.cookies.has(LOGIN_COOKIE)) return NextResponse.next();
  return NextResponse.redirect(new URL("/login", request.url));
}
