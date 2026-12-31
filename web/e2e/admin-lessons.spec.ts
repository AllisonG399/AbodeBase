import AxeBuilder from "@axe-core/playwright";
import {
  expect,
  test,
  type APIRequestContext,
  type Locator,
  type Page,
} from "@playwright/test";

// The admin's lesson screens, through the real API (like admin-sign-in.spec.ts):
// locally with the API running, in CI started by the workflow. Lessons cannot be
// deleted yet (milestone 7), so each lesson made here ends archived, with a
// title starting "E2E" that names the screen size and the time.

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

async function expectNoAxeViolations(page: Page) {
  // After moving to another page, Next.js fills in the title a moment later;
  // axe would otherwise sometimes find it empty.
  await expect(page).toHaveTitle(/\S/);
  const results = await new AxeBuilder({ page }).withTags(wcagTags).analyze();
  expect(results.violations).toEqual([]);
}

// The lesson's ID, from the edit page's address.
function lessonIdFrom(page: Page): string {
  const id = new URL(page.url()).pathname.split("/").at(-1);
  expect(id).toMatch(/^[0-9a-f-]{36}$/);
  return id!;
}

async function signIn(page: Page) {
  await page.goto("/admin/login");
  await page
    .getByRole("textbox", { name: "Username or email" })
    .fill(username!);
  await page.getByLabel("Password", { exact: true }).fill(password!);
  await page.getByRole("button", { name: "Log in" }).click();
  await expect(page).toHaveURL("/admin");
}

test.beforeEach(async ({ request }) => {
  // Locally the API may be off; in CI it must be running, so never skip there.
  test.skip(
    !process.env.CI && !(await apiIsRunning(request)),
    "The API is not running on this machine.",
  );
  expect(username, "ABODEBASE_ADMIN_USERNAME is not set").toBeTruthy();
  expect(password, "ABODEBASE_ADMIN_PASSWORD is not set").toBeTruthy();
});

test("the lesson pages are closed to visitors who are signed out", async ({
  page,
}) => {
  await page.goto("/admin/lessons");
  await expect(page).toHaveURL("/admin/login");

  await page.goto("/admin/lessons/new");
  await expect(page).toHaveURL("/admin/login");
});

