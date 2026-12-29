/** The end of the page: the last waves reach the sand, and there is nothing more to read. */
export function Shore() {
  return (
    <footer className="mt-24 overflow-x-clip">
      {/* The waves are drawn lower than the picture (to 240), so no gap appears when they move up. */}
      <svg
        aria-hidden
        viewBox="0 0 1440 170"
        preserveAspectRatio="none"
        className="block h-28 w-full overflow-visible md:h-40"
      >
        <path className="animate-drift fill-[#17323d] [animation-duration:19s]" d="M0 42C210 4 390 10 640 44S1130 88 1440 30V240H0Z" />
        <path className="animate-drift fill-[#21444f] [animation-delay:-6s] [animation-duration:15s]" d="M0 84C260 112 430 44 720 66S1190 126 1440 72V240H0Z" />
        <path className="animate-drift fill-[#3a626b] [animation-delay:-3s] [animation-duration:12s]" d="M0 112C180 88 420 122 690 112S1220 84 1440 118V240H0Z" />
        <path className="animate-wash fill-[#cfd9d4]" d="M0 136C240 108 470 152 760 134S1230 116 1440 142V240H0Z" />
        <path className="fill-shore" d="M0 143C240 116 470 159 760 141S1230 124 1440 149V240H0Z" />
      </svg>
      <div className="relative -mt-px bg-shore px-5 pb-16 pt-6 text-center text-sea">
        <p className="font-serif text-3xl font-medium md:text-4xl">You&apos;re all caught up</p>
        <p className="mt-2">That&apos;s everything for today. Go enjoy your day.</p>
      </div>
    </footer>
  );
}
