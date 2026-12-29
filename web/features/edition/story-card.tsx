import { ArticleLink } from "./article-link";
import { ArticleMeta, ArticleTitle } from "./article-text";
import { Cover } from "./cover";
import type { Article } from "./types";

/** A card with a big image, for the grid below the highlight. */
export function StoryCard({ article }: { article: Article }) {
  return (
    <article>
      <ArticleLink href={article.url} className="block">
        <Cover src={article.imageUrl} className="aspect-video w-full rounded-2xl" />
        <ArticleTitle className="mt-5 line-clamp-3 text-2xl font-medium leading-snug">{article.title}</ArticleTitle>
        <ArticleMeta article={article} />
      </ArticleLink>
    </article>
  );
}
