# Direct touch for developers

With direct touch, Backtalk passes touches straight to your app, as if no screen reader is on. This page is for developers of audio games and other apps that need this. For how people use direct touch, see [What Backtalk adds](features.md#direct-touch).

The names on this page are the same as in [NVGT Bridge](https://github.com/trypsynth/nvgt-bridge), so an app that works with NVGT Bridge works with Backtalk.

## Direct touch on the whole screen

Add this `<meta-data>` element inside your `<application>` element or your main `<activity>` element:

```xml
<meta-data
    android:name="dev.nvgt.capability.DIRECT_TOUCH"
    android:value="true" />
```

Backtalk turns on direct touch for your app the first time that it sees your app. People can still turn it off in Backtalk settings.

Backtalk takes touch back when a dialog opens, another app opens on top, the notification shade opens, a text field gets focus, or the screen turns off. If your app shows native views, such as buttons, over its play field, touch stays with Backtalk while they show.

## Direct touch on part of the screen

Some apps need direct touch in one area only, such as a player with a gesture pad. The rest of the screen then works with Backtalk as usual.

Add this `<meta-data>` element in place of the one above. If you add both, this one wins.

```xml
<meta-data
    android:name="dev.nvgt.capability.DIRECT_TOUCH_REGIONS"
    android:value="true" />
```

Then give each view that takes touches directly the ID `dev_nvgt_direct_touch_region`. Declare the ID in your app's resources, for example in `res/values/ids.xml`:

```xml
<resources>
    <item name="dev_nvgt_direct_touch_region" type="id" />
</resources>
```

Set the ID in a layout with `android:id="@id/dev_nvgt_direct_touch_region"`, or in code:

```kotlin
gesturePad.id = R.id.dev_nvgt_direct_touch_region
```

Here's how the areas work:

*   More than one view can have the ID.
*   Backtalk passes touches through on the screen bounds of the marked views that are shown.
*   Backtalk follows the views when your content changes or scrolls. It looks again at most every 150 milliseconds.
*   Anything on top of a marked view stays with Backtalk. That includes your own dialogs and popups, the keyboard, and the system bars.
*   While no view is marked, no touches pass through.

You don't need to do anything when you show or hide a marked view. If you give the ID to a view that stays on the screen, or take the ID away, call `view.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)` afterward. Backtalk then looks again.
