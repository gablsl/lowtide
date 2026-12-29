const QUOTES = [
  "One focused hour today is worth more than a perfect plan for tomorrow.",
  "Small steps count, as long as you keep taking them.",
  "You don't have to know everything that happens in the world today.",
  "What you repeat every day is what you become good at.",
  "Slow progress is still progress.",
  "Protect your attention. It is where your life happens.",
  "Start before you feel ready.",
];

/** The same quote all day, and a different one tomorrow. */
export function quoteOfTheDay(): string {
  const day = new Date().toLocaleDateString("en-CA", { timeZone: "America/Sao_Paulo" });
  return QUOTES[Math.floor(Date.parse(day) / 86_400_000) % QUOTES.length];
}
