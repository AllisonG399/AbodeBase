"use client";

import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { SelectField } from "@/components/ui/select-field";
import { TextField } from "@/components/ui/text-field";
import { api, ApiError, unwrap } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { useRouter } from "next/navigation";
import { useRef, useState, type SubmitEvent } from "react";
import { type Area, areaLabels, type LessonStatus as Status } from "./labels";
import { ContentEditor } from "./editor/content-editor";
import { contentChecks } from "./editor/content-checks";
import { saveContentNow } from "./editor/content-saves";
import { LessonOutline } from "./editor/lesson-outline";
import { LessonStatus } from "./lesson-status";
import { MAX_SLUG_LENGTH, slugify } from "./slugify";
import { TopicPicker } from "./topic-picker";

type Lesson = components["schemas"]["AdminLessonResponse"];
type LessonContent = components["schemas"]["LessonContentResponse"];

type Field = "title" | "slug" | "summary" | "area" | "topics";
type FieldErrors = Partial<Record<Field, string[]>>;

const MAX_TITLE_LENGTH = 120;
const MAX_SUMMARY_LENGTH = 160;
const UNREACHABLE = "We couldn't reach AbodeBase. Please try again.";

/** What the admin can do: save the details, or save and change the status. */
type Action =
  "save" | "publish" | "unpublish" | "archive" | "restore" | "preview";
type StatusAction = Exclude<Action, "save" | "preview">;

/**
 * Set right after a new lesson's first save, so its edit page can say so.
 * A new lesson can't be published yet: it has no sections until it is saved.
 */
export type LessonNotice = "created";

const newStatus: Record<StatusAction, Status> = {
  publish: "PUBLISHED",
  unpublish: "DRAFT",
  archive: "ARCHIVED",
  restore: "DRAFT",
};

const doneText: Record<StatusAction | LessonNotice, string> = {
  created: "Lesson created. It is a draft, hidden from visitors.",
  publish: "Published. Anyone can read it within a few minutes.",
  unpublish:
    "Unpublished. It is a draft again; visitors stop seeing it within a few minutes.",
  archive: "Archived. Visitors stop seeing it within a few minutes.",
  restore: "Restored as a draft.",
};

const busyText: Record<Action, string> = {
  save: "Saving…",
  publish: "Publishing…",
  preview: "Opening preview…",
  unpublish: "Unpublishing…",
  archive: "Archiving…",
  restore: "Restoring…",
};

// The two that take a lesson away from readers are confirmed first.
const confirmText: Record<
  "unpublish" | "archive",
  { title: string; body: string; button: string }
> = {
  unpublish: {
    title: "Unpublish this lesson?",
    body: "Visitors stop seeing it within a few minutes. It becomes a draft you can publish again.",
    button: "Unpublish",
  },
  archive: {
    title: "Archive this lesson?",
    body: "It leaves the site for visitors within a few minutes. You can restore it as a draft later.",
    button: "Archive",
  },
};

