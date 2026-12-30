import "server-only";
import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { ApiError } from "./api-client";

export type ActionResult = { ok: boolean; message: string };

export async function runAction(action: () => Promise<string>): Promise<ActionResult> {
  try {
    const message = await action();
    revalidatePath("/", "layout");
    return { ok: true, message };
  } catch (error) {
    if (error instanceof ApiError && error.status === 401) redirect("/login");
    if (error instanceof ApiError) return { ok: false, message: error.message };
    console.error("An action failed", error);
    return { ok: false, message: "Couldn't reach the API. Try again in a moment." };
  }
}
