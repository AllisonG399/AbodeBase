import { defineConfig, devices } from "@playwright/test";

const ci = !!process.env.CI;

// Browser tests. Every test runs once for each project below, so one test
// checks all four mockup sizes.
export default defineConfig({
  testDir: "./e2e",
  // A stray test.only must not quietly skip the rest in CI.
  forbidOnly: ci,
  retries: ci ? 1 : 0,
  // "github" shows failures next to the code in the pull request.
  reporter: ci ? "github" : "list",
  use: {
    baseURL: "http://localhost:3000",
    // A step-by-step recording to open when a retried test failed.
    trace: "on-first-retry",
  },

  // ===== Screen sizes (the mockup sizes in AGENTS.md) =====

  projects: [
    {
      name: "phone",
      use: {
        ...devices["Desktop Chrome"],
        viewport: { width: 320, height: 568 },
        isMobile: true,
        hasTouch: true,
      },
    },
    {
      name: "tablet",
      use: {
        ...devices["Desktop Chrome"],
        viewport: { width: 768, height: 1024 },
        hasTouch: true,
      },
    },
    {
      name: "laptop",
      use: {
        ...devices["Desktop Chrome"],
        viewport: { width: 1280, height: 720 },
      },
    },
    {
      name: "desktop",
      use: {
        ...devices["Desktop Chrome"],
        viewport: { width: 1440, height: 900 },
      },
    },
  ],

  // ===== The site under test =====

  // CI tests the production build, as Vercel serves it. Locally a running
  // dev server is reused, or one is started.
  webServer: {
    command: ci ? "npm run start" : "npm run dev",
    url: "http://localhost:3000",
    reuseExistingServer: !ci,
  },
});
