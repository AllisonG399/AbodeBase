// The saved draft in the shape readers get (ADR-0006), for the admin's
// preview. A draft may still have gaps, so they show by name instead of
// disappearing: "Untitled section 2", "Untitled heading", "No image chosen yet", "Untitled question 1".
import type { PublishedDocument } from "../reader/lesson-body";
import type { Section } from "./content-checks";

export function toPreview(sections: Section[]): PublishedDocument {
  return {
    sections: sections.map((section, index) => ({
      id: section.id,
      title: section.title?.trim() || `Untitled section ${index + 1}`,
      blocks: section.blocks.map((block) => {
        switch (block.type) {
          case "HEADING":
            return {
              type: "HEADING",
              id: block.id,
              text: block.text?.trim() || "Untitled heading",
            };
          case "TEXT":
            return {
              type: "TEXT",
              id: block.id,
              markdown: block.markdown ?? "",
            };
          case "CODE":
            return {
              type: "CODE",
              id: block.id,
              language: block.language,
              code: block.code ?? "",
            };
          case "KEY_WORD":
            return {
              type: "KEY_WORD",
              id: block.id,
              term: block.term?.trim() ?? "",
              definition: block.definition ?? "",
            };
          case "IMAGE":
            if (!block.image) {
              return {
                type: "TEXT",
                id: block.id,
                markdown: "**No image chosen yet.**",
              };
            }
            return {
              type: "IMAGE",
              id: block.id,
              imageId: block.image.id,
              url: block.image.url,
              width: block.image.width,
              height: block.image.height,
              description: block.description?.trim() ?? "",
              caption: block.caption?.trim() || null,
            };
          case "QUIZ":
            return {
              type: "QUIZ",
              id: block.id,
              questions: block.questions.map((question, number) => ({
                id: question.id,
                question:
                  question.question?.trim() ||
                  `Untitled question ${number + 1}`,
                explanation: question.explanation ?? "",
                answers: question.answers.map((answer, index) => ({
                  id: answer.id,
                  answer: answer.answer?.trim() || `Empty answer ${index + 1}`,
                  correct: answer.correct,
                })),
              })),
            };
        }
      }),
    })),
  };
}
