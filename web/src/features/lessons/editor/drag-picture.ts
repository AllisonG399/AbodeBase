// Our own picture of a block while it is dragged (ADR-0018). The browser's own
// picture is hidden, because Android always centres it under the finger, so a
// block grabbed by its grip would jump sideways. This copy starts where the
// block is and follows the pointer from the point it was grabbed.

type Point = { clientX: number; clientY: number };

let picture: HTMLElement | null = null;
let grab = { x: 0, y: 0 };

function follow(point: Point) {
  if (picture) {
    picture.style.left = `${point.clientX - grab.x}px`;
    picture.style.top = `${point.clientY - grab.y}px`;
  }
}

// Some browsers report 0,0 in "drag" events; those are skipped.
function onMove(event: DragEvent) {
  if (event.clientX !== 0 || event.clientY !== 0) {
    follow(event);
  }
}

/** Shows the copy, starting exactly over the block. */
export function liftPicture(block: HTMLElement, input: Point) {
  dropPicture();
  const rect = block.getBoundingClientRect();
  grab = { x: input.clientX - rect.left, y: input.clientY - rect.top };

  const copy = block.cloneNode(true) as HTMLElement;
  // A copy to look at only: no duplicate IDs, nothing to focus or read.
  copy.querySelectorAll("[id]").forEach((node) => node.removeAttribute("id"));
  copy.removeAttribute("id");
  // Nor the drag library's own markers, which belong to the real block.
  for (const node of [copy, ...copy.querySelectorAll("*")]) {
    for (const name of node.getAttributeNames()) {
      if (
        name.startsWith("data-drop-target") ||
        name.startsWith("data-draggable") ||
        name === "draggable"
      ) {
        node.removeAttribute(name);
      }
    }
  }
  copy.setAttribute("aria-hidden", "true");
  copy.inert = true;
  Object.assign(copy.style, {
    position: "fixed",
    zIndex: "50",
    pointerEvents: "none",
    margin: "0",
    width: `${rect.width}px`,
    left: `${rect.left}px`,
    top: `${rect.top}px`,
    opacity: "1",
    transform: "rotate(1deg)",
  });
  copy.classList.add("shadow-overlay");
  document.body.appendChild(copy);
  picture = copy;

  document.addEventListener("drag", onMove, true);
  document.addEventListener("dragover", onMove, true);
}

/** Moves the copy with the library's own pointer updates too. */
export function movePicture(input: Point) {
  follow(input);
}

/** Removes the copy when the drag ends, wherever it ends. */
export function dropPicture() {
  document.removeEventListener("drag", onMove, true);
  document.removeEventListener("dragover", onMove, true);
  picture?.remove();
  picture = null;
}
