# Guardian

Guardian is an Android drift-intervention prototype with a liquid-glass interface. It watches app switches through an Accessibility Service, keeps a local mission/profile store, decides when silence is better than interruption, and displays one sharp line in a four-second overlay when drift is detected.

## Download an APK from GitHub Actions

1. Push this repository to GitHub.
2. Open **Actions**.
3. Choose **Build Guardian APK**.
4. Click **Run workflow**.
5. Open the completed run and download the `guardian-debug-apk` artifact.

The repository intentionally does **not** commit APKs or Gradle wrapper binaries, because the PR dashboard rejects binary files. The workflow installs Gradle and Android SDK packages during CI, then uploads the APK as a build artifact instead.

## Use on Android

1. Install the APK.
2. Open Guardian and save your mission, productive app keywords, distraction app keywords, and optional daily promise.
3. Tap **Enable Accessibility Service** and enable **Guardian Drift Watch**.
4. Tap **Allow Liquid Glass Overlay** so Guardian can show the intervention card.
5. Use **Preview Intervention** to test the overlay.

## Current scope

This first Android build is intentionally local-first: it has no account system, no remote LLM call, and no server dependency. The on-device harness mirrors the Guardian blueprint with confidence scoring, silence, drift levels, and tone routing. A hosted LLM harness can be wired in later behind the same intervention decision boundary.
