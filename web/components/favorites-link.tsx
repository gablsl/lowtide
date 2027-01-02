import { Bookmark } from "lucide-react";
import Link from "next/link";

export function FavoritesLink({ isCurrent = false }: { isCurrent?: boolean }) {
  return (
    <Link
      href="/favorites"
      aria-label="Favorites"
      title="Favorites"
      aria-current={isCurrent ? "page" : undefined}
      className="rounded-lg p-2.5 text-mist transition-colors hover:bg-shallow hover:text-foam aria-[current=page]:bg-shallow aria-[current=page]:text-sand"
    >
      <Bookmark aria-hidden className="size-6" />
    </Link>
  );
}
