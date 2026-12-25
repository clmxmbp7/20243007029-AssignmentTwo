# Assignment Two: Whack-a-Mole

Android coursework using Java and XML layouts.

## Current milestone

- Four screens matching the supplied layout structure and assets.
- Menu navigation and a 30-second countdown leading to player entry.
- Nine Mole objects, one random appearance every second, and one point per hit.
- A hit hides its mole immediately; empty holes and repeated taps do not score.
- Name/avatar validation, result submission, and a session-scoped singleton top-five leaderboard.
- Completed game and player screens are removed from the back stack.
- Leaving an active round cancels it and returns to the menu.

Results are kept only while the app process lives, not persisted to disk.

## Build

Use JDK 21, Android SDK platform 35, and the included Gradle wrapper.
Set sdk.dir in your local.properties to your Android SDK location.
Run `gradlew.bat assembleDebug` on Windows.

## Verification for this milestone

- `assembleDebug` and `lintDebug` pass (lint has warnings but no errors).
- Pixel 6 / API 35: menu, empty leaderboard, countdown, name/avatar validation,
  submission, retained session result, and return-to-menu navigation checked.

## Gameplay integration checks

The device-only `GameplayChecks` instrumentation is in `app/src/androidTest`,
separate from the app delivered to players. It checks the real 30-second round,
empty taps, repeated hits, missed moles, final-score transfer, score submission,
new-round reset, cancellation, and the top-five ranking with mixed scores.

Build and install both debug APKs, then run on a connected emulator:

```text
gradlew.bat assembleDebug assembleDebugAndroidTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w com.example.whackamole.test/com.example.whackamole.GameplayChecks
```

Allow about a minute for the real timer and cancellation checks. The output must
end with `ALL GAMEPLAY CHECKS PASSED`. Test entries are session-only; restarting
the application process clears them.
