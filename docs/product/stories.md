# User stories

Stories trace back to the [PRD](prd.md) requirements. Each one has acceptance criteria and a target week. When the repo moves to GitHub, each story becomes an issue with the same ID, and each week becomes a milestone.

Sizes are S (half a day or less), M (about a day), and L (two days or more).

Every story that adds or changes a screen includes accessibility in its acceptance criteria (NFR-9). It works with TalkBack and with taps only, it passes the screen accessibility tests in CI, and color is never the only signal. WP-16 is the full TalkBack pass on a phone, not the first time accessibility comes up.

## Summary

| ID | Story | Epic | Week | Size | Traces to |
| --- | --- | --- | --- | --- | --- |
| WP-1 | Set up the repo, build, and CI | Foundation | 1 | S | Goal 3 |
| WP-2 | Model a grid and its words | Game logic | 1 | M | FR-1 |
| WP-3 | Turn a selection into a word | Game logic | 1 | M | FR-2, FR-3 |
| WP-4 | Define the puzzle file format | Content | 1 | S | FR-12 |
| WP-5 | Check a puzzle against the content rules | Content | 1 | M | CR-1 to CR-4 |
| WP-6 | Build a grid from a puzzle file | Content | 1 | L | FR-12, CR-4 |
| WP-7 | Track game progress and score | Game logic | 1 | M | FR-5 to FR-8 |
| WP-8 | Show the grid and select words on a phone | Find phase | 2 | L | FR-1, FR-2, FR-4 |
| WP-9 | Load bundled puzzles | Find phase | 2 | S | FR-10 |
| WP-10 | Apply the game's own theme, light and dark | Find phase | 2 | M | NFR-5, NFR-7 |
| WP-11 | Sort found words into groups | Sort phase | 3 | L | FR-5, FR-6 |
| WP-12 | Use hints | Sort phase | 3 | M | FR-8 |
| WP-13 | See results and share them | Finish | 3 | M | FR-9 |
| WP-14 | Save and resume progress | Progress | 3 | M | FR-11, FR-13 |
| WP-15 | Play the pack in order | Progress | 3 | S | FR-10 |
| WP-16 | Play with TalkBack and taps only | Accessibility | 3 | M | NFR-6 |
| WP-17 | Prepare the store listing and privacy policy | Release | 4 | M | NFR-2 |
| WP-18 | Ship a signed build to the closed test | Release | 4 | M | Goal 1 |
| WP-19 | Finish the portfolio README | Release | 4 | M | Goal 3 |
| WP-20 | Keep puzzle answers out of the public repo | Content | 1 | S | NFR-8 |

## Week 1: game logic and puzzle tool

### WP-1: Set up the repo, build, and CI

As a reviewer of this portfolio, I want the project to build and test with one command, so that I can trust the code without setting anything up by hand.

- Given a fresh clone, when I run `./gradlew build`, then all modules compile and all tests pass.
- Given a push or pull request, when CI runs, then it builds, tests, and validates every bundled puzzle.
- The repo has an MIT license for code and a separate notice for puzzle content and branding.

### WP-2: Model a grid and its words

As a player, I want a square grid of letters with words hidden in any of eight directions, so that the search is a real challenge.

- A grid holds a square of uppercase letters A to Z.
- A word placement has a start cell and one of eight directions, and stays inside the grid.
- Reading a placement from the grid returns the word.

### WP-3: Turn a selection into a word

As a player, I want to select a line of letters and have the game recognize a hidden word, so that finding a word feels immediate.

- Given two cells on a straight line (across, down, or diagonal), when I select them, then the game reads the letters between them.
- Given two cells not on a straight line, when I select them, then nothing is selected.
- Given a selection that matches a hidden word read forward or backward, then that word counts as found.
- Given a selection that matches no hidden word, or a word already found, then nothing changes.

### WP-4: Define the puzzle file format

As the puzzle author, I want to write a puzzle as a short JSON file, so that I can focus on words and categories, not grids.

- An authored file has an ID, a title, and four groups, each with a category and four words. (Until Dec 13, 2026, each group also had a tier from 1 to 4.)
- A built file adds the grid rows and each word's placement.
- The format is documented with an example in the repo.

### WP-5: Check a puzzle against the content rules

As the puzzle author, I want the tool to tell me exactly which rule my puzzle breaks, so that I can fix it fast.

- The check reports every broken rule, not only the first.
- It enforces CR-1 to CR-4 from the PRD.
- Across a folder of puzzles, it warns when a word appears in more than one puzzle.

### WP-6: Build a grid from a puzzle file

As the puzzle author, I want the tool to place my words and fill the grid for me, so that every puzzle is valid before anyone plays it.

- Given a valid authored file, when I run the build command, then it writes a built file where every word appears exactly once.
- The same file and seed always produce the same grid.
- Filler letters come from the puzzle's own letters, so the grid doesn't give words away.
- If no valid grid is found within the attempt limit, the tool says so and exits with an error.

### WP-7: Track game progress and score

