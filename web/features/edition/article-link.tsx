"use client";

import { markAsRead } from "./actions";
import type { Article } from "./types";

type Props = { article: Article; className: string; children: React.ReactNode };

export function ArticleLink({ article, className, children }: Props) {
  function read() {
    if (!article.read) markAsRead(article.id).catch(() => {});
  }

  return (
    <a
      href={article.url}
      target="_blank"
      rel="noreferrer"
      data-read={article.read || undefined}
      onClick={read}
      onAuxClick={(event) => {
        if (event.button === 1) read();
      }}
      className={`group ${className}`}
    >
      {children}
    </a>
  );
}
