"use client";

import { Card } from "@/components/ui/card";
import type { Section } from "./content-checks";

/**
 * The lesson as readers will see its headings: each section title (H2) and
 * the heading blocks inside it (H3), in order. It follows every edit and move,
 * and choosing an entry puts the cursor in that title or heading.
 */
export function LessonOutline({
  sections,
  className,
}: {
  sections: Section[];
  /** Layout only, such as letting it scroll in the space it is given. */
  className?: string;
}) {
  function jumpTo(id: string) {
    const field = document.getElementById(id);
    field?.scrollIntoView({ block: "center" });
    field?.focus({ preventScroll: true });
  }

  return (
    <Card as="section" aria-labelledby="lesson-outline" className={className}>
      <nav aria-labelledby="lesson-outline">
        <h2 id="lesson-outline" className="mb-2 text-h3">
          Outline
        </h2>
        {sections.length === 0 ? (
          <p className="text-sm text-ink-muted">
            Add a section to start the outline.
          </p>
        ) : (
          <ol className="flex flex-col">
            {sections.map((section, index) => {
              const headings = section.blocks.filter(
                (b) => b.type === "HEADING",
              );
              return (
                <li key={section.id}>
                  <OutlineEntry
                    level="H2"
                    text={section.title}
                    empty={`Untitled section ${index + 1}`}
                    onChoose={() => jumpTo(`field-${section.id}`)}
                  />
                  {headings.length > 0 && (
                    <ol className="ml-3 flex flex-col border-l border-line pl-3">
                      {headings.map((heading) => (
                        <li key={heading.id}>
                          <OutlineEntry
                            level="H3"
                            text={
                              heading.type === "HEADING" ? heading.text : null
                            }
                            empty="Untitled heading"
                            onChoose={() => jumpTo(`field-${heading.id}`)}
                          />
                        </li>
                      ))}
                    </ol>
                  )}
                </li>
              );
            })}
          </ol>
        )}
      </nav>
    </Card>
  );
}

function OutlineEntry({
  level,
  text,
  empty,
  onChoose,
}: {
  level: "H2" | "H3";
  text: string | null | undefined;
  empty: string;
  onChoose: () => void;
}) {
  const title = text?.trim();
  return (
    <button
      type="button"
      onClick={onChoose}
      className="flex min-h-11 w-full items-center gap-2 rounded-md px-2 text-left hover:bg-palm-tint"
    >
      <span className="text-xs font-bold text-ink-muted">{level}</span>
      {title ? (
        <span
          className={level === "H2" ? "font-semibold text-palm" : "text-palm"}
        >
          {title}
        </span>
      ) : (
        // Marked by words as well as the muted colour.
        <span className="text-ink-muted italic">{empty}</span>
      )}
    </button>
  );
}
