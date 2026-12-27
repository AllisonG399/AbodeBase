import type { Metadata } from "next";
import Link from "next/link";
import { Card } from "@/components/ui/card";
import { requireAdmin } from "@/features/auth/session";

export const metadata: Metadata = {
  title: "Admin",
};

/** The admin's home at /admin: a welcome and the way to each part of the site. */
export default async function AdminHomePage() {
  // Checked here as well as in the layout: see the layout's comment.
  const admin = await requireAdmin();

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-gutter py-8 md:py-12">
      <div className="flex flex-col gap-2">
        <h1>Admin</h1>
        <p className="text-ink-muted">Signed in as {admin.username}.</p>
      </div>

      <Card
        as="section"
        aria-labelledby="lessons-heading"
        className="flex flex-col gap-3"
      >
        <h2 id="lessons-heading">Lessons</h2>
        <p>Write lessons, then publish them so anyone can read them.</p>
        <p>
          <Link
            href="/admin/lessons"
            className="inline-flex min-h-11 items-center font-bold text-palm underline"
          >
            Go to the lesson library
          </Link>
        </p>
      </Card>
    </div>
  );
}
