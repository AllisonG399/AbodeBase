import AxeBuilder from "@axe-core/playwright";
import { expect, test } from "@playwright/test";

// WCAG A and AA, up to 2.2: the level AGENTS.md requires.
const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

// Every page, once each. Add new pages here as they are built.
const pages = ["/", "/nope", "/admin/login", "/lessons"];

for (const path of pages) {
  test(`${path} has no WCAG A or AA violations`, async ({ page }) => {
    await page.goto(path);

    const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();

    // The whole list, so a failure names each rule, element and help link.
    expect(results.violations).toEqual([]);
  });
}
