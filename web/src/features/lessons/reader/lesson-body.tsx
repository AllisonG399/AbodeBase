import { Card } from "@/components/ui/card";
import type { components } from "@/lib/api/schema";
import { codeLanguageLabels } from "../labels";
import { CopyCodeButton } from "./copy-code-button";
import { MarkdownText } from "./markdown-text";
import { LessonImage } from "./lesson-image";

export type PublishedDocument = components["schemas"]["PublishedDocument"];
type PublishedBlock = components["schemas"]["PublishedBlock"];
export type PublishedHeading = components["schemas"]["PublishedHeadingBlock"];

/** The address a section or heading can be jumped to, used by the outline too. */
export const sectionAnchor = (id: string) => `section-${id}`;
export const headingAnchor = (id: string) => `heading-${id}`;

/**
 * A published lesson's sections and blocks (ADR-0006). Each section is an H2
 * in its own container; heading blocks are H3, so there is never an H4.
 */
export function LessonBody({ content }: { content: PublishedDocument }) {
  return (
    <div className="flex min-w-0 flex-col gap-6">
      {content.sections.map((section) => (
        <Card
          key={section.id}
          as="section"
          aria-labelledby={sectionAnchor(section.id)}
          className="flex min-w-0 flex-col gap-4"
        >
          <h2 id={sectionAnchor(section.id)} className="scroll-mt-6">
            {section.title}
          </h2>
          {section.blocks.map((block) => (
            <Block key={block.id} block={block} />
          ))}
        </Card>
      ))}
    </div>
  );
}

// One component for each block type. A new type the website has not learned
// yet fails the build here, in the switch below.
function Block({ block }: { block: PublishedBlock }) {
  switch (block.type) {
    case "HEADING":
      return (
        <h3 id={headingAnchor(block.id)} className="scroll-mt-6">
          {block.text}
        </h3>
      );
    case "TEXT":
      return <MarkdownText source={block.markdown} />;
    case "CODE":
      return (
        <CodeExample
          language={codeLanguageLabels[block.language]}
          code={block.code}
        />
      );
    // Key words never appear in the lesson text: readers find them in the
    // vocabulary list beside it.
    case "KEY_WORD":
      return null;
    case "IMAGE":
      return (
        <LessonImage
          url={block.url}
          width={block.width}
          height={block.height}
          description={block.description}
          caption={block.caption}
        />
      );
    // Drawn with its questions in the next step of the quiz work.
    case "QUIZ":
      return null;
    default:
      return unknownBlock(block);
  }
}

function unknownBlock(block: never): never {
  throw new Error(`No component for block ${JSON.stringify(block)}`);
}

// The code scrolls sideways inside its own box on phones, never the page.
function CodeExample({ language, code }: { language: string; code: string }) {
  return (
    <figure className="flex min-w-0 flex-col gap-2">
      <figcaption className="flex flex-wrap items-center justify-between gap-2">
        <span className="text-sm font-bold text-ink-muted">
          {language} example
        </span>
        <CopyCodeButton code={code} />
      </figcaption>
      {/* Focusable, so the code can be scrolled sideways with the keyboard. */}
      <pre
        tabIndex={0}
        className="overflow-x-auto rounded-lg bg-code p-4 font-mono text-sm leading-relaxed text-code-text"
      >
        <code>{code}</code>
      </pre>
    </figure>
  );
}
