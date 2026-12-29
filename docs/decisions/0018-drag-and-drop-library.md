# ADR-0018: Pragmatic drag and drop for reordering blocks

- **Status:** Accepted
- **Date:** 2026-12-28
- **Decision Owners:** Project Maintainers
- **Related Decisions:** ADR-0004, ADR-0017

## 1. Context

The lesson editor (milestone 5) reorders blocks by drag and drop, within a section and into another one. The API already saves a whole lesson's layout in one request (`PUT /api/admin/lessons/{id}/blocks/order`). The editor needs a library for the dragging itself: the browser's own drag and drop leaves the drop position, flicker as the pointer crosses child elements, scrolling while dragging, and differences between browsers to each page.

The owner is the only admin and will often edit on an Android tablet. They decided on 2026-12-28 that the editor needs no keyboard drag mode and no screen reader announcements of moves, and that ↑ and ↓ buttons on each block are the backup if dragging fails. Every public page keeps the full accessibility rules.

A trial on the owner's Android tablet (two sections of plain blocks, on a throwaway page outside the repository) showed one problem: Android always centres the browser's drag picture under the finger, so a block grabbed by its grip jumped sideways by half its width.

## 2. Decision Drivers

- Works by mouse and by touch on an Android tablet, with the block staying under the finger where it was grabbed
- Drags within a section and into another section, including an empty one, and scrolls the page while dragging
- Leaves the approved look to us: a dark palm edge on the block in use, the dragged block faded, a thick terracotta line where it will land
- Maintained, free, small, and works with React 19
- Needs no outside address in the content security policy (ADR-0013)

## 3. Options Considered

### Option A: Pragmatic drag and drop (Atlassian), with our own drag picture

A thin layer over the browser's drag and drop (core 4.0.2, Apache 2.0), with small add-ons for the nearest edge (top or bottom of a block) and for scrolling while dragging.

#### Advantages

- Actively maintained (releases in December 2026); very small; framework-agnostic
- Draws nothing itself, so the approved look is entirely ours
- In the trial on the owner's tablet, dragging within and between sections, into an empty section and while scrolling all worked

#### Disadvantages

- No keyboard drag mode or announcements (not needed here, by the owner's decision)
- The browser's drag picture is centred under the finger on Android, so the editor hides it (`disableNativeDragPreview`) and draws its own copy of the block, which follows the pointer from the grab point. That is about 30 lines of our own code to keep working
- Its import paths moved between versions (several are marked deprecated), so updates need a check

### Option B: dnd-kit (core 6.3.1 with sortable 10)

Draws the drag with pointer events, so the block follows the finger by itself.

#### Advantages

- Keyboard dragging, announcements and touch built in
- Widely used

#### Disadvantages

- No release since December 2024; its author is rewriting it as `@dnd-kit/react`, still at 0.5 and likely to change
- Larger than A

### Option C: @hello-pangea/dnd (the community fork of react-beautiful-dnd)

#### Advantages

- Excellent keyboard and screen reader support built in

#### Disadvantages

- Runs its own animations, which would have to be matched to the design
- The heaviest option, and slow-moving since February 2025

### Option D: React Aria drag and drop (Adobe)

#### Advantages

- The best accessibility built in; actively maintained

#### Disadvantages

- Dragging works only inside its own list component, whose arrow keys clash with typing in a block's fields
- The largest to add

## 4. Decision

Use **Option A**, Pragmatic drag and drop, with our own drag picture.

- Each block has a grip that starts the drag. The grip sits at the **right** of the block's top bar, so a finger on a tablet does not reach across and cover the block (owner, 2026-12-28; this changes `block-editor.html`, where it is on the left).
- The browser's drag picture is hidden; the editor draws a copy of the block that follows the pointer from where it was grabbed, faded in place underneath.
- The closest-edge add-on decides whether the drop line is above or below a block; each section also accepts drops into its empty space. The auto-scroll add-on scrolls the page near its edges.
- ↑ and ↓ buttons on each block move it one place and cross section edges. Dragging and the arrows send the same layout request.

Option B is kept as the fallback if A stops working on the owner's tablet. C and D are rejected for their size, and D also for clashing with the block's own fields.

## 5. Consequences

### Positive

- The editor drags smoothly by mouse and touch, with the approved look and nothing drawn by the library
- One save path for dragging and the arrows, already validated by the API
- Small, with no outside address to allow

### Negative / Trade-offs

- Our own drag picture and the drop logic are code to maintain and test
- The editor has no keyboard drag mode; the arrow buttons are the only other way to reorder

### Risks and Mitigations

- **A browser update changes touch drag and drop.** The arrows still reorder; dnd-kit is the fallback.
- **Library updates move import paths again.** Dependabot opens the update, and the editor's Playwright tests catch a broken import at build time.
- **Our drag picture lags on a slow device.** It follows both the library's updates and the browser's own drag events; if it still lags, revisit with option B.

## 6. Implementation Notes

- Packages: `@atlaskit/pragmatic-drag-and-drop`, `-hitbox` and `-auto-scroll`, pinned exactly like the other dependencies.
- The drag code belongs in the editor's client components only; public pages never load it.
- The trial bundle, with all three packages and the trial's own code, was 36 KB minified.

## 7. References

- Relevant documentation: Pragmatic drag and drop (atlassian.design/components/pragmatic-drag-and-drop), including `disableNativeDragPreview` and `preserveOffsetOnSource`, whose own notes say Android always centres the native drag preview
- Related ADRs: ADR-0004 (shared block editor), ADR-0013 (content security policy), ADR-0017 (typed block bodies)
- External technical references: dnd-kit, @hello-pangea/dnd, React Aria drag and drop
