import react from "@vitejs/plugin-react";
import { fileURLToPath } from "node:url";
import { defineConfig } from "vitest/config";

const path = (file: string) => fileURLToPath(new URL(file, import.meta.url));

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: [
      { find: /^@\//, replacement: path("./") },
      // "server-only" stops the build when the browser imports server code. In tests it does nothing.
      { find: "server-only", replacement: path("./node_modules/server-only/empty.js") },
    ],
  },
  test: { environment: "jsdom", globals: true },
});
