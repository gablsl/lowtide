import { ArrowLeft, CircleUser, Rss, Tag } from "lucide-react";
import Link from "next/link";
import { SiteHeader } from "./site-header";

const SECTIONS = [
  { name: "Sources", href: "/settings/sources", Icon: Rss },
  { name: "Topics", href: "/settings/topics", Icon: Tag },
  { name: "Account", href: "/settings/account", Icon: CircleUser },
] as const;

type Props = { current: (typeof SECTIONS)[number]["name"]; children: React.ReactNode };

export function SettingsShell({ current, children }: Props) {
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

      <div className="mx-auto max-w-6xl px-5 pb-20 pt-2 md:grid md:grid-cols-[12rem_minmax(0,1fr)] md:gap-12 md:px-8 md:pt-10">
        <nav aria-label="Settings">
          <ul className="-mx-3 flex flex-wrap gap-1 md:mx-0 md:-ml-3 md:flex-col">
            {SECTIONS.map(({ name, href, Icon }) => (
              <li key={href}>
                <Link
                  href={href}
                  aria-current={name === current ? "page" : undefined}
                  className="flex items-center gap-2 rounded-lg px-3 py-2 font-medium text-mist transition-colors hover:text-foam aria-[current=page]:bg-shallow aria-[current=page]:text-sand"
                >
                  <Icon aria-hidden className="size-4 shrink-0" />
                  {name}
                </Link>
              </li>
            ))}
          </ul>
        </nav>

        <main className="mt-10 max-w-3xl md:mt-0">
          <h1 className="mb-10 font-serif text-5xl font-medium tracking-tight">{current}</h1>
          {children}
        </main>
      </div>
    </>
  );
}
