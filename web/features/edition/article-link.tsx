/** Opens the article on the original site. It is a "group", so the parts inside react when you point at it. */
export function ArticleLink({ href, className, children }: { href: string; className: string; children: React.ReactNode }) {
  return (
    <a href={href} target="_blank" rel="noreferrer" className={`group ${className}`}>
      {children}
    </a>
  );
}
