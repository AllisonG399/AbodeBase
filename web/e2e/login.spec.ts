import { expect, test, type Page } from "@playwright/test";

// The API is not running in CI, so these tests answer its requests themselves
// with page.route. The form cannot tell the difference.

// Find the form's parts the way a screen reader names them.
function form(page: Page) {
  return {
    identifier: page.getByRole("textbox", { name: "Username or email" }),
    password: page.getByLabel("Password", { exact: true }),
    showPassword: page.getByRole("button", { name: "Show password" }),
    logIn: page.getByRole("button", { name: "Log in" }),
    // Next.js adds its own hidden alert to every page, so look inside the form.
    alert: page.locator("form [role=alert]"),
  };
}

test("empty fields show a message under each and focus the first", async ({
  page,
}) => {
  await page.goto("/admin/login");
  const f = form(page);

  await f.logIn.click();

  await expect(page.getByText("Enter your username or email.")).toBeVisible();
  await expect(page.getByText("Enter your password.")).toBeVisible();
  await expect(f.identifier).toBeFocused();

  // With the first field filled in, focus moves to the password instead.
  await f.identifier.fill("someone");
  await f.logIn.click();

  await expect(page.getByText("Enter your username or email.")).toHaveCount(0);
  await expect(f.password).toBeFocused();
});

test("the show password button reveals the password and says so", async ({
  page,
}) => {
  await page.goto("/admin/login");
  const f = form(page);

  await expect(f.password).toHaveAttribute("type", "password");
  await expect(f.showPassword).toHaveAttribute("aria-pressed", "false");

  await f.showPassword.click();

  await expect(f.password).toHaveAttribute("type", "text");
  await expect(f.showPassword).toHaveAttribute("aria-pressed", "true");
});

test("wrong details show the API's message above the button", async ({
  page,
}) => {
  // Answer the token request and refuse the login, as the real API would.
  await page.route("**/api/auth/csrf", (route) =>
    route.fulfill({ json: { token: "test-token" } }),
  );
  await page.route("**/api/auth/login", (route) =>
    route.fulfill({
      status: 401,
      json: { status: 401, detail: "Incorrect username, email or password." },
    }),
  );

  await page.goto("/admin/login");
  const f = form(page);
  await f.identifier.fill("someone");
  await f.password.fill("wrong-password1");
  await f.logIn.click();

  await expect(f.alert).toContainText("Incorrect username, email or password.");
  // The button is ready for another try.
  await expect(f.logIn).not.toHaveAttribute("aria-disabled");
});

test("an unreachable API shows a friendly message, never a raw error", async ({
  page,
}) => {
  await page.route("**/api/auth/csrf", (route) =>
    route.fulfill({ json: { token: "test-token" } }),
  );
  // abort() makes the request fail as if the network were down.
  await page.route("**/api/auth/login", (route) => route.abort());

  await page.goto("/admin/login");
  const f = form(page);
  await f.identifier.fill("someone");
  await f.password.fill("secret-password1");
  await f.logIn.click();

  await expect(f.alert).toContainText(
    "We couldn't reach AbodeBase. Please try again.",
  );
});
