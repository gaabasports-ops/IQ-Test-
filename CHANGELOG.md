# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0] - 2026-12-01

First release.

### Added

- Home screen with Easy / Medium / Hard selection and the practice-quiz disclaimer.
- Twenty-question test: six number patterns, four verbal, four logic, six problem-solving
  questions, with A–D options, "Question X of 20", progress bar and elapsed timer.
- Answers stay changeable until the test is finished; Next is disabled until an option is chosen.
- Results screen with score out of 20, rating band (Excellent, Above average, Average, Keep
  practicing), time taken and a review of every wrong answer with your answer and the correct one.
- Session survives rotation and process death (`SavedStateHandle`), including the timer position.
- Light and dark theme following the system, edge-to-edge layout, 48 dp touch targets and
  TalkBack content descriptions.
- Question text, options and explanations all live in `strings.xml` through a resolved resource
  layer, so the app can be translated without touching code.
- No permissions, no network access, no analytics, no personal data.
- Unit tests for generators, scoring, ratings, date maths, the session codec and the view model,
  plus an end-to-end Compose UI test on a Gradle Managed Device.
- GitHub Actions pipeline: ktlint, unit tests, debug build with APK artifact, instrumented tests,
  and signed releases from repository secrets on `v*` tags.

[Unreleased]: https://github.com/gaabasports-ops/IQ-Test-/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/gaabasports-ops/IQ-Test-/releases/tag/v1.0.0
