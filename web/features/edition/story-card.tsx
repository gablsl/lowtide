import { ArticleLink } from "./article-link";
import { ArticleMeta, ArticleTitle } from "./article-text";
import { Cover } from "./cover";
import { FavoriteButton } from "./favorite-button";
import type { Article } from "./types";

export function StoryCard({ article }: { article: Article }) {
  return (
    <article className="relative">
      <ArticleLink article={article} className="block">
        <Cover src={article.imageUrl} className="aspect-video w-full rounded-2xl" />
        <ArticleTitle className="mt-5 line-clamp-3 text-2xl font-medium leading-snug">{article.title}</ArticleTitle>
        <ArticleMeta article={article} />
      </ArticleLink>
      <FavoriteButton article={article} />
    </article>
  );
}
