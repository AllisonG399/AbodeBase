"use client";

import {
  type KeyboardEvent,
  useCallback,
  useEffect,
  useRef,
  useState,
} from "react";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { SelectField } from "@/components/ui/select-field";
import { TextAreaField } from "@/components/ui/text-area-field";
import { TextField } from "@/components/ui/text-field";
import { ApiError, api, unwrap } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { codeLanguageLabels, type CodeLanguage } from "../labels";
import { registerContentSaver } from "./content-saves";

type LessonContent = components["schemas"]["LessonContentResponse"];
type Section = components["schemas"]["SectionContentResponse"];
type Block = components["schemas"]["BlockResponse"];
type BlockType = Block["type"];
type BlockRequest = components["schemas"]["BlockRequest"];

/** How long typing pauses before it is saved. */
const SAVE_AFTER_MS = 800;

const blockNames: Record<BlockType, string> = {
  HEADING: "Heading",
  TEXT: "Text",
  CODE: "Code",
};

const newBlocks: Record<BlockType, BlockRequest> = {
  HEADING: { type: "HEADING", text: "" },
  TEXT: { type: "TEXT", markdown: "" },
  CODE: { type: "CODE", language: "JAVA", code: "" },
};

type SaveState =
  | { kind: "saved" }
  | { kind: "unsaved" }
  | { kind: "saving" }
  | { kind: "failed"; message: string };

type Asking =
  | { kind: "section"; section: Section; number: number }
  | { kind: "block"; section: Section; block: Block };

/** What a block sends when it is saved: its own fields, by its type (ADR-0017). */
function toRequest(block: Block): BlockRequest {
  switch (block.type) {
    case "HEADING":
      return { type: "HEADING", text: block.text ?? "" };
    case "TEXT":
      return { type: "TEXT", markdown: block.markdown ?? "" };
    case "CODE":
      return { type: "CODE", language: block.language, code: block.code ?? "" };
  }
}

function isEmpty(block: Block): boolean {
  switch (block.type) {
    case "HEADING":
      return !block.text?.trim();
    case "TEXT":
      return !block.markdown?.trim();
    case "CODE":
      return !block.code?.trim();
  }
}

/**
 * The lesson's draft sections and blocks (ADR-0004). Every change is saved as
 * it is made: typing after a short pause or when leaving the field, adding and
 * deleting at once. Saves go one at a time, in order. Readers see none of it
 * until the admin publishes (ADR-0006).
 */
