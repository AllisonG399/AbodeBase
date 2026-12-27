// What the public lesson list shows, kept in its address
// (/lessons?area=back-end&topic=java&sort=a-z&page=1), so Back, a reload and a
// shared link all keep it. Used on the server and in the browser.
import type { Area } from "./labels";

export type LessonSort = "NEWEST" | "TITLE";

/** The area, language or tool, order and page the list shows. */
export type LearnView = {
  area?: Area;
  topic?: string;
  sort: LessonSort;
  page: number;
};

type Query = Record<string, string | string[] | undefined>;

/** FRONT_END in the API is front-end in addresses, which read better. */
export function areaSlug(area: Area): string {
  return area.toLowerCase().replaceAll("_", "-");
}

/**
 * Reads a view from the address. Only areas and topics that published lessons
 * use are accepted; anything else is ignored and shows everything, so an old
 * or mistyped link is never an error page.
 */
export function readLearnView(
  query: Query,
  filters: { areas: Area[]; topics: { slug: string }[] },
): LearnView {
  const area = filters.areas.find((a) => areaSlug(a) === query.area);
  const topic = filters.topics.find((t) => t.slug === query.topic)?.slug;
  const sort: LessonSort = query.sort === "a-z" ? "TITLE" : "NEWEST";
  const page = Math.max(0, Math.floor(Number(query.page)) || 0);

  return { area, topic, sort, page };
}

/** The list's address for a view, leaving out anything at its default. */
export function learnHref({ area, topic, sort, page }: LearnView): string {
  const query = new URLSearchParams();
  if (area) query.set("area", areaSlug(area));
  if (topic) query.set("topic", topic);
  if (sort === "TITLE") query.set("sort", "a-z");
  if (page > 0) query.set("page", String(page));

  const text = query.toString();
  return text ? `/lessons?${text}` : "/lessons";
}
