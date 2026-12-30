import { type Scene, SeaScene } from "./sea-scene";
import { SettingsLink } from "./settings-link";
import { SiteHeader } from "./site-header";

type Props = {
  title: string;
  scene: Scene;
  nav?: React.ReactNode;
  action: React.ReactNode;
  children: React.ReactNode;
  isPrivate?: boolean;
};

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
