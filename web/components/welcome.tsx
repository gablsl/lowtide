import { SITE_NAME } from "@/lib/site";
import { GenericCover } from "./generic-cover";

/** The home page while there are no sources. The page puts the form of the current step in it. */
export function Welcome({ step, children }: { step: "topic" | "source"; children: React.ReactNode }) {
  return (
    <div className="animate-surface grid items-center gap-10 pb-20 lg:grid-cols-2 lg:gap-16 lg:pt-10">
      <div className="relative aspect-video overflow-hidden rounded-2xl lg:order-last">
        <GenericCover />
      </div>
      <div>
        <h1 className="font-serif text-4xl font-medium tracking-tight text-balance md:text-5xl">
          Welcome to {SITE_NAME}
        </h1>
        <p className="mt-4 text-lg leading-relaxed text-mist">
          Only the subjects and sites you choose appear here. You can change them later in Settings.
        </p>
        <h2 className="mt-10 mb-5 font-serif text-2xl">
          {step === "topic" ? "First, create a topic" : "Now, add a source to it"}
        </h2>
        {children}
      </div>
    </div>
  );
}
