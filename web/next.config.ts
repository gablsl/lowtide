import type { NextConfig } from "next";

const config: NextConfig = {
  output: "standalone", // a small build for the Docker image
  poweredByHeader: false,
  headers: async () => [
    {
      source: "/:path*",
      headers: [
        { key: "X-Content-Type-Options", value: "nosniff" },
        { key: "X-Frame-Options", value: "DENY" }, // other sites can't show this page inside theirs
        { key: "Referrer-Policy", value: "strict-origin-when-cross-origin" },
        // The site is private, so search engines shouldn't list it. Don't block them in a robots.txt too:
        // then they could never read this. It is only a request, and the login is what protects the page.
        { key: "X-Robots-Tag", value: "noindex, nofollow" },
      ],
    },
  ],
};

export default config;
