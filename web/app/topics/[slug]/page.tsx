import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { ApiDown } from "@/components/api-down";
import { QuietPage } from "@/components/quiet-page";
import { SettingsLink } from "@/components/settings-link";
import { SiteHeader } from "@/components/site-header";
import { getTopicPage } from "@/features/edition/api";
import { ArticleGrid } from "@/features/edition/article-grid";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { ApiError } from "@/lib/api-client";
import { MAIN_BUTTON } from "@/lib/button";
import { pageNumber } from "@/lib/page-number";
import { requireLogin } from "@/lib/require-login";
import { topicPath } from "@/lib/topic";

export const dynamic = "force-dynamic";

type Props = { params: Promise<{ slug: string }>; searchParams: Promise<{ page?: string | string[] }> };

/** Returns null when the API isn't answering. */
async function load({ params, searchParams }: Props) {
  await requireLogin();
  const { slug } = await params;
  const page = pageNumber((await searchParams).page);
  try {
    return { page, ...(await getTopicPage(slug, page)) };
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) notFound();
    console.error("Could not load the topic", error);
    return null;
  }
}

export async function generateMetadata(props: Props): Promise<Metadata> {
  return { title: (await load(props))?.topic.name };
}

const PAGE_LINK = "rounded-lg bg-shallow px-5 py-3 font-semibold transition-colors hover:bg-ripple";

export default async function TopicPage(props: Props) {
  // The menu is an extra: if only it fails, the articles still appear.
  const [found, topics] = await Promise.all([load(props), getTopics().catch(() => [])]);

  if (found === null) return <ApiDown title="This topic can't load" />;

  const { topic, articles, page, hasOlder } = found;
  const nav = <TopicNav topics={topics} current={topic.slug} />;

  if (articles.length === 0) {
    const isFirstPage = page === 1;
    return (
      <QuietPage
        title={isFirstPage ? `Nothing in ${topic.name} yet` : `No older articles in ${topic.name}`}
        scene="calm"
        nav={nav}
        action={
          <Link href={isFirstPage ? "/settings" : topicPath(topic.slug)} className={MAIN_BUTTON}>
            {isFirstPage ? "Add a source" : "See the newest ones"}
          </Link>
        }
      >
        {isFirstPage
          ? "Articles appear here when one of your sources belongs to this topic and isn't paused."
          : "You reached the end of what is saved."}
      </QuietPage>
    );
  }

  return (
    <>
      <SiteHeader>
        <SettingsLink />
      </SiteHeader>
      {nav}

      <main className="mx-auto max-w-6xl px-5 pb-20 pt-2 md:px-8 md:pt-6">
        <h1 className="mb-10 font-serif text-5xl font-medium tracking-tight break-words">{topic.name}</h1>
        <ArticleGrid articles={articles} />
        {(page > 1 || hasOlder) && (
          <nav aria-label="Pages" className="mt-16 flex flex-wrap justify-between gap-4">
            {page > 1 && (
              <Link href={`${topicPath(topic.slug)}?page=${page - 1}`} className={PAGE_LINK}>
                Newer articles
              </Link>
            )}
            {hasOlder && (
              <Link href={`${topicPath(topic.slug)}?page=${page + 1}`} className={`ml-auto ${PAGE_LINK}`}>
                Older articles
              </Link>
            )}
          </nav>
        )}
      </main>
    </>
  );
}
