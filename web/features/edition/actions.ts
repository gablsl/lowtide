"use server";

import { type ActionResult, runAction } from "@/lib/run-action";
import { setArticleFavorite, setArticleRead } from "./api";

export async function markAsRead(id: number): Promise<void> {
  await runAction(async () => {
    await setArticleRead(id);
    return "";
  });
}

export async function setFavorite(id: number, favorite: boolean): Promise<ActionResult> {
  return runAction(async () => {
    await setArticleFavorite(id, favorite);
    return "";
  });
}
