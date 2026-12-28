import react from "@vitejs/plugin-react";
import { fileURLToPath } from "node:url";
import { defineConfig } from "vitest/config";

export default defineConfig({
  plugins: [react()],
  resolve: { alias: { "@": fileURLToPath(new URL("./src", import.meta.url)) } },
  test: {
    environment: "jsdom",
    include: ["test/**/*.test.{ts,tsx}"],
    setupFiles: ["test/setup.ts"],
    coverage: {
      provider: "v8",
      // Mantık taşıyan kod. Durağan içerik sayfaları Selenium E2E testleriyle sınanır.
      include: ["src/lib/**", "src/components/**", "src/app/analiz/page.tsx", "src/app/gecmis/page.tsx", "src/app/istatistik/page.tsx"],
      reporter: ["text", "html"],
      thresholds: { lines: 80, branches: 70, functions: 80, statements: 80 },
    },
  },
});
