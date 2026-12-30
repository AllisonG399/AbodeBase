// What the lesson's content needs before it can be published: the same rules
// the API checks (PublishService), shown while writing so nothing surprises.
import type { components } from "@/lib/api/schema";

export type Section = components["schemas"]["SectionContentResponse"];
export type Block = components["schemas"]["BlockResponse"];

export function isEmptyBlock(block: Block): boolean {
  switch (block.type) {
    case "HEADING":
      return !block.text?.trim();
    case "TEXT":
      return !block.markdown?.trim();
    case "CODE":
      return !block.code?.trim();
    // Like the API: a key word needs both its term and its definition.
    case "KEY_WORD":
      return !block.term?.trim() || !block.definition?.trim();
    // Like the API: an image needs its picture and a description.
    case "IMAGE":
      return !block.image || !block.description?.trim();
  }
}

/** The content items of the "Ready to publish?" list. */
export function contentChecks(sections: Section[]) {
  return [
    { label: "At least one section", done: sections.length > 0 },
    {
      label: "Every section has a title and a block",
      done:
        sections.length > 0 &&
        sections.every((s) => Boolean(s.title?.trim()) && s.blocks.length > 0),
    },
    {
      label: "No empty blocks",
      done: sections.every((s) => s.blocks.every((b) => !isEmptyBlock(b))),
    },
  ];
}
