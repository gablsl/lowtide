export const LOGIN_COOKIE = "__Host-lowtide-login";

export const LOGIN_COOKIE_OPTIONS = {
  httpOnly: true,
  secure: true,
  sameSite: "lax",
  path: "/",
  maxAge: 60 * 60 * 24 * 30,
} as const;
