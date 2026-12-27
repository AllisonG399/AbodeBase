// The admin's lesson reads, on the server only (they carry the admin's cookie).
import "server-only";

import { serverApi } from "@/lib/api/server";
import type { LibraryView } from "./library-view";

/** How many lessons one page of the library shows. */
export const LESSONS_PER_PAGE = 20;

/** One page of lessons for the admin, newest change first. */
export async function listAdminLessons({ page, status, q }: LibraryView) {
  const api = await serverApi();
  const { data, response } = await api.GET("/api/admin/lessons", {
    params: { query: { page, size: LESSONS_PER_PAGE, status, q } },
  });

  // requireAdmin() has already run, so anything but success is a real fault:
  // error.tsx shows a friendly page.
  if (!response.ok || !data) {
    throw new Error(`Loading lessons failed with status ${response.status}.`);
  }

  return data;
}

/** How many lessons each status holds, for the filter links. */
export async function countAdminLessons() {
  const api = await serverApi();
  const { data, response } = await api.GET("/api/admin/lessons/counts");

  if (!response.ok || !data) {
    throw new Error(`Counting lessons failed with status ${response.status}.`);
  }

  return data;
}
