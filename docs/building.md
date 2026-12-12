# Building Backtalk

This page is for people who want to build Backtalk from its source code. To install a ready-made build, see the [README](../README.md).

## What you need

*   JDK 17 or newer.
*   The Android SDK with platform 37.1.
*   NDK 27.3.13750724.

You don't need to install Gradle. The Gradle wrapper downloads the correct version.

## Build

On Linux or macOS, set `ANDROID_SDK` to the path of your SDK, then run `./build.sh`. The script builds the phone and watch APKs. It keeps anything else that's in `local.properties`.

On Windows, set `ANDROID_HOME` to the path of your SDK, then run:

```
.\gradlew.bat assemblePhoneDebug
```

To build the phone APK for phones without Google Play services, add `-PbundledOcr` to the Gradle command.

## Install your build

Install the APK with `adb install`.

On Windows, `.\deploy.ps1` builds the APK and installs it with adb. The script needs PowerShell 7. To install the last build without a new build, add `-SkipBuild`.

Android only installs an update that's signed with the same key as the installed app. Your build is signed with your own debug key, so the builds from GitHub can't update it. To use those builds, uninstall your build first.

## Build in a Gemini API key

You can add a Gemini API key in Backtalk settings, so you don't need to build one in. If you want to, add this line to `local.properties` in the project folder:

```
gemini.api.key=YOUR_KEY
```

To build in a different model, add `gemini.model=MODEL_NAME`. The default is `gemini-3.5-flash`.

A key that's entered in settings is used in place of the built-in key. Git ignores `local.properties`, so your key isn't committed. Don't share an APK that contains your key.

## Dependencies

Library and plugin versions are in `gradle/libs.versions.toml`. Renovate opens pull requests to update them each week. GitHub Actions builds each pull request.

The build downloads the QuickJS-NG source for scripts. Its version and checksum are in `scripting/quickjs/src/main/cpp/CMakeLists.txt`.

## Before you push

Run the tests and lint, and make sure all of it passes:

```
./gradlew testPhoneDebugUnitTest :lintPhoneDebug :lintWearDebug
```

## Find lag

Debug builds have tools to find lag:

*   The `BacktalkStall` logcat tag logs each time the main thread is blocked for more than 100 ms, with the code that was running.
*   The `BacktalkGesture` logcat tag logs touch state changes and each gesture that Backtalk detects.
*   Event processing has trace sections, which show in [Perfetto](https://perfetto.dev) system traces.

## Read the screen from a computer

Backtalk answers `adb shell dumpsys activity service` commands, so that you can load a script, read its log, and read the screen without touching the phone. [Writing Backtalk scripts](scripting.md) describes them.
