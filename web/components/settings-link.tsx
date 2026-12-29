import { Settings } from "lucide-react";
import Link from "next/link";

export function SettingsLink() {
  return (
    <Link
      href="/settings"
      aria-label="Settings"
      title="Settings"
      className="group rounded-lg p-2.5 text-mist transition-colors hover:bg-shallow hover:text-foam"
    >
      <Settings aria-hidden className="size-6 transition-transform duration-500 ease-out group-hover:rotate-60" />
    </Link>
  );
}
