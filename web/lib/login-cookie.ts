/** "__Host-" makes the browser refuse this cookie if it is not secure, or if another site tries to set it. */
export const LOGIN_COOKIE = "__Host-lowtide-login";

export const LOGIN_COOKIE_OPTIONS = {
  httpOnly: true, // JavaScript in the page can't read it
  secure: true, // only travels over HTTPS. Browsers also accept it on localhost
  sameSite: "lax", // other sites can't send it with their forms
  path: "/",
  maxAge: 60 * 60 * 24 * 30, // 30 days. The API ends it earlier, after 14 days without use
} as const;
