import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { requireAdmin } from "@/features/auth/session";
import {
  getAdminLesson,
  getLessonContent,
} from "@/features/lessons/admin-lessons";
import { BackToLibrary } from "@/features/lessons/back-to-library";
import { LessonForm, type LessonNotice } from "@/features/lessons/lesson-form";

const notices: LessonNotice[] = ["created"];

export const metadata: Metadata = {
  title: "Edit lesson",
};

/**
 * /admin/lessons/{id}: the lesson form, filled in. ?done=created is added
 * right after a new lesson is first saved, so the form can say so.
 */
export default async function EditLessonPage(
  props: PageProps<"/admin/lessons/[id]">,
) {
  // Checked here as well as in the layout: see the layout's comment.
  await requireAdmin();

  const { id } = await props.params;
  const query = await props.searchParams;
  const lesson = await getAdminLesson(id);

  if (!lesson) {
    notFound();
  }
  const content = await getLessonContent(lesson.id);

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-4 px-gutter py-8 md:py-12">
      <BackToLibrary />
      {/* key: a different lesson starts a fresh form, never one with the last lesson's typing. */}
      <LessonForm
        key={lesson.id}
        lesson={lesson}
        content={content}
        notice={notices.find((notice) => notice === query.done)}
      />
    </div>
  );
}
