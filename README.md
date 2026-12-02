# Reasoning Test

A small, fully offline Android quiz that asks twenty reasoning questions — number patterns, verbal
analogies, logic puzzles and everyday arithmetic — and scores the result out of twenty.

It is a practice quiz. It is **not** a clinical IQ test, it is not administered by a psychologist,
and it does not measure intelligence.

> **Screenshots:** still to be captured from a running build. Drop `home.png`, `test.png` and
> `results.png` into [`docs/screenshots/`](docs/screenshots/README.md) and they will be shown below.
> *(Placeholder for: home screen with the three levels, a question with A–D options and the timer,
> and the result screen with the score and the wrong-answer review.)*

## Contents

- [Features](#features)
- [How the questions are generated](#how-the-questions-are-generated)
- [Building and running](#building-and-running)
- [Tests](#tests)
- [Release builds](#release-builds)
- [Adding a question type](#adding-a-question-type)
- [Project layout](#project-layout)
- [Disclaimer](#disclaimer)

## Features

- **Three levels.** Easy, Medium and Hard. The level changes the arithmetic, how many people the
  ordering puzzle has (3, 4 or 5) and which half of the word and logic banks is used.
- **Twenty questions per test.** Six number patterns, four verbal, four logic, six problem solving —
  the same mix every time, in that order, so a score is comparable between attempts.
- **Answer freely until you finish.** The four options are labelled A–D, answers can be changed, and
  you move with Back / Next. Next stays disabled until an option is selected.
- **Elapsed timer and progress.** "Question X of 20" with a progress bar and a running clock.
- **Results and review.** Score out of 20, a rating band, the time taken, and every wrong answer
  listed with *your answer* and the *correct answer* plus a one-line explanation.
- **Survives rotation and process death.** The session is written to `SavedStateHandle`, so the test
  continues where it was even if Android kills the app in the background.
- **Offline by design.** No `INTERNET` permission, no analytics, no accounts, no personal data.
- **Light and dark theme** following the system, with edge-to-edge layout and a fixed Material 3
  palette (no dynamic colour), so the app looks the same on every device.
- **Accessible.** 48 dp touch targets, content descriptions on the options, the progress bar, the
  timer and the score, and text that scales with the system font size (TalkBack and large fonts are
  covered by the UI test setup).
- **No hardcoded strings.** Every user-facing sentence lives in `res/values/strings.xml`, including
  the questions themselves, so the app can be translated (Urdu is the intended next locale).

## How the questions are generated

Every question is produced by `QuestionGenerator` (`domain/QuestionGenerator.kt`) from a seed:

```kotlin
val generator = QuestionGenerator(Random(seed))
val questions = generator.generate(Level.MEDIUM) // always exactly 20
```

The generators never build sentences. They emit a `Message`, which is either a literal (a name, a
number) or a `Resource(key, args)` pair naming a template in `strings.xml`. `MessageResolver`
turns those into text at composition time. That indirection is what allows a question to be fully
translated, and it is guarded by `QuestionResourcesContractTest`, which fails if a generator emits a
key that is missing from `strings.xml` or passes the wrong number of arguments.

Per section:

| Section | Questions | What it contains |
| --- | --- | --- |
| Number patterns | 6 | Add/subtract a constant, multiply, squares, Fibonacci, growing differences, alternating steps |
| Verbal | 4 | Analogy, odd one out, opposite, synonym — drawn from curated word banks |
| Logic | 4 | One ordering puzzle (3/4/5 people), one day-of-week offset, two syllogisms |
| Problem solving | 6 | Price, sharing, speed, totals, discount back to the original price, work rate; age puzzles are added on Hard |

Guarantees, enforced in code and covered by property tests that run 5,000 generated tests per level:

- every question has exactly four **unique** options, one of them the correct answer;
- options are shuffled, so the correct answer is not always in the same slot;
- no blank text, no `NaN` or infinite numbers, no duplicate questions inside a test;
- the same seed always produces the same twenty questions (determinism test) — this is what makes
  restoring a session after process death possible.

Wrong options are deliberate near misses (a common arithmetic slip, a neighbouring day of the week,
the other side of a ratio), not random numbers.

## Building and running

Requirements: JDK 17 and the Android SDK with platform **37.1** (Android Studio's SDK Manager
lists it as "Android 37.1"; it is the minor level Compose 1.13 requires). Nothing else is
downloaded at runtime.

```bash
git clone https://github.com/gaabasports-ops/IQ-Test-.git
cd IQ-Test-
./gradlew assembleDebug            # debug APK in app/build/outputs/apk/debug/
./gradlew installDebug             # or install it on a connected device/emulator
```

Open the project in Android Studio (Ladybug or newer) and press Run; the app needs no API key,
backend or network connection. `local.properties` with `sdk.dir=…` is created by Android Studio and
is git-ignored.

Versions are pinned in `gradle/libs.versions.toml`: Kotlin 2.4.21, AGP 9.5.3, Gradle 9.9.3,
Compose BOM 2026.11.01, `minSdk` 24, `compileSdk` 37.1 (`compileSdk` + `compileSdkMinor`),
`targetSdk` 37, Java 17 bytecode. `gradle.properties` sets a 4 GB daemon heap, which D8 needs.

## Tests

```bash
./gradlew testDebugUnitTest           # JVM tests
./gradlew pixel6api34DebugAndroidTest # Compose UI test on a managed emulator
```

The managed-device task needs an x86_64 host with hardware acceleration (KVM on Linux); on a
machine without it, pass `-Pandroid.testoptions.manageddevices.emulator.gpu=swiftshader_indirect`
and expect it to be slow. The same test can be run on any connected device or emulator with
`./gradlew connectedDebugAndroidTest`.

Unit tests (135 of them) cover the domain and the view model: the generator guarantees above,
scoring and rating bands, the day-of-week arithmetic, the `SavedStateHandle` codec (including
rejecting a corrupted session), the timer, and the session rules (answers changeable, Next disabled
without an answer, results after the twentieth question).

The instrumented test `FullTestFlowTest` drives the real UI: start a test, answer all twenty
questions, and assert the results screen. It runs on a Gradle Managed Device (`pixel6api34`, a
Pixel 6 with the lightweight AOSP ATD API 34 image) so no phone needs to be plugged in.

## Release builds

Release APKs are signed from four secrets and can only be produced by the CI workflow, never from a
keystore committed to the repository (`.gitignore` refuses `*.jks` and `*.keystore`).

1. Create a keystore (keep it and its passwords somewhere safe — losing them means you can never
   update the app on Play):

   ```bash
   keytool -genkeypair -v -keystore release.jks -alias reasoningtest \
     -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Base64-encode it so it can be stored as a secret:

   ```bash
   base64 -w 0 release.jks > release.jks.b64     # macOS: base64 -i release.jks -o release.jks.b64
   ```

3. Add four repository secrets under *Settings → Secrets and variables → Actions*:

   | Secret | Value |
   | --- | --- |
   | `KEYSTORE_BASE64` | contents of `release.jks.b64` |
   | `KEYSTORE_PASSWORD` | the store password |
   | `KEY_ALIAS` | `reasoningtest` (or your alias) |
   | `KEY_PASSWORD` | the key password |

4. Tag a release. The workflow runs lint, unit tests, the debug build and the instrumented tests
   first, then signs `assembleRelease` and attaches the APK to a GitHub Release:

   ```bash
   git tag -a v1.0.0 -m "Reasoning Test 1.0.0"
   git push origin v1.0.0
   ```

Without the secrets a local `./gradlew assembleRelease` still works — it falls back to the debug
signing key, which is fine for testing but cannot be uploaded to Play.

## Adding a question type

Adding a type means touching four places, all of which fail loudly if you forget one:

1. **Text** — add the question and explanation templates to `app/src/main/res/values/strings.xml`.
   Use positional placeholders (`%1$s`, `%2$d`) when the template takes arguments.
2. **Generator** — emit the question in the relevant generator under `domain/` (for example
   `domain/problems/ProblemSolvingGenerator.kt`), returning a `Question` built from `Message.Resource`
   keys and four unique options. Keep the number of questions per section unchanged, or update
   `QuestionSection` and the tests that assert the mix.
3. **Resolver** — `resourceId(key)` in `ui/strings/MessageResolver.kt` maps a key to its `R.string`
   id; add your key to that `when`. An unmapped key throws instead of rendering an empty question,
   and the compiler will point at anything else you missed.
4. **Tests** — add a case to the section's unit test and extend
   `QuestionResourcesContractTest` samples if the new template has unusual arguments.

Then run `./gradlew testDebugUnitTest`, and format with ktlint 1.8.0 using the repository's
`.editorconfig` (`intellij_idea` code style, 120 columns); CI runs the same check and fails on any
violation.

## Project layout

```
app/src/main/java/com/gaabasports/reasoningtest/
├── domain/       pure Kotlin: questions, generators, scoring, ratings, calendar maths
├── data/         TestSession (state machine), TestSessionCodec (SavedStateHandle format), Clock
└── ui/           Compose screens (home, test, results), components, theme, MessageResolver
app/src/test/         JVM tests
app/src/androidTest/  Compose UI test
.github/workflows/    lint → unit tests → build → instrumented tests → signed release
```

The UI layer is a single activity (`MainActivity`) hosting `ReasoningTestApp`; the view model
exposes one `StateFlow<ReasoningTestUiState>` (`Home`, `InProgress`, `Finished`) and receives events
(`startTest`, `selectOption`, `next`, `back`, `newTest`, `changeLevel`). The domain layer knows
nothing about Android, which is why the generator can be tested on the JVM at scale.

## Disclaimer

This is a practice quiz made for fun. It is not a clinical IQ test, it is not administered by a
psychologist, and it does not measure your intelligence. Scores are only meaningful as a rough
indication of how you did on these twenty puzzles.

Licensed under the MIT licence, see [LICENSE](LICENSE). No data leaves the device, see
[PRIVACY.md](PRIVACY.md).
