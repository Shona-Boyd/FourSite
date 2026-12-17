# 0012: Stay on Kotlin 2.4 so the security scan can run

- Status: Accepted
- Date: December 17, 2026

## Context

FourSite moved to Kotlin 2.5.0 on December 13. GitHub's CodeQL security scan can only read Kotlin below 2.4.30, so the scan was switched off until it catches up.

GitHub hasn't announced when CodeQL will read Kotlin 2.5. The owner decided not to wait on a date nobody knows.

## Decision

FourSite moves back to Kotlin 2.4.21, the newest 2.4 release, and the CodeQL scan runs again on each push to main, on pull requests, and once a week.

Dependabot is told to skip Kotlin 2.5 updates, so it doesn't undo this.

## Consequences

The app gets a security scan now instead of at some later date. FourSite gives up nothing it uses from Kotlin 2.5.

A check runs every two weeks to see whether CodeQL reads Kotlin 2.5. When it does, move Kotlin to 2.5, remove the Dependabot ignore, and mark this record as replaced.
