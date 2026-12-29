/** Reads the page from the address, where anyone can type anything. The limit is far beyond any real page. */
export function pageNumber(value: string | string[] | undefined): number {
  const page = Number(value);
  return Number.isInteger(page) && page >= 1 && page <= 100_000 ? page : 1;
}
