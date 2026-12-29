import { Settings } from "lucide-react";
import Link from "next/link";
import { Message } from "@/components/message";
import { SiteHeader } from "@/components/site-header";
import { getEdition } from "@/features/edition/api";
import { Edition } from "@/features/edition/edition";
import { Shore } from "@/features/edition/shore";
import { getFeeds } from "@/features/sources/api";
import { Welcome } from "@/features/sources/welcome";
import { SITE_NAME } from "@/lib/site";

export const dynamic = "force-dynamic"; // always read the newest articles

export default async function HomePage() {
  const [articles, feeds] = await Promise.all([getEdition(), getFeeds()]).catch((error) => {
    console.error("Could not load the home page", error);
    return [null, null];
  });
  const hasNoSources = feeds?.length === 0;

  return (
    <>
      <SiteHeader>
        <Link
          href="/settings"
          aria-label="Settings"
          title="Settings"
          className="group rounded-lg p-2.5 text-mist transition-colors hover:bg-shallow hover:text-foam"
        >
          <Settings aria-hidden className="size-6 transition-transform duration-500 ease-out group-hover:rotate-60" />
        </Link>
      </SiteHeader>

      <main className="mx-auto max-w-6xl px-5 pt-2 md:px-8 md:pt-6">
        {hasNoSources ? (
          <Welcome />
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
            If you just started the project, they are on the way: reload in a few seconds. If not, check your sources in{" "}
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
