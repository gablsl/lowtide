import { GenericCover } from "@/components/generic-cover";
import { SITE_NAME } from "@/lib/site";
import { AddSourceForm } from "./add-source-form";

/** The home page while there are no sources. It goes away when the first one is added. */
export function Welcome() {
  return (
    <div className="animate-surface grid items-center gap-10 pb-20 lg:grid-cols-2 lg:gap-16 lg:pt-10">
      <div className="relative aspect-video overflow-hidden rounded-2xl lg:order-last">
        <GenericCover />
      </div>
      <div>
        <h1 className="font-serif text-4xl font-medium tracking-tight text-balance md:text-5xl">
          Welcome to {SITE_NAME}
        </h1>
        <p className="mt-4 mb-8 text-lg leading-relaxed text-mist">
          Only the sites you choose appear here. Add the first one to start, and the others later in Settings.
        </p>
        <AddSourceForm topics={[]} />
      </div>
    </div>
  );
}
