# 0005: Kotlin and Jetpack Compose, with game logic in a plain Kotlin module

- Status: Accepted
- Date: December 12, 2026

## Decision

The app uses Kotlin and Jetpack Compose. All game rules live in `core`, a plain Kotlin module with no Android code. The puzzle tool in `tools` reuses `core`.

## Why

- Tests for the rules run in seconds on any machine, without an emulator.
- The puzzle tool and the app can't disagree about the rules, because they share one implementation.
- Three modules are enough. More would add setup without adding clarity.
