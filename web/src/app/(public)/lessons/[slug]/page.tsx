import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { Card } from "@/components/ui/card";
import { Tag } from "@/components/ui/tag";
import { areaLabels, formatDate } from "@/features/lessons/labels";
import { getPublishedLesson } from "@/features/lessons/public-lessons";
import { LessonBody } from "@/features/lessons/reader/lesson-body";
import { LessonOutline } from "@/features/lessons/reader/lesson-outline";

// Kept for a few minutes, then asked for again (lib/api/public.ts).
export const revalidate = 300;

export async function generateMetadata(
  props: PageProps<"/lessons/[slug]">,
): Promise<Metadata> {
  const { slug } = await props.params;
  const lesson = await getPublishedLesson(slug);

  // The same request as the page's, so Next.js sends it only once.
  return lesson
    ? { title: lesson.title, description: lesson.summary ?? undefined }
    : { title: "Page not found" };
}

/**
 * A published lesson on its own page (ADR-0015), readable without an account.
 * Drafts and archived lessons show "not found". Everything here is the
 * published copy (ADR-0006): the summary first, then "On this page" (beside
 * the lesson on wide screens, above it on phones), then the sections.
 */
export default async function LessonPage(props: PageProps<"/lessons/[slug]">) {
  const { slug } = await props.params;
  const lesson = await getPublishedLesson(slug);

  if (!lesson) {
    notFound();
  }

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-4 px-gutter py-8 md:py-12">
      <Link
        href="/lessons"
        className="inline-flex min-h-11 items-center gap-1.5 self-start font-bold text-palm underline"
      >
        <span aria-hidden="true">←</span>
        All lessons
      </Link>

      <article className="flex flex-col gap-6">
        <Card as="header" tone="palm" className="flex max-w-3xl flex-col gap-3">
          <p className="text-sm font-semibold text-ink-muted">
            {lesson.area && <>{areaLabels[lesson.area]} · </>}
            Updated {formatDate(lesson.updatedAt)}
          </p>
          <h1>{lesson.title}</h1>
          {lesson.summary && (
            <p className="text-lg">
              <strong>In short:</strong> {lesson.summary}
            </p>
          )}
          {lesson.topics.length > 0 && (
            <div className="flex flex-col gap-1.5">
              <h2 className="text-sm font-bold text-ink-muted">
                Languages and tools
              </h2>
              <ul className="flex flex-wrap gap-1.5">
                {lesson.topics.map((topic) => (
                  <li key={topic.slug}>
                    {/* Sand, not palm: a tag on its own tint would disappear. */}
                    <Tag tone="sand">{topic.name}</Tag>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </Card>

        <div className="grid items-start gap-6 xl:grid-cols-[16rem_minmax(0,48rem)]">
          <LessonOutline content={lesson.content} />
          <LessonBody content={lesson.content} />
        </div>
      </article>
    </div>
  );
}
