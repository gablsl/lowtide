import Link from "next/link";

const PAGE_LINK = "rounded-lg bg-shallow px-5 py-3 font-semibold transition-colors hover:bg-ripple";

export function PageLinks({ path, page, hasOlder }: { path: string; page: number; hasOlder: boolean }) {
  if (page === 1 && !hasOlder) return null;

  return (
    <nav aria-label="Pages" className="mt-16 flex flex-wrap justify-between gap-4">
      {page > 1 && (
        <Link href={`${path}?page=${page - 1}`} className={PAGE_LINK}>
          Newer articles
        </Link>
      )}
      {hasOlder && (
        <Link href={`${path}?page=${page + 1}`} className={`ml-auto ${PAGE_LINK}`}>
          Older articles
        </Link>
      )}
    </nav>
  );
}
