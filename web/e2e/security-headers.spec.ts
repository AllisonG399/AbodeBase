import { expect, test } from "@playwright/test";

// The website's security headers (ADR-0013). They change nothing you can see,
// so without this test a deleted line would go unnoticed.

// One public page and one admin page: every path gets the same headers.
const pages = ["/", "/admin/login"];

for (const path of pages) {
  test(`${path} sends the security headers`, async ({ page }) => {
    const response = await page.goto(path);
    const headers = response!.headers();

    const csp = headers["content-security-policy"];
    expect(csp).toContain("default-src 'self'");
    expect(csp).toContain("object-src 'none'");
    expect(csp).toContain("frame-ancestors 'none'");

    expect(headers["strict-transport-security"]).toContain("max-age=");
    expect(headers["x-content-type-options"]).toBe("nosniff");
    expect(headers["x-frame-options"]).toBe("DENY");
    expect(headers["referrer-policy"]).toBe("strict-origin-when-cross-origin");
    expect(headers["permissions-policy"]).toContain("camera=()");

    // The framework is not announced.
    expect(headers["x-powered-by"]).toBeUndefined();
  });

  test(`${path} runs without the policy blocking anything`, async ({
    page,
  }) => {
    const blocked: string[] = [];
    page.on("console", (message) => {
      if (message.text().includes("Content Security Policy")) {
        blocked.push(message.text());
      }
    });

    await page.goto(path);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();

    expect(blocked).toEqual([]);
  });
}
