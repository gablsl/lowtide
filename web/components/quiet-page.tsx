import { type Scene, SeaScene } from "./sea-scene";
import { SettingsLink } from "./settings-link";
import { SiteHeader } from "./site-header";

type Props = {
  title: string;
  scene: Scene;
  /** The menu of topics, when there is one. */
  nav?: React.ReactNode;
  /** What to do next: one link or button. */
  action: React.ReactNode;
  children: React.ReactNode;
  /** False for someone who didn't log in, so the page has no link to Settings. */
  isPrivate?: boolean;
};

/** A whole page for when there is nothing to show: it says what happened and what to do. */
export function QuietPage({ title, scene, nav, action, children, isPrivate = true }: Props) {
  return (
    <div className="flex min-h-dvh flex-col">
      <div>
        <SiteHeader>
          {isPrivate && <SettingsLink />}
        </SiteHeader>
        {nav}
        <main className="mx-auto max-w-6xl px-5 pt-8 pb-12 md:px-8 md:pt-12">
          <h1 className="max-w-3xl font-serif text-5xl font-medium leading-[1.05] tracking-tight text-balance break-words md:text-6xl">
            {title}
          </h1>
          <p className="mt-5 mb-8 max-w-xl text-lg leading-relaxed text-mist">{children}</p>
          {action}
        </main>
      </div>
      <div className="mt-auto">
        <SeaScene scene={scene} />
      </div>
    </div>
  );
}
