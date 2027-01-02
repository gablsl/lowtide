import { ArticleLink } from "./article-link";
import { ArticleMeta, ArticleTitle } from "./article-text";
import { Cover } from "./cover";
import { FavoriteButton } from "./favorite-button";
import type { Article } from "./types";

export function Highlight({ article }: { article: Article }) {
  return (
    <article className="animate-surface relative">
      <ArticleLink article={article} className="block">
        <div className="relative">
          <Cover loadFirst src={article.imageUrl} className="aspect-video w-full rounded-t-2xl" />
          <div className="absolute inset-x-0 -bottom-px top-0 bg-linear-to-t from-sea via-sea/70 via-35% to-transparent to-75%" />
        </div>
        <div className="relative -mt-10 md:-mt-28 md:px-8">
          <ArticleTitle className="text-3xl font-medium leading-[1.1] tracking-tight md:text-[2.75rem]">
            {article.title}
          </ArticleTitle>
          <p className="mt-3 line-clamp-2 max-w-prose leading-relaxed text-foam/85 transition-colors duration-500 group-data-read:text-mist">{article.excerpt}</p>
          <ArticleMeta article={article} />
        </div>
      </ArticleLink>
      <FavoriteButton article={article} />
    </article>
  );
}
