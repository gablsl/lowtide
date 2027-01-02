import { FavoritesLink } from "./favorites-link";
import { SettingsLink } from "./settings-link";

export function HeaderLinks({ isFavorites }: { isFavorites?: boolean }) {
  return (
    <div className="flex items-center gap-1">
      <FavoritesLink isCurrent={isFavorites} />
      <SettingsLink />
    </div>
  );
}
