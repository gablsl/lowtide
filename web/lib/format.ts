const TIME_ZONE = "America/Sao_Paulo";

export function timeAgo(date: string): string {
  const hours = Math.floor((Date.now() - new Date(date).getTime()) / 3_600_000);
  if (hours < 1) return "Just now";
  if (hours < 24) return `${hours}h ago`;
  const days = Math.floor(hours / 24);
  if (days === 1) return "Yesterday";
  if (days < 30) return `${days} days ago`;
  return new Intl.DateTimeFormat("en", {
    month: "short",
    day: "numeric",
    year: "numeric",
    timeZone: TIME_ZONE,
  }).format(new Date(date));
}

export function fullDate(date: string): string {
  return new Intl.DateTimeFormat("en", { dateStyle: "long", timeZone: TIME_ZONE }).format(new Date(date));
}
