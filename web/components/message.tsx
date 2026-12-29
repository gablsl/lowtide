/** A big message for when there is nothing to show. */
export function Message({ title, children }: { title: string; children: React.ReactNode }) {
  return (
    <div className="max-w-xl py-16">
      <h2 className="font-serif text-4xl font-medium">{title}</h2>
      <p className="mt-4 text-lg leading-relaxed text-mist">{children}</p>
    </div>
  );
}
