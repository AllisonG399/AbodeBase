"use client";

import {
  type Dispatch,
  type KeyboardEvent,
  type SetStateAction,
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
import { combine } from "@atlaskit/pragmatic-drag-and-drop/combine";
import {
  draggable,
  dropTargetForElements,
  monitorForElements,
} from "@atlaskit/pragmatic-drag-and-drop/element/adapter";
import { disableNativeDragPreview } from "@atlaskit/pragmatic-drag-and-drop/utils/disable-native-drag-preview";
import { autoScrollWindowForElements } from "@atlaskit/pragmatic-drag-and-drop-auto-scroll/element";
import { attachClosestEdge } from "@atlaskit/pragmatic-drag-and-drop-hitbox/closest-edge/attach-closest-edge";
import { extractClosestEdge } from "@atlaskit/pragmatic-drag-and-drop-hitbox/closest-edge/extract-closest-edge";
import { isEmptyBlock } from "./content-checks";
import { ImageField } from "./image-field";
import {
  blankQuestion,
  keepTyping,
  QuizEditor,
  quizRequest,
} from "./quiz-editor";
import { registerContentSaver } from "./content-saves";
import { dropPicture, liftPicture, movePicture } from "./drag-picture";

type Section = components["schemas"]["SectionContentResponse"];
type Block = components["schemas"]["BlockResponse"];
type BlockType = Block["type"];
type BlockRequest = components["schemas"]["BlockRequest"];
type QuizBlock = components["schemas"]["QuizBlockResponse"];
type QuizRequest = components["schemas"]["QuizBlockRequest"];

/** How long typing pauses before it is saved. */
const SAVE_AFTER_MS = 800;

const blockNames: Record<BlockType, string> = {
  HEADING: "Heading",
  TEXT: "Text",
  CODE: "Code",
  KEY_WORD: "Key word",
  IMAGE: "Image",
  QUIZ: "Quiz",
};

const newBlocks: Record<BlockType, BlockRequest> = {
  HEADING: { type: "HEADING", text: "" },
  TEXT: { type: "TEXT", markdown: "" },
  CODE: { type: "CODE", language: "JAVA", code: "" },
  KEY_WORD: { type: "KEY_WORD", term: "", definition: "" },
  IMAGE: { type: "IMAGE" },
  QUIZ: { type: "QUIZ", questions: [blankQuestion] },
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
    case "KEY_WORD":
      return {
        type: "KEY_WORD",
        term: block.term ?? "",
        definition: block.definition ?? "",
      };
    case "IMAGE":
      return {
        type: "IMAGE",
        imageId: block.image?.id,
        description: block.description ?? "",
        caption: block.caption ?? "",
      };
    case "QUIZ":
      return quizRequest(block);
  }
}

/**
 * The lesson with one block moved to a section and position. Positions are
 * counted before the block leaves its old place, as drop targets report them.
 */
function moved(
  sections: Section[],
  blockId: string,
  toSectionId: string,
  toIndex: number,
): Section[] {
  const from = sections.find((s) => s.blocks.some((b) => b.id === blockId));
  const block = from?.blocks.find((b) => b.id === blockId);
  if (!from || !block) {
    return sections;
  }
  const fromIndex = from.blocks.indexOf(block);
  const index =
    from.id === toSectionId && fromIndex < toIndex ? toIndex - 1 : toIndex;

  const without = sections.map((s) =>
    s.id === from.id
      ? { ...s, blocks: s.blocks.filter((b) => b.id !== blockId) }
      : s,
  );
  return without.map((s) => {
    if (s.id !== toSectionId) {
      return s;
    }
    const blocks = [...s.blocks];
    blocks.splice(index, 0, block);
    return { ...s, blocks: blocks.map((b, i) => ({ ...b, displayOrder: i })) };
  });
}

/**
 * The lesson's draft sections and blocks (ADR-0004). Every change is saved as
 * it is made: typing after a short pause or when leaving the field, adding and
 * deleting at once. Saves go one at a time, in order. Readers see none of it
 * until the admin publishes (ADR-0006).
 */
