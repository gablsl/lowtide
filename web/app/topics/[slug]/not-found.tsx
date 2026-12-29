import Link from "next/link";
import { Message } from "@/components/message";
import { SettingsLink } from "@/components/settings-link";
import { SiteHeader } from "@/components/site-header";

/** Renaming a topic changes its address, so an old bookmark can end here. */
export default function TopicNotFound() {
  return (
    <>
      <SiteHeader>
        <SettingsLink />
      </SiteHeader>
      <main className="mx-auto max-w-6xl px-5 md:px-8">
        <Message title="This topic doesn't exist">
          It may have a new name. Go to{" "}
          <Link href="/" className="text-sand underline underline-offset-4">
            today&apos;s articles
          </Link>{" "}
          to see your topics.
        </Message>
      </main>
    </>
  );
}
