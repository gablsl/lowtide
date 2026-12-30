"use server";

import { revalidatePath } from "next/cache";
import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { ApiError } from "@/lib/api-client";
import { LOGIN_COOKIE, LOGIN_COOKIE_OPTIONS } from "@/lib/login-cookie";
import { createAccount, createLogin, endLogin } from "./api";

/** The password never goes back to the page. */
export type LoginResult = { message: string; email: string };

export async function signUp(_previous: LoginResult | null, form: FormData): Promise<LoginResult> {
  const setupCode = form.get("setupCode");
  return enter(form, (email, password) => createAccount(email, password, setupCode && String(setupCode)));
}

export async function logIn(_previous: LoginResult | null, form: FormData): Promise<LoginResult> {
  return enter(form, createLogin);
}

export async function logOut(): Promise<void> {
  try {
    await endLogin();
  } catch (error) {
    // Without the cookie this browser is out anyway, so the person isn't stuck.
    console.error("The API could not end the login", error);
  }
  (await cookies()).set(LOGIN_COOKIE, "", { ...LOGIN_COOKIE_OPTIONS, maxAge: 0 });
  leaveTo("/login");
}

async function enter(form: FormData, ask: (email: string, password: string) => Promise<{ token: string }>) {
  const email = String(form.get("email"));
  try {
    const { token } = await ask(email, String(form.get("password")));
    (await cookies()).set(LOGIN_COOKIE, token, LOGIN_COOKIE_OPTIONS);
  } catch (error) {
    if (error instanceof ApiError) return { message: error.message, email };
    console.error("Could not log in", error);
    return { message: "Couldn't reach the API. Try again in a moment.", email };
  }
  return leaveTo("/");
}

/** Forgets the pages the browser kept, so nothing from before the change appears. */
function leaveTo(path: string): never {
  revalidatePath("/", "layout");
  redirect(path);
}