export function ContentEditor({
  lessonId,
  sections,
  setSections,
}: {
  lessonId: string;
  /** Kept by the lesson form, which shows the outline and the checks too. */
  sections: Section[];
  setSections: Dispatch<SetStateAction<Section[]>>;
}) {
  const [save, setSave] = useState<SaveState>({ kind: "saved" });
  const [asking, setAsking] = useState<Asking | null>(null);

  // Typing waits here, one save per section or block, until it is sent.
  const waiting = useRef(new Map<string, () => Promise<void>>());
  const timers = useRef(new Map<string, ReturnType<typeof setTimeout>>());
  // Every request, one after another, so they reach the API in order.
  const queue = useRef<Promise<void>>(Promise.resolve());
  const failed = useRef(false);
  // Each edited block's newest copy, read when its save goes. Kept here
  // because a choice is saved at once, before the page is drawn again.
  const newest = useRef(new Map<string, Block>());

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
      let target = document.getElementById(focusNext.current);
      // An arrow that has just become disabled hands the focus to the other one.
      if (target instanceof HTMLButtonElement && target.disabled) {
        const other = focusNext.current.includes("-up-")
          ? focusNext.current.replace("-up-", "-down-")
          : focusNext.current.replace("-down-", "-up-");
        target = document.getElementById(other);
      }
      target?.focus();
      focusNext.current = null;
    }
  });

  // The drag library calls back from outside React, so it reads the latest
  // sections and move function from here.
  const latest = useRef(sections);
  const moveRef = useRef<
    (blockId: string, toSectionId: string, toIndex: number) => void
  >(() => {});
  useEffect(() => {
    latest.current = sections;
  });

  // One watcher for every drag in the editor, and scrolling near the edges.
  useEffect(
    () =>
      combine(
        monitorForElements({
          canMonitor: ({ source }) => typeof source.data.blockId === "string",
          onDrag: ({ location }) => movePicture(location.current.input),
          onDrop: ({ source, location }) => {
            dropPicture();
            const target = location.current.dropTargets[0];
            if (!target) {
              return;
            }
            const blockId = source.data.blockId as string;
            const sectionId = target.data.sectionId as string;
            const section = latest.current.find((s) => s.id === sectionId);
            if (!section) {
              return;
            }
            // Dropped on a block: above or below it. On a section's space: at its end.
            const onBlock = target.data.blockId as string | undefined;
            if (!onBlock) {
              moveRef.current(blockId, sectionId, section.blocks.length);
              return;
            }
            const index = section.blocks.findIndex((b) => b.id === onBlock);
            const edge = extractClosestEdge(target.data);
            moveRef.current(
              blockId,
              sectionId,
              edge === "bottom" ? index + 1 : index,
            );
          },
        }),
        autoScrollWindowForElements(),
      ),
    [],
  );

  // ===== Changes =====

  /**
   * Moves a block, by dragging or the arrows (ADR-0018): shown at once, then
   * the whole layout is saved in one request, so a block can never be lost
   * between two sections. A failed save can be tried again.
   */
  function moveBlock(blockId: string, toSectionId: string, toIndex: number) {
    const next = moved(latest.current, blockId, toSectionId, toIndex);
    if (next === latest.current) {
      return;
    }
    latest.current = next;
    setSections(next);
    waiting.current.set("layout", async () => {
      await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/blocks/order", {
          params: { path: { lessonId } },
          body: {
            sections: latest.current.map((s) => ({
              sectionId: s.id,
              blockIds: s.blocks.map((b) => b.id),
            })),
          },
        }),
      );
    });
    send("layout");
  }

  useEffect(() => {
    moveRef.current = moveBlock;
  });

  /**
   * ↑ and ↓ move one place. At a section's edge they cross into the next or
   * previous section, so the arrows can do everything dragging can.
   */
  function stepBlock(block: Block, direction: "up" | "down") {
    const all = latest.current;
    const si = all.findIndex((s) => s.blocks.some((b) => b.id === block.id));
    const bi = all[si].blocks.findIndex((b) => b.id === block.id);
    if (direction === "up") {
      if (bi > 0) {
        moveBlock(block.id, all[si].id, bi - 1);
      } else if (si > 0) {
        moveBlock(block.id, all[si - 1].id, all[si - 1].blocks.length);
      }
    } else if (bi < all[si].blocks.length - 1) {
      moveBlock(block.id, all[si].id, bi + 2);
    } else if (si < all.length - 1) {
      moveBlock(block.id, all[si + 1].id, 0);
    }
    // The pressed arrow keeps the focus, or the other one at the very end.
    focusNext.current = moveId(block.id, direction);
  }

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
    newest.current.set(block.id, block);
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
      // The block as it is when the save goes, which may have changed since
      // (a quiz may have gained a question meanwhile).
      const current = newest.current.get(block.id) ?? block;
      await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/blocks/{blockId}", {
          params: { path: { lessonId, blockId: block.id } },
          body: toRequest(current),
        }),
      );
    });
  }

  /**
   * Adds or removes a quiz's question or answer: saved at once, since the
   * API gives each new one its ID, and waiting typing goes with it. Then the
   * cursor moves to the field named.
   */
  function reshapeQuiz(
    section: Section,
    block: QuizBlock,
    request: QuizRequest,
    focusAfter: (saved: QuizBlock) => string,
  ) {
    const key = `block-${block.id}`;
    clearTimeout(timers.current.get(key));
    timers.current.delete(key);
    waiting.current.delete(key);
    run(async () => {
      const saved = (await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/blocks/{blockId}", {
          params: { path: { lessonId, blockId: block.id } },
          body: request,
        }),
      )) as QuizBlock;
      setSections((all) =>
        all.map((s) =>
          s.id === section.id
            ? {
                ...s,
                blocks: s.blocks.map((b) => {
                  if (b.id !== block.id || b.type !== "QUIZ") {
                    return b;
                  }
                  const merged = keepTyping(b, saved);
                  newest.current.set(b.id, merged);
                  return merged;
                }),
              }
            : s,
        ),
      );
      focusNext.current = focusAfter(saved);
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

  /**
   * ↑ and ↓ on a section move it one place, with all its blocks. Shown at once,
   * then the new order is saved in one request (PUT .../sections/order).
   */
  function stepSection(section: Section, direction: "up" | "down") {
    const all = latest.current;
    const from = all.findIndex((s) => s.id === section.id);
    const to = direction === "up" ? from - 1 : from + 1;
    if (from === -1 || to < 0 || to >= all.length) {
      return;
    }
    const next = [...all];
    next.splice(to, 0, ...next.splice(from, 1));
    latest.current = next.map((s, index) => ({ ...s, displayOrder: index }));
    setSections(latest.current);
    waiting.current.set("section-order", async () => {
      await unwrap(
        api.PUT("/api/admin/lessons/{lessonId}/sections/order", {
          params: { path: { lessonId } },
          body: { sectionIds: latest.current.map((s) => s.id) },
        }),
      );
    });
    send("section-order");
    focusNext.current = sectionMoveId(section.id, direction);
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
    // A chosen picture is content even before it has a description, and a
    // quiz with anything typed in it is content even before it is complete.
    const blank =
      block.type === "IMAGE"
        ? !block.image && !block.description?.trim() && !block.caption?.trim()
        : block.type === "QUIZ"
          ? block.questions.every(
              (q) =>
                !q.question?.trim() &&
                !q.explanation?.trim() &&
                q.answers.every((a) => !a.answer?.trim()),
            )
          : isEmptyBlock(block);
    if (blank) {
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
            lessonId={lessonId}
            section={section}
            number={index + 1}
            isFirstSection={index === 0}
            isLastSection={index === sections.length - 1}
            onStep={stepBlock}
            onStepSection={(direction) => stepSection(section, direction)}
            onRename={(title) => renameSection(section, title)}
            onLeave={() => send(`section-${section.id}`)}
            onDelete={() => askToDeleteSection(section, index + 1)}
            onAdd={(type) => addBlock(section, type)}
            onEditBlock={(block) => editBlock(section, block)}
            onLeaveBlock={(block) => send(`block-${block.id}`)}
            onReshapeQuiz={(block, request, focusAfter) =>
              reshapeQuiz(section, block, request, focusAfter)
            }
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

type ReshapeQuiz = (
  block: QuizBlock,
  request: QuizRequest,
  focusAfter: (saved: QuizBlock) => string,
) => void;

const fieldId = (id: string) => `field-${id}`;

// "a heading", "an image".
const withArticle = (word: string) =>
  `${/^[aeiou]/.test(word) ? "an" : "a"} ${word}`;
const addId = (sectionId: string) => `add-${sectionId}`;
const sectionMoveId = (sectionId: string, direction: "up" | "down") =>
  `section-${direction}-${sectionId}`;
const moveId = (blockId: string, direction: "up" | "down") =>
  `move-${direction}-${blockId}`;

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
    // Its own line on phones: beside the heading, a shorter text ("Saving…")
    // could unwrap the row and move every button below it mid-tap.
    <div className="flex w-full flex-wrap items-center gap-2 md:w-auto">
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
  lessonId,
  section,
  number,
  isFirstSection,
  isLastSection,
  onStep,
  onStepSection,
  onRename,
  onLeave,
  onDelete,
  onAdd,
  onEditBlock,
  onLeaveBlock,
  onReshapeQuiz,
  onDeleteBlock,
}: {
  lessonId: string;
  section: Section;
  number: number;
  isFirstSection: boolean;
  isLastSection: boolean;
  onStep: (block: Block, direction: "up" | "down") => void;
  onStepSection: (direction: "up" | "down") => void;
  onRename: (title: string) => void;
  onLeave: () => void;
  onDelete: () => void;
  onAdd: (type: BlockType) => void;
  onEditBlock: (block: Block) => void;
  onLeaveBlock: (block: Block) => void;
  onReshapeQuiz: ReshapeQuiz;
  onDeleteBlock: (block: Block) => void;
}) {
  // The section's own space takes drops too, so a block can go into an empty one.
  const listRef = useRef<HTMLDivElement>(null);
  const [over, setOver] = useState(false);

  useEffect(() => {
    const element = listRef.current;
    if (!element) {
      return;
    }
    return dropTargetForElements({
      element,
      getData: () => ({ sectionId: section.id }),
      // Lit only when the pointer is over empty space, not over a block in it.
      onDrag: ({ location }) =>
        setOver(location.current.dropTargets[0]?.element === element),
      onDragLeave: () => setOver(false),
      onDrop: () => setOver(false),
    });
  }, [section.id]);

  return (
    <Card
      as="section"
      aria-label={`Section ${number}`}
      className="flex flex-col gap-4"
    >
      {/* On narrow screens the buttons wrap below the title field. */}
      <div className="flex flex-wrap items-end gap-2">
        <TextField
          id={fieldId(section.id)}
          label={`Section ${number} title`}
          className="min-w-48 flex-1"
          maxLength={120}
          value={section.title ?? ""}
          onChange={(event) => onRename(event.target.value)}
          onBlur={onLeave}
        />
        <div className="flex gap-2">
          <Button
            id={sectionMoveId(section.id, "up")}
            variant="plain"
            disabled={isFirstSection}
            onClick={() => onStepSection("up")}
            aria-label={`Move section ${number} up`}
          >
            <span aria-hidden="true">↑</span>
          </Button>
          <Button
            id={sectionMoveId(section.id, "down")}
            variant="plain"
            disabled={isLastSection}
            onClick={() => onStepSection("down")}
            aria-label={`Move section ${number} down`}
          >
            <span aria-hidden="true">↓</span>
          </Button>
          <Button
            variant="plain"
            onClick={onDelete}
            aria-label={`Delete section ${number}`}
          >
            Delete
          </Button>
        </div>
      </div>

      <div
        ref={listRef}
        className={`min-h-16 rounded-lg ${over ? "outline-2 outline-offset-4 outline-terracotta outline-dashed" : ""}`}
      >
        {section.blocks.length === 0 ? (
          <p className="rounded-lg border border-dashed border-sand-line p-4 text-center text-ink-muted">
            This section is empty. Add its first block, or drag one here.
          </p>
        ) : (
          <ol className="flex flex-col gap-3">
            {section.blocks.map((block, index) => (
              <li key={block.id}>
                {/* ↑ is off only at the very start of the lesson, and ↓ only at its
                    very end: at a section's edge they cross into the next one. */}
                <BlockEditor
                  lessonId={lessonId}
                  block={block}
                  sectionId={section.id}
                  isFirst={isFirstSection && index === 0}
                  isLast={isLastSection && index === section.blocks.length - 1}
                  onStep={(direction) => onStep(block, direction)}
                  onEdit={onEditBlock}
                  onLeave={() => onLeaveBlock(block)}
                  onReshapeQuiz={onReshapeQuiz}
                  onDelete={() => onDeleteBlock(block)}
                />
              </li>
            ))}
          </ol>
        )}
      </div>

      <div className="flex flex-wrap items-center gap-2">
        <span className="text-sm font-semibold text-ink-muted">Add</span>
        {(Object.keys(blockNames) as BlockType[]).map((type, index) => (
          <Button
            key={type}
            id={index === 0 ? addId(section.id) : undefined}
            variant="plain"
            onClick={() => onAdd(type)}
            aria-label={`Add ${withArticle(blockNames[type].toLowerCase())} block to section ${number}`}
          >
            {blockNames[type]}
          </Button>
        ))}
      </div>
    </Card>
  );
}

