# Build log

Dated entries on how FourSite gets built: what got done, who made each call, and why. FourSite is also a record of working with AI. In the owner's words:

> This project is for me but also to showcase my AI skill. Because people think AI is just telling a computer what to do... and that is not how any of that works.

Puzzle answers stay out of this log, because the puzzle pack is private ([ADR 0007](decisions/0007-private-puzzle-pack.md)).

## December 14, 2026: drafting the puzzle pack

**Where it ended:** 16 of the 30 puzzles are built into the private pack. Puzzles 17 to 21 are drafted and waiting for the owner's review. The first batch is due December 20.

### How the work was split

The owner handed puzzle drafting to an AI assistant, in rounds of five. She reviews the groups only, not the word search. Every title, group name and word is hers to change or okay, and nothing is built until she okays it. After her okay, the assistant builds the grid, checks it against the content rules, scans the whole grid for offensive words, and pushes it to the private pack.

### Setting the bar

She approved two of the first five drafts, one of them after cutting a word from a five-word group. She rejected the other three. In her words: "I felt they were stereotypical and insulting." They leaned on slang and identity-based categories.

She rewrote two of them herself, using specific craft and culture vocabulary from around the world. Those rewrites became the standard for every later draft. The assistant redrafted the third to that standard, and she renamed its groups in her own voice.

This led to [ADR 0011](decisions/0011-check-ai-drafts-for-microaggressions.md) and content rule CR-10: every AI-drafted puzzle is assessed for microaggressions as well as accuracy before it's built. The same day she added her reason for building FourSite to the README.

### Her calls on words and groups

- Asked to replace a dye technique because its name sounds close to another word. In her words: "I know the difference, but you know."
- Flagged a word she didn't understand in its group, and it was replaced.
- Renamed groups so they read in her voice.
- Sent her own edits to puzzles 7 to 11, 14 and 15, and wrote puzzle 16 herself.
- Chose the replacement word each time a group needed one.

### Taking pushback

The assistant's checks caught problems in her edits as well as its own:

- A word that hid a crude word inside it.
- A word that repeated an answer from an earlier puzzle.
- A word used in two puzzles in the same round.
- A word in a "shares this root" group that doesn't come from that root.

She took each correction and picked the replacement.
