import Link from "next/link";
import { type Topic, topicPath } from "@/lib/topic";

/** Goes between today's edition and the page of each topic. `current` is a slug, null on the home page, or missing on a page that isn't in the menu. */
export function TopicNav({ topics, current }: { topics: Topic[]; current?: string | null }) {
  const links = [
    { slug: null, name: "Today", href: "/" },
    ...topics.map(({ slug, name }) => ({ slug, name, href: topicPath(slug) })),
  ];

  return (
    <nav aria-label="Topics" className="mx-auto max-w-6xl px-5 pb-6 md:px-8">
      <ul className="-mx-3 flex flex-wrap gap-1">
        {links.map(({ slug, name, href }) => (
          <li key={href}>
            <Link
              href={href}
              aria-current={slug === current ? "page" : undefined}
              className="block rounded-lg px-3 py-2 font-medium text-mist transition-colors hover:text-foam aria-[current=page]:bg-shallow aria-[current=page]:text-sand"
            >
              {name}
            </Link>
          </li>
        ))}
      </ul>
    </nav>
  );
}
