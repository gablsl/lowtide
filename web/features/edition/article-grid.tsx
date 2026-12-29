import { StoryCard } from "./story-card";
import type { Article } from "./types";

export function ArticleGrid({ articles }: { articles: Article[] }) {
  return (
    <div className="grid gap-x-8 gap-y-14 sm:grid-cols-2 lg:grid-cols-3">
      {articles.map((article) => (
        <StoryCard key={article.id} article={article} />
      ))}
    </div>
  );
}
