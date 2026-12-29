// Lets the lesson form's Publish button wait for the content editor's
// unsaved typing, so publishing never misses the last few words.

type Saver = () => Promise<boolean>;

let saver: Saver | null = null;

/** Called by the content editor while it is on the page. */
export function registerContentSaver(save: Saver): () => void {
  saver = save;
  return () => {
    if (saver === save) {
      saver = null;
    }
  };
}

/** Sends any waiting content saves now. False if one of them failed. */
export function saveContentNow(): Promise<boolean> {
  return saver ? saver() : Promise.resolve(true);
}
