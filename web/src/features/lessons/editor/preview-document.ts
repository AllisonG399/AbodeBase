// The saved draft in the shape readers get (ADR-0006), for the admin's
// preview. A draft may still have gaps, so they show by name instead of
// disappearing: "Untitled section 2", "Untitled heading".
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
        }
      }),
    })),
  };
}
