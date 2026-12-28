// The simple Markdown that text blocks are written in (AGENTS.md): **bold**,
// `inline code`, [links](https://...) and lists. It is turned into a small tree
// that markdown-text.tsx draws with React, so text is always escaped and raw
// HTML is never rendered (ADR-0013). Anything else stays as written.

export type Inline =
  | { kind: "text"; text: string }
  | { kind: "code"; text: string }
  | { kind: "bold"; children: Inline[] }
  | { kind: "link"; href: string; children: Inline[] };

export type MarkdownBlock =
  | { kind: "paragraph"; children: Inline[] }
  | { kind: "list"; ordered: boolean; items: Inline[][] };

const BULLET = /^\s*[-*]\s+/;
const NUMBER = /^\s*\d+[.)]\s+/;
const ESCAPABLE = "\\`*[]()";

/**
 * Only web addresses and paths on this site may become links. Anything else,
 * such as javascript: or data:, is shown as plain text.
 */
export function isSafeHref(href: string): boolean {
  return /^https?:\/\/\S+$/i.test(href) || /^\/(?!\/)\S*$/.test(href);
}

/** Paragraphs and lists, split by blank lines. */
export function parseMarkdown(source: string): MarkdownBlock[] {
  const blocks: MarkdownBlock[] = [];

  for (const chunk of source.replace(/\r\n?/g, "\n").split(/\n\s*\n/)) {
    const lines = chunk.split("\n").filter((line) => line.trim() !== "");
    if (lines.length === 0) {
      continue;
    }

    const marker = BULLET.test(lines[0])
      ? BULLET
      : NUMBER.test(lines[0])
        ? NUMBER
        : null;

    if (marker === null) {
      blocks.push({
        kind: "paragraph",
        children: parseInline(lines.map((line) => line.trim()).join(" ")),
      });
      continue;
    }

    // A line without a marker continues the item above it.
    const items: string[] = [];
    for (const line of lines) {
      if (marker.test(line)) {
        items.push(line.replace(marker, ""));
      } else {
        items[items.length - 1] += " " + line.trim();
      }
    }
    blocks.push({
      kind: "list",
      ordered: marker === NUMBER,
      items: items.map((item) => parseInline(item.trim())),
    });
  }

  return blocks;
}

/** Bold, inline code and links inside one paragraph or list item. */
export function parseInline(text: string, allowLinks = true): Inline[] {
  const result: Inline[] = [];
  let plain = "";
  let i = 0;

  const flush = () => {
    if (plain) {
      result.push({ kind: "text", text: plain });
      plain = "";
    }
  };

  while (i < text.length) {
    const char = text[i];

    // A backslash keeps the next mark as written, as in \*not bold\*.
    if (
      char === "\\" &&
      i + 1 < text.length &&
      ESCAPABLE.includes(text[i + 1])
    ) {
      plain += text[i + 1];
      i += 2;
      continue;
    }

    if (char === "`") {
      const end = text.indexOf("`", i + 1);
      if (end > i + 1) {
        flush();
        result.push({ kind: "code", text: text.slice(i + 1, end) });
        i = end + 1;
        continue;
      }
    }

    if (text.startsWith("**", i)) {
      const end = text.indexOf("**", i + 2);
      if (end > i + 2) {
        flush();
        result.push({
          kind: "bold",
          children: parseInline(text.slice(i + 2, end), allowLinks),
        });
        i = end + 2;
        continue;
      }
    }

    if (char === "[" && allowLinks) {
      const close = text.indexOf("](", i + 1);
      const end = close === -1 ? -1 : text.indexOf(")", close + 2);
      if (close > i + 1 && end > close + 2) {
        const label = parseInline(text.slice(i + 1, close), false);
        const href = text.slice(close + 2, end).trim();
        flush();
        if (isSafeHref(href)) {
          result.push({ kind: "link", href, children: label });
        } else {
          // Not a safe address: keep the words, drop the link.
          result.push(...label);
        }
        i = end + 1;
        continue;
      }
    }

    plain += char;
    i += 1;
  }

  flush();
  return result;
}
