# Assignment Two: Whack-a-Mole

COMPX202 / Y05853 Android coursework. Student ID: 20243007029.
Implemented with Java, XML layouts, and the provided artwork.

## Run the application

1. Open this repository folder in Android Studio and select JDK 21 for Gradle.
2. Install Android SDK platform 35 and build tools 35.0.0 using SDK Manager.
3. Let Android Studio create `local.properties` for the local SDK location.
4. Sync Gradle, select the `app` configuration, and run on an emulator or device.

The verified configuration is JDK 21, Gradle 8.14, Android Gradle Plugin 8.10.1,
and a portrait Pixel 6 emulator running Android 15 / API 35. Minimum Android API
is 24. The first build needs network access to download Gradle and dependencies.

For a command-line build, set `JAVA_HOME` to JDK 21 and supply `sdk.dir` in a
local `local.properties` file. For example, a Windows SDK path has this syntax:

```properties
sdk.dir=C\:/Users/YourName/AppData/Local/Android/Sdk
```

Run from the repository root:

```text
gradlew.bat assembleDebug lintDebug
```

On macOS or Linux, use `./gradlew` instead. The debug APK is written to
`app/build/outputs/apk/debug/app-debug.apk`.

## Play

- Select **Play Game** to start a 30-second round on the 3-by-3 grid.
- One mole appears in a randomly selected hole every second. Tap it for one point.
- A hit immediately hides the mole. Empty holes, repeated taps on the same
  appearance, and taps after the deadline do not score.
- At the end, enter a name, select one of six avatar colours, and submit.
- The leaderboard shows up to five results in descending score order. Equal
  scores retain submission order, and the same name may appear more than once.
- Back returns to the menu. Leaving an active round cancels it; starting again
  begins a new 30-second round with zero points.

The leaderboard is an in-memory singleton. Results survive screen changes but
are cleared when the application process ends; no disk persistence is implemented.

## Assignment structure

| Specification | Implementation |
| --- | --- |
| Four Activities | `MainActivity`, `GameActivity`, `PlayerActivity`, `LeaderboardActivity` |
| Appendix A XML layouts | Four files in `app/src/main/res/layout`; three grid rows, six radio buttons, five leaderboard rows |
| Appendix C screen transitions | Intents between Activities; completed game and entry screens finish so Back reaches the menu |
| `Mole` | Index, `ImageView`, visibility state and matching accessors |
| `GameLogic` | Nine `Mole` objects, a `Handler`/`Runnable` loop, `CountDownTimer`, random positions and score updates |
| `Player` | Name, avatar `Drawable`, score and getters |
| `Leaderboard` | Private constructor, `getInstance()`, shared result list and maximum size of five |
| Artwork and colour | Supplied PNGs in `drawable-nodpi`; purple `#6750A4` in `colors.xml` |

`ScreenInsets` is a small compatibility helper for system bars and the keyboard.
It preserves the screen layout on Android 15 while drawing the purple status bar
and black navigation bar shown in the reference screenshots.

## Verification

The project includes device integration checks in `app/src/androidTest`, separate
from the application APK. They use actual Views and the real 30-second timer.

```text
gradlew.bat assembleDebug assembleDebugAndroidTest lintDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w com.example.whackamole.test/com.example.whackamole.GameplayChecks
```

Allow about a minute. The output must end with `ALL GAMEPLAY CHECKS PASSED`.
The checks cover initial and subsequent appearances, empty taps, repeated taps,
missed moles, final-score transfer, submission, reset on a new round, cancellation,
and top-five ranking with mixed scores. Test results are session-only and clear
when the application process restarts.

The UI flow has also been checked on Pixel 6 / API 35, including empty-name and
missing-avatar validation, an empty leaderboard, and Back navigation.

Lint has no errors. Remaining warnings concern the specified nested-weight layouts,
white backgrounds, native PNG drawable loading, and a newer available Gradle version.
These are retained deliberately to keep the supplied layout structure and the
verified build configuration.

## Submission

The repository must be named `20243007029-AssignmentTwo`. Push all development
commits to GitHub or GitLab, verify the remote files, and submit the repository URL
on Canvas. A successful local build does not verify the remote upload: clone the
remote repository to a fresh folder and build it again before submitting.

`local.properties`, IDE configuration, build outputs, and local Gradle caches are
excluded from Git. The Gradle wrapper, source code, resources and tests are included.
