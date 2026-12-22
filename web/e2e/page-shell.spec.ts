import { expect, test } from "@playwright/test";

// The page shell rules from AGENTS.md, checked at every screen size.

// ===== Home page =====

test("the home page has the site's default title", async ({ page }) => {
  await page.goto("/");
  await expect(page).toHaveTitle(
    "AbodeBase: your home base for tech education",
  );
});

test("the home page has one h1 and one main landmark", async ({ page }) => {
  await page.goto("/");
  await expect(page.locator("h1")).toHaveCount(1);
  await expect(page.locator("main")).toHaveCount(1);
});

test("the skip link comes first and moves focus to the content", async ({
  page,
}) => {
  await page.goto("/");

  await page.keyboard.press("Tab");
  const skip = page.getByRole("link", { name: "Skip to content" });
  await expect(skip).toBeFocused();
  await expect(skip).toBeVisible();

  await page.keyboard.press("Enter");
  await expect(page.locator("#main")).toBeFocused();
});

test("the home page never scrolls sideways", async ({ page }) => {
  await page.goto("/");
  const fits = await page.evaluate(
    () =>
      document.documentElement.scrollWidth <=
      document.documentElement.clientWidth,
  );
  expect(fits).toBe(true);
});

// ===== Not found =====

test("an unknown address shows the not-found page with a 404", async ({
  page,
}) => {
  const response = await page.goto("/nope");
  expect(response?.status()).toBe(404);
  await expect(page).toHaveTitle("Page not found – AbodeBase");
});
