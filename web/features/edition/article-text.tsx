import { fullDate, timeAgo } from "@/lib/format";
import type { Article } from "./types";

/** The line under the title draws itself from left to right when you point at the article. */
export function ArticleTitle({ children, className }: { children: string; className: string }) {
  return (
    <h2 className={`font-serif text-balance transition-colors duration-500 group-data-read:text-mist ${className}`}>
      <span className="bg-linear-to-r from-sand to-sand bg-[length:0%_1px] bg-[position:0_95%] bg-no-repeat transition-[background-size] duration-500 ease-out group-hover:bg-[length:100%_1px] group-focus-visible:bg-[length:100%_1px]">
        {children}
      </span>
    </h2>
  );
}

export function ArticleMeta({ article }: { article: Article }) {
  return (
    <p className="mt-2.5 flex flex-wrap gap-x-4 gap-y-0.5 text-sm text-mist">
      <span className="font-semibold text-foam">{article.source}</span>
      <span className="text-sand">{article.topic}</span>
      <time dateTime={article.publishedAt} title={fullDate(article.publishedAt)}>
        {timeAgo(article.publishedAt)}
      </time>
      {/* A word, because a softer color alone is easy to miss. */}
      {article.read && <span>Read</span>}
    </p>
  );
}
