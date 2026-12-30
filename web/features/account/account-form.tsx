"use client";

import { useActionState } from "react";
import { MAIN_BUTTON } from "@/lib/button";
import { FIELD } from "@/lib/field";
import { logIn, signUp } from "./actions";
import { PasswordField } from "./password-field";

type Props = { mode: "log in" | "sign up"; needsSetupCode: boolean };

export function AccountForm({ mode, needsSetupCode }: Props) {
  const isNew = mode === "sign up";
  const [result, action, pending] = useActionState(isNew ? signUp : logIn, null);

  return (
    <form action={action} className="space-y-5">
      <label className="block font-medium">
        Email
        <input
          name="email"
          type="email"
          defaultValue={result?.email}
          required
          maxLength={254}
          autoComplete="username"
          className={`mt-2 ${FIELD}`}
        />
      </label>
      <PasswordField isNew={isNew} />
      {isNew && needsSetupCode && (
        <label className="block font-medium">
          Setup code
          <input name="setupCode" required autoComplete="off" aria-describedby="code-help" className={`mt-2 ${FIELD}`} />
          <span id="code-help" className="mt-2 block text-sm font-normal text-mist">
            It is SETUP_CODE, in the .env file of the server.
          </span>
        </label>
      )}
      {result && (
        <p role="alert" className="text-coral">
          {result.message}
        </p>
      )}
      <button disabled={pending} className={`w-full ${MAIN_BUTTON}`}>
        {isNew ? "Create account" : "Log in"}
      </button>
    </form>
  );
}
