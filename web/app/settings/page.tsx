import { ArrowLeft } from "lucide-react";
import type { Metadata } from "next";
import Link from "next/link";
import { AddSourceForm } from "@/features/sources/add-source-form";
import { CheckNowButton } from "@/features/sources/check-now-button";
import { SiteHeader } from "@/components/site-header";
import { SourceRow } from "@/features/sources/source-row";
import { getFeeds } from "@/features/sources/api";
import { timeAgo } from "@/lib/format";

export const metadata: Metadata = { title: "Settings" };
export const dynamic = "force-dynamic";

export default async function SettingsPage() {
  const feeds = await getFeeds().catch((error) => {
    console.error("Could not load the sources", error);
    return null;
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

        {feeds === null ? (
          <p className="mt-4 text-mist">The API isn&apos;t answering. Wait a moment and reload the page.</p>
        ) : (
          <div className="mt-12 space-y-16">
            <section>
              <h2 className="mb-5 font-serif text-2xl">Add a source</h2>
              <AddSourceForm topics={[...new Set(feeds.map((feed) => feed.topic))]} />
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
