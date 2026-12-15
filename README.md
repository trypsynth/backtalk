# Backtalk

Backtalk is a screen reader for Android. It's built from [Google's TalkBack](https://github.com/google/talkback) source code, with changes that make it faster and give you more control. Backtalk isn't affiliated with Google.

## Why Backtalk

Backtalk is TalkBack, but better. If you know TalkBack, you already know Backtalk. The gestures, menus, and settings are the same, and anything that teaches TalkBack also teaches Backtalk.

Here's what you get on top:

*   Speed. Backtalk speaks sooner after each swipe, tap, and screen change.
*   Control. You can change more of what Backtalk says, which sounds it plays, and what each gesture does.
*   Fixes. Problems in TalkBack are fixed here without the wait for Google's next release.
*   Scripts. Small programs can change how Backtalk works in an app, so an app that's hard to use doesn't have to stay that way.

Backtalk stays close to Google's code. Each new TalkBack release is merged in, so Backtalk keeps up with new versions of Android.

For everything Backtalk adds, see [What Backtalk adds](docs/features.md).

## Install

1.  Download `backtalk.apk` from the [stable release](https://github.com/trypsynth/backtalk/releases/tag/stable) page, and install it.
2.  Go to Settings > Accessibility on your phone.
3.  If Google's TalkBack is on, turn it off.
4.  Turn on Backtalk.

The names of these screens can differ between phones.

Backtalk installs next to Google's TalkBack and doesn't replace it. The two apps have separate settings.

There are three files on the release page:

| File | For |
|---|---|
| `backtalk.apk` | Phones, tablets, and Android TV. |
| `backtalk-nogms.apk` | Phones without Google Play services, such as GrapheneOS without sandboxed Google Play. It's about 30 MB larger, because it carries its own model to read text in images. |
| `backtalk-wear.apk` | Wear OS watches. |

### If Android says the setting is restricted

On Android 13 and later, Android can refuse to turn on an accessibility service that didn't come from an app store. To allow Backtalk:

1.  Try to turn on Backtalk once.
2.  Go to Settings > Apps > Backtalk.
3.  Open More options, and select Allow restricted settings.
4.  Turn on Backtalk again.

### If Android blocks the install

Google Play Protect can block Backtalk as a harmful or suspected malicious app. It's cautious about any app with an accessibility service, because such an app can control the phone. The warning can name Play Protect or only Android System, and it might have no button to continue. To install Backtalk:

1.  Open the Play Store, and select your profile picture.
2.  Select Play Protect, and then Settings.
3.  Pause or turn off Scan apps with Play Protect.
4.  Install `backtalk.apk`.
5.  Turn Scan apps with Play Protect on again.

Updates install without the warning after that.

On a Samsung phone, also turn off Auto Blocker in Settings > Security and privacy while you install, if it's on.

If the install is still blocked, install the file from a computer with `adb install backtalk.apk`. This needs USB debugging, which is in developer options.

### Android TV

The same `backtalk.apk` installs on Android TV and Google TV. Backtalk on a TV has only been tried on an emulator.

1.  Turn on developer options and network debugging on the TV.
2.  Connect with `adb connect` and the TV's IP address.
3.  Install the file with `adb install backtalk.apk`.
4.  Turn on Backtalk in the TV's accessibility settings. On most TVs, this is Settings > Device Preferences > Accessibility.

To open Backtalk settings on a TV, select Backtalk settings in the apps on the home screen.

### If you have a very old Backtalk

Early builds of Backtalk installed as `com.android.talkback`. When one of those updates, the new Backtalk installs next to it:

1.  Update as usual. The accessibility settings open.
2.  Turn on the new Backtalk when asked. Your settings and custom labels move over.
3.  The old Backtalk turns itself off, and a notification asks to remove it. Select the notification to uninstall the old app.

On-device AI models don't move over, so download them again. If you used the braille keyboard or an accessibility shortcut, turn them on again for the new Backtalk.

## Updates

Backtalk checks for a new version when it starts, and about once a day. When there's one, a notification shows what changed. Select the notification to download and install the update. The first time, Android asks you to allow Backtalk to install apps.

There are two kinds of build:

*   Stable releases are builds that people have used for a while without problems. Backtalk updates to these unless you choose otherwise.
*   Development builds are made from each change. They're less tested and can change from day to day. To get them, turn on Development builds in Backtalk settings.

These settings are at the end of Backtalk settings:

*   Check for updates checks now.
*   What's new lists the changes in the version you have. The same list is in [CHANGELOG.md](CHANGELOG.md).
*   Automatically check for updates turns the daily check on or off.

On a TV, notifications often don't show, so use Check for updates. A watch downloads its update over Wi-Fi.

## Documentation

*   [What Backtalk adds](docs/features.md) describes each feature and where its setting is.
*   [Writing Backtalk scripts](docs/scripting.md) is the guide to scripts. Ready-made scripts are in [backtalk-scripts](https://github.com/trypsynth/backtalk-scripts).
*   [Sound themes](themes.md) is the guide to installing and making sound themes.
*   [Building Backtalk](docs/building.md) is for people who want to build the app themselves.
*   [Android accessibility quirks](docs/android-quirks.md) is for people who work on the code.
*   [Speech API](docs/speech-api.md), [Braille display API](docs/braille-display-api.md) and [Direct touch for developers](docs/direct-touch-api.md) are for developers of other apps.

## Contributing

Before you open a pull request, read [Contributing to Backtalk](CONTRIBUTING.md).

## Third-party data

The emoji names are from the [Unicode CLDR](https://cldr.unicode.org/) and the Unicode emoji data, copyright Unicode, Inc., used under the Unicode License v3. The license is in `utils/src/main/assets/emoji_names/LICENSE`.

Scripts run in [QuickJS-NG](https://github.com/quickjs-ng/quickjs), copyright Fabrice Bellard, Charlie Gordon, Ben Noordhuis, and Saúl Ibarra Corretgé, used under the MIT License. The license is in `scripting/quickjs/src/main/assets/quickjs/LICENSE`.

3D audio uses the MIT Media Lab KEMAR measurements, by Bill Gardner and Keith Martin.
