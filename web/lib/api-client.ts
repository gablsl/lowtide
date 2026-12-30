import "server-only";
import { cookies } from "next/headers";
import { LOGIN_COOKIE } from "./login-cookie";

/** An error that the API explained. Its message can be shown on the page. */
export class ApiError extends Error {
  constructor(
    message: string,
    readonly status: number,
  ) {
    super(message);
  }
}

// Only the Next.js server talks to the API, so the browser never needs this address.
const API_URL = process.env.API_URL ?? "http://localhost:8080";
const TIMEOUT = 60_000; // adding or checking sources waits for other sites

type Options = { method?: "GET" | "POST" | "PATCH" | "DELETE"; body?: object };

export async function api<T>(path: string, { method = "GET", body }: Options = {}): Promise<T> {
  // The API never sees the browser, so the login goes from the cookie to this header.
  const token = (await cookies()).get(LOGIN_COOKIE)?.value;
  const response = await fetch(`${API_URL}/api/v1${path}`, {
    method,
    cache: "no-store",
    signal: AbortSignal.timeout(TIMEOUT),
    headers: { ...(token && { "X-Auth-Token": token }), ...(body && { "Content-Type": "application/json" }) },
    body: body && JSON.stringify(body),
  });
  if (!response.ok) throw await toError(response);
  return response.status === 204 ? (undefined as T) : response.json();
}

/** The API explains its errors (4xx) in the "detail" field of the standard problem format. */
async function toError(response: Response): Promise<Error> {
  if (response.status < 500) {
    const problem = await response.json().catch(() => null);
    if (problem?.detail) return new ApiError(problem.detail, response.status);
  }
  return new Error(`The API answered with status ${response.status}`);
}
