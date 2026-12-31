"use client";

import { Button } from "@/components/ui/button";
import { TextAreaField } from "@/components/ui/text-area-field";
import { TextField } from "@/components/ui/text-field";
import type { components } from "@/lib/api/schema";

type QuizBlock = components["schemas"]["QuizBlockResponse"];
type QuizRequest = components["schemas"]["QuizBlockRequest"];
type Question = components["schemas"]["QuizQuestionResponse"];

// The API's limits (ADR-0019).
const MAX_QUESTIONS = 5;
const MIN_ANSWERS = 2;
const MAX_ANSWERS = 4;

/** A new question, as in the mockup: two empty answers, the first one correct. */
export const blankQuestion = {
  question: "",
  explanation: "",
  answers: [
    { answer: "", correct: true },
    { answer: "", correct: false },
  ],
};

/** What a quiz sends when it is saved: the whole quiz, keeping every ID. */
export function quizRequest(block: QuizBlock): QuizRequest {
  return {
    type: "QUIZ",
    questions: block.questions.map((question) => ({
      id: question.id,
      question: question.question ?? "",
      explanation: question.explanation ?? "",
      answers: question.answers.map((answer) => ({
        id: answer.id,
        answer: answer.answer ?? "",
        correct: answer.correct,
      })),
    })),
  };
}

/**
 * After adding or removing a question or answer, the saved quiz brings the
 * new IDs. Text typed meanwhile is kept, by ID, so nothing typed is lost.
 */
export function keepTyping(current: QuizBlock, saved: QuizBlock): QuizBlock {
  const questions = new Map(current.questions.map((q) => [q.id, q]));
  return {
    ...saved,
    questions: saved.questions.map((question) => {
      const typed = questions.get(question.id);
      if (!typed) {
        return question;
      }
      const answers = new Map(typed.answers.map((a) => [a.id, a]));
      return {
        ...question,
        question: typed.question,
        explanation: typed.explanation,
        answers: question.answers.map((answer) => {
          const typedAnswer = answers.get(answer.id);
          return typedAnswer
            ? {
                ...answer,
                answer: typedAnswer.answer,
                correct: typedAnswer.correct,
              }
            : answer;
        }),
      };
    }),
  };
}

export const questionFieldId = (questionId: string) =>
  `quiz-question-${questionId}`;
export const answerFieldId = (answerId: string) => `quiz-answer-${answerId}`;
export const addQuestionId = (blockId: string) =>
  `quiz-add-question-${blockId}`;
export const addAnswerId = (questionId: string) =>
  `quiz-add-answer-${questionId}`;

/**
 * The form for one quiz block (ADR-0019), from block-editor.html: each
 * question with 2 to 4 answers, a radio button for the correct one, and why
 * it is correct. Typing is saved after a pause like any block; adding or
 * removing a question or answer is saved at once, because the API gives the
 * new one its ID.
 */
