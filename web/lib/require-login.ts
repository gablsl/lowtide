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

export const requireLogin = cache(async () => {
  const loggedIn = await isLoggedIn().catch(() => true);
  if (!loggedIn) redirect("/login");
});
