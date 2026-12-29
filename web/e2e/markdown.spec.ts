import { expect, test } from "@playwright/test";
import {
  isSafeHref,
  parseInline,
  parseMarkdown,
} from "../src/features/lessons/reader/markdown";

// The simple Markdown of text blocks (AGENTS.md). These need no browser, so
// they run at one screen size only.
test.beforeEach(({}, testInfo) => {
  test.skip(testInfo.project.name !== "laptop", "No browser needed.");
});

test("bold, inline code and links become their own pieces", () => {
  expect(
    parseInline(
      "Use a **slow** hash such as `BCrypt`, see [the docs](https://example.com).",
    ),
  ).toEqual([
    { kind: "text", text: "Use a " },
    { kind: "bold", children: [{ kind: "text", text: "slow" }] },
    { kind: "text", text: " hash such as " },
    { kind: "code", text: "BCrypt" },
    { kind: "text", text: ", see " },
    {
      kind: "link",
      href: "https://example.com",
      children: [{ kind: "text", text: "the docs" }],
    },
    { kind: "text", text: "." },
  ]);
});

test("only web addresses and paths on this site become links", () => {
  expect(isSafeHref("https://example.com/a?b=c")).toBe(true);
  expect(isSafeHref("http://example.com")).toBe(true);
  expect(isSafeHref("/lessons/hashing")).toBe(true);

  expect(isSafeHref("javascript:alert(1)")).toBe(false);
  expect(isSafeHref("JavaScript:alert(1)")).toBe(false);
  expect(isSafeHref("data:text/html,<b>hi</b>")).toBe(false);
  expect(isSafeHref("//evil.example")).toBe(false);
  expect(isSafeHref("mailto:a@example.com")).toBe(false);
});

test("an unsafe link keeps its words and loses the link", () => {
  expect(parseInline("[Click me](javascript:alert(1))")).toEqual([
    { kind: "text", text: "Click me" },
    { kind: "text", text: ")" },
  ]);
});

test("HTML stays text, to be escaped when drawn", () => {
  expect(parseInline("<script>alert(1)</script>")).toEqual([
    { kind: "text", text: "<script>alert(1)</script>" },
  ]);
});

test("code keeps its marks as written", () => {
  expect(parseInline("`**not bold**`")).toEqual([
    { kind: "code", text: "**not bold**" },
  ]);
});

test("a backslash keeps a mark as written", () => {
  expect(parseInline("\\*\\*not bold\\*\\*")).toEqual([
    { kind: "text", text: "**not bold**" },
  ]);
});

test("unclosed marks stay as written", () => {
  expect(parseInline("2 ** 3 and a `tick and [a link")).toEqual([
    { kind: "text", text: "2 ** 3 and a `tick and [a link" },
  ]);
});

test("blank lines split paragraphs, and lists keep their items", () => {
  expect(
    parseMarkdown(
      "First line\nsame paragraph.\n\n- one\n- two\n  still two\n\n1. first\n2. second",
    ),
  ).toEqual([
    {
      kind: "paragraph",
      children: [{ kind: "text", text: "First line same paragraph." }],
    },
    {
      kind: "list",
      ordered: false,
      items: [
        [{ kind: "text", text: "one" }],
        [{ kind: "text", text: "two still two" }],
      ],
    },
    {
      kind: "list",
      ordered: true,
      items: [
        [{ kind: "text", text: "first" }],
        [{ kind: "text", text: "second" }],
      ],
    },
  ]);
});
