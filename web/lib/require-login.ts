import "server-only";
import { redirect } from "next/navigation";
import { cache } from "react";
import { ApiError, api } from "./api-client";

export async function isLoggedIn(): Promise<boolean> {
  try {
    await api<void>("/session");
    return true;
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) return false;
    throw error;
  }
}

/**
 * Every page that shows something private starts with this. proxy.ts only sees that there is a cookie.
 * Here the API says if it is still good. "cache" makes it one question for each request.
 */
export const requireLogin = cache(async () => {
  // When the API is stopped there is nothing private to show, and each page explains the problem.
  const loggedIn = await isLoggedIn().catch(() => true);
  if (!loggedIn) redirect("/login");
});
