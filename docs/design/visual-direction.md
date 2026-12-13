# Visual direction: warmer

This is the look chosen in round 6 of the [design log](design-log.md). It applies to the find screen first, and the sort and results screens follow it in week 3.

## Feel

A warm, playful page that invites you to settle in for a few minutes. Personality comes from color, paper texture, background circles, and tilted chips. Lines and text stay clean.

## Color

| Role | Color | Notes |
| --- | --- | --- |
| Page | `#FFDCC2` peach | With a dot texture, dots in the secondary text color at 16% opacity, every 14 dp |
| Background circles | `#FFB98A`, `#FF9F8F`, `#FFD27F` | Solid circles and two outline rings, behind all content |
| Grid card | `#FFFFFF` | Rounded corners, 16 dp |
| Text | `#2B1610` | Grid letters, title, and counts |
| Secondary text | `#5E3D2E` | Greeting and labels. A shade darker than the mockup's `#6B4A3A`, so it still passes 4.5 to 1 where it crosses a background circle |
| Name tag | `#C2410C` with white text | Tilted -3 degrees |
| Word chips | `#2B1610` with white text | Shadow in the word's loop color |
| Loop colors | `#C8326B`, `#C2410C`, `#9A6A00`, `#9C2F2F`, `#8E3B8E` | One per found word, in turn |

Every text color passes WCAG 2.2 AA (4.5 to 1) on its background. Every loop color has at least 4.7 to 1 contrast on white. The app's unit test checks every text pair, including text over each circle, and every loop color against the grid at 3 to 1. A dark theme for this direction is still to come; until then, dark mode keeps the week 2 colors with lighter loop colors.

## Type

- **Bricolage Grotesque** for everything on the find screen: 28 sp extra bold for the puzzle title, 15 sp semibold for grid letters.
- The app bundles Bricolage Grotesque as one variable font under the SIL Open Font License; see [licenses](../../licenses/).

## Grid and loops

- 12 by 12, with space between words (see [ADR 0008](../decisions/0008-bigger-grid-with-space-between-words.md)).
- A found word gets one smooth loop: a rounded oval around the word, 0.38 of a square from the word's center line, drawn in the next loop color. No filled squares.

## Layout

From top to bottom, with generous space between sections:

1. Name tag, then the greeting "Settle in. This is your time."
2. The puzzle's title, such as "Under lock and key". Each puzzle file sets its own.
3. The grid card.
4. A clean count, such as "7 found · 9 left".
5. Found words as tilted chips.
