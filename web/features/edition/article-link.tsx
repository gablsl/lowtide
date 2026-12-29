"use client";

import { markAsRead } from "./actions";
import type { Article } from "./types";

type Props = { article: Article; className: string; children: React.ReactNode };

/**
 * Opens the article on the original site and marks it as read.
 * It is a "group", so the parts inside react when you point at it and when it is read.
 */
export function ArticleLink({ article, className, children }: Props) {
  function read() {
    // Without the "catch", a lost connection would show an error over the page.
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
        if (event.button === 1) read(); // the middle button also opens it; the right one only opens a menu
      }}
      className={`group ${className}`}
    >
      {children}
    </a>
  );
}
