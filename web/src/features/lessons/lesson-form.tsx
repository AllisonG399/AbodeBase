"use client";

import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { SelectField } from "@/components/ui/select-field";
import { TextField } from "@/components/ui/text-field";
import { api, ApiError, unwrap } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { useRouter } from "next/navigation";
import { useRef, useState, type SubmitEvent } from "react";
import { type Area, areaLabels } from "./labels";
import { LessonStatus } from "./lesson-status";
import { MAX_SLUG_LENGTH, slugify } from "./slugify";
import { TopicPicker } from "./topic-picker";

type Lesson = components["schemas"]["AdminLessonResponse"];

type Field = "title" | "slug" | "summary" | "area" | "topics";
type FieldErrors = Partial<Record<Field, string[]>>;

const MAX_TITLE_LENGTH = 120;
const MAX_SUMMARY_LENGTH = 160;
const UNREACHABLE = "We couldn't reach AbodeBase. Please try again.";

const statusText: Record<Lesson["status"], string> = {
  DRAFT:
    "Hidden from visitors. Publishing makes it readable at once on its own page, even before it is in a course.",
  PUBLISHED: "Anyone can read it. Saved changes show within a few minutes.",
  ARCHIVED: "Hidden from visitors and from the lesson list.",
};

/** The API names list items "topics[0]"; they all show under the one field. */
function toFieldErrors(errors: Record<string, string[]>): FieldErrors {
  const result: FieldErrors = {};
  for (const [key, messages] of Object.entries(errors)) {
    const field = (key.startsWith("topics") ? "topics" : key) as Field;
    result[field] = [...(result[field] ?? []), ...messages];
  }
  return result;
}

function savedAt(): string {
  return new Date().toLocaleTimeString("en-US", {
    hour: "numeric",
    minute: "2-digit",
  });
}

/**
 * One form for a new lesson and for editing one (admin-lessons.html). A draft
 * can be saved with only a title; the "Ready to publish?" list shows what
 * publishing will need. In milestone 4 saved details go live at once.
 */
