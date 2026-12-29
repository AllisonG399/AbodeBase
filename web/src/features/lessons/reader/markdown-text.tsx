import type { ReactNode } from "react";
import { parseMarkdown, type Inline } from "./markdown";

/**
 * A text block's Markdown, drawn with React elements only: every piece of
 * text is escaped, so HTML typed into a lesson shows as text (ADR-0013).
 */
export function MarkdownText({ source }: { source: string }) {
  return (
    <div className="flex flex-col gap-3">
      {parseMarkdown(source).map((block, index) => {
        if (block.kind === "paragraph") {
          return <p key={index}>{renderInline(block.children)}</p>;
        }
        const List = block.ordered ? "ol" : "ul";
        return (
          <List
            key={index}
            className={`flex flex-col gap-1 pl-6 ${block.ordered ? "list-decimal" : "list-disc"}`}
          >
            {block.items.map((item, itemIndex) => (
              <li key={itemIndex}>{renderInline(item)}</li>
            ))}
          </List>
        );
      })}
    </div>
  );
}

function renderInline(nodes: Inline[]): ReactNode[] {
  return nodes.map((node, index) => {
    switch (node.kind) {
      case "text":
        return node.text;
      case "code":
        return (
          <code
            key={index}
            className="rounded-sm bg-sand px-1 font-mono text-[0.9em] [overflow-wrap:anywhere]"
          >
            {node.text}
          </code>
        );
      case "bold":
        return <strong key={index}>{renderInline(node.children)}</strong>;
      case "link":
        return (
          <a
            key={index}
            href={node.href}
            className="font-semibold text-palm underline"
          >
            {renderInline(node.children)}
          </a>
        );
    }
  });
}
