## What this changes

<!-- One or two sentences. Link the issue: "Closes #12". -->

## Why

<!-- The problem being solved, or the reasoning behind the approach. -->

## How it was checked

- [ ] `./gradlew testDebugUnitTest`
- [ ] `./gradlew assembleDebug`
- [ ] ktlint 1.8.0 with the repository `.editorconfig` (CI runs the same check)
- [ ] `./gradlew pixel6api34DebugAndroidTest` (only if UI behaviour changed)
- [ ] Tried it on a device or emulator, including rotating during a test

## Checklist

- [ ] No new runtime dependency, or it was agreed in an issue first
- [ ] No `INTERNET` permission and no data collection added — `PRIVACY.md` is still accurate
- [ ] All user-facing text is in `res/values/strings.xml` (no hardcoded strings)
- [ ] New or changed logic has tests; generator changes keep the guarantee and contract tests green
- [ ] `README.md` / `CHANGELOG.md` updated if users will notice
- [ ] The disclaimer wording is unchanged (or the change was discussed first)
- [ ] Screenshots attached for anything visual

## Screenshots

<!-- Light and dark, phone and large font, if the UI changed. -->
