import Link from "next/link";
import { QuietPage } from "@/components/quiet-page";
import { getTopics } from "@/features/topics/api";
import { TopicNav } from "@/features/topics/topic-nav";
import { MAIN_BUTTON } from "@/lib/button";

/** Renaming a topic changes its address, so an old bookmark can end here. The menu shows the new names. */
export default async function TopicNotFound() {
  const topics = await getTopics().catch(() => []);

  return (
    <QuietPage
      title="This topic doesn't exist"
      scene="ashore"
      nav={topics.length > 0 && <TopicNav topics={topics} />}
      action={
        <Link href="/" className={MAIN_BUTTON}>
          Go to today&apos;s articles
        </Link>
      }
    >
      It was deleted, or it has a new name.
      {topics.length > 0 && " All your topics are in the menu above."}
    </QuietPage>
  );
}
