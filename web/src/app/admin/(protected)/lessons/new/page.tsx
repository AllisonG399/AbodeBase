import type { Metadata } from "next";
import { requireAdmin } from "@/features/auth/session";
import { BackToLibrary } from "@/features/lessons/back-to-library";
import { LessonForm } from "@/features/lessons/lesson-form";

export const metadata: Metadata = {
  title: "New lesson",
};

/** /admin/lessons/new: an empty lesson form. Saving creates a draft. */
export default async function NewLessonPage() {
  // Checked here as well as in the layout: see the layout's comment.
  await requireAdmin();

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-4 px-gutter py-8 md:py-12">
      <BackToLibrary />
      <LessonForm />
    </div>
  );
}
