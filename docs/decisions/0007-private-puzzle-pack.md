# 0007: Keep the puzzle pack in a private repo

- Status: Accepted
- Date: December 12, 2026

## Context

The code repo is public for the portfolio. Every puzzle file holds its answers, so a public pack lets anyone read the solutions before playing.

## Options

1. **Pack in the public repo.** Simplest, but every answer is public.
2. **Pack in a private repo.** The code repo keeps one sample puzzle. The app build reads the pack from a folder you point it to.
3. **Encrypt the pack in the public repo.** Hides answers from casual readers, but the key has to ship in the app, so it only slows people down.

## Decision

Option 2. It keeps answers private with no extra code, and the public repo still builds and tests on its own.

## Consequences

The release build in week 4 needs the private pack, so CI for release builds needs read access to the private repo. Everyday CI checks only the sample.
