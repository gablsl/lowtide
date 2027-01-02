"use client";

import { Bookmark } from "lucide-react";
import { useOptimistic, useState, useTransition } from "react";
import { setFavorite } from "./actions";
import type { Article } from "./types";

export function FavoriteButton({ article }: { article: Article }) {
  const [, startTransition] = useTransition();
  const [favorite, showFavorite] = useOptimistic(article.favorite);
  const [error, setError] = useState("");

  function toggle() {
    startTransition(async () => {
      showFavorite(!favorite);
      const result = await setFavorite(article.id, !favorite).catch(() => ({
        ok: false,
        message: "Couldn't save it. Try again in a moment.",
      }));
      setError(result.ok ? "" : result.message);
    });
  }

  return (
    <div className="absolute top-2 right-2 flex flex-col items-end gap-1">
      <button
        aria-pressed={favorite}
        aria-label={`Favorite ${article.title}`}
        title={favorite ? "Remove from favorites" : "Add to favorites"}
        onClick={toggle}
        className="rounded-lg bg-sea/70 p-2.5 text-mist transition-colors duration-500 hover:bg-sea/90 hover:text-foam aria-pressed:text-sand"
      >
        <Bookmark
          aria-hidden
          className={`size-5 transition-[fill] duration-500 ${favorite ? "fill-current" : "fill-transparent"}`}
        />
      </button>
      {error && (
        <p role="alert" className="max-w-52 rounded-lg bg-sea/90 px-3 py-2 text-sm text-coral">
          {error}
        </p>
      )}
    </div>
  );
}
