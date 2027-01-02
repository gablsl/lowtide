import type { Metadata } from "next";
import Link from "next/link";
import { ApiDown } from "@/components/api-down";
import { HeaderLinks } from "@/components/header-links";
import { PageLinks } from "@/components/page-links";
import { QuietPage } from "@/components/quiet-page";
import { SiteHeader } from "@/components/site-header";
import { getFavorites } from "@/features/edition/api";
import { ArticleGrid } from "@/features/edition/article-grid";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { MAIN_BUTTON } from "@/lib/button";
import { pageNumber } from "@/lib/page-number";
import { requireLogin } from "@/lib/require-login";

export const dynamic = "force-dynamic";

export const metadata: Metadata = { title: "Favorites" };

type Props = { searchParams: Promise<{ page?: string | string[] }> };

export default async function FavoritesPage({ searchParams }: Props) {
  await requireLogin();
  const page = pageNumber((await searchParams).page);
  const loaded = await Promise.all([getFavorites(page), getTopics()]).catch((error) => {
    console.error("Could not load the favorites", error);
    return null;
  });

  if (loaded === null) return <ApiDown title="Your favorites can't load" />;

  const [{ articles, hasOlder }, topics] = loaded;
  const nav = <TopicNav topics={topics} />;

  if (articles.length === 0) {
    const isFirstPage = page === 1;
    return (
      <QuietPage
        title={isFirstPage ? "No favorites yet" : "No older favorites"}
        scene="calm"
        nav={nav}
        action={
          <Link href={isFirstPage ? "/" : "/favorites"} className={MAIN_BUTTON}>
            {isFirstPage ? "Go to today's articles" : "See the newest ones"}
          </Link>
        }
      >
        {isFirstPage
          ? "Use the bookmark on the cover of an article to keep it here, even if you remove its source."
          : "You reached the end of your favorites."}
      </QuietPage>
    );
  }

  return (
    <>
      <SiteHeader>
        <HeaderLinks isFavorites />
      </SiteHeader>
      {nav}

      <main className="mx-auto max-w-6xl px-5 pb-20 pt-2 md:px-8 md:pt-6">
        <h1 className="mb-10 font-serif text-5xl font-medium tracking-tight">Favorites</h1>
        <ArticleGrid articles={articles} />
        <PageLinks path="/favorites" page={page} hasOlder={hasOlder} />
      </main>
    </>
  );
}
