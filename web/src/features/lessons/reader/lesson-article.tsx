import type { ReactNode } from "react";
import { Card } from "@/components/ui/card";
import { Tag } from "@/components/ui/tag";
import { cx } from "@/lib/cx";
import { areaLabels, type Area } from "../labels";
import { LessonBody, type PublishedDocument } from "./lesson-body";
import { LessonOutline } from "./lesson-outline";
import { VocabularyList, type VocabularyWord } from "./vocabulary-list";

/**
 * A lesson as readers see it: the summary first, then "On this page" and the
 * vocabulary (beside the lesson on wide screens, left and right, and above it
 * on smaller ones), then the sections. Used by the public lesson page and by
 * the admin's preview, so both always match.
 */
export function LessonArticle({
  title,
  summary,
  area,
  topics,
  dateLine,
  content,
}: {
  title: string;
  summary?: string | null;
  area?: Area | null;
  /** The names of its languages and tools. */
  topics: string[];
  /** Such as "Updated Dec 28, 2026". */
  dateLine: ReactNode;
  content: PublishedDocument;
}) {
  const words = keyWords(content);

  return (
    // Without key words, as wide as the outline and the sections together
    // (16rem + 1.5rem gap + 48rem), so the title card's edges line up with the
    // row below it. With them, the vocabulary fills the page's width.
    <article
      className={cx(
        "flex flex-col gap-6",
        !words.length && "xl:max-w-[65.5rem]",
      )}
    >
      <Card as="header" tone="palm" className="flex flex-col gap-3">
        <p className="text-sm font-semibold text-ink-muted">
          {area && <>{areaLabels[area]} · </>}
          {dateLine}
        </p>
        {/* The words keep a comfortable reading width inside the wider card. */}
        <h1 className="max-w-3xl">{title}</h1>
        {summary && (
          <p className="max-w-3xl text-lg">
            <strong>In short:</strong> {summary}
          </p>
        )}
        {topics.length > 0 && (
          <div className="flex flex-col gap-1.5">
            <h2 className="text-sm font-bold text-ink-muted">
              Languages and tools
            </h2>
            <ul className="flex flex-wrap gap-1.5">
              {topics.map((topic) => (
                <li key={topic}>
                  {/* Sand, not palm: a tag on its own tint would disappear. */}
                  <Tag tone="sand">{topic}</Tag>
                </li>
              ))}
            </ul>
          </div>
        )}
      </Card>

      {words.length > 0 ? (
        // The vocabulary comes before the lesson in reading order, as on
        // phones, and moves to the right-hand column from 1280 px.
        <div className="grid items-start gap-6 xl:grid-cols-[13rem_minmax(0,1fr)_15rem]">
          <LessonOutline content={content} />
          <VocabularyList
            words={words}
            className="xl:sticky xl:top-6 xl:col-start-3 xl:row-start-1"
          />
          <div className="min-w-0 xl:col-start-2 xl:row-start-1">
            <LessonBody content={content} />
          </div>
        </div>
      ) : (
        <div className="grid items-start gap-6 xl:grid-cols-[16rem_minmax(0,48rem)]">
          <LessonOutline content={content} />
          <LessonBody content={content} />
        </div>
      )}
    </article>
  );
}

/** Every key word in the lesson, in the order it comes in the sections. */
function keyWords(content: PublishedDocument): VocabularyWord[] {
  return content.sections.flatMap((section) =>
    section.blocks.flatMap((block) =>
      block.type === "KEY_WORD"
        ? [{ id: block.id, term: block.term, definition: block.definition }]
        : [],
    ),
  );
}
