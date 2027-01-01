import Link from "next/link";
import { buttonClasses } from "@/components/ui/button";
import { Card } from "@/components/ui/card";

const steps = [
  ["Read", "One idea, in short sections with an outline."],
  ["Look up words", "Key words open their meaning beside the lesson."],
  ["Check yourself", "Answer the quiz and see why at once."],
];

/**
 * For visitors new to the site: how a lesson works. The "where to start"
 * list of courses takes its place once courses exist (milestone 7).
 */
export function NewHere() {
  return (
    <Card as="aside" aria-labelledby="new-here" className="flex flex-col gap-3">
      <h2 id="new-here" className="text-h3">
        New here?
      </h2>
      <p className="text-ink-muted">How a lesson works:</p>
      <ol className="flex list-decimal flex-col gap-3 pl-5">
        {steps.map(([title, text]) => (
          <li key={title}>
            <strong className="block">{title}</strong>
            <span className="text-sm text-ink-muted">{text}</span>
          </li>
        ))}
      </ol>
      <Link href="/lessons" className={buttonClasses("primary", "w-full")}>
        Browse lessons
      </Link>
    </Card>
  );
}
