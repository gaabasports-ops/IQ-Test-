# Privacy policy

Reasoning Test collects nothing.

- The app has **no `INTERNET` permission**, so it cannot send or receive any data. Nothing is
  uploaded, downloaded, synced or backed up.
- There is **no analytics, no crash reporting, no advertising and no third-party SDK**. The only
  dependencies are AndroidX / Jetpack Compose and the Kotlin standard library.
- **No account, no sign-in, no profile.** You choose a difficulty and press start.
- **No personal data is stored.** A test in progress is kept in memory and in the activity's saved
  instance state so it survives a rotation or Android killing the app; that state never leaves the
  device and is discarded when the test is finished or the app is closed. `android:allowBackup` is
  off, so nothing is copied to Google Drive either.
- **No permissions are requested at all.**

Because no data is collected, there is nothing to delete, export or opt out of. Questions, feedback
and bug reports go through GitHub Issues and are public — please do not include personal details
there.

If a future version ever changes any of the above, this file and the app's permission list will be
updated in the same pull request, and the change will be called out in
[CHANGELOG.md](CHANGELOG.md).
