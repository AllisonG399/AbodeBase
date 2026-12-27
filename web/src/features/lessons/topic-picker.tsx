"use client";

import { Button } from "@/components/ui/button";
import { TextField } from "@/components/ui/text-field";
import { useId, useRef, useState } from "react";

/** The most languages and tools a lesson can have (ADR-0016). */
export const MAX_TOPICS = 5;

/** The longest name the API accepts for one. */
const MAX_TOPIC_LENGTH = 40;

/**
 * "Languages and tools": names added one at a time with Enter or Add, shown as
 * chips that each have a remove button. Changes are announced, and focus never
 * gets lost when a chip disappears.
 */
export function TopicPicker({
  topics,
  onChange,
  error,
}: {
  topics: string[];
  onChange: (topics: string[]) => void;
  error?: string[];
}) {
  const labelId = useId();
  const [text, setText] = useState("");
  const [announcement, setAnnouncement] = useState("");
  const inputRef = useRef<HTMLInputElement>(null);
  const full = topics.length >= MAX_TOPICS;

  function add() {
    const name = text.trim().replace(/\s+/g, " ");
    if (!name) {
      return;
    }

    // The API reuses a name whatever its case, so the same one twice is a no-op.
    const already = topics.some(
      (topic) => topic.toLowerCase() === name.toLowerCase(),
    );
    const next = already ? topics : [...topics, name];

    onChange(next);
    setText("");
    setAnnouncement(
      already
        ? `${name} is already added.`
        : next.length >= MAX_TOPICS
          ? `${name} added. That is the limit of ${MAX_TOPICS}.`
          : `${name} added.`,
    );
  }

  function remove(name: string) {
    onChange(topics.filter((topic) => topic !== name));
    setAnnouncement(`${name} removed.`);
    // The pressed button is gone, so focus goes back to the text box.
    inputRef.current?.focus();
  }

  return (
    <div role="group" aria-labelledby={labelId} className="flex flex-col gap-2">
      <span id={labelId} className="font-semibold text-ink">
        Languages and tools
      </span>

      {topics.length > 0 && (
        <ul className="flex flex-wrap gap-2">
          {topics.map((topic) => (
            <li
              key={topic}
              className="inline-flex items-center gap-1 rounded-full border border-palm-tint-line bg-palm-tint py-0.5 pr-0.5 pl-3 font-semibold text-ink"
            >
              {topic}
              <button
                type="button"
                aria-label={`Remove ${topic}`}
                onClick={() => remove(topic)}
                className="inline-flex size-11 items-center justify-center rounded-full text-lg text-palm hover:bg-surface"
              >
                <span aria-hidden="true">×</span>
              </button>
            </li>
          ))}
        </ul>
      )}

      <div className="flex items-end gap-2">
        <TextField
          ref={inputRef}
          label="Add a language or tool"
          hint={
            full
              ? `That is the limit of ${MAX_TOPICS}. Remove one to add another.`
              : `Optional, up to ${MAX_TOPICS}, such as Java or Spring Boot.`
          }
          error={error}
          value={text}
          maxLength={MAX_TOPIC_LENGTH}
          disabled={full}
          autoComplete="off"
          enterKeyHint="done"
          className="flex-1"
          onChange={(event) => setText(event.target.value)}
          onKeyDown={(event) => {
            // Enter adds the name instead of saving the whole form.
            if (event.key === "Enter") {
              event.preventDefault();
              add();
            }
          }}
        />
        <Button variant="plain" onClick={add} disabled={full}>
          Add
        </Button>
      </div>

      {/* Always on the page, so each change is read out. */}
      <p role="status" className="sr-only">
        {announcement}
      </p>
    </div>
  );
}
