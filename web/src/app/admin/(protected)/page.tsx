import type { Metadata } from "next";
import { EmptyState } from "@/components/ui/empty-state";
import { requireAdmin } from "@/features/auth/session";
import { LogoutButton } from "@/features/auth/logout-button";

export const metadata: Metadata = {
  title: "Admin",
};

/** The admin's home at /admin. A placeholder until the course screens arrive. */
export default async function AdminHomePage() {
  // Checked here as well as in the layout: see the layout's comment.
  const admin = await requireAdmin();

  return (
    <div className="mx-auto flex w-full max-w-page flex-col gap-6 px-gutter py-8 md:py-12">
      <div className="flex flex-col gap-2">
        <h1>Admin</h1>
        <p className="text-ink-muted">Signed in as {admin.username}.</p>
        <LogoutButton />
      </div>

      <EmptyState as="h2" title="Nothing to manage yet">
        <p>
          Courses, lessons and articles will appear here as each one is built.
        </p>
      </EmptyState>
    </div>
  );
}
