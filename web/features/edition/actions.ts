"use server";

import { runAction } from "@/lib/run-action";
import { setArticleRead } from "./api";

/** An error is not shown: the article already opened, and the only problem is that it can appear again. */
export async function markAsRead(id: number): Promise<void> {
  await runAction(async () => {
    await setArticleRead(id);
    return "";
  });
}
