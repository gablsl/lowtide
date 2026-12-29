import { ArticleLink } from "./article-link";
import { ArticleMeta, ArticleTitle } from "./article-text";
import { Cover } from "./cover";
import type { Article } from "./types";

/** A small story for the column beside the highlight. */
export function SideStory({ article }: { article: Article }) {
  return (
    <article>
      <ArticleLink href={article.url} className="flex items-center gap-5">
        <div className="min-w-0 flex-1">
          <ArticleTitle className="line-clamp-3 text-xl leading-snug">{article.title}</ArticleTitle>
          <ArticleMeta article={article} />
        </div>
        <Cover src={article.imageUrl} className="aspect-video w-36 shrink-0 rounded-lg" />
      </ArticleLink>
    </article>
  );
}