export function ContentEditor({
  lessonId,
  initial,
}: {
  lessonId: string;
  initial: LessonContent;
}) {
  const [sections, setSections] = useState(initial.sections);
  const [save, setSave] = useState<SaveState>({ kind: "saved" });
  const [asking, setAsking] = useState<Asking | null>(null);

  // Typing waits here, one save per section or block, until it is sent.
  const waiting = useRef(new Map<string, () => Promise<void>>());
  const timers = useRef(new Map<string, ReturnType<typeof setTimeout>>());
  // Every request, one after another, so they reach the API in order.
  const queue = useRef<Promise<void>>(Promise.resolve());
  const failed = useRef(false);

  const run = useCallback((work: () => Promise<void>): Promise<void> => {
    queue.current = queue.current.then(async () => {
      setSave({ kind: "saving" });
      try {
        await work();
        failed.current = false;
        setSave(
          waiting.current.size > 0 ? { kind: "unsaved" } : { kind: "saved" },
        );
      } catch (error) {
        failed.current = true;
        setSave({
          kind: "failed",
          message:
            error instanceof ApiError
              ? error.message
              : "We couldn't reach AbodeBase.",
        });
      }
    });
    return queue.current;
  }, []);

  const send = useCallback(
    (key: string) => {
      clearTimeout(timers.current.get(key));
      timers.current.delete(key);
      const job = waiting.current.get(key);
      if (!job) {
        return queue.current;
      }
      waiting.current.delete(key);
      return run(async () => {
        try {
          await job();
        } catch (error) {
          // Kept to try again, unless newer typing has replaced it.
          if (!waiting.current.has(key)) {
            waiting.current.set(key, job);
          }
          throw error;
        }
      });
    },
    [run],
  );

  const later = useCallback(
    (key: string, job: () => Promise<void>) => {
      waiting.current.set(key, job);
      clearTimeout(timers.current.get(key));
      timers.current.set(
        key,
        setTimeout(() => send(key), SAVE_AFTER_MS),
      );
      setSave({ kind: "unsaved" });
    },
    [send],
  );

  const saveAll = useCallback(async () => {
    for (const key of [...waiting.current.keys()]) {
      send(key);
    }
    await queue.current;
    return !failed.current && waiting.current.size === 0;
  }, [send]);

  // The lesson form's Publish button waits for these first.
  useEffect(() => registerContentSaver(saveAll), [saveAll]);

  // Leaving with unsaved typing asks first.
  useEffect(() => {
    if (save.kind === "saved") {
      return;
    }
    const warn = (event: BeforeUnloadEvent) => event.preventDefault();
    window.addEventListener("beforeunload", warn);
    return () => window.removeEventListener("beforeunload", warn);
  }, [save.kind]);

  // After adding or deleting, the cursor moves on: into the new section or
  // block, or to the button that adds the next one. Run after every render.
  const focusNext = useRef<string | null>(null);
  useEffect(() => {
    if (focusNext.current) {
      document.getElementById(focusNext.current)?.focus();
      focusNext.current = null;
    }
  });

  // ===== Changes =====

  function renameSection(section: Section, title: string) {
    setSections((all) =>
      all.map((s) => (s.id === section.id ? { ...s, title } : s)),
    );
    later(`section-${section.id}`, async () => {
      await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/sections/{sectionId}", {
          params: { path: { lessonId, sectionId: section.id } },
          body: { title },
        }),
      );
    });
  }

  function editBlock(section: Section, block: Block) {
    setSections((all) =>
      all.map((s) =>
        s.id === section.id
          ? {
              ...s,
              blocks: s.blocks.map((b) => (b.id === block.id ? block : b)),
            }
          : s,
      ),
    );
    later(`block-${block.id}`, async () => {
      await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/blocks/{blockId}", {
          params: { path: { lessonId, blockId: block.id } },
          body: toRequest(block),
        }),
      );
    });
  }

  function addSection() {
    run(async () => {
      const added = await unwrap(
        api.POST("/api/admin/lessons/{lessonId}/sections", {
          params: { path: { lessonId } },
          body: { title: "" },
        }),
      );
      setSections((all) => [...all, { ...added, blocks: [] }]);
      focusNext.current = fieldId(added.id);
    });
  }

  function addBlock(section: Section, type: BlockType) {
    run(async () => {
      const added = await unwrap(
        api.POST("/api/admin/lessons/{lessonId}/sections/{sectionId}/blocks", {
          params: { path: { lessonId, sectionId: section.id } },
          body: newBlocks[type],
        }),
      );
      setSections((all) =>
        all.map((s) =>
          s.id === section.id ? { ...s, blocks: [...s.blocks, added] } : s,
        ),
      );
      focusNext.current = fieldId(added.id);
    });
  }

  function deleteSection(section: Section) {
    // Its waiting typing would only be refused once it is gone.
    for (const key of [
      `section-${section.id}`,
      ...section.blocks.map((b) => `block-${b.id}`),
    ]) {
      clearTimeout(timers.current.get(key));
      timers.current.delete(key);
      waiting.current.delete(key);
    }
    run(async () => {
      await unwrap(
        api.DELETE("/api/admin/lessons/{lessonId}/sections/{sectionId}", {
          params: { path: { lessonId, sectionId: section.id } },
        }),
      );
      setSections((all) =>
        all
          .filter((s) => s.id !== section.id)
          .map((s, index) => ({ ...s, displayOrder: index })),
      );
      focusNext.current = "add-section";
    });
  }

  function deleteBlock(section: Section, block: Block) {
    const key = `block-${block.id}`;
    clearTimeout(timers.current.get(key));
    timers.current.delete(key);
    waiting.current.delete(key);
    run(async () => {
      await unwrap(
        api.DELETE("/api/admin/lessons/{lessonId}/blocks/{blockId}", {
          params: { path: { lessonId, blockId: block.id } },
        }),
      );
      setSections((all) =>
        all.map((s) =>
          s.id === section.id
            ? {
                ...s,
                blocks: s.blocks
                  .filter((b) => b.id !== block.id)
                  .map((b, index) => ({ ...b, displayOrder: index })),
              }
            : s,
        ),
      );
      focusNext.current = addId(section.id);
    });
  }

  // Deleting written content is confirmed first; deleting something empty is not.
  function askToDeleteSection(section: Section, number: number) {
    if (section.blocks.length === 0 && !section.title?.trim()) {
      deleteSection(section);
    } else {
      setAsking({ kind: "section", section, number });
    }
  }

  function askToDeleteBlock(section: Section, block: Block) {
    if (isEmpty(block)) {
      deleteBlock(section, block);
    } else {
      setAsking({ kind: "block", section, block });
    }
  }

  // Enter in a one-line field would submit the lesson form around this editor.
  function keepEnter(event: KeyboardEvent<HTMLDivElement>) {
    if (event.key === "Enter" && event.target instanceof HTMLInputElement) {
      event.preventDefault();
    }
  }

  return (
    <section aria-labelledby="lesson-content" className="flex flex-col gap-4">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <h2 id="lesson-content">Lesson content</h2>
        <SaveStatus save={save} onRetry={() => saveAll()} />
      </div>

      <div onKeyDown={keepEnter} className="flex flex-col gap-4">
        {sections.length === 0 && (
          <p className="text-ink-muted">
            No sections yet. A lesson needs at least one section, with a title
            and something in it, before it can be published.
          </p>
        )}

        {sections.map((section, index) => (
          <SectionEditor
            key={section.id}
            section={section}
            number={index + 1}
            onRename={(title) => renameSection(section, title)}
            onLeave={() => send(`section-${section.id}`)}
            onDelete={() => askToDeleteSection(section, index + 1)}
            onAdd={(type) => addBlock(section, type)}
            onEditBlock={(block) => editBlock(section, block)}
            onLeaveBlock={(block) => send(`block-${block.id}`)}
            onDeleteBlock={(block) => askToDeleteBlock(section, block)}
          />
        ))}

        <Button
          id="add-section"
          variant="plain"
          className="w-full border-dashed border-sand-line"
          onClick={addSection}
        >
          Add section
        </Button>
      </div>

      {asking && (
        <ConfirmDialog
          open
          title={
            asking.kind === "section"
              ? `Delete section ${asking.number}?`
              : `Delete this ${blockNames[asking.block.type].toLowerCase()} block?`
          }
          confirmLabel="Delete"
          onCancel={() => setAsking(null)}
          onConfirm={() => {
            if (asking.kind === "section") {
              deleteSection(asking.section);
            } else {
              deleteBlock(asking.section, asking.block);
            }
            setAsking(null);
          }}
        >
          {asking.kind === "section"
            ? `Its title and ${asking.section.blocks.length === 1 ? "1 block go" : `${asking.section.blocks.length} blocks go`} with it. Readers keep the published lesson until you publish changes.`
            : "What it holds goes with it. Readers keep the published lesson until you publish changes."}
        </ConfirmDialog>
      )}
    </section>
  );
}

