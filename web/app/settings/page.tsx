import { ArrowLeft } from "lucide-react";
import type { Metadata } from "next";
import Link from "next/link";
import { AddSourceForm } from "@/features/sources/add-source-form";
import { CheckNowButton } from "@/features/sources/check-now-button";
import { SiteHeader } from "@/components/site-header";
import { SourceRow } from "@/features/sources/source-row";
import { getFeeds } from "@/features/sources/api";
import { AddTopicForm } from "@/features/topics/add-topic-form";
import { getTopics } from "@/features/topics/api";
import { TopicRow } from "@/features/topics/topic-row";
import { timeAgo } from "@/lib/format";

export const metadata: Metadata = { title: "Settings" };
export const dynamic = "force-dynamic";

export default async function SettingsPage() {
  const [feeds, topics] = await Promise.all([getFeeds(), getTopics()]).catch((error) => {
    console.error("Could not load the settings", error);
    return [null, null];
  });

  return (
    <>
      <SiteHeader>
        <Link
          href="/"
          className="flex items-center gap-2 rounded-lg px-4 py-2.5 font-medium text-mist transition-colors hover:bg-shallow hover:text-foam"
        >
          <ArrowLeft aria-hidden className="size-4" />
          Home
        </Link>
      </SiteHeader>

      <main className="mx-auto max-w-3xl px-5 pb-20 pt-10 md:px-7">
        <h1 className="font-serif text-5xl font-medium tracking-tight">Settings</h1>

        {feeds === null || topics === null ? (
          <p className="mt-4 text-mist">The API isn&apos;t answering. Wait a moment and reload the page.</p>
        ) : (
          <div className="mt-12 space-y-16">
            <section>
              <h2 className="mb-5 font-serif text-2xl">Topics</h2>
              <AddTopicForm />
              {topics.length > 0 && (
                <ul className="mt-6 divide-y divide-ripple">
                  {topics.map((topic) => (
                    <TopicRow key={topic.id} topic={topic} />
                  ))}
                </ul>
              )}
            </section>

            <section>
              <h2 className="mb-5 font-serif text-2xl">Add a source</h2>
              {topics.length === 0 ? (
                <p className="text-mist">Create a topic first. Each source belongs to one.</p>
              ) : (
                <AddSourceForm topics={topics} />
              )}
            </section>

            <section>
              <h2 className="mb-5 font-serif text-2xl">Your sources</h2>
              {feeds.length === 0 ? (
                <p className="text-mist">You don&apos;t follow any source yet.</p>
              ) : (
                <ul className="-mt-2 divide-y divide-ripple">
                  {feeds.map((feed) => (
                    <SourceRow
                      key={feed.id}
                      feed={feed}
                      topics={topics}
                      checked={feed.lastCheckedAt ? `Checked ${timeAgo(feed.lastCheckedAt).toLowerCase()}` : "Not checked yet"}
                    />
                  ))}
                </ul>
              )}
            </section>

            <section>
              <h2 className="mb-5 font-serif text-2xl">Updates</h2>
              <p className="mb-5 text-mist">New articles come in by themselves every hour.</p>
              <CheckNowButton />
            </section>
          </div>
        )}
      </main>
    </>
  );
}
