import { expect, test, type APIRequestContext } from "@playwright/test";

// The home page reads the newest lessons on the Next.js server, which
// page.route can't answer, so this needs the real API: locally it skips
// itself when the API is off, and in CI the workflow starts it. The lessons
// it finds depend on the database and on the 5-minute cache, so the test
// follows whichever it shows: the newest lesson, or the empty state.

const apiUrl = process.env.API_URL ?? "http://localhost:8080";

async function apiIsRunning(request: APIRequestContext): Promise<boolean> {
  try {
    return (await request.get(`${apiUrl}/actuator/health`)).ok();
  } catch {
    return false;
  }
}

test.beforeEach(async ({ request }) => {
  test.skip(
    !process.env.CI && !(await apiIsRunning(request)),
    "The API is not running on this machine.",
  );
});

test("the home page says what AbodeBase is and reaches a new lesson", async ({
  page,
  request,
}) => {
  await page.goto("/");
  await expect(
    page.getByRole("heading", {
      level: 1,
      name: "Learn tech, one clear lesson at a time",
    }),
  ).toBeVisible();
  await expect(
    page.getByRole("link", { name: "Browse lessons" }).first(),
  ).toHaveAttribute("href", "/lessons");

  // "See what's new" jumps to the lessons, whatever state they are in.
  await page.getByRole("link", { name: "See what's new" }).click();
  await expect(page).toHaveURL(/#new$/);

  const newest = page.getByRole("region", { name: "New on AbodeBase" });
  const nothingYet = page.getByRole("heading", {
    name: "The first lessons are on their way",
  });
  await expect(newest.or(nothingYet)).toBeVisible();

  if (await nothingYet.isVisible()) {
    // Nothing published: no lists, and no "New here?" pointing at nothing.
    await expect(
      page.getByRole("complementary", { name: "New here?" }),
    ).toHaveCount(0);
    return;
  }

  // Each lesson says what it holds.
  const cards = newest.getByRole("article");
  await expect(cards.first().getByText(/^\d+ sections?/)).toBeVisible();

  // A card opens its lesson. The list is kept for 5 minutes, so it may still
  // show a lesson archived since (as the editor test does to its own): open
  // one the API says is still published.
  const links = await newest.getByRole("article").getByRole("link").all();
  for (const link of links) {
    const href = (await link.getAttribute("href"))!;
    const slug = href.split("/").at(-1);
    if (!(await request.get(`${apiUrl}/api/lessons/${slug}`)).ok()) {
      continue;
    }
    const title = await link.innerText();
    await link.click();
    await expect(page).toHaveURL(href);
    await expect(page.getByRole("heading", { level: 1 })).toHaveText(title);
    return;
  }
});
