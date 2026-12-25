# Assignment Two: Whack-a-Mole

Android coursework using Java and XML layouts.

## Current milestone

- Four screens matching the supplied layout structure and assets.
- Menu navigation and a 30-second countdown leading to player entry.
- Name/avatar validation, result submission, and a session-scoped singleton top-five leaderboard.
- Completed game and player screens are removed from the back stack.
- Leaving an active round cancels it and returns to the menu.

Mole spawning and hit scoring are not implemented yet; rounds currently finish with zero points.
Results are kept only while the app process lives, not persisted to disk.

## Build

Use JDK 21, Android SDK platform 35, and the included Gradle wrapper.
Set sdk.dir in your local.properties to your Android SDK location.
Run `gradlew.bat assembleDebug` on Windows.

## Verification for this milestone

- `assembleDebug` and `lintDebug` pass (lint has warnings but no errors).
- Pixel 6 / API 35: menu, empty leaderboard, countdown, name/avatar validation,
  submission, retained session result, and return-to-menu navigation checked.
- Mole hit scoring and leaderboard ranking with multiple nonzero scores remain
  for the gameplay milestone.
