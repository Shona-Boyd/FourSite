# 0008: Use a 12 by 12 grid with space between words

- Status: Accepted
- Date: December 13, 2026

## Context

In the first sample puzzle, SPONGE ran straight into MAP, which ran backward along the same row, with CUP starting right beside them. The grid was correct but felt needlessly complex. At 10 by 10, the 16 words fill about 8 in 10 squares, so words sit side by side even when they don't touch.

## Options

1. **Forward-only words.** Fewer directions to scan, but it makes the find phase too easy for a game built to make you think.
2. **Keep all eight directions and add space between words.** No two words overlap or touch end to end along the same line.
3. **Option 2 plus a 12 by 12 grid.** The same 16 words fill about 6 in 10 squares, so they spread out.

## Decision

Option 3. Words still run in all eight directions. Forward-only grids may come later as a player setting.

## Consequences

Letters are about a sixth smaller on a phone. The grid builder enforces the spacing rule, and the puzzle tool reports any built puzzle that breaks it as CR-9. Existing built puzzles need a rebuild.
