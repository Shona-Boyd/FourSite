# Icon ideas (first drafts)

Status: not chosen. On Dec 18, 2026 the owner decided to keep the current icon (four tiles, one of them a lens). These drafts stay here only as a record; none of them is wired in.

Why not: A's letters get too small at launcher size, C reads too close to an existing comic-book logo, and B's shapes only mean something to people who turn on Shapes on groups.

A 512 x 512 store export of the current icon was made for Google Play. After the owner decided not to release, it moved to her private puzzle repo with the other release files.

![Three icon ideas shown at launcher size in round and rounded-square masks, on light and dark home screens](preview.png)

| Idea | What it shows | Why it fits |
| --- | --- | --- |
| **A. The loop** | The white grid card on peach paper, with FOUR and SITE looped in rose and orange, like found words. | It's the game itself, and it spells the name. The letters get small at launcher size. |
| **B. Four stickers** | Four tilted group stickers in honey, apricot, coral and mint on burnt orange, each with an ink shape: circle, triangle, square, diamond. | Four groups of four, and the shapes are the ones the Shapes on groups setting adds, so color is never the only signal. Reads clearly at small sizes. |
| **C. Circled four** | A bold ink 4 circled by hand in rose, on a honey disc and dotted peach paper. | The simplest at small sizes, and the hand-drawn loop matches how found words look. |

All three use the light theme's own colors and Bricolage Grotesque, and keep their main shape inside the adaptive icon's safe zone, so no phone's mask crops it.

## After a pick

- The chosen idea is redrawn as an Android vector (`ic_launcher_foreground.xml` and a background), with letters turned into shapes so no font is needed.
- A one-color version is made for Android's themed icons.
- A 512 by 512 PNG is exported for the Play listing.

`concept-a.png`, `concept-b.png` and `concept-c.png` are each idea at 512 px. `make_previews.py` redraws everything (it needs Pillow).