export function LessonForm({
  lesson: initial,
  justCreated = false,
}: {
  lesson?: Lesson;
  justCreated?: boolean;
}) {
  const router = useRouter();

  const [lesson, setLesson] = useState(initial);
  const [title, setTitle] = useState(initial?.title ?? "");
  const [slug, setSlug] = useState(initial?.slug ?? "");
  // A new lesson's address follows its title until the admin changes it.
  const [slugEdited, setSlugEdited] = useState(Boolean(initial));
  const [summary, setSummary] = useState(initial?.summary ?? "");
  const [area, setArea] = useState<Area | "">(initial?.area ?? "");
  const [topics, setTopics] = useState(initial?.topics ?? []);

  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState("");
  const [saved, setSaved] = useState(
    justCreated ? "Lesson created. It is a draft, hidden from visitors." : "",
  );
  const [busy, setBusy] = useState(false);

  const titleRef = useRef<HTMLInputElement>(null);
  const slugRef = useRef<HTMLInputElement>(null);
  const summaryRef = useRef<HTMLInputElement>(null);
  const areaRef = useRef<HTMLSelectElement>(null);

  const status = lesson?.status ?? "DRAFT";
  // Locked once published, so links to the lesson keep working.
  const slugLocked = status === "PUBLISHED";

  const ready = [
    { label: "A title", done: Boolean(title.trim()) },
    { label: 'An "In short" sentence', done: Boolean(summary.trim()) },
    { label: "An area", done: Boolean(area) },
  ];

  // Typing in a field clears its error, so a fixed field stops saying it is wrong.
  function clearError(field: Field) {
    setFieldErrors((errors) => ({ ...errors, [field]: undefined }));
  }

  // Shows errors under their fields and moves focus to the first of them.
  function showFieldErrors(errors: FieldErrors) {
    setFieldErrors(errors);

    const first = [
      [errors.title, titleRef],
      [errors.slug, slugRef],
      [errors.summary, summaryRef],
      [errors.area, areaRef],
    ] as const;
    first.find(([messages]) => messages)?.[1].current?.focus();
  }

  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault();

    // A second press while waiting must not save twice.
    if (busy) {
      return;
    }

    // Clear old messages, so a repeated one is announced again.
    setFieldErrors({});
    setFormError("");
    setSaved("");

    // ===== Before sending =====

    const finalSlug = slug.trim() || slugify(title);
    const missing: FieldErrors = {};
    if (!title.trim()) {
      // The address comes from the title, so this one message is enough.
      missing.title = ["Enter a title."];
    } else if (!finalSlug) {
      missing.slug = ["Enter a web address."];
    }
    if (missing.title || missing.slug) {
      showFieldErrors(missing);
      return;
    }

    // ===== Save =====

    setBusy(true);
    const body = {
      title,
      slug: finalSlug,
      summary,
      area: area || undefined,
      topics,
    };

    try {
      if (!lesson) {
        const created = await unwrap(api.POST("/api/admin/lessons", { body }));
        // replace, not push: Back should return to the library, not an empty form.
        router.replace(`/admin/lessons/${created.id}?created=1`);
        return;
      }

      const updated = await unwrap(
        api.PUT("/api/admin/lessons/{id}", {
          params: { path: { id: lesson.id } },
          body,
        }),
      );
      setLesson(updated);
      setSlug(updated.slug);
      setSaved(`Saved at ${savedAt()}.`);
      setBusy(false);
    } catch (error) {
      setBusy(false);

      // A network failure, the API still waking up, or a crash: never show the raw error.
      if (
        !(error instanceof ApiError) ||
        error.status === 0 ||
        error.status >= 500
      ) {
        setFormError(UNREACHABLE);
        return;
      }

      const errors = toFieldErrors(error.fieldErrors);
      if (Object.keys(errors).length > 0) {
        showFieldErrors(errors);
        return;
      }

      // Rules that belong to no one field, such as a web address already used.
      setFormError(error.message);
    }
  }

  return (
    <form noValidate onSubmit={handleSubmit} className="flex flex-col gap-6">
      <div className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-2">
        <h1>{lesson ? "Edit lesson" : "New lesson"}</h1>
        <p role="status" className="font-semibold text-palm">
          {saved}
        </p>
      </div>

      <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_20rem]">
        <div className="flex flex-col gap-6">
          <Card as="section" aria-labelledby="lesson-basics">
            <h2 id="lesson-basics" className="mb-4">
              Basics
            </h2>
            <div className="flex flex-col gap-5">
              <TextField
                ref={titleRef}
                label="Title"
                hint={`Up to ${MAX_TITLE_LENGTH} characters. Phrase it the way a learner would search, such as "How to center a div".`}
                value={title}
                maxLength={MAX_TITLE_LENGTH}
                error={fieldErrors.title}
                onChange={(event) => {
                  setTitle(event.target.value);
                  clearError("title");
                  if (!slugEdited) {
                    setSlug(slugify(event.target.value));
                  }
                }}
              />
              <TextField
                ref={slugRef}
                label="Web address"
                hint={
                  slugLocked
                    ? `Locked because the lesson is published, so links to it keep working. Readers find it at /lessons/${slug}.`
                    : `Readers find it at /lessons/ followed by this. Lowercase letters, numbers and hyphens, filled in from the title until you change it.`
                }
                value={slug}
                maxLength={MAX_SLUG_LENGTH}
                readOnly={slugLocked}
                spellCheck={false}
                autoCapitalize="none"
                autoComplete="off"
                error={fieldErrors.slug}
                onChange={(event) => {
                  setSlug(event.target.value);
                  setSlugEdited(true);
                  clearError("slug");
                }}
              />
              <TextField
                ref={summaryRef}
                label="In short"
                hint={`One sentence readers see first, and on the lesson card. ${summary.length} of ${MAX_SUMMARY_LENGTH} characters.`}
                value={summary}
                maxLength={MAX_SUMMARY_LENGTH}
                error={fieldErrors.summary}
                onChange={(event) => {
                  setSummary(event.target.value);
                  clearError("summary");
                }}
              />
            </div>
          </Card>

          <Card as="section" aria-labelledby="lesson-place">
            <h2 id="lesson-place" className="mb-4">
              Where it belongs
            </h2>
            <div className="flex flex-col gap-5">
              <SelectField
                ref={areaRef}
                label="Area"
                value={area}
                error={fieldErrors.area}
                onChange={(event) => {
                  setArea(event.target.value as Area | "");
                  clearError("area");
                }}
              >
                <option value="">Choose an area</option>
                {Object.entries(areaLabels).map(([value, label]) => (
                  <option key={value} value={value}>
                    {label}
                  </option>
                ))}
              </SelectField>
              <TopicPicker
                topics={topics}
                onChange={(next) => {
                  setTopics(next);
                  clearError("topics");
                }}
                error={fieldErrors.topics}
              />
            </div>
          </Card>

          <Card as="section" tone="sand" aria-labelledby="lesson-content">
            <h2 id="lesson-content" className="mb-2">
              Lesson content
            </h2>
            <p>
              Sections, text, code and the other blocks are written in the
              lesson editor, which comes next. Until then the public page shows
              the title, the &ldquo;In short&rdquo; sentence, the area and the
              languages, with a note that the full lesson is coming.
            </p>
          </Card>
        </div>

        <Card as="aside" aria-labelledby="lesson-status">
          <h2 id="lesson-status" className="mb-3 text-h3">
            Status
          </h2>
          <div className="flex flex-col gap-4">
            <p>
              <LessonStatus status={status} />
            </p>
            <p className="text-sm text-ink-muted">{statusText[status]}</p>

            {status === "DRAFT" && (
              <div>
                <h3 className="mb-2 font-sans text-base font-bold">
                  Ready to publish?
                </h3>
                <ul className="flex flex-col gap-1">
                  {ready.map((item) => (
                    <li key={item.label} className="flex gap-2">
                      {/* A tick or a cross as well as the words, never color alone. */}
                      <span
                        aria-hidden="true"
                        className={item.done ? "text-palm" : "text-terracotta"}
                      >
                        {item.done ? "✓" : "✗"}
                      </span>
                      <span>
                        {item.label}
                        <span className="sr-only">
                          {item.done ? ", done" : ", missing"}
                        </span>
                      </span>
                    </li>
                  ))}
                </ul>
              </div>
            )}

            {/* Always on the page, so screen readers announce it when the text changes. */}
            <p
              role="alert"
              className="flex gap-1.5 text-sm text-terracotta empty:hidden"
            >
              {formError && (
                <>
                  <span aria-hidden="true" className="font-bold">
                    !
                  </span>
                  <span>{formError}</span>
                </>
              )}
            </p>

            {/* aria-disabled, not disabled, so keyboard focus stays on the button. */}
            <Button
              type="submit"
              className="w-full"
              aria-disabled={busy || undefined}
            >
              {busy
                ? "Saving…"
                : status === "DRAFT"
                  ? "Save draft"
                  : "Save changes"}
            </Button>
          </div>
        </Card>
      </div>
    </form>
  );
}
