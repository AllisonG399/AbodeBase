import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { formatDate } from "@/features/lessons/labels";
import { getPublishedLesson } from "@/features/lessons/public-lessons";
import { LessonArticle } from "@/features/lessons/reader/lesson-article";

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

      <LessonArticle
        title={lesson.title}
        summary={lesson.summary}
        area={lesson.area}
        topics={lesson.topics.map((topic) => topic.name)}
        dateLine={<>Updated {formatDate(lesson.updatedAt)}</>}
        content={lesson.content}
      />
    </div>
  );
}
