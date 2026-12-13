# Design log: finding FourSite's look

The find screen went through six rounds of mockups on December 13, 2026. Each round started from the owner's feedback on the one before. This log records what was tried, what the feedback was, and what changed, so the final look has a trail behind it.

The chosen direction is written up in [visual direction](visual-direction.md) and [ADR 0009](../decisions/0009-warm-hand-drawn-look.md).

## The question

Week 2 shipped a working find screen with a plain look: filled color bands over found words, on a quiet background. It worked, but it didn't feel like anything. The goal for week 3 was a look with warmth, whimsy, and personality, an invitation to take 15 minutes for yourself, without copying any existing word game.

## Round 1: first pass

**Tried:** Find, sort, and results screens in muted colors chosen without the owner's input.

**Feedback:** The colors felt muted and understated, and they hadn't been discussed. The sample grid also felt needlessly complex: SPONGE ran straight into MAP, which ran backward along the same row, with CUP right beside them.

**Changed:** Colors became the owner's call from here on. The tangled layout led to [ADR 0008](../decisions/0008-bigger-grid-with-space-between-words.md).

## Round 2: bolder colors and spacing

**Tried:** Three bolder color options, a grid where words never touch end to end, a "show word list" option at 1 point per hidden word, and a 12 by 12 grid beside the 10 by 10.

**Feedback:** Yes to space between words and to keeping all eight directions. Yes to the bigger grid. No to all three color options. The filled squares over found words also had to go, in favor of traditional loops.

**Changed:** The grid moved to 12 by 12 with a spacing rule enforced by the grid builder (CR-9). Colors were paused.

## Round 3: loops

**Tried:** Pen loops and marker loops in gray, on the real 12 by 12 grid.

**Feedback:** Pen loops were the right shape, but the gray screens were too sterile. The loops should feel like they have a soul.

**Changed:** The next round was about mood, not color swatches.

## Round 4: three moods

**Tried:** Three complete moods, each changing type, paper, loop style, and voice together:

- **Kitchen table:** cream paper with a dot texture, a soft serif, and every word circled in its own ink.
- **Block party:** mango paper with big background circles, a sticker tag for the name, and tilted word chips.
- **Golden hour:** dusk colors and a "settle in" greeting.

**Feedback:** Not golden hour's colors, too much. Block party was closest. Keep block party's top section and its off-kilter chips, kitchen table's paper texture, and golden hour's "settle in" line. Drop the found count under the title. The double-pass loops did not work.

## Round 5: the mix

**Tried:** One screen combining those picks, with single loops drawn to look hand-made: a slight wobble and overlapping ends.

**Feedback:** Bring back block party's big background circles.

## Round 6: smooth loops, room, and temperature

**Tried:** The wobble read as wonky, and the screen felt cramped. Round 6 used clean, smooth loops, more space between every section, lighter letters in the grid, and the same screen in three color sets: block party, warmer, and cooler.

**Feedback and edits:** The owner rewrote the greeting to "Settle in. This is your time." and asked for a clean "7 found · 9 left" count in place of the handwritten note, with more space under it, then a few more decorative circles.

**Decision:** Warmer.

## Round 7: sort and results in the warm look

**Tried:** The sort and results screens in the warmer look, with the count and score on one line, white word tiles that turn dark and tilt when picked, and solved groups as tilted color cards.

**Feedback:** The plain "Yes!" after a solved group felt weak, so it became a dark sticker that pops in with a line, kept to one line. Showing difficulty tiers, and a purple group color, felt too close to another game, so the tiers never show and the colors follow solve order instead. The share text should use icons. The lines should rotate, from a list of 20 to 50.

**Decision:** Build it. Picked words lift and turn dark, Shuffle stays, and the hint cost shows on its button.

## What the rounds taught

- **Warmth comes from color, paper, and tilt, not from messy lines.** Smooth loops on a warm, playful page felt more human than wobbly ones.
- **Mood beats swatches.** Three color options on the same plain screen got a no. Three moods with type, paper, and voice changing together got specific, useful feedback.
- **Space is part of the look.** The 12 by 12 grid and the spacing rule were product decisions as much as visual ones.
- **The owner owns the look and the words.** Every color, layout, and line of copy in the final direction was chosen or rewritten by the owner. The mockups were drafts to react to.
