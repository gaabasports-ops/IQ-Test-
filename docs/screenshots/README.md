# Screenshots

Screenshots used by the top of [README.md](../README.md). Capture them from a real build on a
phone-sized device (or the `pixel6api34` managed emulator) and keep the file names exact:

| File | Screen | What it should show |
| --- | --- | --- |
| `home.png` | Home | "Start new test", the Easy / Medium / Hard rows with a level selected, the disclaimer |
| `test.png` | Test | "Question 5 of 20", the progress bar, the timer and a question with A–D options |
| `results.png` | Results | The score out of 20, the rating, the time taken and one or two wrong-answer cards |

Guidelines:

- Capture light **and** dark if you want both in the README (`home-dark.png` etc. and add them
  alongside). Pick whichever set reads better on the repository page.
- Use `adb exec-out screencap -p > home.png`, or Android Studio's Logcat → screenshot button.
- Do not add a device frame or marketing text; plain screenshots age better with the UI.
- Keep them compressed (a pixel-6 screenshot is roughly 150–300 KB as PNG). No personal data is
  ever shown by this app, so there is nothing to redact.
