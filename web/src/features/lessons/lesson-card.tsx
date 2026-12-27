import Link from "next/link";
import { Card } from "@/components/ui/card";
import { Tag } from "@/components/ui/tag";
import type { components } from "@/lib/api/schema";
import { areaLabels, formatDate } from "./labels";

type Lesson = components["schemas"]["PublicLessonResponse"];

/**
 * One lesson in the public list: area, title, "In short", languages and tools,
 * and when it was updated. The title's link is stretched over the whole card,
 * so the card is one big target, but a screen reader hears only the title.
 */
export function LessonCard({ lesson }: { lesson: Lesson }) {
  return (
    <Card as="article" className="relative flex h-full flex-col gap-2">
      {lesson.area && (
        <p className="text-sm font-semibold text-ink-muted">
          {areaLabels[lesson.area]}
        </p>
      )}
      <h3>
        <Link
          href={`/lessons/${lesson.slug}`}
          className="text-ink underline after:absolute after:inset-0 after:content-['']"
        >
          {lesson.title}
        </Link>
      </h3>
      {lesson.summary && <p className="text-ink-muted">{lesson.summary}</p>}
      {lesson.topics.length > 0 && (
        <ul aria-label="Languages and tools" className="flex flex-wrap gap-1.5">
          {lesson.topics.map((topic) => (
            <li key={topic.slug}>
              <Tag>{topic.name}</Tag>
            </li>
          ))}
        </ul>
      )}
      {/* mt-auto keeps the dates in line along a row of cards. */}
      <p className="mt-auto pt-2 text-sm text-ink-muted">
        Lesson · Updated {formatDate(lesson.updatedAt)}
      </p>
    </Card>
  );
}
