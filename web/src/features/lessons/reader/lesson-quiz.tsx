"use client";

import { useState } from "react";
import type { components } from "@/lib/api/schema";

type Quiz = components["schemas"]["PublishedQuizBlock"];
type Question = components["schemas"]["PublishedQuizQuestion"];

/**
 * A short check inside the lesson (ADR-0019), never on its own page. The
 * reader picks an answer and hears at once whether it is right: a wrong one
 * says to try another, the right one shows why. Nothing is saved and no
 * account is needed. Right and wrong are shown by words and a mark as well
 * as color.
 */
export function LessonQuiz({ quiz }: { quiz: Quiz }) {
  return (
    <section
      aria-labelledby={`quiz-${quiz.id}`}
      className="flex min-w-0 flex-col gap-4 rounded-lg border border-seaglass-line bg-seaglass p-4 md:p-5"
    >
      <h3 id={`quiz-${quiz.id}`}>Check what you learned</h3>
      {quiz.questions.map((question) => (
        <QuizQuestion key={question.id} question={question} />
      ))}
    </section>
  );
}

function QuizQuestion({ question }: { question: Question }) {
  // The answer picked last, or none yet.
  const [picked, setPicked] = useState<string | null>(null);
  const answer = question.answers.find((a) => a.id === picked);

  return (
    <fieldset className="flex min-w-0 flex-col gap-2">
      <legend className="mb-2 font-bold">{question.question}</legend>
      {question.answers.map((option) => {
        const chosen = option.id === picked;
        return (
          <button
            key={option.id}
            type="button"
            onClick={() => setPicked(option.id)}
            className={`flex min-h-11 w-full items-center justify-between gap-3 rounded-md border-2 px-4 py-2 text-left motion-safe:transition-colors ${
              !chosen
                ? "border-seaglass-line bg-surface hover:border-seaglass-deep"
                : option.correct
                  ? "border-palm bg-palm-tint font-bold"
                  : "border-dashed border-terracotta bg-surface"
            }`}
          >
            <span>{option.answer}</span>
            {chosen && (
              <span
                className={`flex shrink-0 items-center gap-1 text-sm font-bold ${
                  option.correct ? "text-palm" : "text-terracotta"
                }`}
              >
                <span aria-hidden="true">{option.correct ? "✓" : "✗"}</span>
                {option.correct ? "Correct" : "Not this one"}
              </span>
            )}
          </button>
        );
      })}
      {/* Read out when it changes, so a screen reader hears the result too. */}
      <p role="status" className="min-h-6">
        {answer &&
          (answer.correct ? (
            <>
              <strong>Correct.</strong> {question.explanation}
            </>
          ) : (
            <>
              <strong>Not quite.</strong> Try another answer.
            </>
          ))}
      </p>
    </fieldset>
  );
}
