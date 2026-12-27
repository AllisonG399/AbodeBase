// What the lesson library shows, kept in its address (?status=&q=&page=), so the
// back button, a reload and a bookmark all keep the view. Used on the server and
// in the browser, so it holds no API calls.
import { type LessonStatus, statusLabels } from "./labels";

/** The longest search the API accepts: the longest title. */
export const MAX_SEARCH_LENGTH = 120;

/** The page, and an optional status and title search. */
export type LibraryView = {
  page: number;
  status?: LessonStatus;
  q?: string;
};

type Query = Record<string, string | string[] | undefined>;

/**
 * Reads a view from the address. Anything unknown or malformed is ignored and
 * shows everything, so a mistyped address is never an error page.
 */
export function readLibraryView(query: Query): LibraryView {
  const page = Math.max(0, Math.floor(Number(query.page)) || 0);

  const status = Object.hasOwn(statusLabels, String(query.status))
    ? (query.status as LessonStatus)
    : undefined;

  const q =
    typeof query.q === "string"
      ? query.q.trim().slice(0, MAX_SEARCH_LENGTH) || undefined
      : undefined;

  return { page, status, q };
}

/** The library's address for a view, leaving out anything at its default. */
export function libraryHref({ page, status, q }: LibraryView): string {
  const query = new URLSearchParams();
  if (status) query.set("status", status);
  if (q) query.set("q", q);
  if (page > 0) query.set("page", String(page));

  const text = query.toString();
  return text ? `/admin/lessons?${text}` : "/admin/lessons";
}
