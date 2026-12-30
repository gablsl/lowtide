import { redirect } from "next/navigation";
import { requireLogin } from "@/lib/require-login";

export const dynamic = "force-dynamic";

export default async function SettingsPage() {
  await requireLogin();
  redirect("/settings/sources");
}