test("the admin can write, publish and archive a lesson, then find it", async ({
  page,
  browser,
}, testInfo) => {
  // Unique for each screen size, worker and run, because tests run at once.
  const stamp = `${testInfo.project.name} ${testInfo.workerIndex} ${Date.now()}`;
  const title = `E2E lesson ${stamp}`;
  const slug = `e2e-lesson-${stamp.replaceAll(" ", "-")}`;

  await signIn(page);

  // ===== New lesson =====

  await page.goto("/admin/lessons");
  await page.getByRole("link", { name: "New lesson" }).click();
  await expect(page).toHaveURL("/admin/lessons/new");
  await expect(
    page.getByRole("heading", { level: 1, name: "New lesson" }),
  ).toBeVisible();
  await expectNoAxeViolations(page);

  const titleBox = page.getByRole("textbox", { name: "Title" });
  const slugBox = page.getByRole("textbox", { name: "Web address" });
  const status = page.getByRole("complementary", { name: "Status" });

  // An empty save names the field and moves focus to it.
  await status.getByRole("button", { name: "Save draft" }).click();
  await expect(page.getByText("Enter a title.")).toBeVisible();
  await expect(titleBox).toBeFocused();

  // The web address follows the title.
  await titleBox.fill(title);
  await expect(slugBox).toHaveValue(slug);

  const topicBox = page.getByRole("textbox", {
    name: "Add a language or tool",
  });
  await topicBox.fill("Java");
  await topicBox.press("Enter");
  await expect(page.getByRole("button", { name: "Remove Java" })).toBeVisible();

  await status.getByRole("button", { name: "Save draft" }).click();
  await expect(page).toHaveURL(
    /\/admin\/lessons\/[0-9a-f-]{36}\?done=created$/,
  );
  await expect(page.getByText("Lesson created.")).toBeVisible();

  // A visitor, signed out, in a browser of their own.
  const visitorContext = await browser.newContext();
  // So the copy button can be checked by reading the clipboard back.
  await visitorContext.grantPermissions(["clipboard-read", "clipboard-write"]);
  const visitor = await visitorContext.newPage();

  // A draft is not readable. "Not found" is never kept in the cache, so
  // publishing below shows at once.
  await visitor.goto(`/lessons/${slug}`);
  await expect(
    visitor.getByRole("heading", { level: 1, name: "Page not found" }),
  ).toBeVisible();

  // ===== Publish =====

  // Publishing needs "In short" and an area; both are named.
  await status.getByRole("button", { name: "Publish" }).click();
  await expect(page.getByText("Fix 2 things before publishing.")).toBeVisible();
  await expect(page.getByRole("textbox", { name: "In short" })).toBeFocused();

  await page
    .getByRole("textbox", { name: "In short" })
    .fill("Made by a browser test.");
  await page.getByRole("combobox", { name: "Area" }).selectOption("BACK_END");

  // The details are saved, but the API also needs content to publish.
  await status.getByRole("button", { name: "Publish" }).click();
  await expect(
    status.getByText("Fix 1 thing before publishing: add a section."),
  ).toBeVisible();

  // ===== Lesson content =====

  const editor = page.getByRole("region", { name: "Lesson content" });
  await editor.getByRole("button", { name: "Add section" }).click();
  const section = editor.getByRole("region", { name: "Section 1" });
  // A new section puts the cursor in its title.
  await expect(
    section.getByRole("textbox", { name: "Section 1 title" }),
  ).toBeFocused();
  await page.keyboard.type("First steps");

  await section
    .getByRole("button", { name: "Add a heading block to section 1" })
    .click();
  await expect(section.getByRole("textbox", { name: "Heading" })).toBeFocused();
  await page.keyboard.type("Why it matters");

  await section
    .getByRole("button", { name: "Add a text block to section 1" })
    .click();
  await section
    .getByRole("textbox", { name: "Paragraphs and lists" })
    .fill(
      [
        "Use a **slow** hash such as `BCrypt`. Read [the guide](https://example.com/guide).",
        "",
        "[Not a link](javascript:alert(1)) and <b>not bold</b>.",
        "",
        "- first point",
        "- second point",
      ].join("\n"),
    );

  await section
    .getByRole("button", { name: "Add a code block to section 1" })
    .click();
  await section
    .getByRole("combobox", { name: "Language" })
    .selectOption("JAVA");
  await section
    .getByRole("textbox", { name: "Code" })
    .fill("String hash = encoder.encode(password);");

  // A key word needs its term and its definition before it can be published.
  await section
    .getByRole("button", { name: "Add a key word block to section 1" })
    .click();
  await expect(section.getByRole("textbox", { name: "Term" })).toBeFocused();
  await page.keyboard.type("Salt");
  await expect(status.getByText("No empty blocks, missing")).toBeAttached();
  await section
    .getByRole("textbox", { name: "Definition" })
    .fill("Random data added to a password before hashing.");
  // Above the code, so the code stays the lesson's last block for the moves below.
  await section.getByRole("button", { name: "Move key word block up" }).click();

  // An image block. Nothing reaches Cloudinary in these tests: each file is
  // refused first, by the browser or by the API, which reads its first bytes.
  await section
    .getByRole("button", { name: "Add an image block to section 1" })
    .click();
  const imageFile = section.getByLabel("Image file");
  await expect(imageFile).toBeFocused();
  // A file box has a wide size of its own, which once pushed the editor
  // past the edge of a phone.
  expect(
    await page.evaluate(
      () =>
        document.documentElement.scrollWidth <=
        document.documentElement.clientWidth,
    ),
  ).toBe(true);
  const uploadMessage = section.getByRole("alert");
  await imageFile.setInputFiles({
    name: "notes.png",
    mimeType: "image/png",
    buffer: Buffer.from("Only text, named as a picture."),
  });
  await expect(uploadMessage).toHaveText("Choose a PNG, JPEG or WebP image.");
  await imageFile.setInputFiles({
    name: "huge.png",
    mimeType: "image/png",
    buffer: Buffer.alloc(4 * 1024 * 1024 + 1),
  });
  await expect(uploadMessage).toHaveText("Choose an image of 4 MB or less.");
  await imageFile.setInputFiles({
    name: "moving.gif",
    mimeType: "image/gif",
    buffer: Buffer.from("GIF89a"),
  });
  await expect(uploadMessage).toHaveText("Choose a PNG, JPEG or WebP image.");
  // Without a picture it is an empty block, so it goes without asking.
  await expect(status.getByText("No empty blocks, missing")).toBeAttached();
  await section.getByRole("button", { name: "Delete image block" }).click();
  await expect(page.getByRole("dialog")).toHaveCount(0);
  await expect(section.getByLabel("Image file")).toHaveCount(0);

  // A quiz (ADR-0019): it starts with one question and two answers, the
  // first one marked correct, as in the mockup.
  await section
    .getByRole("button", { name: "Add a quiz block to section 1" })
    .click();
  const quiz = section.getByRole("group", { name: "Question 1" });
  await expect(
    quiz.getByRole("textbox", { name: "Question", exact: true }),
  ).toBeFocused();
  await page.keyboard.type("What should the database store?");
  await quiz
    .getByRole("textbox", { name: "Answer 1", exact: true })
    .fill("The password");
  await quiz
    .getByRole("textbox", { name: "Answer 2", exact: true })
    .fill("A hash of the password");
  await expect(
    quiz.getByRole("radio", { name: "Answer 1 is correct" }),
  ).toBeChecked();
  await quiz.getByRole("radio", { name: "Answer 2 is correct" }).check();
  await expect(status.getByText("No empty blocks, missing")).toBeAttached();

  // A third answer: added, focused, then removed again.
  await quiz.getByRole("button", { name: "Add answer to question 1" }).click();
  await expect(
    quiz.getByRole("textbox", { name: "Answer 3", exact: true }),
  ).toBeFocused();
  // With three answers, each has a Remove button, and it still fits a phone.
  expect(
    await page.evaluate(
      () =>
        document.documentElement.scrollWidth <=
        document.documentElement.clientWidth,
    ),
  ).toBe(true);
  await quiz
    .getByRole("button", { name: "Remove answer 3 from question 1" })
    .click();
  await expect(
    quiz.getByRole("textbox", { name: "Answer 3", exact: true }),
  ).toHaveCount(0);
  await expect(
    quiz.getByRole("button", { name: "Add answer to question 1" }),
  ).toBeFocused();

  // A second question: added, focused, then removed again.
  await section.getByRole("button", { name: "Add question" }).click();
  const secondQuestion = section.getByRole("group", { name: "Question 2" });
  await expect(
    secondQuestion.getByRole("textbox", { name: "Question", exact: true }),
  ).toBeFocused();
  await section.getByRole("button", { name: "Remove question 2" }).click();
  await expect(secondQuestion).toHaveCount(0);

  await quiz
    .getByRole("textbox", { name: "Why is it correct?" })
    .fill("A stolen hash doesn't reveal the password.");
  await expect(status.getByText("No empty blocks, done")).toBeAttached();
  await expect(editor.getByText("All changes saved")).toBeVisible();

  // Saved as typed, with the second answer correct and one question left.
  const savedContent = await page.request.get(
    `/api/admin/lessons/${lessonIdFrom(page)}/content`,
  );
  const savedQuiz = (await savedContent.json()).sections[0].blocks.find(
    (b: { type: string }) => b.type === "QUIZ",
  );
  expect(savedQuiz.questions).toHaveLength(1);
  expect(savedQuiz.questions[0]).toMatchObject({
    question: "What should the database store?",
    explanation: "A stolen hash doesn't reveal the password.",
    answers: [
      { answer: "The password", correct: false },
      { answer: "A hash of the password", correct: true },
    ],
  });
  await expectNoAxeViolations(page);

  // A quiz with something written in it asks before it goes; this one stays.
  await section.getByRole("button", { name: "Delete quiz block" }).click();
  await page
    .getByRole("dialog", { name: "Delete this quiz block?" })
    .getByRole("button", { name: "Cancel" })
    .click();
  await expect(quiz).toHaveCount(1);
  // Above the code, so the code stays the lesson's last block for the moves below.
  await section.getByRole("button", { name: "Move quiz block up" }).click();

  // An empty block is deleted without asking; one with content asks first.
  const headings = section.getByRole("textbox", { name: "Heading" });
  await section
    .getByRole("button", { name: "Add a heading block to section 1" })
    .click();
  await expect(headings).toHaveCount(2);
  await expect(headings.last()).toBeFocused();
  await section
    .getByRole("button", { name: "Delete heading block" })
    .last()
    .click();
  await expect(headings).toHaveCount(1);
  await expect(page.getByRole("dialog")).toHaveCount(0);

  await section.getByRole("button", { name: "Delete heading block" }).click();
  const confirm = page.getByRole("dialog", {
    name: "Delete this heading block?",
  });
  await expect(confirm).toBeVisible();
  await confirm.getByRole("button", { name: "Cancel" }).click();
  await expect(headings).toHaveValue("Why it matters");

  // ===== Outline and checks =====

  // The outline follows the content: the section (H2) and its heading (H3).
  const editorOutline = page.getByRole("navigation", { name: "Outline" });
  await expect(
    editorOutline.getByRole("button", { name: "H2 First steps" }),
  ).toBeVisible();
  await editorOutline
    .getByRole("button", { name: "H3 Why it matters" })
    .click();
  await expect(
    section.getByRole("textbox", { name: "Heading text" }),
  ).toBeFocused();
  // The content is ready, so its checks are ticked.
  await expect(
    status.getByText("Every section has a title and a block"),
  ).toBeVisible();
  await expect(status.getByText("No empty blocks, done")).toBeAttached();

  // ===== Preview =====

  // The saved draft, as readers will see it, before anyone can.
  await status.getByRole("button", { name: "Preview" }).click();
  await expect(page).toHaveURL(/\/admin\/lessons\/[0-9a-f-]{36}\/preview$/);
  await expect(
    page.getByRole("heading", { level: 1, name: title }),
  ).toBeVisible();
  await expect(
    page.getByText("Readers can't see it until you publish it."),
  ).toBeVisible();
  await expect(
    page.getByRole("heading", { level: 2, name: "First steps" }),
  ).toBeVisible();
  await expect(
    page.getByRole("heading", { level: 3, name: "Why it matters" }),
  ).toBeVisible();
  await expectNoAxeViolations(page);
  await page.getByRole("link", { name: "Back to editing" }).click();
  await expect(editor).toBeVisible();

  // ===== Moving blocks =====

  // A second section to move into.
  await editor.getByRole("button", { name: "Add section" }).click();
  const second = editor.getByRole("region", { name: "Section 2" });
  await expect(
    second.getByRole("textbox", { name: "Section 2 title" }),
  ).toBeFocused();
  await page.keyboard.type("Going further");

  // A whole section moves with ↑ and ↓. At the top, its ↑ is off and ↓ has the focus.
  await second.getByRole("button", { name: "Move section 2 up" }).click();
  await expect(
    editor
      .getByRole("region", { name: "Section 1" })
      .getByRole("textbox", { name: "Section 1 title" }),
  ).toHaveValue("Going further");
  await expect(
    editor.getByRole("button", { name: "Move section 1 down" }),
  ).toBeFocused();
  await editor.getByRole("button", { name: "Move section 1 down" }).click();
  await expect(
    editor.getByRole("textbox", { name: "Section 1 title" }),
  ).toHaveValue("First steps");

  // ↓ on a section's last block crosses into the next section, and keeps focus.
  await section.getByRole("button", { name: "Move code block down" }).click();
  await expect(
    second.getByRole("textbox", { name: "Lines of code" }),
  ).toBeVisible();
  await expect(
    section.getByRole("textbox", { name: "Lines of code" }),
  ).toHaveCount(0);
  // It is now the lesson's last block, so its ↓ is off and ↑ has the focus.
  await expect(
    second.getByRole("button", { name: "Move code block down" }),
  ).toBeDisabled();
  await expect(
    second.getByRole("button", { name: "Move code block up" }),
  ).toBeFocused();

  // ↑ brings it back to the end of the first section.
  await second.getByRole("button", { name: "Move code block up" }).click();
  await expect(
    section.getByRole("textbox", { name: "Lines of code" }),
  ).toBeVisible();

  // Dragging by the grip: the text block onto the top half of the heading,
  // so it goes first; then the heading back onto the top half of the text.
  const blockOf = (name: string) =>
    section.locator("li").filter({ has: page.getByRole("textbox", { name }) });
  const gripOf = (name: string) =>
    blockOf(name).locator('[title="Drag to move"]');

  await dragOnto(page, gripOf("Paragraphs and lists"), blockOf("Heading text"));
  await expect(section.locator("li").first()).toContainText(
    "Paragraphs and lists",
  );
  await expect(section.locator("li").nth(1)).toContainText("Heading text");

  await dragOnto(page, gripOf("Heading text"), blockOf("Paragraphs and lists"));
  await expect(section.locator("li").first()).toContainText("Heading text");

  // The empty second section goes again before publishing.
  await second.getByRole("textbox", { name: "Section 2 title" }).fill("");
  await second.getByRole("button", { name: "Delete section 2" }).click();
  await expect(editor.getByRole("region", { name: "Section 2" })).toHaveCount(
    0,
  );

  await expect(editor.getByText("All changes saved")).toBeVisible();
  await expectNoAxeViolations(page);

  // The typing was saved: it is all still there after a reload.
  await page.reload();
  await expect(
    page.getByRole("textbox", { name: "Section 1 title" }),
  ).toHaveValue("First steps");
  // The order was saved too: heading, text, key word, quiz, then code.
  const saved = page.getByRole("region", { name: "Section 1" }).locator("li");
  await expect(saved.nth(0)).toContainText("Heading text");
  await expect(saved.nth(1)).toContainText("Paragraphs and lists");
  await expect(saved.nth(2)).toContainText("Term");
  await expect(saved.nth(3)).toContainText("Why is it correct?");
  await expect(saved.nth(4)).toContainText("Lines of code");
  await expect(page.getByRole("textbox", { name: "Definition" })).toHaveValue(
    "Random data added to a password before hashing.",
  );
  await expect(page.getByRole("textbox", { name: "Heading" })).toHaveValue(
    "Why it matters",
  );
  await status.getByRole("button", { name: "Publish" }).click();

  await expect(page.getByText("Published. Anyone can read it")).toBeVisible();
  await expect(
    status.getByRole("button", { name: "Publish changes" }),
  ).toBeVisible();
  await expect(status.getByRole("button", { name: "Unpublish" })).toBeVisible();
  // Locked, so links to it keep working.
  await expect(slugBox).not.toBeEditable();
  await expectNoAxeViolations(page);

  // Now anyone can read it, without an account.
  await visitor.goto(`/lessons/${slug}`);
  await expect(
    visitor.getByRole("heading", { level: 1, name: title }),
  ).toBeVisible();
  await expect(visitor.getByText("Made by a browser test.")).toBeVisible();
  await expect(visitor.getByText("Java", { exact: true })).toBeVisible();

  // The body: the section, its heading, the text and the code.
  await expect(
    visitor.getByRole("heading", { level: 2, name: "First steps" }),
  ).toBeVisible();
  await expect(
    visitor.getByRole("heading", { level: 3, name: "Why it matters" }),
  ).toBeVisible();
  await expect(visitor.locator("strong", { hasText: "slow" })).toBeVisible();
  await expect(visitor.locator("code", { hasText: "BCrypt" })).toBeVisible();
  await expect(
    visitor.getByRole("link", { name: "the guide" }),
  ).toHaveAttribute("href", "https://example.com/guide");
  await expect(
    visitor.getByRole("listitem").filter({ hasText: "second point" }),
  ).toBeVisible();
  // Key words stay out of the lesson text.
  await expect(
    visitor.getByText("Random data added to a password before hashing."),
  ).toHaveCount(0);

  // ...they are in the vocabulary list, and a word opens its definition.
  // Below 1280 px the vocabulary and the outline start folded up above the
  // lesson; from 1280 px they are open beside it.
  const wide = (visitor.viewportSize()?.width ?? 0) >= 1280;
  const vocabulary = visitor.getByRole("region", { name: "Vocabulary" });
  const word = vocabulary.getByRole("button", { name: "Salt" });
  const definition = visitor.getByRole("dialog", { name: "Salt" });
  await unfold(vocabulary, word, wide);
  await word.click();
  await expect(definition).toBeVisible();
  await expect(
    definition.getByText("Random data added to a password before hashing."),
  ).toBeVisible();
  await expect(definition.getByRole("button", { name: "Close" })).toBeFocused();
  await expectNoAxeViolations(visitor);
  // Escape, the Close button and a click outside each close it, and focus
  // goes back to the word.
  await visitor.keyboard.press("Escape");
  await expect(definition).toBeHidden();
  await expect(word).toBeFocused();
  await word.click();
  await definition.getByRole("button", { name: "Close" }).click();
  await expect(definition).toBeHidden();
  await expect(word).toBeFocused();
  await word.click();
  await expect(definition).toBeVisible();
  await visitor.mouse.click(4, 4);
  await expect(definition).toBeHidden();
  await expect(word).toBeFocused();

  // The quiz answers at once: a wrong pick says to try again, the right one
  // says why, in words as well as color.
  const check = visitor.getByRole("region", { name: "Check what you learned" });
  const question = check.getByRole("group", {
    name: "What should the database store?",
  });
  await question
    .getByRole("button", { name: "The password", exact: true })
    .click();
  await expect(
    question.getByRole("button", { name: "The password Not this one" }),
  ).toBeVisible();
  await expect(question.getByRole("status")).toHaveText(
    "Not quite. Try another answer.",
  );
  await question
    .getByRole("button", { name: "A hash of the password" })
    .click();
  await expect(
    question.getByRole("button", { name: "A hash of the password Correct" }),
  ).toBeVisible();
  await expect(question.getByRole("status")).toHaveText(
    "Correct. A stolen hash doesn't reveal the password.",
  );
  await expectNoAxeViolations(visitor);

  // Never a javascript: link, and HTML shows as typed.
  await expect(visitor.getByRole("link", { name: "Not a link" })).toHaveCount(
    0,
  );
  await expect(visitor.getByText("Not a link")).toBeVisible();
  await expect(
    visitor.getByText("<b>not bold</b>", { exact: false }),
  ).toBeVisible();
  await expect(visitor.locator("b")).toHaveCount(0);

  // The outline jumps to the section and the heading.
  const outline = visitor.getByRole("navigation", { name: "On this page" });
  await unfold(
    outline,
    outline.getByRole("link", { name: "Why it matters" }),
    wide,
  );
  await outline.getByRole("link", { name: "Why it matters" }).click();
  await expect(visitor).toHaveURL(/#heading-[0-9a-f-]{36}$/);

  // The copy button says what happened.
  await visitor.getByRole("button", { name: "Copy code" }).click();
  await expect(
    visitor.getByRole("status").filter({ hasText: "Copied" }),
  ).toBeVisible();
  expect(await visitor.evaluate(() => navigator.clipboard.readText())).toBe(
    "String hash = encoder.encode(password);",
  );

  // Code scrolls inside its own box; the page never scrolls sideways.
  expect(
    await visitor.evaluate(
      () =>
        document.documentElement.scrollWidth <=
        document.documentElement.clientWidth,
    ),
  ).toBe(true);

  await expectNoAxeViolations(visitor);
  await visitor.context().close();

  // ===== Archive, after cancelling once =====

  await status.getByRole("button", { name: "Archive" }).click();
  const dialog = page.getByRole("dialog", { name: "Archive this lesson?" });
  await expect(dialog).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(dialog).toBeHidden();
  // Still published, and focus is back on the button that opened it.
  await expect(status.getByRole("button", { name: "Archive" })).toBeFocused();

  await status.getByRole("button", { name: "Archive" }).click();
  await dialog.getByRole("button", { name: "Archive" }).click();
  await expect(
    page.getByText("Archived. Visitors stop seeing it"),
  ).toBeVisible();
  await expect(
    status.getByRole("button", { name: "Restore to draft" }),
  ).toBeVisible();

  // ===== Find it in the library =====

  await page.getByRole("link", { name: "All lessons" }).click();
  await expect(page).toHaveURL("/admin/lessons");

  await page.getByRole("textbox", { name: "Find a lesson" }).fill(stamp);
  await expect(page).toHaveURL(/q=/);
  await expect(
    page.getByRole("status").filter({ hasText: "1 lesson" }),
  ).toBeVisible();

  const filter = page.getByRole("navigation", { name: "Filter by status" });
  await filter.getByRole("link", { name: /^Archived/ }).click();
  await expect(page).toHaveURL(/status=ARCHIVED/);
  await expect(filter.getByRole("link", { name: /^Archived/ })).toHaveAttribute(
    "aria-current",
    "page",
  );
  // A table on tablets and up, cards on phones: either way the title is a link.
  await expect(page.getByRole("link", { name: title }).first()).toBeVisible();

  // Drafts hold no archived lesson, so the search finds nothing there.
  await filter.getByRole("link", { name: /^Draft/ }).click();
  await expect(
    page.getByRole("heading", { name: "Nothing here" }),
  ).toBeVisible();
  await expectNoAxeViolations(page);
});

/**
 * Checks a fold beside the lesson: open from 1280 px; below that closed, with
 * its contents hidden, until its title bar is pressed.
 */
async function unfold(box: Locator, inside: Locator, wide: boolean) {
  const fold = box.locator("details");
  if (wide) {
    await expect(fold).toHaveAttribute("open", "");
  } else {
    await expect(fold).not.toHaveAttribute("open");
    await expect(inside).toBeHidden();
    await box.locator("summary").click();
    await expect(fold).toHaveAttribute("open", "");
  }
  await expect(inside).toBeVisible();
}

test("an unknown lesson shows the not found page", async ({ page }) => {
  await signIn(page);

  await page.goto("/admin/lessons/00000000-0000-0000-0000-000000000000");
  await expect(
    page.getByRole("heading", { level: 1, name: "Page not found" }),
  ).toBeVisible();

  await page.goto("/admin/lessons/not-an-id");
  await expect(
    page.getByRole("heading", { level: 1, name: "Page not found" }),
  ).toBeVisible();
});

/**
 * Drags by a grip onto the top half of a block, moving the pointer in steps
 * as a person would. Playwright's dragTo jumps straight to the target, which
 * may be off the screen; a person's drag scrolls the page instead. So the
 * page is scrolled first, until the grip and the drop point are both in view.
 */
async function dragOnto(page: Page, grip: Locator, target: Locator) {
  const before = await grip.boundingBox();
  const aim = await target.boundingBox();
  if (!before || !aim) {
    throw new Error("The grip or the block to drop on is not on the page.");
  }
  const top = Math.min(before.y, aim.y);
  await page.evaluate((by) => window.scrollBy(0, by), top - 12);

  const from = await grip.boundingBox();
  const to = await target.boundingBox();
  if (!from || !to) {
    throw new Error("The grip or the block to drop on is not on the page.");
  }
  await page.mouse.move(from.x + from.width / 2, from.y + from.height / 2);
  await page.mouse.down();
  await page.mouse.move(
    from.x + from.width / 2,
    from.y + from.height / 2 + 20,
    {
      steps: 4,
    },
  );
  await page.mouse.move(to.x + 40, to.y + 8, { steps: 10 });
  await page.mouse.up();
}
