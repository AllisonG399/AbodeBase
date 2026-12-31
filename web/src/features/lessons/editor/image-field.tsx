"use client";

import Image from "next/image";
import { type ChangeEvent, useId, useState } from "react";
import { ApiError, api, unwrap } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";

type UploadedImage = components["schemas"]["ImageResponse"];

// The API's own limits (AGENTS.md), checked here first so a wrong file is
// refused at once instead of after the upload.
const MAX_BYTES = 4 * 1024 * 1024;
const TYPES = ["image/png", "image/jpeg", "image/webp"];

type Upload =
  | { kind: "idle" }
  | { kind: "uploading" }
  | { kind: "done" }
  | { kind: "failed"; message: string };

/**
 * Chooses an image block's picture: the file goes to the API, which checks it
 * again and stores it in Cloudinary (ADR-0007), then the block points to it.
 * The chosen picture shows above the file box, small.
 */
export function ImageField({
  id,
  lessonId,
  image,
  onUploaded,
}: {
  id: string;
  lessonId: string;
  image: UploadedImage | null;
  onUploaded: (image: UploadedImage) => void;
}) {
  const [upload, setUpload] = useState<Upload>({ kind: "idle" });
  const hintId = useId();
  const statusId = useId();

  async function choose(event: ChangeEvent<HTMLInputElement>) {
    const input = event.currentTarget;
    const file = input.files?.[0];
    if (!file) {
      return;
    }
    if (!TYPES.includes(file.type)) {
      setUpload({
        kind: "failed",
        message: "Choose a PNG, JPEG or WebP image.",
      });
      input.value = "";
      return;
    }
    if (file.size > MAX_BYTES) {
      setUpload({
        kind: "failed",
        message: "Choose an image of 4 MB or less.",
      });
      input.value = "";
      return;
    }

    setUpload({ kind: "uploading" });
    const form = new FormData();
    form.append("file", file);
    try {
      const uploaded = await unwrap(
        api.POST("/api/admin/lessons/{lessonId}/images", {
          params: { path: { lessonId } },
          // The typed body names the field; the browser sends the form itself.
          body: {} as { file: string },
          bodySerializer: () => form,
        }),
      );
      setUpload({ kind: "done" });
      onUploaded(uploaded);
    } catch (error) {
      setUpload({
        kind: "failed",
        message:
          error instanceof ApiError
            ? error.message
            : "We couldn't reach AbodeBase.",
      });
    } finally {
      input.value = "";
    }
  }

  return (
    <div className="flex flex-col gap-2">
      {image && (
        <Image
          src={image.url}
          width={image.width}
          height={image.height}
          // The description field below says what it shows.
          alt=""
          sizes="20rem"
          // A set width keeps its space while it loads, as in the reader.
          className="h-auto w-full max-w-80 self-start rounded-md border border-line bg-linen"
        />
      )}
      <label htmlFor={id} className="font-semibold">
        {image ? "Replace the image" : "Image file"}
      </label>
      <p id={hintId} className="text-sm text-ink-muted">
        PNG, JPEG or WebP, 4 MB or less. Large pictures are made at most 2400 px
        wide, and location details are removed.
      </p>
      <input
        id={id}
        type="file"
        accept={TYPES.join(",")}
        aria-describedby={`${hintId} ${statusId}`}
        aria-invalid={upload.kind === "failed" || undefined}
        disabled={upload.kind === "uploading"}
        onChange={choose}
        className="min-h-11 w-full min-w-0 rounded-md border border-ink-muted bg-white p-2 text-sm file:mr-3 file:min-h-9 file:cursor-pointer file:rounded-md file:border-0 file:bg-palm file:px-3 file:font-semibold file:text-linen"
      />
      <p
        id={statusId}
        role={upload.kind === "failed" ? "alert" : "status"}
        className={
          upload.kind === "failed"
            ? "text-sm font-semibold text-terracotta"
            : "text-sm text-ink-muted"
        }
      >
        {upload.kind === "uploading" && "Uploading…"}
        {upload.kind === "done" && "Image uploaded."}
        {upload.kind === "failed" && upload.message}
      </p>
    </div>
  );
}
