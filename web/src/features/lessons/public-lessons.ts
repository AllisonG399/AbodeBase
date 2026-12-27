// Reads of published lessons for the public pages, on the server only.
import "server-only";

import { publicApi } from "@/lib/api/public";

/**
 * One published lesson, or null when there is none at this address. The API
 * answers 400 for drafts, archived and unknown lessons alike, so a draft's
 * address shows the same "not found" page as one that never existed.
 */
export async function getPublishedLesson(slug: string) {
  const { data, response } = await publicApi().GET("/api/lessons/{slug}", {
    params: { path: { slug } },
  });

  if (response.status === 400) {
    return null;
  }
  if (!response.ok || !data) {
    throw new Error(`Loading a lesson failed with status ${response.status}.`);
  }

  return data;
}