function BlockEditor({
  lessonId,
  block,
  sectionId,
  isFirst,
  isLast,
  onStep,
  onEdit,
  onLeave,
  onReshapeQuiz,
  onDelete,
}: {
  lessonId: string;
  block: Block;
  sectionId: string;
  isFirst: boolean;
  isLast: boolean;
  onStep: (direction: "up" | "down") => void;
  onEdit: (block: Block) => void;
  onLeave: () => void;
  onReshapeQuiz: ReshapeQuiz;
  onDelete: () => void;
}) {
  const name = blockNames[block.type];
  const rootRef = useRef<HTMLDivElement>(null);
  const gripRef = useRef<HTMLDivElement>(null);
  const [dragging, setDragging] = useState(false);
  const [edge, setEdge] = useState<"top" | "bottom" | null>(null);

  // Dragged by its grip; other blocks show a line where it would land.
  useEffect(() => {
    const element = rootRef.current;
    const grip = gripRef.current;
    if (!element || !grip) {
      return;
    }
    return combine(
      draggable({
        element,
        dragHandle: grip,
        getInitialData: () => ({ blockId: block.id }),
        onGenerateDragPreview: ({ nativeSetDragImage }) =>
          disableNativeDragPreview({ nativeSetDragImage }),
        onDragStart: ({ location }) => {
          setDragging(true);
          liftPicture(element, location.current.input);
        },
        onDrop: () => {
          setDragging(false);
          dropPicture();
        },
      }),
      dropTargetForElements({
        element,
        canDrop: ({ source }) => source.data.blockId !== block.id,
        getData: ({ input }) =>
          attachClosestEdge(
            { sectionId, blockId: block.id },
            { input, element, allowedEdges: ["top", "bottom"] },
          ),
        onDrag: ({ self }) => {
          const closest = extractClosestEdge(self.data);
          setEdge(closest === "top" || closest === "bottom" ? closest : null);
        },
        onDragLeave: () => setEdge(null),
        onDrop: () => setEdge(null),
      }),
    );
  }, [block.id, sectionId]);

  return (
    <div
      ref={rootRef}
      className={`relative flex flex-col gap-3 rounded-lg border border-l-[6px] border-line bg-white p-3 focus-within:border-l-palm-deep ${dragging ? "opacity-40" : ""}`}
    >
      {/* Where the dragged block will land: a thick terracotta line. */}
      {edge && (
        <span
          aria-hidden="true"
          className={`pointer-events-none absolute inset-x-0 h-1.5 rounded-full bg-terracotta ${edge === "top" ? "-top-2.5" : "-bottom-2.5"}`}
        />
      )}
      {/* The grip stays at the top right however narrow the screen; the name
          and buttons wrap beside it. */}
      <div className="flex items-start gap-2">
        <div className="flex flex-1 flex-wrap items-center justify-end gap-2">
          <span className="mr-auto font-bold">{name}</span>
          <Button
            id={moveId(block.id, "up")}
            variant="plain"
            disabled={isFirst}
            onClick={() => onStep("up")}
            aria-label={`Move ${name.toLowerCase()} block up`}
          >
            <span aria-hidden="true">↑</span>
          </Button>
          <Button
            id={moveId(block.id, "down")}
            variant="plain"
            disabled={isLast}
            onClick={() => onStep("down")}
            aria-label={`Move ${name.toLowerCase()} block down`}
          >
            <span aria-hidden="true">↓</span>
          </Button>
          <Button
            variant="plain"
            onClick={onDelete}
            aria-label={`Delete ${name.toLowerCase()} block`}
          >
            Delete
          </Button>
        </div>
        {/* On the right, so a finger on a tablet doesn't cover the block (ADR-0018).
            Mouse and touch only; the arrows are the other way to move. */}
        <div
          ref={gripRef}
          aria-hidden="true"
          title="Drag to move"
          className="flex min-h-11 min-w-11 shrink-0 cursor-grab touch-none items-center justify-center rounded-md text-ink-muted hover:bg-palm-tint"
        >
          <svg width="16" height="24" viewBox="0 0 16 24" fill="currentColor">
            {[4, 12, 20].flatMap((y) => [
              <circle key={`a${y}`} cx="5" cy={y} r="2" />,
              <circle key={`b${y}`} cx="11" cy={y} r="2" />,
            ])}
          </svg>
        </div>
      </div>

      <div onBlur={onLeave} className="flex flex-col gap-3">
        {block.type === "HEADING" && (
          <TextField
            id={fieldId(block.id)}
            label="Heading text"
            maxLength={120}
            value={block.text ?? ""}
            onChange={(event) => onEdit({ ...block, text: event.target.value })}
          />
        )}
        {block.type === "TEXT" && (
          <TextAreaField
            id={fieldId(block.id)}
            label="Paragraphs and lists"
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
              label="Lines of code"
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
        {block.type === "KEY_WORD" && (
          <>
            <TextField
              id={fieldId(block.id)}
              label="Term"
              maxLength={80}
              value={block.term ?? ""}
              onChange={(event) =>
                onEdit({ ...block, term: event.target.value })
              }
            />
            <TextAreaField
              label="Definition"
              hint="Plain text. Shown when a reader opens the word."
              rows={3}
              maxLength={500}
              value={block.definition ?? ""}
              onChange={(event) =>
                onEdit({ ...block, definition: event.target.value })
              }
            />
          </>
        )}
        {block.type === "IMAGE" && (
          <>
            <ImageField
              id={fieldId(block.id)}
              lessonId={lessonId}
              image={block.image}
              // Saved at once: the picture is chosen, not typed.
              onUploaded={(image) => {
                onEdit({ ...block, image });
                onLeave();
              }}
            />
            <TextAreaField
              label="Description"
              hint="For screen readers: what the picture shows, in a sentence or two. Needed to publish."
              rows={2}
              maxLength={250}
              value={block.description ?? ""}
              onChange={(event) =>
                onEdit({ ...block, description: event.target.value })
              }
            />
            <TextField
              label="Caption"
              hint="Optional. Shown under the picture."
              maxLength={200}
              value={block.caption ?? ""}
              onChange={(event) =>
                onEdit({ ...block, caption: event.target.value })
              }
            />
          </>
        )}
        {block.type === "QUIZ" && (
          <QuizEditor
            block={block}
            firstFieldId={fieldId(block.id)}
            onEdit={onEdit}
            onChoose={(quiz) => {
              onEdit(quiz);
              onLeave();
            }}
            onReshape={(request, focusAfter) =>
              onReshapeQuiz(block, request, focusAfter)
            }
          />
        )}
      </div>
    </div>
  );
}