// ===== Pieces =====

const fieldId = (id: string) => `field-${id}`;
const addId = (sectionId: string) => `add-${sectionId}`;

function SaveStatus({
  save,
  onRetry,
}: {
  save: SaveState;
  onRetry: () => void;
}) {
  const text = {
    saved: "All changes saved",
    unsaved: "Unsaved changes",
    saving: "Saving…",
    failed: "",
  }[save.kind];

  return (
    <div className="flex flex-wrap items-center gap-2">
      <p
        role="status"
        className={
          save.kind === "failed"
            ? "flex gap-1.5 text-sm text-terracotta"
            : "text-sm text-ink-muted"
        }
      >
        {save.kind === "failed" ? (
          <>
            <span aria-hidden="true" className="font-bold">
              !
            </span>
            <span>Not saved: {save.message} Your changes are kept here.</span>
          </>
        ) : (
          text
        )}
      </p>
      {save.kind === "failed" && (
        <Button variant="plain" onClick={onRetry}>
          Try again
        </Button>
      )}
    </div>
  );
}

function SectionEditor({
  section,
  number,
  onRename,
  onLeave,
  onDelete,
  onAdd,
  onEditBlock,
  onLeaveBlock,
  onDeleteBlock,
}: {
  section: Section;
  number: number;
  onRename: (title: string) => void;
  onLeave: () => void;
  onDelete: () => void;
  onAdd: (type: BlockType) => void;
  onEditBlock: (block: Block) => void;
  onLeaveBlock: (block: Block) => void;
  onDeleteBlock: (block: Block) => void;
}) {
  return (
    <Card
      as="section"
      aria-label={`Section ${number}`}
      className="flex flex-col gap-4"
    >
      <div className="flex items-end gap-2">
        <TextField
          id={fieldId(section.id)}
          label={`Section ${number} title`}
          className="flex-1"
          maxLength={120}
          value={section.title ?? ""}
          onChange={(event) => onRename(event.target.value)}
          onBlur={onLeave}
        />
        <Button
          variant="plain"
          onClick={onDelete}
          aria-label={`Delete section ${number}`}
        >
          Delete
        </Button>
      </div>

      {section.blocks.length === 0 ? (
        <p className="text-ink-muted">
          This section is empty. Add its first block.
        </p>
      ) : (
        <ol className="flex flex-col gap-3">
          {section.blocks.map((block) => (
            <li key={block.id}>
              <BlockEditor
                block={block}
                onEdit={onEditBlock}
                onLeave={() => onLeaveBlock(block)}
                onDelete={() => onDeleteBlock(block)}
              />
            </li>
          ))}
        </ol>
      )}

      <div className="flex flex-wrap items-center gap-2">
        <span className="text-sm font-semibold text-ink-muted">Add</span>
        {(Object.keys(blockNames) as BlockType[]).map((type, index) => (
          <Button
            key={type}
            id={index === 0 ? addId(section.id) : undefined}
            variant="plain"
            onClick={() => onAdd(type)}
            aria-label={`Add a ${blockNames[type].toLowerCase()} block to section ${number}`}
          >
            {blockNames[type]}
          </Button>
        ))}
      </div>
    </Card>
  );
}