export function QuizEditor({
  block,
  firstFieldId,
  onEdit,
  onChoose,
  onReshape,
}: {
  block: QuizBlock;
  /** The editor focuses this field when the block is new. */
  firstFieldId: string;
  /** Typing: saved after a pause. */
  onEdit: (block: QuizBlock) => void;
  /** A choice, such as the correct answer: saved at once. */
  onChoose: (block: QuizBlock) => void;
  /** Adding or removing: saved at once, then the cursor goes to the field named. */
  onReshape: (
    request: QuizRequest,
    focusAfter: (saved: QuizBlock) => string,
  ) => void;
}) {
  function editQuestion(index: number, change: Partial<Question>) {
    onEdit({
      ...block,
      questions: block.questions.map((q, i) =>
        i === index ? { ...q, ...change } : q,
      ),
    });
  }

  function editAnswer(index: number, answerIndex: number, answer: string) {
    const question = block.questions[index];
    editQuestion(index, {
      answers: question.answers.map((a, j) =>
        j === answerIndex ? { ...a, answer } : a,
      ),
    });
  }

  function chooseCorrect(index: number, answerIndex: number) {
    onChoose({
      ...block,
      questions: block.questions.map((q, i) =>
        i === index
          ? {
              ...q,
              answers: q.answers.map((a, j) => ({
                ...a,
                correct: j === answerIndex,
              })),
            }
          : q,
      ),
    });
  }

  // The current quiz with one change to its list of questions or answers.
  function reshaped(
    change: (questions: QuizRequest["questions"] & object) => void,
  ): QuizRequest {
    const request = quizRequest(block);
    const questions = request.questions ?? [];
    change(questions);
    return { ...request, questions };
  }

  function addQuestion() {
    onReshape(
      reshaped((questions) => questions.push(structuredClone(blankQuestion))),
      (saved) =>
        questionFieldId(saved.questions[saved.questions.length - 1].id),
    );
  }

  function removeQuestion(index: number) {
    onReshape(
      reshaped((questions) => questions.splice(index, 1)),
      () => addQuestionId(block.id),
    );
  }

  function addAnswer(index: number) {
    onReshape(
      reshaped((questions) =>
        questions[index].answers?.push({ answer: "", correct: false }),
      ),
      (saved) => {
        const answers = saved.questions[index].answers;
        return answerFieldId(answers[answers.length - 1].id);
      },
    );
  }

  function removeAnswer(index: number, answerIndex: number) {
    const questionId = block.questions[index].id;
    onReshape(
      reshaped((questions) => {
        const answers = questions[index].answers ?? [];
        const [removed] = answers.splice(answerIndex, 1);
        // The correct answer gone, the first one takes its place, as in the mockup.
        if (removed?.correct && answers.length > 0) {
          answers[0].correct = true;
        }
      }),
      () => addAnswerId(questionId),
    );
  }

  return (
    <div className="flex flex-col gap-4">
      {block.questions.map((question, index) => {
        const number = index + 1;
        return (
          <fieldset
            key={question.id}
            className="flex min-w-0 flex-col gap-3 rounded-lg border border-line p-3"
          >
            <legend className="px-1 font-bold">Question {number}</legend>
            <TextField
              id={index === 0 ? firstFieldId : questionFieldId(question.id)}
              label="Question"
              maxLength={250}
              value={question.question ?? ""}
              onChange={(event) =>
                editQuestion(index, { question: event.target.value })
              }
            />

            {/* The radio buttons are one group, named by this legend. */}
            <fieldset className="flex min-w-0 flex-col gap-2">
              <legend className="font-semibold">Answers</legend>
              <p className="text-sm text-ink-muted">
                Choose the correct one with the round button.
              </p>
              {question.answers.map((answer, answerIndex) => (
                // On a phone, Remove moves to its own line so the answer keeps its width.
                <div
                  key={answer.id}
                  className="flex min-w-0 flex-wrap items-end gap-2"
                >
                  {/* The round button and its answer always stay on one line. */}
                  <div className="flex min-w-0 grow basis-48 items-end gap-2">
                    <label className="flex min-h-11 min-w-11 shrink-0 cursor-pointer items-center justify-center">
                      <input
                        type="radio"
                        name={`correct-${question.id}`}
                        checked={answer.correct}
                        onChange={() => chooseCorrect(index, answerIndex)}
                        className="size-5 accent-palm"
                      />
                      <span className="sr-only">
                        Answer {answerIndex + 1} is correct
                      </span>
                    </label>
                    <TextField
                      id={answerFieldId(answer.id)}
                      label={`Answer ${answerIndex + 1}`}
                      maxLength={200}
                      value={answer.answer ?? ""}
                      onChange={(event) =>
                        editAnswer(index, answerIndex, event.target.value)
                      }
                      className="min-w-0 flex-1"
                    />
                  </div>
                  {question.answers.length > MIN_ANSWERS && (
                    <Button
                      variant="plain"
                      className="ml-auto"
                      onClick={() => removeAnswer(index, answerIndex)}
                      aria-label={`Remove answer ${answerIndex + 1} from question ${number}`}
                    >
                      Remove
                    </Button>
                  )}
                </div>
              ))}
              {question.answers.length < MAX_ANSWERS && (
                <Button
                  id={addAnswerId(question.id)}
                  variant="plain"
                  className="self-start"
                  onClick={() => addAnswer(index)}
                  aria-label={`Add answer to question ${number}`}
                >
                  Add answer
                </Button>
              )}
            </fieldset>

            <TextAreaField
              label="Why is it correct?"
              hint="Shown once the reader picks the correct answer."
              rows={2}
              maxLength={500}
              value={question.explanation ?? ""}
              onChange={(event) =>
                editQuestion(index, { explanation: event.target.value })
              }
            />
            {block.questions.length > 1 && (
              <Button
                variant="plain"
                className="self-start"
                onClick={() => removeQuestion(index)}
                aria-label={`Remove question ${number}`}
              >
                Remove question
              </Button>
            )}
          </fieldset>
        );
      })}
      {block.questions.length < MAX_QUESTIONS && (
        <Button
          id={addQuestionId(block.id)}
          variant="plain"
          className="self-start"
          onClick={addQuestion}
        >
          Add question
        </Button>
      )}
    </div>
  );
}