As a player, I want the game to keep score fairly and never end in a loss, so that a hard puzzle feels worth finishing.

- The puzzle starts in the find phase and moves to the sort phase after all 16 words are found.
- A correct group locks in. A wrong group costs 10 points. A hint costs 5 points (15 until Dec 13, 2026). The score never drops below 0.
- A sort hint reveals one word of an unsolved group and its category. The find phase has no hint (FR-8).
- After four correct groups, the puzzle is finished.

### WP-20: Keep puzzle answers out of the public repo

As the puzzle author, I want my puzzle pack in a private repo, so that people can read the code without seeing every answer.

- The shipped pack lives in a private repo with the same `puzzles/authored` and `puzzles/built` folders.
- The puzzle tool can check any folder with `-PpuzzlesDir`.
- The public repo keeps one sample puzzle, so the tools and tests run for anyone who clones it.

## Week 2: the find phase on a phone

### WP-8: Show the grid and select words on a phone

As a player, I want to find words by dragging across the grid or by tapping two letters, so that I can play one-handed on my phone.

- The grid fills the screen width in portrait, and each letter cell is at least 32 dp wide on a 360 dp wide screen.
- Given I drag from a letter, when my finger moves, then the selection snaps to the nearest straight line (across, down, or diagonal) and stays inside the grid.
- Given I tap a letter and then a second letter on a straight line, then the game checks the letters between them. Tapping the first letter again clears it.
- Given a selection that matches a hidden word, then the word stays marked in the grid and joins the found tray.
- Given a selection that matches no hidden word, or a word already found, then the selection clears and a short message says why. TalkBack reads the message aloud.
- The tray shows the found words and a count out of 16, and never shows a word that is still hidden.
- When all 16 words are found, the screen says that sorting comes next. Sorting itself is WP-11.

### WP-9: Load bundled puzzles

As a player, I want puzzles to come with the app, so that I can play with no connection.

- At build time, the app bundles every built puzzle from `content/puzzles/built`, or from `<puzzlesDir>/built` when the build gets `-PpuzzlesDir`.
- The app reads puzzles with the same `PuzzleJson` code that the puzzle tool uses, so the two always agree on the format.
- The app has no network permission, and it opens and plays the first bundled puzzle offline.
- Given a puzzle file the app can't read, then it shows a message instead of crashing.

### WP-10: Apply the game's own theme, light and dark

As a player, I want FourSite to look like its own game and be easy to read in any light, so that it's comfortable to play at night or outdoors.

- The app follows the phone's light or dark setting. It doesn't take its colors from the phone's wallpaper.
- Every text color in both themes has at least 4.5 to 1 contrast against its background, and a unit test checks this on every build.
- A found word is marked by an outline and bold letters as well as by color, so color is never the only signal.
- The look is FourSite's own: its own palette and icon, with no four-color group scheme and no name or art from another game.

## Week 3: sort, hints, and results

### WP-11: Sort found words into groups

As a player of the game, I want to sort my found words into groups, so that I can start to visualize patterns.

- Sorting starts only when all 16 words are found. The grid gives way to 16 word tiles in a shuffled order.
- Tapping a tile picks it, and tapping it again unpicks it. At most four tiles are picked at once.
- A picked tile turns dark and lifts, so picking never relies on color alone.
- The Check button stays off until four tiles are picked, and says how many more to pick.
- A correct group becomes a card that names its category, colored by the order it was solved, never by difficulty. A line from the rotating list (FR-17) shows with it.
- A wrong group costs 10 points and says so. Checking the same four again costs nothing and says they were already tried.
- Shuffle puts the tiles left in a new order. Clear unpicks every tile.
- With TalkBack, each tile reads its word and whether it's picked, and the result of each check is read out. The sort screen passes the screen accessibility tests (NFR-9).

### WP-12: Use hints

As a player of the game, I want a hint when I'm stuck, so that I feel like I'm making progress, not getting frustrated.

- During sorting, Hint shows one word from an unsolved group and that group's category.
- A hint costs 5 points, and the button shows the cost. The score never drops below 0.
- The hint stays on screen until the player solves a group.
- When no hints are left, the game says so and takes no points.
- The find phase has no hint. Show word list (FR-15) is the help there.
- With TalkBack, a new hint is read out as soon as it appears.

### WP-13: See results and share them

As a player of the game, I want the option to share how I did, so that I can enjoy the experience with my friends.

- After the last group, a results screen shows a headline from the rotating list (FR-17), the score out of 100, the time, the mistakes, the hints used, and the four group cards.
- Share opens Android's share sheet with icon text: the puzzle title, then ⭐ score, ⏱️ time, ❌ mistakes, and 💡 hints. It never includes words, categories, or a grid of colors.
- Next puzzle opens the next bundled puzzle. With only one puzzle, the button is Play again.
- With TalkBack, each result reads as its label and value, like "Time: 4:12". The results screen passes the screen accessibility tests (NFR-9).

## Weeks 3 and 4, still to come

Stories WP-14 to WP-19 get full acceptance criteria at the start of their week, after the previous week's demo and playtest.
