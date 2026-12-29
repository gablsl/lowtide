import { Highlight } from "./highlight";
import { layOut } from "./layout";
import { SideStory } from "./side-story";
import { StoryCard } from "./story-card";
import type { Article } from "./types";

export function Edition({ articles }: { articles: Article[] }) {
  const layout = layOut(articles);
  if (!layout) return null;
  const { highlight, beside, below } = layout;

  return (
    <>
      <div className={`grid gap-10 ${beside.length > 0 ? "lg:grid-cols-[minmax(0,1.75fr)_minmax(0,1fr)]" : ""}`}>
        <Highlight article={highlight} />
        {beside.length > 0 && (
          <div className="flex flex-col justify-between gap-7 divide-y divide-ripple *:not-last:pb-7">
            {beside.map((article) => (
              <SideStory key={article.id} article={article} />
            ))}
          </div>
        )}
      </div>

      {below.length > 0 && (
        <div className="mt-16 grid gap-x-8 gap-y-14 sm:grid-cols-2 lg:grid-cols-3">
          {below.map((article) => (
            <StoryCard key={article.id} article={article} />
          ))}
        </div>
      )}
    </>
  );
}
