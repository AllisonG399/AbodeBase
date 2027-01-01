// Reads of published lessons for the public pages, on the server only.
import "server-only";

import { publicApi } from "@/lib/api/public";
import type { LearnView } from "./learn-view";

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

/** How many lessons one page of the public list shows: the API's most. */
export const PUBLIC_LESSONS_PER_PAGE = 50;

/** One page of published lessons, filtered and ordered as the view says. */
export async function listPublishedLessons({
  area,
  topic,
  sort,
  page,
}: LearnView) {
  const { data, response } = await publicApi().GET("/api/lessons", {
    params: {
      query: { area, topic, sort, page, size: PUBLIC_LESSONS_PER_PAGE },
    },
  });

  if (!response.ok || !data) {
    throw new Error(`Loading lessons failed with status ${response.status}.`);
  }

  return data;
}

/** The newest published lessons, for the home page. */
export async function listNewestLessons(count: number) {
  const { data, response } = await publicApi().GET("/api/lessons", {
    params: { query: { sort: "NEWEST", page: 0, size: count } },
  });

  if (!response.ok || !data) {
    throw new Error(`Loading lessons failed with status ${response.status}.`);
  }

  return data.items;
}

/** The areas and languages and tools that published lessons use. */
export async function getLessonFilters() {
  const { data, response } = await publicApi().GET("/api/lessons/filters");

  if (!response.ok || !data) {
    throw new Error(
      `Loading lesson filters failed with status ${response.status}.`,
    );
  }

  return data;
}
