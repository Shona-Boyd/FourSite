# Puzzle content

Puzzle content, the game's name, and its art are all rights reserved. They aren't covered by the MIT license that applies to the source code. See [LICENSE](LICENSE).

## Folders

- `puzzles/authored`: puzzles as the author writes them, with words and categories only
- `puzzles/built`: the same puzzles with a grid, made by the puzzle tool

`sample-001` is an example for tests and the docs. It isn't part of the shipped pack, which lives in a separate private repo so its answers stay private ([ADR 0007](../docs/decisions/0007-private-puzzle-pack.md)).

## Write a puzzle

1. Copy `puzzles/authored/sample-001.json` and give it a new `id`.
2. Write four groups of four words. Give each group a `category` and a `tier` from 1 (most direct) to 4 (wordplay).
3. Build it:

   ```
   ./gradlew :tools:run --args="build content/puzzles/authored/<id>.json content/puzzles/built"
   ```

4. If the tool reports a broken rule, fix the words and build again.
5. Have someone who didn't write the puzzle solve it, and note any second grouping they argue for.

## Rules the tool checks

| Rule | What it means |
| --- | --- |
| CR-1 | Exactly four groups of four unique words |
| CR-2 | Each word is 3 to 9 letters, A to Z only |
| CR-3 | No word contains another word from the same puzzle, forward or backward |
| CR-4 | Each word appears in the grid exactly once |
| CR-7 | One group in each tier, 1 to 4 |

The full list, including the rules that need a person to judge, is in the [PRD](../docs/product/prd.md#puzzle-content-rules).
