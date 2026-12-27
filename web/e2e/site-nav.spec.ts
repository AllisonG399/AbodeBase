import { expect, test } from "@playwright/test";

// The site's main links (AGENTS.md, Navigation): in the header from 1280 px,
// behind a Menu button below that. Runs at every screen size.

test("the main links reach the Learn page at every size", async ({ page }) => {
  await page.goto("/");
  const menu = page.getByRole("button", { name: "Menu" });
  const wide = (page.viewportSize()?.width ?? 0) >= 1280;

  if (wide) {
    await expect(menu).toBeHidden();
  } else {
    // Closed until asked for.
    await expect(menu).toHaveAttribute("aria-expanded", "false");
    await expect(page.getByRole("link", { name: "Learn" })).toBeHidden();

    // Escape closes it and puts focus back on the button.
    await menu.click();
    await expect(menu).toHaveAttribute("aria-expanded", "true");
    await page.keyboard.press("Escape");
    await expect(menu).toHaveAttribute("aria-expanded", "false");
    await expect(menu).toBeFocused();

    // A click outside closes it.
    await menu.click();
    await page.locator("main").click({ position: { x: 5, y: 300 } });
    await expect(menu).toHaveAttribute("aria-expanded", "false");

    await menu.click();
  }

  await page.getByRole("link", { name: "Learn" }).click();
  await expect(page).toHaveURL("/lessons");

  // Choosing a link closes the menu, and Learn is marked as the current page.
  if (!wide) {
    await expect(menu).toHaveAttribute("aria-expanded", "false");
    await menu.click();
  }
  await expect(page.getByRole("link", { name: "Learn" })).toHaveAttribute(
    "aria-current",
    "page",
  );
});
