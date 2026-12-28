import type { Metadata } from "next";
import Link from "next/link";
import { notFound } from "next/navigation";
import { buttonClasses } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { requireAdmin } from "@/features/auth/session";
import {
  getAdminLesson,
  getLessonContent,
} from "@/features/lessons/admin-lessons";
import { toPreview } from "@/features/lessons/editor/preview-document";
import { LessonArticle } from "@/features/lessons/reader/lesson-article";

export const metadata: Metadata = {
  title: "Preview",
};

/**
 * /admin/lessons/{id}/preview: the saved draft, drawn by the same components
 * readers get, before anyone else can see it. The Preview button saves
 * everything first, so this is exactly what publishing would show.
 */
export default async function LessonPreviewPage(
  props: PageProps<"/admin/lessons/[id]/preview">,
) {
  // Checked here as well as in the layout: see the layout's comment.
  await requireAdmin();

  const { id } = await props.params;
  const lesson = await getAdminLesson(id);
  if (!lesson) {
    notFound();
  }
  const content = await getLessonContent(lesson.id);

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-4 px-gutter py-8 md:py-12">
      {/* As wide as the lesson below it (see LessonArticle). */}
      <Card
        as="section"
        tone="sand"
        aria-label="Preview"
        className="flex flex-wrap items-center justify-between gap-3 xl:max-w-[65.5rem]"
      >
        <p>
          <strong>Preview.</strong> The saved draft, as readers will see it.{" "}
          {lesson.status === "PUBLISHED"
            ? "Readers still see the last published version until you publish changes."
            : "Readers can't see it until you publish it."}
        </p>
        <Link
          href={`/admin/lessons/${lesson.id}`}
          className={buttonClasses("plain")}
        >
          Back to editing
        </Link>
      </Card>

      <LessonArticle
        title={lesson.title}
        summary={lesson.summary}
        area={lesson.area}
        topics={lesson.topics}
        dateLine="Draft"
        content={toPreview(content.sections)}
      />
    </div>
  );
}
