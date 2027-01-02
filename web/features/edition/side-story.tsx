import { ArticleLink } from "./article-link";
import { ArticleMeta, ArticleTitle } from "./article-text";
import { Cover } from "./cover";
import { FavoriteButton } from "./favorite-button";
import type { Article } from "./types";

export function SideStory({ article }: { article: Article }) {
  return (
    <article className="relative">
      <ArticleLink article={article} className="flex items-start gap-5">
        <div className="min-w-0 flex-1">
          <ArticleTitle className="line-clamp-3 text-xl leading-snug">{article.title}</ArticleTitle>
          <ArticleMeta article={article} />
        </div>
        <Cover src={article.imageUrl} className="aspect-video w-36 shrink-0 rounded-lg" />
      </ArticleLink>
      <FavoriteButton article={article} />
    </article>
  );
}
