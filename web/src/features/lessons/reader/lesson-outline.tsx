import { FoldBelowWide } from "@/components/ui/fold-below-wide";
import {
  headingAnchor,
  sectionAnchor,
  type PublishedDocument,
  type PublishedHeading,
} from "./lesson-body";

/**
 * "On this page": every section (H2) and the headings inside it (H3), each a
 * link that jumps to it. Beside the lesson on wide screens; above it below
 * 1280 px, folded up so the lesson starts near the top.
 */
export function LessonOutline({ content }: { content: PublishedDocument }) {
  return (
    <nav
      aria-label="On this page"
      className="rounded-xl border border-line bg-surface shadow-card xl:sticky xl:top-6"
    >
      <FoldBelowWide title="On this page">
        <ol className="flex flex-col">
          {content.sections.map((section) => {
            const headings = section.blocks.filter(
              (block): block is PublishedHeading => block.type === "HEADING",
            );
            return (
              <li key={section.id}>
                <a
                  href={`#${sectionAnchor(section.id)}`}
                  className="flex min-h-11 items-center font-semibold text-palm underline"
                >
                  {section.title}
                </a>
                {headings.length > 0 && (
                  <ol className="flex flex-col border-l border-line pl-4">
                    {headings.map((heading) => (
                      <li key={heading.id}>
                        <a
                          href={`#${headingAnchor(heading.id)}`}
                          className="flex min-h-11 items-center text-palm underline"
                        >
                          {heading.text}
                        </a>
                      </li>
                    ))}
                  </ol>
                )}
              </li>
            );
          })}
        </ol>
      </FoldBelowWide>
    </nav>
  );
}
