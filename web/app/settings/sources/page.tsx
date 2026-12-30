import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { ApiDown } from "@/components/api-down";
import { SettingsShell } from "@/components/settings-shell";
import { AddSourceForm } from "@/features/sources/add-source-form";
import { getFeeds } from "@/features/sources/api";
import { CheckNowButton } from "@/features/sources/check-now-button";
import { SourceRow } from "@/features/sources/source-row";
import { getTopics } from "@/features/topics/api";
import { timeAgo } from "@/lib/format";
import { requireLogin } from "@/lib/require-login";

export const metadata: Metadata = { title: "Sources" };
export const dynamic = "force-dynamic";

export default async function SourceSettingsPage() {
  await requireLogin();
  const loaded = await Promise.all([getFeeds(), getTopics()]).catch((error) => {
    console.error("Could not load the sources", error);
    return null;
  });

  if (loaded === null) return <ApiDown title="Your sources can't load" />;

  const [feeds, topics] = loaded;
  if (feeds.length === 0) redirect("/");

  return (
    <SettingsShell current="Sources">
      <div className="space-y-16">
        <section>
          <h2 className="mb-5 font-serif text-2xl">Add a source</h2>
          <AddSourceForm topics={topics} />
        </section>

        <section>
          <h2 className="mb-5 font-serif text-2xl">Your sources</h2>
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
        </section>

        <section>
          <h2 className="mb-5 font-serif text-2xl">Updates</h2>
          <p className="mb-5 text-mist">New articles come in by themselves every hour.</p>
          <CheckNowButton />
        </section>
      </div>
    </SettingsShell>
  );
}
