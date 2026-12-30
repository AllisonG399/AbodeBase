"use client";

// Every next/image on the site goes through here (images.loaderFile in
// next.config.ts). Lesson images live in Cloudinary (ADR-0007), which makes
// each width on request, in the best format the browser takes (f_auto) and at
// a sensible quality (q_auto), so a phone never downloads a desktop-sized
// picture. c_limit never makes an image larger than it is.

const UPLOAD = "/image/upload/";

export default function cloudinaryLoader({
  src,
  width,
}: {
  src: string;
  width: number;
}): string {
  if (!src.startsWith("https://res.cloudinary.com/") || !src.includes(UPLOAD)) {
    return src;
  }
  return src.replace(UPLOAD, `${UPLOAD}f_auto,q_auto,c_limit,w_${width}/`);
}