function BlockEditor({
  block,
  onEdit,
  onLeave,
  onDelete,
}: {
  block: Block;
  onEdit: (block: Block) => void;
  onLeave: () => void;
  onDelete: () => void;
}) {
  const name = blockNames[block.type];

  return (
    <div className="flex flex-col gap-3 rounded-lg border border-l-[6px] border-line bg-white p-3 focus-within:border-l-palm-deep">
      <div className="flex items-center justify-between gap-2">
        <span className="font-bold">{name}</span>
        <Button
          variant="plain"
          onClick={onDelete}
          aria-label={`Delete ${name.toLowerCase()} block`}
        >
          Delete
        </Button>
      </div>

      <div onBlur={onLeave} className="flex flex-col gap-3">
        {block.type === "HEADING" && (
          <TextField
            id={fieldId(block.id)}
            label="Heading"
            maxLength={120}
            value={block.text ?? ""}
            onChange={(event) => onEdit({ ...block, text: event.target.value })}
          />
        )}
        {block.type === "TEXT" && (
          <TextAreaField
            id={fieldId(block.id)}
            label="Text"
            hint="**bold**, `code`, [a link](https://…), and lists with - at the start of a line."
            rows={Math.max(3, (block.markdown ?? "").split("\n").length + 1)}
            maxLength={10000}
            value={block.markdown ?? ""}
            onChange={(event) =>
              onEdit({ ...block, markdown: event.target.value })
            }
          />
        )}
        {block.type === "CODE" && (
          <>
            <SelectField
              id={fieldId(block.id)}
              label="Language"
              value={block.language}
              onChange={(event) =>
                onEdit({
                  ...block,
                  language: event.target.value as CodeLanguage,
                })
              }
            >
              {(Object.keys(codeLanguageLabels) as CodeLanguage[]).map(
                (language) => (
                  <option key={language} value={language}>
                    {codeLanguageLabels[language]}
                  </option>
                ),
              )}
            </SelectField>
            <TextAreaField
              label="Code"
              className="font-mono text-sm"
              spellCheck={false}
              wrap="off"
              rows={Math.max(3, (block.code ?? "").split("\n").length + 1)}
              maxLength={10000}
              value={block.code ?? ""}
              onChange={(event) =>
                onEdit({ ...block, code: event.target.value })
              }
            />
          </>
        )}
      </div>
    </div>
  );
}
