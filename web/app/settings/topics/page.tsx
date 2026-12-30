import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { ApiDown } from "@/components/api-down";
import { SettingsShell } from "@/components/settings-shell";
import { getFeeds } from "@/features/sources/api";
import { AddTopicForm } from "@/features/topics/add-topic-form";
import { getTopics } from "@/features/topics/api";
import { TopicRow } from "@/features/topics/topic-row";
import { requireLogin } from "@/lib/require-login";

export const metadata: Metadata = { title: "Topics" };
export const dynamic = "force-dynamic";

export default async function TopicSettingsPage() {
  await requireLogin();
  const loaded = await Promise.all([getFeeds(), getTopics()]).catch((error) => {
    console.error("Could not load the topics", error);
    return null;
  });

  if (loaded === null) return <ApiDown title="Your topics can't load" />;

  const [feeds, topics] = loaded;
  if (feeds.length === 0) redirect("/");

  return (
    <SettingsShell current="Topics">
      <AddTopicForm />
      <ul className="mt-6 divide-y divide-ripple">
        {topics.map((topic) => (
          <TopicRow key={topic.id} topic={topic} />
        ))}
      </ul>
    </SettingsShell>
  );
}
