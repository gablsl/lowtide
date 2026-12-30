import { LogOut } from "lucide-react";
import { logOut } from "./actions";

export function LogOutButton() {
  return (
    <form action={logOut}>
      <button className="flex items-center gap-2 rounded-lg px-4 py-2.5 font-medium text-mist transition-colors hover:bg-shallow hover:text-foam">
        <LogOut aria-hidden className="size-4" />
        Log out
      </button>
    </form>
  );
}