const statusText: Record<Status, string> = {
  DRAFT:
    "Hidden from visitors. Publishing makes it readable at once on its own page, even before it is in a course.",
  PUBLISHED:
    "Anyone can read it. Saved changes stay hidden from visitors until you publish them.",
  ARCHIVED: "Hidden from visitors. Restore it as a draft to publish it again.",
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
 * publishing will need. Saved details of a published lesson reach visitors
 * only when the admin presses "Publish changes" (ADR-0006).
 */
export function LessonForm({
  lesson: initial,
  content,
  notice,
}: {
  lesson?: Lesson;
  /** The draft sections and blocks; only an existing lesson has them. */
  content?: LessonContent;
  notice?: LessonNotice;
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
  const [saved, setSaved] = useState(notice ? doneText[notice] : "");
  // The action being sent, so only its button says "…ing".
  const [pending, setPending] = useState<Action | null>(null);
  const [asking, setAsking] = useState<"unpublish" | "archive" | null>(null);

  const titleRef = useRef<HTMLInputElement>(null);
  const slugRef = useRef<HTMLInputElement>(null);
  const summaryRef = useRef<HTMLInputElement>(null);
  const areaRef = useRef<HTMLSelectElement>(null);
  // Focus moves here after a status change, because the pressed button is gone.
  const statusRef = useRef<HTMLHeadingElement>(null);

  const status = lesson?.status ?? "DRAFT";
  // Locked once published, so links to the lesson keep working.
  const slugLocked = status === "PUBLISHED";

  // The draft sections and blocks, written in the content editor and read by
  // the outline and the checks beside it.
  const [sections, setSections] = useState(content?.sections ?? []);

  const ready = [
    { label: "A title", done: Boolean(title.trim()) },
    { label: 'An "In short" sentence', done: Boolean(summary.trim()) },
    { label: "An area", done: Boolean(area) },
    // A new lesson has no content yet; it is added after the first save.
    ...(lesson ? contentChecks(sections) : []),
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

  // What must be filled in before sending. Publishing also needs "In short" and an area.
  function missingFields(publishing: boolean): FieldErrors {
    const missing: FieldErrors = {};
    if (!title.trim()) {
      // The address comes from the title, so this one message is enough.
      missing.title = ["Enter a title."];
    } else if (!(slug.trim() || slugify(title))) {
      missing.slug = ["Enter a web address."];
    }
    if (publishing && !summary.trim()) {
      missing.summary = ['Write one sentence for "In short".'];
    }
    if (publishing && !area) {
      missing.area = ["Choose an area."];
    }
    return missing;
  }

  function showError(error: unknown) {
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

  /**
   * Saves the details (for save and publish), then changes the status (for
   * everything but save). Unpublish, archive and restore change only the
   * status, so the API's rules about details never block taking a lesson down.
   */
  async function run(action: Action) {
    // A second press while waiting must not send twice.
    if (pending) {
      return;
    }

    // Clear old messages, so a repeated one is announced again.
    setFieldErrors({});
    setFormError("");
    setSaved("");

    const saving =
      action === "save" || action === "publish" || action === "preview";
    if (saving) {
      const missing = missingFields(action === "publish");
      const count = Object.keys(missing).length;
      if (count > 0) {
        showFieldErrors(missing);
        if (action === "publish") {
          setFormError(
            `Fix ${count === 1 ? "1 thing" : `${count} things`} before publishing.`,
          );
        }
        return;
      }
    }

    setPending(action);

    try {
      let current = lesson;

      if (saving) {
        const body = {
          title,
          slug: slug.trim() || slugify(title),
          summary,
          area: area || undefined,
          topics,
        };
        current = current
          ? await unwrap(
              api.PUT("/api/admin/lessons/{id}", {
                params: { path: { id: current.id } },
                body,
              }),
            )
          : await unwrap(api.POST("/api/admin/lessons", { body }));
        // Kept even if publishing then fails: the details were saved.
        if (lesson) {
          setLesson(current);
          setSlug(current.slug);
        }
      }

      // The preview shows the saved draft, so everything is saved first.
      if (action === "preview") {
        if (!current || !(await saveContentNow())) {
          setPending(null);
          setFormError(
            "Some lesson content isn't saved yet. Save it, then preview.",
          );
          return;
        }
        router.push(`/admin/lessons/${current.id}/preview`);
        return;
      }

      // Publishing checks the content and saves the copy readers see; the
      // other actions only change the status.
      const wasPublished = current?.status === "PUBLISHED";
      if (action === "publish" && current) {
        // The content editor's last typing goes first, so nothing is missed.
        if (!(await saveContentNow())) {
          setPending(null);
          setFormError(
            "Some lesson content isn't saved yet. Save it, then publish.",
          );
          return;
        }
        current = await unwrap(
          api.POST("/api/admin/lessons/{id}/publish", {
            params: { path: { id: current.id } },
          }),
        );
      } else if (action !== "save" && current) {
        current = await unwrap(
          api.PATCH("/api/admin/lessons/{id}/status", {
            params: { path: { id: current.id } },
            body: { status: newStatus[action] },
          }),
        );
      }

      if (!lesson && current) {
        // replace, not push: Back should return to the library, not an empty form.
        const done: LessonNotice = "created";
        router.replace(`/admin/lessons/${current.id}?done=${done}`);
        return;
      }

      setLesson(current);
      setPending(null);
      if (action === "save") {
        setSaved(`Saved at ${savedAt()}.`);
      } else {
        setSaved(
          action === "publish" && wasPublished
            ? "Changes published. Visitors see them within a few minutes."
            : doneText[action],
        );
        statusRef.current?.focus();
      }
    } catch (error) {
      setPending(null);
      showError(error);
    }
  }

  function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault();
    run("save");
  }

  return (
    <form noValidate onSubmit={handleSubmit} className="flex flex-col gap-6">
      <div className="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-2">
        <h1>{lesson ? "Edit lesson" : "New lesson"}</h1>
        <p role="status" className="font-semibold text-palm">
          {saved}
        </p>
      </div>

      <div className="grid items-start gap-6 md:grid-cols-[minmax(0,1fr)_17.5rem] xl:grid-cols-[minmax(0,1fr)_20rem]">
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

          {lesson && content ? (
            <ContentEditor
              lessonId={lesson.id}
              sections={sections}
              setSections={setSections}
            />
          ) : (
            <Card as="section" tone="sand" aria-labelledby="lesson-content">
              <h2 id="lesson-content" className="mb-2">
                Lesson content
              </h2>
              <p>
                Save the lesson first, then add its sections, headings, text and
                code here.
              </p>
            </Card>
          )}
        </div>

        {/* Status, then the outline. From 768 px this column stays in view and
            scrolls on its own, so the outline can sit beside the content while
            the page scrolls through it. */}
        <div className="flex flex-col gap-6 md:sticky md:top-6 md:max-h-[calc(100dvh-3rem)] md:self-start md:overflow-y-auto md:overscroll-contain">
          <Card
            as="aside"
            aria-labelledby="lesson-status"
            className="md:shrink-0"
          >
            <h2
              id="lesson-status"
              ref={statusRef}
              tabIndex={-1}
              className="mb-3 text-h3"
            >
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
                          className={
                            item.done ? "text-palm" : "text-terracotta"
                          }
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

              <div className="flex flex-col gap-3">
                {status === "DRAFT" && (
                  <>
                    {lesson && (
                      <ActionButton
                        action="publish"
                        pending={pending}
                        onRun={run}
                      >
                        Publish
                      </ActionButton>
                    )}
                    <ActionButton
                      action="save"
                      variant="plain"
                      pending={pending}
                      submit
                    >
                      Save draft
                    </ActionButton>
                  </>
                )}
                {status === "PUBLISHED" && (
                  <>
                    <ActionButton
                      action="publish"
                      pending={pending}
                      onRun={run}
                    >
                      Publish changes
                    </ActionButton>
                    <ActionButton
                      action="save"
                      variant="plain"
                      pending={pending}
                      submit
                    >
                      Save changes
                    </ActionButton>
                    <ActionButton
                      action="unpublish"
                      variant="plain"
                      pending={pending}
                      onRun={() => setAsking("unpublish")}
                    >
                      Unpublish
                    </ActionButton>
                    <ActionButton
                      action="archive"
                      variant="plain"
                      pending={pending}
                      onRun={() => setAsking("archive")}
                    >
                      Archive
                    </ActionButton>
                  </>
                )}
                {status === "ARCHIVED" && (
                  <>
                    <ActionButton
                      action="restore"
                      pending={pending}
                      onRun={run}
                    >
                      Restore to draft
                    </ActionButton>
                    <ActionButton
                      action="save"
                      variant="plain"
                      pending={pending}
                      submit
                    >
                      Save changes
                    </ActionButton>
                  </>
                )}
                {/* The saved draft as readers will see it, before anyone can. */}
                {lesson && (
                  <ActionButton
                    action="preview"
                    variant="plain"
                    pending={pending}
                    onRun={run}
                  >
                    Preview
                  </ActionButton>
                )}
              </div>
            </div>
          </Card>
          {lesson && content && <LessonOutline sections={sections} />}
        </div>
      </div>

      {asking && (
        <ConfirmDialog
          open
          title={confirmText[asking].title}
          confirmLabel={confirmText[asking].button}
          onCancel={() => setAsking(null)}
          onConfirm={() => {
            const action = asking;
            setAsking(null);
            run(action);
          }}
        >
          <p>{confirmText[asking].body}</p>
        </ConfirmDialog>
      )}
    </form>
  );
}

/**
 * A button in the Status box. aria-disabled, not disabled, while anything is
 * being sent, so keyboard focus stays where it is; only the pressed one says
 * what is happening.
 */
function ActionButton({
  action,
  pending,
  variant = "primary",
  submit = false,
  onRun,
  children,
}: {
  action: Action;
  pending: Action | null;
  variant?: "primary" | "plain";
  submit?: boolean;
  onRun?: (action: Action) => void;
  children: string;
}) {
  return (
    <Button
      type={submit ? "submit" : "button"}
      variant={variant}
      className="w-full"
      aria-disabled={pending ? true : undefined}
      onClick={submit ? undefined : () => onRun?.(action)}
    >
      {pending === action ? busyText[action] : children}
    </Button>
  );
}
