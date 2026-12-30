"use server";

import { runAction } from "@/lib/run-action";
import { setArticleRead } from "./api";

export async function markAsRead(id: number): Promise<void> {
  await runAction(async () => {
    await setArticleRead(id);
    return "";
  });
}
