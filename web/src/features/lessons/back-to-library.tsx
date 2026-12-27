import Link from "next/link";

/** The "All lessons" link above the lesson form. */
export function BackToLibrary() {
  return (
    <Link
      href="/admin/lessons"
      className="inline-flex min-h-11 items-center gap-1.5 self-start font-bold text-palm underline"
    >
      <span aria-hidden="true">←</span>
      All lessons
    </Link>
  );
}
