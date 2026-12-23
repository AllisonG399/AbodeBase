import AxeBuilder from "@axe-core/playwright";
import { expect, test, type APIRequestContext } from "@playwright/test";

// Signs in as the admin through the real API, so the API must be running:
// locally with `.\mvnw.cmd spring-boot:run`, in CI started by the workflow.
// The details come from the same variables the API creates the admin from,
// never from this file.

const apiUrl = process.env.API_URL ?? "http://localhost:8080";
const username = process.env.ABODEBASE_ADMIN_USERNAME;
const password = process.env.ABODEBASE_ADMIN_PASSWORD;

// The same WCAG levels as accessibility.spec.ts.
const wcagTags = ["wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa"];

async function apiIsRunning(request: APIRequestContext): Promise<boolean> {
  try {
    const response = await request.get(`${apiUrl}/actuator/health`);
    return response.ok();
  } catch {
    return false;
  }
}

test("the admin can sign in, see the admin page and sign out", async ({
  page,
  request,
}) => {
  // Locally the API may be off; in CI it must be running, so never skip there.
  test.skip(
    !process.env.CI && !(await apiIsRunning(request)),
    "The API is not running on this machine.",
  );
  expect(username, "ABODEBASE_ADMIN_USERNAME is not set").toBeTruthy();
  expect(password, "ABODEBASE_ADMIN_PASSWORD is not set").toBeTruthy();

  // ===== Signed out: /admin sends you to log in =====

  await page.goto("/admin");
  await expect(page).toHaveURL("/admin/login");

  // ===== Sign in =====

  await page
    .getByRole("textbox", { name: "Username or email" })
    .fill(username!);
  await page.getByLabel("Password", { exact: true }).fill(password!);
  await page.getByRole("button", { name: "Log in" }).click();

  await expect(page).toHaveURL("/admin");
  await expect(
    page.getByRole("heading", { level: 1, name: "Admin" }),
  ).toBeVisible();
  await expect(page.getByText("Signed in as")).toBeVisible();

  const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
  expect(results.violations).toEqual([]);

  // ===== Sign out =====

  await page.getByRole("button", { name: "Log out" }).click();
  await expect(page).toHaveURL("/admin/login");

  // The session really ended: /admin is closed again.
  await page.goto("/admin");
  await expect(page).toHaveURL("/admin/login");
});
