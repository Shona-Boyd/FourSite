# 0001: Find all words before sorting

- Status: Accepted
- Date: December 12, 2026

## Context

Players could either find all 16 words before sorting, or start sorting once they've found some.

## Options

1. **Strict phases.** Sorting starts after all 16 words are found.
2. **Overlapping phases.** Sorting opens after 12 words are found.

## Decision

Strict phases for v1. It's the simpler build and the clearer rule to explain.

## Consequences

If week 2 playtests show players stalling on the last few words, the first fix is a word-length hint, and overlapping phases are the second.
