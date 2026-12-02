# Contributing to Reasoning Test

Thanks for helping. This is a small, deliberately dependency-light app; the bar for a change is that
it keeps the app offline, keeps the questions honest and keeps the tests green.

## Getting set up

1. JDK 17 and the Android SDK with platform 37. Android Studio (Ladybug or newer) installs both.
2. `./gradlew assembleDebug` to check the build, `./gradlew testDebugUnitTest` to run the tests.
3. Optional: `./gradlew pixel6api34DebugAndroidTest` runs the Compose test on a managed emulator.

Code style is pinned in `.editorconfig` — Kotlin uses ktlint's `intellij_idea` style with a 120
column limit and 4-space indentation. Run ktlint 1.8.0 against your files before pushing (CI runs
exactly that version and blocks the merge otherwise):

```bash
curl -sSLo ktlint https://github.com/pinterest/ktlint/releases/download/1.8.0/ktlint && chmod +x ktlint
./ktlint --relative "app/src/**/*.kt" "*.kts" "app/*.kts"
```

## Ground rules

- **No new runtime dependency** without opening an issue first — AndroidX, Compose, and the existing
  test libraries only. No analytics, no network libraries, no ad SDKs.
- **No network permission** and no data collection. `PRIVACY.md` must stay true.
- **No hardcoded user-facing text.** Add a string to `app/src/main/res/values/strings.xml` and refer
  to it through the existing `Message` / `MessageResolver` indirection. Template arguments use
  positional placeholders (`%1$s`, `%2$d`).
- **Questions stay self-contained.** No trivia that needs outside knowledge, no ambiguity: exactly
  one option must be defensible, and every question needs an explanation.
- **Stay in scope.** This is a practice quiz, not a clinical assessment. Do not add features that
  imply clinical validity, and do not change the disclaimer wording without discussing it first.
- **Domain layer knows nothing about Android.** Generators and scoring are pure Kotlin, which is
  what lets the property tests run on the JVM.

## Making a change

1. Open an issue for anything larger than a typo or a small fix, so the approach can be agreed first.
2. Branch from `main`, keep commits small and focused, and write messages in the
   [Conventional Commits](https://www.conventionalcommits.org/) style:
   `feat(domain): …`, `fix(ui): …`, `test(viewmodel): …`, `docs: …`, `ci: …`, `build: …`.
3. Add or update tests. New question types need a case in the relevant generator test; generator
   changes must keep `QuestionGeneratorGuaranteesTest` and `QuestionResourcesContractTest` passing.
4. Update `README.md` if behaviour is visible to users, and `CHANGELOG.md` under `[Unreleased]`.
5. Open a pull request using the template. CI must be green: ktlint, unit tests, debug build and the
   instrumented test.

## Reporting question problems

Please open a bug report with the level, the question text, the four options and the answer the app
marked as correct. A screenshot is the most useful attachment: the question text, the options and the
level together are enough to reproduce the generated question.
