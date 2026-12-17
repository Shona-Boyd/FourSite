# 0013: Grid letters with TalkBack, and their touch size

- Status: Proposed, for the owner's okay
- Date: December 17, 2026

## Context

The letter grid was drawn as one picture, so TalkBack could read it but not play it (WP-16, NFR-6).

Android's guideline is a 48 by 48 dp touch target. A 12 by 12 grid on a phone leaves each letter about 29 dp wide, so the letters can't meet it without a grid too big for the screen.

## Decision

Each letter is its own item in a 12 by 12 table for TalkBack. It reads the letter, its row and column, and whether it's picked or in a found word. A double tap picks it, the same as a tap: pick the first letter of a word, then the last. The found message is read aloud as before.

Grid letters are held to WCAG 2.5.8's minimum of 24 by 24 instead of 48 by 48. Every other tap target still has to be 48 by 48, and the screen tests check both. Google's own size check is turned off in the tests, because it can't tell grid letters apart from buttons. The tests' own 48 dp check covers everything else.

## Consequences

TalkBack players can play the find phase with double taps only. They have to swipe through letters one at a time, which is slow on a 144-letter grid. A faster way, such as reading a whole row at once, can come after the owner plays it with TalkBack on her phone.

The Play Console's pre-launch report may still flag the grid letters as small.
