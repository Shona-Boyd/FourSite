# FourSite

FourSite is an Android puzzle game where 16 words hide in a letter grid, and the word list costs points to see. Find them, then sort them into four groups of four.

[![CI](https://github.com/Shona-Boyd/foursite/actions/workflows/ci.yml/badge.svg)](https://github.com/Shona-Boyd/foursite/actions/workflows/ci.yml)
![License: MIT](https://img.shields.io/badge/code-MIT-blue)

> **Status:** Built, and not going to Google Play. On December 18, 2026 the owner decided not to release FourSite publicly; this repo stays up as a record of how it was built. All 30 puzzles play in order from the pack screen, progress is saved, the grid plays with TalkBack, and an Accessibility page has six options. See the [build log](docs/build-log.md).

<img src="docs/media/gameplay.gif" width="300" alt="A 16-second clip of FourSite on a phone, playing the sample puzzle Under lock and key. The player finds the last hidden word in a letter grid with the word list open, then moves to the sort phase, taps four words, checks the group, and solves two of the four groups.">

_The clip shows the sample puzzle. The 30 pack puzzles stay private._

## How to play

1. Search the grid for 16 hidden words. They run across, down, or diagonally, forward or backward. If you're stuck, you can open the word list for 1 point per word you haven't found.
2. Select a word by dragging across it or by tapping its first and last letter.
3. When you've found all 16, sort them into four groups of four. Tap four words and check them. Solved groups take their color from the order you solve them, so a color never tells you how hard a group was.
4. Your score starts at 100. Each wrong group costs 10 points and each hint costs 5. If you find a real word that isn't one of the 16, you win back 2 points, up to what you've spent. You can't lose; you can only finish with a better or worse score.

## Why I built it

The reason why I wanted to make the app is not only because I wanted to showcase my skills, but that most apps on the market are not geared toward me in this space: a consumer who likes language challenges, the need to pull out a dictionary, and who is not satisfied with basic knowledge.

Most word searches hand you the word list, so the only challenge is scanning. Most grouping puzzles hand you the words, so the only challenge is the links. I wanted a puzzle that makes you think about meaning while you search, with categories that are hard because they're clever, not because the words are obscure.

I also built it the way I'd build any product: a PRD, user stories with acceptance criteria, and a decision record for each tradeoff. Those live in [`docs/`](docs/) next to the code.

## Puzzle design

A puzzle is hard in a good way when:

- Every word is one a general adult reader knows. The difficulty is in the link: "things with keys" (piano, map, Florida, answer) beats "musical instruments."
- At least two words plausibly fit two groups.
- Groups have no difficulty ranking. Each puzzle mixes straight links with wordplay by feel, and some words fit two groups on purpose.
- Words run in all eight directions and cross where they share letters.

The puzzle tool checks the rules code can check, and a human playtest checks the rest. See [content rules](docs/product/prd.md#puzzle-content-rules) and [how to write a puzzle](content/README.md).

The shipped puzzles live in a separate private repo, because every puzzle file holds its answers. This repo has one sample puzzle so the tools and tests run for anyone. See [ADR 0007](docs/decisions/0007-private-puzzle-pack.md). The owner's guide to adding puzzles, [ADDING-PUZZLES.md](https://github.com/Shona-Boyd/foursite-puzzles/blob/main/ADDING-PUZZLES.md), lives in that private repo, so only she can open it.

## Architecture

```
puzzles/authored/*.json              words and categories, written by hand (private repo)
        │
        ▼  tools (command line)      places words, fills the grid, checks the rules
puzzles/built/*.json                 grid, placements, and groups
        │
        ▼  app (Android)             bundles the built puzzles and runs a game
core (plain Kotlin)                  grid, selection, content rules, game state and scoring
```

How a game moves through the app:

```mermaid
flowchart LR
    pack["Pack screen<br/>30 puzzles in order"] -->|open a puzzle| find["Find<br/>16 words in the grid"]
    find -->|all 16 found| sort["Sort<br/>four groups of four"]
    sort -->|all groups solved| results["Results<br/>score and share text"]
    results -->|next puzzle| find
    find -->|back| pack
    sort -->|back| pack
    results -->|all puzzles| pack
    vm(["GameViewModel"]) -.->|saves after every move| file[("progress.json<br/>on the phone")]
    file -.->|read at start| vm
    vm -.->|rules and scoring| core(["core"])
```

The pack screen opens each puzzle once the one before it is finished. The app saves after every move, so a puzzle picks up where the player left off, and time with the app closed doesn't count. The menu on every screen holds Send feedback, which opens the tester form with the puzzle number and app version filled in, and the Accessibility page.

All game rules live in `core`, which has no Android code. The app and the puzzle tool share it, so they can't disagree about the rules, and its tests run in seconds without an emulator. See [ADR 0005](docs/decisions/0005-kotlin-compose-pure-core.md).

## Tech stack

| Part | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose with Material 3, minimum Android 8.0 |
| Game logic | Plain Kotlin module, `core` |
| Puzzle format | JSON with kotlinx.serialization |
| Tests | JUnit 5 for `core` and `tools`, JUnit 4 for app unit tests, Android lint |
| CI | GitHub Actions |

## Product decisions

| Decision | Record |
| --- | --- |
| Find all words before sorting | [ADR 0001](docs/decisions/0001-strict-find-then-sort.md) |
| Score from 100 and never end in a loss | [ADR 0002](docs/decisions/0002-no-lose-scoring.md) |
| Hand-written groups, generated grids | [ADR 0003](docs/decisions/0003-hand-authored-puzzles.md) |
| Ship a puzzle pack before a daily puzzle | [ADR 0004](docs/decisions/0004-pack-before-daily.md) |
| Kotlin and Compose, with logic in plain Kotlin | [ADR 0005](docs/decisions/0005-kotlin-compose-pure-core.md) |
| MIT for code, all rights reserved for puzzles | [ADR 0006](docs/decisions/0006-licensing.md) |
| Keep the puzzle pack in a private repo | [ADR 0007](docs/decisions/0007-private-puzzle-pack.md) |
| Use a 12 by 12 grid with space between words | [ADR 0008](docs/decisions/0008-bigger-grid-with-space-between-words.md) |
| Use a warm, playful look with smooth loops | [ADR 0009](docs/decisions/0009-warm-hand-drawn-look.md) |
| Price the word list and give points back for real words | [ADR 0010](docs/decisions/0010-word-list-and-points-back.md) |
| Check AI-drafted puzzles for microaggressions as well as accuracy | [ADR 0011](docs/decisions/0011-check-ai-drafts-for-microaggressions.md) |
| Stay on Kotlin 2.4 so the security scan can run | [ADR 0012](docs/decisions/0012-kotlin-2-4-for-codeql.md) |
| Make grid letters playable with TalkBack, at 24 dp | [ADR 0013](docs/decisions/0013-grid-letters-with-talkback.md) |

The product requirements are in the [PRD](docs/product/prd.md), and the work is broken into [user stories](docs/product/stories.md).

## Design process

The look came out of six rounds of mockups and feedback, from muted first drafts to a warm, playful page with smooth loops. The [design log](docs/design/design-log.md) walks through each round, and [visual direction](docs/design/visual-direction.md) has the colors, type, and layout.

## Build log

The [build log](docs/build-log.md) records what got done each day, who made each call, and why, including how AI drafts are directed and checked.

## Build and run

Prerequisites: JDK 21 or later and the Android SDK (Android Studio installs it).

```
./gradlew build                     # compile, test, and lint every module
./gradlew :app:installDebug         # install the app on a connected phone or emulator
./gradlew :tools:checkPuzzles       # check the sample puzzle against the content rules
./gradlew :tools:run --args="build content/puzzles/authored/sample-001.json content/puzzles/built"
./gradlew :tools:run --args="show content/puzzles/built/sample-001.json"
```

## Testing

- `core` has unit tests for the grid, selection in all eight directions, every content rule, grid building across many seeds, and the full game flow from find to finish.
- `core` also tests how a drag snaps to the nearest straight line, so a crooked swipe still selects a word.
- The app has a unit test that checks every text color in both themes against WCAG 2.2 AA contrast (4.5 to 1).
- CI builds, tests, lints, and checks every puzzle on each push and pull request, and keeps a debug APK from each run for playtests.
- Accessibility is part of every screen, not a final pass. Screen tests open the real app under Robolectric, play a puzzle start to finish, and run Google's Accessibility Test Framework on each screen, plus checks for TalkBack labels, 48 dp touch targets, headings, and 200% text size. Lint treats its accessibility warnings as errors.
- The grid is a 12 by 12 table for TalkBack. Each letter reads its row, column, and state, and a double tap picks it. A screen test plays a word with double taps only. Grid letters are held to 24 dp, every other target to 48 dp. See [ADR 0013](docs/decisions/0013-grid-letters-with-talkback.md).
- `core` tests that saved progress comes back exactly and that a damaged save starts fresh, and app tests check that time in the background isn't counted.
- A menu on every screen opens Send feedback and an Accessibility page: larger letters, high contrast at 7 to 1, shapes on groups, reduce motion, hide the timer, and vibration. A screen test turns every option on and plays a whole puzzle with them. A unit test checks the high contrast colors against WCAG AAA.
- CodeQL scans the Kotlin code for security problems on each push to main, on pull requests, and once a week. FourSite stays on Kotlin 2.4 until CodeQL can read 2.5. See [ADR 0012](docs/decisions/0012-kotlin-2-4-for-codeql.md).
- Dependabot opens a weekly pull request when a library or GitHub Action has an update. It skips Kotlin 2.5 until CodeQL can read it.

## Roadmap

- **Week 2 (done):** playable find phase on a phone, with its own light and dark theme
- **Week 3 (done):** the warmer look, the sort phase, sort hints, and the results screen with icon share text are in the app
- **Week 3 (done):** saved progress, playing the pack in order, TalkBack on the grid, Send feedback
- **Week 3 (done):** warm dark mode with a Theme choice, and the owner's own icon
- **Week 4 (dropped):** store listing and a Google Play closed test. On December 18, 2026 the owner decided not to release; see the [build log](docs/build-log.md).
- **Next:** the owner keeps adding her own puzzles to the private pack

## License

The source code is under the [MIT License](LICENSE). The Bricolage Grotesque font is under the [SIL Open Font License](licenses/BricolageGrotesque-OFL.txt). The word list for points back comes from the public-domain ENABLE list; see [licenses/word-list.md](licenses/word-list.md). Puzzle content, the game's name, and its art are all rights reserved; see [content/LICENSE](content/LICENSE).
