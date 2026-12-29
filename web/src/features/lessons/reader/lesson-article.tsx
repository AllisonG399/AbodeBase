import type { ReactNode } from "react";
import { Card } from "@/components/ui/card";
import { Tag } from "@/components/ui/tag";
import { areaLabels, type Area } from "../labels";
import { LessonBody, type PublishedDocument } from "./lesson-body";
import { LessonOutline } from "./lesson-outline";

/**
 * A lesson as readers see it: the summary first, then "On this page" (beside
 * the lesson on wide screens, above it on phones), then the sections. Used by
 * the public lesson page and by the admin's preview, so both always match.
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
  return (
    // As wide as the outline and the sections together (16rem + 1.5rem gap +
    // 48rem), so the title card's edges line up with the row below it.
    <article className="flex flex-col gap-6 xl:max-w-[65.5rem]">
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

      <div className="grid items-start gap-6 xl:grid-cols-[16rem_minmax(0,48rem)]">
        <LessonOutline content={content} />
        <LessonBody content={content} />
      </div>
    </article>
  );
}
