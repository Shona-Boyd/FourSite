# 0002: Score from 100 and never end in a loss

- Status: Accepted, amended by [ADR 0010](0010-word-list-and-points-back.md)
- Date: December 12, 2026

## Context

Grouping games often end a puzzle after a set number of mistakes. These puzzles are meant to be hard, and a hard puzzle that can end in a loss feels punishing.

## Options

1. **No-lose score.** Start at 100, minus 10 per wrong group, minus 15 per hint, never below 0.
2. **Mistake limit.** The puzzle ends after four wrong groups.

## Decision

The no-lose score. Every player can finish and share a result, and the score still rewards care.

## Consequences

The score is the only measure of skill, so its numbers need tuning after playtests.
