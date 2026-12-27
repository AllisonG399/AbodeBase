"use client";

import { useRouter } from "next/navigation";
import { useEffect, useRef } from "react";
import { TextField } from "@/components/ui/text-field";
import {
  type LibraryView,
  MAX_SEARCH_LENGTH,
  libraryHref,
} from "./library-view";

/** How long typing must pause before the list is asked for again. */
const WAIT_MS = 300;

/**
 * "Find a lesson": narrows the library by title as the admin types, by putting
 * the words in the address (?q=), so the server page reads them. Enter
 * searches at once. replace(), not push(), so each letter typed does not add
 * a step to the back button.
 */
export function LessonSearch({ view }: { view: LibraryView }) {
  const router = useRouter();
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  // A search still waiting when the page is left is dropped.
  useEffect(() => () => clearTimeout(timer.current), []);

  // Keeps the status, and starts again at the first page.
  function show(q: string) {
    router.replace(libraryHref({ ...view, q: q.trim(), page: 0 }), {
      scroll: false,
    });
  }

  return (
    <form
      role="search"
      action="/admin/lessons"
      className="w-full md:w-80"
      onSubmit={(event) => {
        event.preventDefault();
        clearTimeout(timer.current);
        show(new FormData(event.currentTarget).get("q")?.toString() ?? "");
      }}
    >
      {view.status && <input type="hidden" name="status" value={view.status} />}
      <TextField
        label="Find a lesson"
        type="text"
        enterKeyHint="search"
        name="q"
        defaultValue={view.q}
        maxLength={MAX_SEARCH_LENGTH}
        autoComplete="off"
        onChange={(event) => {
          const q = event.currentTarget.value;
          clearTimeout(timer.current);
          timer.current = setTimeout(() => show(q), WAIT_MS);
        }}
      />
    </form>
  );
}
