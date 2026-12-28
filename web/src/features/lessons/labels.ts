// Words people read for the values the API sends, kept in one place.
import type { components } from "@/lib/api/schema";

export type Area = NonNullable<
  components["schemas"]["AdminLessonResponse"]["area"]
>;
export type LessonStatus =
  components["schemas"]["AdminLessonResponse"]["status"];

// Record<Area, string> fails the build if the API adds an area without a label.
export const areaLabels: Record<Area, string> = {
  FRONT_END: "Front End",
  BACK_END: "Back End",
  DATABASES: "Databases",
  MOBILE: "Mobile",
  SOFTWARE_ENGINEERING: "Software Engineering",
  SECURITY: "Security",
  DEVOPS_TOOLS: "DevOps & Tools",
};

export type CodeLanguage =
  components["schemas"]["PublishedCodeBlock"]["language"];

export const codeLanguageLabels: Record<CodeLanguage, string> = {
  JAVA: "Java",
  JAVASCRIPT: "JavaScript",
  TYPESCRIPT: "TypeScript",
  SQL: "SQL",
  HTML: "HTML",
  CSS: "CSS",
  PYTHON: "Python",
  BASH: "Bash",
};

export const statusLabels: Record<LessonStatus, string> = {
  DRAFT: "Draft",
  PUBLISHED: "Published",
  ARCHIVED: "Archived",
};

const dateFormat = new Intl.DateTimeFormat("en-US", {
  month: "short",
  day: "numeric",
  year: "numeric",
});

/** "Dec 20, 2026" from the API's date-time text. */
export function formatDate(value: string): string {
  return dateFormat.format(new Date(value));
}
