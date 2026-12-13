# 0010: Price the word list and give points back for real words

- Status: Accepted
- Date: December 13, 2026
- Amends: [ADR 0002](0002-no-lose-scoring.md)

## Context

The first playtest on a phone, on December 13, surfaced two problems in the find phase.

- The owner found three real words that weren't hidden words, and the game said "That isn't one of the hidden words" each time. Finding a real word is a small win, and the game treated it as a miss.
- When stuck, there was no way forward. The round 2 mockups had shown a word list for 1 point per hidden word, but it wasn't built.

## Options for real words that aren't hidden

1. **Say nothing new.** Keeps the rules simple, but the frustration stays.
2. **Points back.** Each real word wins back a few points, but only points already lost, so the score can't go above 100.
3. **Every few extra words earn a hint.** Rejected: that's another game's mechanic, and FourSite keeps its own (NFR-7).

## Decision

Option 2, chosen by the owner.

- A real word is 4 or more letters, in the bundled word list, read forward or backward along the selection.
- It doesn't count if it's one of the hidden words, or if it sits inside one hidden word, like WORD inside SWORD.
- Each new one gives back 2 points, up to what hints, mistakes, and the word list have cost. Finding the same one again does nothing.

The word list costs 1 point for each word still hidden when the player first opens it. After that, hiding and showing it is free. It's only on offer during the find phase.

## Consequences

The score rule in ADR 0002 gains two terms, and the score now stays between 0 and 100. The app bundles a word list of about 151,000 words, which adds about 400 KB to the download. It's built from the public-domain ENABLE list with offensive words taken out; see [licenses/word-list.md](../../licenses/word-list.md). The list loads after the puzzle, so play starts right away. Extra finds aren't marked on the grid; the message under the count is the only sign.
