import Link from "next/link";
import { Tag } from "@/components/ui/tag";
import type { components } from "@/lib/api/schema";
import { cx } from "@/lib/cx";
import { areaLabels, formatDate } from "./labels";

type Lesson = components["schemas"]["PublicLessonResponse"];

const plural = (n: number, one: string, many: string) =>
  n === 1 ? `1 ${one}` : `${n} ${many}`;

/** "4 sections, 3 key words, a quiz": what the lesson holds. */
export function whatIsInside(lesson: Lesson): string {
  const parts = [plural(lesson.sectionCount, "section", "sections")];
  if (lesson.keyWordCount > 0) {
    parts.push(plural(lesson.keyWordCount, "key word", "key words"));
  }
  if (lesson.quizCount > 0) {
    parts.push(
      lesson.quizCount === 1 ? "a quiz" : `${lesson.quizCount} quizzes`,
    );
  }
  return parts.join(", ");
}

/**
 * The newest published lessons, newest first: the first one across the whole
 * row, the next ones beneath it. Each card says it is a lesson in words, so
 * courses, articles and flashcard sets can join the list later (milestones
 * 7, 8 and 10) without relying on color.
 */
export function NewestLessons({ lessons }: { lessons: Lesson[] }) {
  return (
    <ul className="grid gap-4 md:grid-cols-3">
      {lessons.map((lesson, index) => (
        <li key={lesson.slug} className={cx(index === 0 && "md:col-span-3")}>
          <NewLessonCard lesson={lesson} featured={index === 0} />
        </li>
      ))}
    </ul>
  );
}

function NewLessonCard({
  lesson,
  featured,
}: {
  lesson: Lesson;
  featured: boolean;
}) {
  return (
    // The title's link is stretched over the card, so the whole card is one
    // target, while a screen reader hears only the title.
    <article
      className={cx(
        "relative flex h-full flex-col gap-2 rounded-xl border border-line p-5 shadow-card hover:border-sand-line",
        featured
          ? "bg-linear-to-r from-surface from-60% to-palm-tint md:p-7"
          : "bg-surface",
      )}
    >
      <p className="flex flex-wrap items-center gap-x-3 gap-y-1 text-sm">
        <Tag>Lesson</Tag>
        {lesson.area && (
          <span className="text-ink-muted">{areaLabels[lesson.area]}</span>
        )}
      </p>
      <h3 className={cx(featured && "text-h2")}>
        <Link
          href={`/lessons/${lesson.slug}`}
          className="text-ink underline after:absolute after:inset-0 after:content-['']"
        >
          {lesson.title}
        </Link>
      </h3>
      {lesson.summary && (
        <p className={cx("max-w-prose", featured && "text-lg")}>
          {lesson.summary}
        </p>
      )}
      <p className="text-sm font-bold text-palm">{whatIsInside(lesson)}</p>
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
        Added {formatDate(lesson.publishedAt)}
      </p>
    </article>
  );
}
