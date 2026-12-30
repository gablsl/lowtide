import type { Metadata } from "next";
import { redirect } from "next/navigation";
import { ApiDown } from "@/components/api-down";
import { SeaScene } from "@/components/sea-scene";
import { AccountForm } from "@/features/account/account-form";
import { getAccountStatus } from "@/features/account/api";
import { isLoggedIn } from "@/lib/require-login";
import { SITE_NAME } from "@/lib/site";

export const metadata: Metadata = { title: "Log in" };
export const dynamic = "force-dynamic";

/** The only page for someone without a login. While there is no account it is "Sign up", and after that "Log in". */
export default async function LoginPage() {
  const loaded = await Promise.all([getAccountStatus(), isLoggedIn()]).catch((error) => {
    console.error("Could not load the login page", error);
    return null;
  });
  if (loaded === null) return <ApiDown title="The login can't load" isPrivate={false} />;

  const [account, loggedIn] = loaded;
  if (loggedIn) redirect("/");

  return (
    <div className="flex min-h-dvh flex-col lg:grid lg:grid-cols-2">
      <main className="mx-auto flex w-full max-w-md flex-col justify-center px-5 py-10 md:py-14">
        <p className="mb-10 font-serif text-3xl font-semibold leading-none tracking-tight lg:mb-14">{SITE_NAME}</p>
        <h1 className="font-serif text-5xl font-medium leading-[1.05] tracking-tight text-balance">
          {account.exists ? "Welcome back" : "Create your account"}
        </h1>
        <p className="mt-4 mb-8 text-lg leading-relaxed text-mist">
          {account.exists
            ? "Log in to read today's articles."
            : `This ${SITE_NAME} will be only yours. After this, nobody else can sign up.`}
        </p>
        <AccountForm mode={account.exists ? "log in" : "sign up"} needsSetupCode={account.needsSetupCode} />
      </main>

      {/* Below the form on a phone, and beside it on a bigger screen. */}
      <div className="relative mt-auto overflow-hidden lg:m-4 lg:rounded-3xl lg:bg-shallow">
        <div className="lg:absolute lg:inset-x-0 lg:bottom-0">
          <SeaScene scene="adrift" />
        </div>
      </div>
    </div>
  );
}
