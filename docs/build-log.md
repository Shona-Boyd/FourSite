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

## December 15, 2026: the drafts stop working

**Where it ended:** still 16 of 30. All five drafts for puzzles 17 to 21 were dropped, and the way the work was split changed.

She rejected all five drafts. In her words: "I dont like these 5 and Claude chat is spewing microagressions and nonsense."

The checks from December 14 weren't enough. The assistant could avoid slang and identity-based categories and still pick themes she found flat, off or quietly insulting. So she changed the split. In her words: "How about you give me 10 Fun themes that are worthy of my effort and I will look for categories and words." From here on, the creative calls were hers, and the assistant's job was options, checks and the build.

## December 16, 2026: her themes, the full pack

**Where it ended:** all 30 puzzles are built into the private pack, three days before the December 20 batch date. The pack has 480 answers with none repeated, every grid passed the offensive-word scan, and the app build passed.

### How the work was split

She set aside the assistant's theme list and wrote ten themes of her own, each with its categories, in her own voice. Her rules for the assistant: "I will make the final decision, no microagressions, keep a redherring and embrace different cultures."

For each category the assistant offered more word options than a group needs, checked against every answer already in the pack, with a red herring marked. She picked the words, often more than four, and added her own. In her words: "If I leave more than 4 words, I leave it to you to pick... I am okay with all of them." Every title and group name in puzzles 17 to 30 is hers.

When she dropped two of her themes, she asked for seven more to choose from, picked from them, and wrote her own extra groups and red herrings into those.

### Pushback from the assistant

The checks ran on every puzzle before it was built:

- Words cut because they contain a crude word or a slur, read forward or backward, or are close to one in another language.
- Words that repeated an answer from an earlier puzzle.
- Words too long for the 12 by 12 grid's 9-letter limit.
- Words that contain another answer in the same puzzle, which makes the word search ambiguous.
- Words in a hidden-word group that don't actually hide the word.

Each time a cut left a group short, the assistant picked a replacement from her list where it could. Where it had to add a word of its own, it flagged the word for her. She okayed each one she was asked about.

### Pushback from her

- She caught a word the assistant had kept from her list after she'd decided it should go, and it was replaced.
- When the assistant dropped one of her groups to keep a puzzle at four, she said which group she liked better, and her pick went in.
- She dropped two themes that didn't feel right to her rather than force them into the pack.

### Looking back

In her words, after the last puzzle was built: "I didnt think doing 30 puzzles would take so long. I really think it is because of the care I took with word choices. I had a vision for something fun, not pedantic, and [never] could be offensive in anyway, while working against the inherit microagressions and blinders that are inately built into AI."

The time went into the word choices. The build itself was the fast part.

## December 16 to 17, 2026: overnight build

Before bed she made two calls and handed off the rest: move Kotlin back to 2.4 so the security scan can run (the assistant had suggested waiting for the scan to catch up, and she chose not to wait on an unknown date), and give testers a short form for feedback. Her words: "get through as much as you can without me please."

Overnight the assistant built, one item at a time, and merged each only after the build, tests, and accessibility checks passed:

- Kotlin 2.4, with CodeQL scanning again and reporting no findings ([ADR 0012](decisions/0012-kotlin-2-4-for-codeql.md)).
- A Send feedback link on the puzzle and results screens. The form address is one setting, left blank until she sets up the form's questions.
- Saved progress and a pack screen, so the 30 puzzles play in order and a puzzle picks up where it was left. The pack screen is a first draft for her to mark up.
- The grid as a table TalkBack can play with double taps ([ADR 0013](decisions/0013-grid-letters-with-talkback.md)), waiting on her okay and a test on her phone.

Held for her: dark mode, the icon, the store listing, the privacy page wording, and anything that makes a signing key or a release.

Later that night she asked for a menu that holds feedback and accessibility options, and for all of them to go in. The menu now opens Send feedback and an Accessibility page with six switches: larger letters, high contrast, shapes on groups, reduce motion, hide the timer, and vibration. TalkBack and text size stay with the phone's own settings, and the app follows them. The page is a first draft of the design for her markup.

## December 17, 2026: the build list closes

**Where it ended:** every item on the build list is done and every check passed. The release drafts (store listing, privacy page, signing steps) wait on her. That evening a Play Store app with a similar name turned up.

### From the night before

The overnight entry above covers what was already in place by the morning: Kotlin 2.4 with the security scan running again, the menu with Send feedback and an Accessibility page with six options, saved progress and the pack screen, and the grid playable with TalkBack. An empty feedback form sits in her Google account. Until it has its questions, the Send feedback address stays blank, and tapping Send feedback shows a short message instead of opening the form.

### Protecting the main branch

She added a branch ruleset to the default branch that blocks deleting it and blocks force pushes, so main can only move forward. The assistant kept merging only after checks passed.

### Library updates

Dependabot opened two updates, and she said to handle both. The JUnit update merged as it was. The Compose update needed a newer Android version to build against, so she said to try Android 37; with that, the build and the security scan passed and it merged. The app still targets Android 16.

### Finishing the build list

- **Navigation bar fix:** every screen now stays clear of the phone's button bar, with or without larger letters, and a test checks the pack, find, sort and results screens.
- **Warm dark mode:** dark brown with cream text in place of plain black, plus a Theme choice on the Accessibility page: match my phone, light or dark. A first draft for her to judge on her phone.
- **README clip:** made from her own screen recording, showing only the sample puzzle, with alt text that describes it.
- **Release drafts:** a store listing, a privacy page draft and step-by-step signing instructions. The assistant made no signing key and sent nothing to Google Play; both stayed hers.

### The icon

The assistant drafted three icons: the name looped on a grid, four colored stickers with shapes, and a circled four. She turned down all three and kept the placeholder icon she already had. In her words: "The first one is the most logical. but hate that the letters being small. The four with a circle reminds me of the Fantastic 4 logo. and the shapes only make sense if someone uses that accessibiity feature. Why can't we keep the current place holder logo. I actually really like that"

Her icon passed Android's checks as it was: it has no text to shrink and already had a layer for themed icons. The assistant added the 512 pixel store version. One catch came up: the tip of the magnifying glass handle sat past the safe zone, so round icons trimmed it. She chose to shorten the handle, and nothing else changed.

### A name close to hers

That evening she found a Play Store app named FourSight, from another developer, that sorts given words into four groups. FourSite has players find the words in a grid first, but the names are close. She asked for the official US trademark search. It found no live trademark for FourSite or FourSight covering games or apps, and nothing filed by that developer. That search covers federal filings only, not rights from use alone.

## December 18, 2026: not releasing

She decided not to release FourSite on Google Play. In her words: "Strategically it doesn't make sense. I have always been honest that I am building it for myself to challenge myself. I did the hard part but I think just because you put effort into building something doesnt mean you cant decide not to GA it."

The repo stays public to show her process. She keeps adding her own puzzles to the private pack, using the guide in that repo, and plays them from test builds on her phone. Later that evening she asked for the release files to come out of this repo and go somewhere private. The store listing, the privacy page draft, the signing steps, the release signing setup in the app's build file and the 512 store icon moved to her private puzzle repo. Earlier versions of them are still in this repo's history, which isn't rewritten. The empty feedback form and the Send feedback menu item stay. She also stopped the twice-a-month check for security scan support of Kotlin 2.5, so FourSite stays on Kotlin 2.4.
