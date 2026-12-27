"use client";

import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";
import { SelectField } from "@/components/ui/select-field";
import { areaSlug, type LearnView, learnHref } from "./learn-view";

/**
 * "Language or tool" and "Sort by" for the lesson list. A choice applies at
 * once by changing the address. Without JavaScript it is a plain form with a
 * "Show lessons" button.
 */
export function LearnOptions({
  view,
  topics,
}: {
  view: LearnView;
  topics: { name: string; slug: string }[];
}) {
  const router = useRouter();

  return (
    <form
      action="/lessons"
      className="flex flex-wrap items-end gap-4"
      onSubmit={(event) => event.preventDefault()}
    >
      {view.area && (
        <input type="hidden" name="area" value={areaSlug(view.area)} />
      )}

      {topics.length > 0 && (
        <SelectField
          label="Language or tool"
          name="topic"
          value={view.topic ?? ""}
          className="w-full md:w-56"
          onChange={(event) =>
            router.push(
              learnHref({
                ...view,
                topic: event.target.value || undefined,
                page: 0,
              }),
              { scroll: false },
            )
          }
        >
          <option value="">Any</option>
          {topics.map((topic) => (
            <option key={topic.slug} value={topic.slug}>
              {topic.name}
            </option>
          ))}
        </SelectField>
      )}

      <SelectField
        label="Sort by"
        name="sort"
        value={view.sort === "TITLE" ? "a-z" : ""}
        className="w-full md:w-44"
        onChange={(event) =>
          router.push(
            learnHref({
              ...view,
              sort: event.target.value === "a-z" ? "TITLE" : "NEWEST",
              page: 0,
            }),
            { scroll: false },
          )
        }
      >
        <option value="">Newest</option>
        <option value="a-z">A to Z</option>
      </SelectField>

      <noscript>
        <Button type="submit" variant="plain">
          Show lessons
        </Button>
      </noscript>
    </form>
  );
}
