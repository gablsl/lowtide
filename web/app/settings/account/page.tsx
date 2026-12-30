import type { Metadata } from "next";
import { SettingsShell } from "@/components/settings-shell";
import { LogOutButton } from "@/features/account/log-out-button";
import { requireLogin } from "@/lib/require-login";

export const metadata: Metadata = { title: "Account" };
export const dynamic = "force-dynamic";

export default async function AccountSettingsPage() {
  await requireLogin();

  return (
    <SettingsShell current="Account">
      <div className="-ml-4">
        <LogOutButton />
      </div>
    </SettingsShell>
  );
}
