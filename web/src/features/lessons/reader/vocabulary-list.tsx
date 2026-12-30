"use client";

import { useEffect, useId, useRef, useState } from "react";
import { Button } from "@/components/ui/button";
import { FoldBelowWide } from "@/components/ui/fold-below-wide";
import { cx } from "@/lib/cx";

export type VocabularyWord = { id: string; term: string; definition: string };

/**
 * The lesson's key words, in lesson order, each a button that opens its
 * definition. The definition is the browser's own modal <dialog>: focus moves
 * into it, Escape, the Close button or a click outside closes it, and focus
 * goes back to the word. No key words, no list. Below 1280 px the list sits
 * above the lesson, folded up.
 */
export function VocabularyList({
  words,
  className,
}: {
  words: VocabularyWord[];
  className?: string;
}) {
  const ref = useRef<HTMLDialogElement>(null);
  const [chosen, setChosen] = useState<VocabularyWord | null>(null);
  const termId = useId();

  // Opened once React has drawn the chosen word, so the dialog is announced
  // with the right name.
  useEffect(() => {
    if (chosen && !ref.current?.open) {
      ref.current?.showModal();
    }
  }, [chosen]);

  if (words.length === 0) {
    return null;
  }

  return (
    <section
      aria-label="Vocabulary"
      className={cx(
        "rounded-xl border border-sand-line bg-sand shadow-card",
        className,
      )}
    >
      <FoldBelowWide title="Vocabulary">
        {/* Words wrap side by side on smaller screens, one per line beside the lesson. */}
        <ul className="flex flex-wrap gap-2 xl:flex-col">
          {words.map((word) => (
            <li key={word.id} className="max-w-full">
              <button
                type="button"
                aria-haspopup="dialog"
                onClick={() => setChosen(word)}
                className="inline-flex min-h-11 max-w-full items-center rounded-md border border-sand-line bg-surface px-3 py-2 text-left font-bold break-words text-palm hover:bg-palm-tint motion-safe:transition-colors xl:w-full"
              >
                {word.term}
              </button>
            </li>
          ))}
        </ul>
      </FoldBelowWide>

      <dialog
        ref={ref}
        aria-labelledby={termId}
        // Escape and the Close button both end here.
        onClose={() => setChosen(null)}
        // The dialog itself is clicked only outside its content, on the backdrop.
        onClick={(event) => {
          if (event.target === event.currentTarget) {
            event.currentTarget.close();
          }
        }}
        className="m-auto w-[min(28rem,calc(100vw-2rem))] rounded-xl border border-line bg-surface p-0 text-ink shadow-overlay backdrop:bg-ink/50"
      >
        {chosen && (
          <div className="flex flex-col gap-2 p-6">
            <p className="text-sm font-semibold text-ink-muted">Vocabulary</p>
            <h2 id={termId} className="text-h3 break-words">
              {chosen.term}
            </h2>
            {/* Plain text: the line breaks the admin typed are kept. */}
            <p className="whitespace-pre-line">{chosen.definition}</p>
            <div className="mt-4 flex justify-end">
              <Button autoFocus onClick={() => ref.current?.close()}>
                Close
              </Button>
            </div>
          </div>
        )}
      </dialog>
    </section>
  );
}
