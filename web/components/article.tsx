import type { Article } from "@/lib/api";
import { timeAgo } from "@/lib/format";
import { Cover } from "./cover";

type Props = { article: Article };

const TITLE = "font-serif text-balance";

/** The line draws itself from left to right when you point at the article. */
function Underlined({ children }: { children: string }) {
  return (
    <span className="bg-linear-to-r from-sand to-sand bg-[length:0%_1px] bg-[position:0_95%] bg-no-repeat transition-[background-size] duration-500 ease-out group-hover:bg-[length:100%_1px] group-focus-visible:bg-[length:100%_1px]">
      {children}
    </span>
  );
}

function Meta({ article }: Props) {
  return (
    <p className="mt-3 flex flex-wrap gap-x-4 gap-y-1 text-sm text-mist">
      <span className="font-semibold text-foam">{article.source}</span>
      <span className="text-sand">{article.topic}</span>
      <span>{timeAgo(article.publishedAt)}</span>
    </p>
  );
}

/** The first article of the day: a big image, with the text beside it. */
export function LeadStory({ article }: Props) {
  return (
    <a
      href={article.url}
      target="_blank"
      rel="noreferrer"
      className="group grid items-center gap-x-12 gap-y-6 lg:grid-cols-[7fr_5fr]"
    >
      <Cover src={article.imageUrl} source={article.source} className="animate-surface aspect-3/2 w-full rounded-lg" />
      <div className="animate-surface [animation-delay:150ms]">
        <h2 className={`${TITLE} text-4xl font-medium leading-[1.08] tracking-tight md:text-5xl`}><Underlined>{article.title}</Underlined></h2>
        <p className="mt-5 max-w-prose text-lg leading-relaxed text-mist">{article.excerpt}</p>
        <Meta article={article} />
      </div>
    </a>
  );
}

/** Image on top, for the second row. */
export function Story({ article }: Props) {
  return (
    <a href={article.url} target="_blank" rel="noreferrer" className="group block">
      <Cover src={article.imageUrl} source={article.source} className="aspect-3/2 w-full rounded-lg" />
      <h2 className={`${TITLE} mt-5 text-2xl font-medium leading-snug`}><Underlined>{article.title}</Underlined></h2>
      <Meta article={article} />
    </a>
  );
}

/** A quiet line with a small image, for the rest of the edition. */
export function StoryRow({ article }: Props) {
  return (
    <a
      href={article.url}
      target="_blank"
      rel="noreferrer"
      className="group flex h-full items-start gap-5 border-t border-ripple pt-6"
    >
      <div className="min-w-0 flex-1">
        <h2 className={`${TITLE} text-xl leading-snug`}><Underlined>{article.title}</Underlined></h2>
        <Meta article={article} />
      </div>
      <Cover src={article.imageUrl} source={article.source} className="aspect-square w-20 shrink-0 rounded-lg" />
    </a>
  );
}
