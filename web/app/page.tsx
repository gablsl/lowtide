import Link from "next/link";
import { ApiDown } from "@/components/api-down";
import { QuietPage } from "@/components/quiet-page";
import { SettingsLink } from "@/components/settings-link";
import { SiteHeader } from "@/components/site-header";
import { Welcome } from "@/components/welcome";
import { LogOutButton } from "@/features/account/log-out-button";
import { getEdition } from "@/features/edition/api";
import { Edition } from "@/features/edition/edition";
import { Shore } from "@/features/edition/shore";
import { AddSourceForm } from "@/features/sources/add-source-form";
import { getFeeds } from "@/features/sources/api";
import { AddTopicForm } from "@/features/topics/add-topic-form";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { MAIN_BUTTON } from "@/lib/button";
import { requireLogin } from "@/lib/require-login";
import { SITE_NAME } from "@/lib/site";

export const dynamic = "force-dynamic"; // always read the newest articles

export default async function HomePage() {
  await requireLogin();
  const loaded = await Promise.all([getEdition(), getFeeds(), getTopics()]).catch((error) => {
    console.error("Could not load the home page", error);
    return null;
  });

  if (loaded === null) return <ApiDown title="Today's articles can't load" />;

  const [articles, feeds, topics] = loaded;
  const hasNoSources = feeds.length === 0;
  if (articles.length === 0 && !hasNoSources) {
    return (
      <QuietPage
        title="No articles yet"
        scene="calm"
        nav={<TopicNav topics={topics} current={null} />}
        action={
          <Link href="/settings" className={MAIN_BUTTON}>
            Check your sources
          </Link>
        }
      >
        This page shows articles from the last 14 days, and looks for new ones every hour. Older ones are in the topics
        above.
      </QuietPage>
    );
  }

  return (
    <>
      {/* No Settings on the welcome page: the first steps are the only thing to do there. */}
      <SiteHeader>{hasNoSources ? <LogOutButton /> : <SettingsLink />}</SiteHeader>
      {!hasNoSources && <TopicNav topics={topics} current={null} />}

      <main className="mx-auto max-w-6xl px-5 pt-2 md:px-8 md:pt-6">
        {hasNoSources ? (
          topics.length === 0 ? (
            <Welcome step="topic">
              <AddTopicForm />
            </Welcome>
          ) : (
            <Welcome step="source">
              <AddSourceForm topics={topics} />
            </Welcome>
          )
        ) : (
          // Only for screen readers: every page needs a main title.
          <h1 className="sr-only">{SITE_NAME}, today&apos;s articles</h1>
        )}

        <Edition articles={articles} />
      </main>

      {articles.length > 0 && <Shore />}
    </>
  );
}
