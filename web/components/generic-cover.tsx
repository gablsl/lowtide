/** The sea at dusk. Used for articles without an image, and on the welcome screen. */
export function GenericCover() {
  return (
    <svg aria-hidden viewBox="0 0 160 90" preserveAspectRatio="xMidYMid slice" className="absolute inset-0 size-full">
      <rect width="160" height="90" className="fill-shallow" />
      <circle cx="112" cy="40" r="13" className="fill-sand" />
      <path className="fill-[#21444f]" d="M0 46C24 40 48 40 74 46S130 53 160 45V90H0Z" />
      <path className="fill-[#3a626b]" d="M0 60C30 65 52 54 84 58S136 67 160 60V90H0Z" />
      <path className="fill-[#1b3a45]" d="M0 74C22 69 56 77 88 73S138 70 160 75V90H0Z" />
    </svg>
  );
}
