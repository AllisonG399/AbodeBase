/** The longest web address the API accepts. */
export const MAX_SLUG_LENGTH = 80;

/**
 * A web address from a title: "How to center a div" becomes
 * "how-to-center-a-div". Accents are dropped, anything else that is not a
 * letter or number becomes one hyphen, and it fits the API's 80 characters.
 */
export function slugify(title: string): string {
  return title
    .normalize("NFKD")
    .replace(/[\u0300-\u036f]/g, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .slice(0, MAX_SLUG_LENGTH)
    .replace(/^-+|-+$/g, "");
}
