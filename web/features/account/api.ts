import "server-only";
import { api } from "@/lib/api-client";

type Login = { token: string };

export const getAccountStatus = () => api<{ exists: boolean; needsSetupCode: boolean }>("/account");

export const createAccount = (email: string, password: string, setupCode: string | null) =>
  api<Login>("/account", { method: "POST", body: { email, password, setupCode } });

export const createLogin = (email: string, password: string) =>
  api<Login>("/session", { method: "POST", body: { email, password } });

export const endLogin = () => api<void>("/session", { method: "DELETE" });
