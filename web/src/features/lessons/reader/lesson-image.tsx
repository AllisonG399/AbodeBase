import Image from "next/image";

/**
 * A lesson's picture, with its description for screen readers and its
 * caption below. Width and height keep its space while it loads, so the text
 * never jumps. Cloudinary sends the size each screen needs
 * (lib/cloudinary-loader.ts).
 */
export function LessonImage({
  url,
  width,
  height,
  description,
  caption,
}: {
  url: string;
  width: number;
  height: number;
  description: string;
  caption: string | null;
}) {
  return (
    <figure className="flex flex-col gap-2">
      <Image
        src={url}
        width={width}
        height={height}
        alt={description}
        // The lesson column is at most 48rem wide, and the full width below 1280 px.
        sizes="(min-width: 80rem) 48rem, 100vw"
        className="h-auto w-full rounded-lg border border-line bg-linen"
      />
      {caption && (
        <figcaption className="text-sm text-ink-muted">{caption}</figcaption>
      )}
    </figure>
  );
}
