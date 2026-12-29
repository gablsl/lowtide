import Link from "next/link";
import { Message } from "@/components/message";
import { SettingsLink } from "@/components/settings-link";
import { SiteHeader } from "@/components/site-header";
import { Welcome } from "@/components/welcome";
import { getEdition } from "@/features/edition/api";
import { Edition } from "@/features/edition/edition";
import { Shore } from "@/features/edition/shore";
import { AddSourceForm } from "@/features/sources/add-source-form";
import { getFeeds } from "@/features/sources/api";
import { AddTopicForm } from "@/features/topics/add-topic-form";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { SITE_NAME } from "@/lib/site";

export const dynamic = "force-dynamic"; // always read the newest articles

export default async function HomePage() {
  const [articles, feeds, topics] = await Promise.all([getEdition(), getFeeds(), getTopics()]).catch((error) => {
    console.error("Could not load the home page", error);
    return [null, null, null];
  });
  const hasNoSources = feeds?.length === 0;

  return (
    <>
      <SiteHeader>
        <SettingsLink />
      </SiteHeader>
      {topics && !hasNoSources && <TopicNav topics={topics} current={null} />}

      <main className="mx-auto max-w-6xl px-5 pt-2 md:px-8 md:pt-6">
        {hasNoSources ? (
          topics?.length === 0 ? (
            <Welcome step="topic">
              <AddTopicForm />
            </Welcome>
          ) : (
            <Welcome step="source">
              <AddSourceForm topics={topics ?? []} />
            </Welcome>
          )
        ) : (
          // Only for screen readers: every page needs a main title.
          <h1 className="sr-only">{SITE_NAME}, today&apos;s articles</h1>
        )}

        {articles === null && (
          <Message title="The API isn't answering">
            It can take a few seconds to start. Wait a moment and reload the page.
          </Message>
        )}
        {articles?.length === 0 && !hasNoSources && (
          <Message title="No articles yet">
            Today&apos;s page only shows articles from the last 14 days. If you just started the project, they are on the
            way: reload in a few seconds. If not, look at your topics above, or check your sources in{" "}
            <Link href="/settings" className="text-sand underline underline-offset-4">
              Settings
            </Link>
            .
          </Message>
        )}
        {articles && <Edition articles={articles} />}
      </main>

      {articles && articles.length > 0 && <Shore />}
    </>
  );
}
