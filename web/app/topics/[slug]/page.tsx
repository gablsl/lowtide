import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Message } from "@/components/message";
import { SettingsLink } from "@/components/settings-link";
import { SiteHeader } from "@/components/site-header";
import { getTopicPage } from "@/features/edition/api";
import { ArticleGrid } from "@/features/edition/article-grid";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { ApiError } from "@/lib/api-client";
import { pageNumber } from "@/lib/page-number";
import { topicPath } from "@/lib/topic";

export const dynamic = "force-dynamic";

type Props = { params: Promise<{ slug: string }>; searchParams: Promise<{ page?: string | string[] }> };

/** Returns null when the API isn't answering. */
async function load({ params, searchParams }: Props) {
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

  return (
    <>
      <SiteHeader>
        <SettingsLink />
      </SiteHeader>
      <TopicNav topics={topics} current={(await props.params).slug} />

      <main className="mx-auto max-w-6xl px-5 pb-20 pt-2 md:px-8 md:pt-6">
        {found === null ? (
          <Message title="The API isn't answering">
            It can take a few seconds to start. Wait a moment and reload the page.
          </Message>
        ) : (
          <>
            <h1 className="mb-10 font-serif text-5xl font-medium tracking-tight break-words">{found.topic.name}</h1>
            {found.articles.length === 0 ? (
              <p className="text-lg text-mist">
                There are no articles here. Add a source to this topic in{" "}
                <Link href="/settings" className="text-sand underline underline-offset-4">
                  Settings
                </Link>
                .
              </p>
            ) : (
              <ArticleGrid articles={found.articles} />
            )}
            {(found.page > 1 || found.hasOlder) && (
              <nav aria-label="Pages" className="mt-16 flex flex-wrap justify-between gap-4">
                {found.page > 1 && (
                  <Link href={`${topicPath(found.topic.slug)}?page=${found.page - 1}`} className={PAGE_LINK}>
                    Newer articles
                  </Link>
                )}
                {found.hasOlder && (
                  <Link href={`${topicPath(found.topic.slug)}?page=${found.page + 1}`} className={`ml-auto ${PAGE_LINK}`}>
                    Older articles
                  </Link>
                )}
              </nav>
            )}
          </>
        )}
      </main>
    </>
  );
}
