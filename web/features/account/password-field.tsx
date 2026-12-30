"use client";

import { Eye, EyeOff } from "lucide-react";
import { useState } from "react";
import { FIELD } from "@/lib/field";

/** Has a button to show the password, which avoids mistakes better than typing it twice. */
export function PasswordField({ isNew }: { isNew: boolean }) {
  const [visible, setVisible] = useState(false);
  const Icon = visible ? EyeOff : Eye;

  return (
    <div>
      <label htmlFor="password" className="font-medium">
        Password
      </label>
      <div className="relative mt-2">
        <input
          id="password"
          name="password"
          type={visible ? "text" : "password"}
          required
          minLength={isNew ? 15 : undefined}
          maxLength={128}
          // Tells the password manager if it should create a password or fill the saved one.
          autoComplete={isNew ? "new-password" : "current-password"}
          aria-describedby={isNew ? "password-help" : undefined}
          className={`pr-13 ${FIELD}`}
        />
        <button
          type="button"
          onClick={() => setVisible(!visible)}
          aria-label="Show password"
          aria-pressed={visible}
          className="absolute inset-y-0 right-0 grid w-12 place-items-center rounded-lg text-mist transition-colors hover:text-foam"
        >
          <Icon aria-hidden className="size-5" />
        </button>
      </div>
      {isNew && (
        <p id="password-help" className="mt-2 text-sm text-mist">
          At least 15 characters. A few random words are strong and easy to remember.
        </p>
      )}
    </div>
  );
}
