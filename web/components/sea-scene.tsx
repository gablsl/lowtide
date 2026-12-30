/**
 * "ashore": the tide went out and left the boat on the sand. For a page that isn't there.
 * "adrift": the boat waits on the water. For something that failed.
 * "calm": only the sea. For when there is nothing to read.
 */
export type Scene = "ashore" | "adrift" | "calm";

/** The picture at the bottom of a page that has nothing to show. */
export function SeaScene({ scene }: { scene: Scene }) {
  return (
    <div aria-hidden className="relative h-[44dvh] max-h-[30rem] min-h-72 overflow-hidden">
      <div
        className={`absolute right-[16%] size-24 rounded-full bg-sand md:right-[22%] md:size-32 ${
          scene === "calm" ? "top-[8%]" : "top-[20%]"
        }`}
      />
      {scene === "ashore" ? <Beach /> : <OpenSea withBoat={scene === "adrift"} />}
    </div>
  );
}

// The water is stretched to any width. The boat is a separate picture, so it always keeps its shape.
// The waves start and end outside the picture, to hide their ends when they move.
const WATER = "absolute inset-0 size-full overflow-visible";

function Beach() {
  return (
    <>
      <svg viewBox="0 0 1440 400" preserveAspectRatio="none" className={WATER}>
        <path className="fill-[#21444f]" d="M0 128C260 122 520 134 760 128S1230 122 1440 129V400H0Z" />
        <path className="animate-drift fill-[#3a626b]" d="M0 158C230 146 470 168 740 156S1210 148 1440 160V400H0Z" />
        <path className="animate-wash fill-[#cfd9d4]" d="M0 190C240 176 480 204 760 188S1220 178 1440 194V420H0Z" />
        <path className="fill-shore" d="M0 200C240 186 480 212 760 197S1220 188 1440 203V400H0Z" />
        {/* Water that stayed behind, and the marks of the waves in the sand. */}
        <path className="fill-[#3a626b]" d="M170 306C230 290 372 292 418 306S352 326 282 325S120 320 170 306Z" />
        <path className="fill-[#3a626b]" d="M1130 268C1170 258 1262 260 1290 269S1240 282 1200 281S1100 277 1130 268Z" />
        <g className="fill-none stroke-[#8f7650]" strokeWidth="2">
          <path d="M520 262C580 254 640 270 700 262" />
          <path d="M90 250C150 242 220 258 290 249" />
          <path d="M1010 340C1090 330 1170 350 1260 339" />
          <path d="M480 366C560 356 640 376 730 365" />
        </g>
      </svg>
      <div className="absolute bottom-[14%] left-[42%] w-40 md:left-[52%] md:w-56">
        <div className="absolute inset-x-[4%] bottom-[2%] h-3 rounded-[50%] bg-[#7d6644]" />
        <Boat className="relative origin-bottom -rotate-12" />
      </div>
    </>
  );
}

function OpenSea({ withBoat }: { withBoat: boolean }) {
  return (
    <>
      <svg viewBox="0 0 1440 400" preserveAspectRatio="none" className={WATER}>
        <path className="fill-[#17323d]" d="M0 132C260 124 520 142 760 133S1230 124 1440 135V400H0Z" />
        <path className="animate-drift fill-[#21444f] [animation-duration:19s]" d="M0 176C230 156 470 196 740 176S1210 158 1440 180V420H0Z" />
      </svg>
      {withBoat && (
        <div className="absolute bottom-[31%] left-[36%] w-36 md:left-[50%] md:w-48">
          <Boat sails className="origin-bottom animate-bob" />
        </div>
      )}
      <svg viewBox="0 0 1440 400" preserveAspectRatio="none" className={WATER}>
        <path className="animate-drift fill-[#3a626b] [animation-delay:-5s]" d="M0 254C240 232 480 278 760 252S1220 234 1440 260V420H0Z" />
        <path className="animate-drift fill-[#1b3a45] [animation-delay:-9s] [animation-duration:12s]" d="M0 324C250 304 500 346 770 322S1230 306 1440 330V420H0Z" />
      </svg>
    </>
  );
}

/** Without wind or water, the sails are down. */
function Boat({ sails = false, className }: { sails?: boolean; className: string }) {
  return (
    <svg viewBox="0 0 120 100" className={`block w-full overflow-visible ${className}`}>
      <path className="stroke-mist" strokeWidth="2.5" strokeLinecap="round" d="M58 66V6" />
      {sails ? (
        <>
          <path className="fill-foam" d="M62 10C82 24 92 42 93 58H62Z" />
          <path className="fill-[#cfd9d4]" d="M54 18C46 34 36 48 26 58H54Z" />
        </>
      ) : (
        <path className="stroke-foam" strokeWidth="6" strokeLinecap="round" d="M62 57H92" />
      )}
      <path className="fill-foam" d="M8 66H112C107 84 96 94 82 94H38C22 94 12 84 8 66Z" />
      <path className="fill-[#3a626b]" d="M10 72H110L108 78H12Z" />
    </svg>
  );
}
