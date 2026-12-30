# What Backtalk adds

Backtalk is built from Google's TalkBack, so everything in TalkBack is here too. This page describes what Backtalk adds, and where to find each setting.

Unless a section says otherwise, the settings are in Backtalk settings. A path such as Touch and activation > Reduce delay starts there. Settings screens are listed under headings such as Feedback and Controls.

To install Backtalk, see the [README](../README.md).

## Faster

Backtalk responds sooner than TalkBack. Most of that needs no setting. You get it when you install.

Here's what's faster without a setting:

*   An item is spoken sooner after you swipe to it.
*   The click sound and vibration come as soon as you double-tap.
*   A switch says its new state, such as "on", as soon as you double-tap it.
*   A letter is spoken sooner after you type it.
*   Backtalk prepares the next and previous items while you listen, so most swipes speak at once.
*   A swipe that scrolls a list speaks the next item without the wait for the scroll to end.
*   Touching an empty part of the screen plays its sound sooner.
*   A new screen says its title sooner.
*   Scrolling and busy apps hold up your gestures less.

The settings in this section are in Touch and activation > Reduce delay.

### Low-latency audio

Low-latency audio plays Backtalk's speech and sounds through a faster audio path, so you hear them sooner. It's on by default, except on watches.

With it on, a two-finger tap stops speech in the middle of a word, and the next two-finger tap continues from the same place.

If speech or sounds break up, turn off Low-latency audio.

### Speak items before they scroll into view

When a swipe moves to an item that's only partly on the screen, the list scrolls to show it. Backtalk waits for that scroll before it speaks. With "Speak items before they scroll into view" on, Backtalk speaks at once.

This setting is off by default, because some apps then have text read that isn't shown on the screen.

### Focus delay

When you touch the screen, Backtalk waits a moment to see if you're starting a gesture. Then it focuses the item under your finger. Focus delay sets how long it waits. The default is 200 ms.

A shorter delay makes touch feel faster. If Backtalk focuses items when you meant to swipe, select a longer delay.

### Time between one-finger taps

Backtalk waits for a possible second tap before it decides that a tap gesture is finished. Time between one-finger taps sets that wait, from 0.25 seconds down to 0.1 seconds.

A shorter time makes tap gestures respond faster. A slow double-tap can then count as two single taps.

Gestures with two or more fingers don't wait at all when no gesture with more taps is assigned. For example, if nothing is assigned to a two-finger double-tap, a two-finger tap acts when your fingers lift.

This setting needs Android 13 or later, and Handle gestures in Backtalk turned on.

### Turn off animations

Turn off animations turns off screen animations for the whole phone. Screens change at once, and Backtalk says the new screen sooner. It's on by default. When you turn off Backtalk, animations come back.

### Speak first item without waiting for window name

Usually, Backtalk says the name of a new screen and then the first item. With "Speak first item without waiting for window name" on, the first item interrupts the screen's name. In most cases, you only hear the window sound and then the item.

### Send long text a sentence at a time

Some speech engines can't stop in the middle of a long paragraph, so the next item waits. If you hear that delay when you swipe away from long text, turn on Text-to-speech > Send long text a sentence at a time.

This setting is off by default, because some engines pause longer between sentences when it's on.

## Speech

### Text-to-speech settings

Backtalk has its own Text-to-speech screen. On it, you can:

*   Select a speech engine for Backtalk that's different from Android's default engine.
*   Set the speech volume, rate, and pitch with sliders.
*   Open Android's own speech settings.

### Voice profiles

A voice profile is a set of speech settings that you can switch to at once. A profile holds a speech engine, language, voice, volume, rate, and pitch. For example, one profile can read long text slowly while your usual voice stays fast.

To add a profile, go to Text-to-speech > Voice profiles, and select Add voice profile.

To switch profiles, do one of these:

*   Add the Voice profile reading control in Reading controls, then swipe up or down.
*   Add the Voice profile item to the Backtalk menu.
*   Assign the Choose voice profile, Previous voice profile, or Next voice profile action to a gesture or keyboard shortcut.
*   Select "Voice profile in use" on the Voice profiles screen.

To change the order of the profiles, use the Move up and Move down actions on a profile. Each profile also has Rename and Delete actions.

Backtalk default is always in the list. It uses the settings on the Text-to-speech screen.

While a profile is in use, all speech uses that profile's voice. Backtalk doesn't switch to another language for text in that language.

### Speech engine reading control

The Speech engine reading control switches between your installed speech engines. To add it, go to Reading controls. It isn't available while a voice profile is in use.

### Accessibility volume or media volume

Backtalk plays speech and sounds at the accessibility volume. To use the media volume instead, turn off Text-to-speech > Use accessibility volume.

Android makes accessibility speech much louder while the phone rings. On Android 12 and later, Backtalk keeps its speech at the volume that you set.

### Language and dialect changes

When text is marked as another language, Backtalk switches the voice to that language. Two settings in Text-to-speech control this:

*   Switch language automatically controls a change to another language.
*   Switch dialect automatically controls a change to another country's form of the same language, such as US English text with a British voice.

Both are on by default.

### Emoji

Some speech engines read emoji badly or not at all. Verbosity > Emoji sets how emoji are spoken:

*   Read by speech engine is the default. The speech engine reads the emoji.
*   Read by Backtalk says each emoji's standard name, in the language of the text.
*   None leaves emoji out. Text that's only an emoji, such as a reaction button, is still named.

With Read by Backtalk, you can turn on Count repeated emoji. A repeated emoji is then said once with a count, such as "3 grinning face".

You can also add Emoji to the reading controls and the Backtalk menu.

### Numbers as digits

With Verbosity > Speak numbers as digits on, Backtalk reads each digit of a number separately. For example, 000123 is spoken as "0 0 0 1 2 3". This helps with phone numbers and codes. It's off by default.

A number that's joined to a letter, such as 21st or 10am, is read as usual. How the digits and the punctuation between them sound depends on your speech engine.

### Letters spoken phonetically

Verbosity > Speak letters phonetically sets how Backtalk says a letter when you type or move by character:

*   Off says only the letter.
*   "After the letter, delayed" is the default. You hear the letter, then its word a moment later, as in "h, hotel". If you move on quickly, the word is skipped.
*   "After the letter, no delay" says the letter and its word together.
*   "Instead of the letter" says only the word, as in "hotel".

The same setting is in the on-screen keyboard settings.

In Chinese, the word tells a character apart from others that sound the same, as in "大，大小的大". When your phone is set to Simplified Chinese, the words are in Simplified Chinese too, and a Traditional character is followed by "繁体字", as in "髮，头发的发，繁体字".

### Order of item details

Verbosity > Order of item details sets the order in which Backtalk says an item's name, type, and state. You can put the three in any order. To move one, use its Move up and Move down actions, or double-tap and hold it, then drag.

The order applies to every control, so with the default order a button is "Upload, button" everywhere.

### Lists, tables, and grids

Verbosity > Speak container info turns on or off what Backtalk says about lists, tables, grids, and other containers. While it's on, two switches below it leave out one kind:

*   Speak list info: "In list", the position in the list, such as "3 of 10", and "Out of list".
*   Speak table info: "In grid", the row and column, and "Out of grid". This covers tables too.

For example, to hear about lists but not grids, turn off Speak table info.

Verbosity has two more settings for tables and grids:

*   Read column headers sets when headers are read: After cell data, Before cell data, or Do not read.
*   Speak row and column numbers turns the row and column numbers on or off.

Both need Speak container info and Speak table info turned on.

### Volume changes

When you press a volume key, Backtalk says the new volume at once. If it's reading something, it finishes that first. If you hold the key, Backtalk says the first level, and then the level you end at.

Backtalk doesn't say the volume when you connect or disconnect headphones.

To stop hearing volume changes, turn off Verbosity > Speak volume changes. This also applies when you change the volume with a gesture, a reading control, or a keyboard shortcut. Backtalk still tells you when those reach the minimum or maximum volume.

### Speech when you touch the screen

Touch and activation > Stop speech when touching the screen is on by default. Touching the screen then stops all speech, including a notification.

With it off, speech continues until you do something:

*   Touch another item.
*   Activate an item.
*   Make a gesture that does a command, such as a swipe to the next item.

Gestures that change the volume don't stop speech.

### Speech that's easier to follow

These need no setting:

*   When you move to another item, the item you left stops at once.
*   Words aren't broken up by invisible characters or by a link that starts in the middle of a word.
*   With Audio ducking on, music stays lowered between items. It doesn't jump up and down as you move.
*   An item is read once while your finger rests on it.
*   When you pause speech and resume it, speech continues from near where it stopped, with any speech engine.
*   A two-finger tap right after a swipe pauses the item you swiped to.
*   A word with an apostrophe or hyphen, such as "don't", is echoed as one word when you type it.
*   When speech is off, the sounds and vibrations for each item still play.
*   "Backtalk off" is spoken at the correct volume.
*   The screen stays on while Backtalk is speaking, so long text isn't cut off.

## Notifications and announcements

### Speak notifications

To stop Backtalk from reading notifications when they arrive, turn off Verbosity > Speak notifications. Backtalk still reads incoming calls, and you can still read notifications in the notification shade.

### Less noise

These need no setting:

*   Backtalk doesn't say "Notification shade" each time a notification pops up.
*   Backtalk doesn't say "collapsed" on every notification in the shade and on the lock screen.
*   A screen's name isn't repeated when an app reports it several times in a row.
*   Toasts, the short messages at the bottom of the screen, are still spoken while Do Not Disturb is on.
*   You can dismiss Backtalk's own notices, such as the notice that it was updated.
*   On Samsung watches, a notification card reads its message, and not only the app and title.

## Sound and vibration

### Audio output device

Sound and vibration > Audio output device sets where Backtalk's speech and sounds play:

*   System default follows Android.
*   Phone speaker plays on the phone's speaker, even when Bluetooth headphones are connected.
*   You can also select a connected Bluetooth, wired, USB, or hearing aid device by name.

Backtalk keeps your choice when devices connect and disconnect. During a phone call, Android decides where audio plays.

To switch quickly, add Audio output device in Reading controls.

### Media controls

You can control music and other audio without leaving the app you're in.

*   Add Media controls in Reading controls. Swipe up or down to select Previous track, Rewind, Play/pause, Fast forward, Next track, or Stop. Double-tap to do it.
*   Add Media volume in Reading controls to change the media volume with a swipe up or down.
*   Assign these actions to gestures: Play or pause media, Previous track, Next track, Rewind, Fast forward, Stop media, Increase media volume, and Decrease media volume.

### A vibration for every sound

Every sound in Backtalk has its own vibration. No two actions share one. The vibrations play even when Sound feedback is off, so you can turn off all sounds and still feel each action.

For example, a soft tap means that focus landed on an item. A firm click means an item that you can activate. Two firm knocks mean the end of a list.

### Ticks while you scroll

While you scroll with two fingers, Backtalk plays a sound and a light tick for each item that scrolls past. A slow drag ticks slowly, and a fast drag ticks quickly.

### Individual sounds and vibrations

To turn off one sound or one vibration and keep the rest, go to Sound and vibration > Individual sounds and vibrations. There's a switch for each sound and each vibration.

To hear or feel one, open the Actions menu on its switch, and select Preview.

Sound feedback and Vibration feedback still turn all of them off at once.

### Sound themes

A sound theme is a set of sounds and vibrations that replaces Backtalk's own. You can install as many themes as you like, and switch between them in Sound and vibration > Sound themes.

To install a theme, do one of these:

*   Select "From a source" under Install a theme. It lists themes from the [backtalk-themes](https://github.com/trypsynth/backtalk-themes) repository.
*   Open or share a theme file, or a link to one, with Backtalk.

To replace single sounds with your own, open Sounds under the theme that you're using. To share your sounds, save the theme as a file. To make a theme, see [Sound themes](../themes.md).

On a watch, you can install themes only from a link.

### Control sounds and vibrations

Backtalk can play a different sound for each kind of control, and leave out words such as "button" and "checkbox". You then hear what an item is before its name is finished.

To turn this on, go to Sound and vibration > Sound themes, and turn on Control sounds and vibrations.

The sounds come from the sound theme that you're using. If the theme has no sound for a kind of control, Backtalk plays the usual focus sound and says the kind of control.

To hear the sound and the word together, turn on "Still say the kind of control" in Sound and vibration. It's off by default, and it applies to every sound theme.

### 3D audio

With control sounds on, each sound comes from where the item is on the screen. An item on the left sounds from the left, and an item near the top sounds from higher up.

With headphones, the sounds play in 3D. On the phone speaker, they only move between left and right. To change this, set 3D audio for the theme.

## Gestures

### Default gestures

These gestures do something different in Backtalk than in TalkBack. You can assign any of them to another action in Gestures.

| Gesture | Backtalk | TalkBack |
|---|---|---|
| Tap with four fingers | Back | Practice gestures |
| Double-tap with four fingers | Home | Tutorial |
| Triple-tap with four fingers | Overview (recent apps) | None |
| Double-tap and hold with four fingers | Notifications | Pass through the next gesture |
| Tap and hold with three fingers | Pass through the next gesture | Screen search |
| Double-tap with three fingers | Turn speech on or off | Copy |
| Triple-tap with three fingers | Copy last spoken phrase | Paste |
| Triple-tap and hold with three fingers | Paste | None |
| Quadruple-tap with three fingers | Hide or show screen | None |
| Double-tap and hold with two fingers | Braille keyboard | Selection mode |
| Triple-tap with two fingers | Speak status | Read from focused item |
| Triple-tap and hold with two fingers | None | Turn speech on or off |
| Rotate clockwise with two fingers | Next reading control | None |
| Rotate counterclockwise with two fingers | Previous reading control | None |

Watches have their own defaults. See [Wear OS watches](#wear-os-watches).

### Rotor

Turn two fingers on the screen like a dial to select a reading control. Turn clockwise for the next one, and counterclockwise for the previous one. Then swipe up or down to use it.

Keep turning to move further. If you often go past the reading control that you want, select a larger step in Rotor turn per step in Gestures. A smaller step needs less finger movement, which helps when you assign the rotation gestures to something with many steps, such as the media volume.

The rotor also works in the [braille keyboard](#braille-keyboard).

### Order of reading controls

To put the reading controls in the order that you want, go to Reading controls > Order of reading controls. Use the Move up and Move down actions, or double-tap and hold a reading control and then drag it. The rotor and the gestures for the next and previous reading control follow this order.

The list has the reading controls that are turned on, and those that your scripts add. A reading control that you turn off keeps its place for when you turn it on again. To go back to the default order, select Restore default order at the end of the list.

This setting isn't on watches.

### Swipe and hold

Each one-finger swipe has a second form. Swipe, keep your finger still for a moment, and then lift it. This doubles the number of one-finger gestures.

None of these gestures has an action by default. In Gestures, they have names such as "Swipe right and hold". Until you assign one, that swipe works as usual.

To change how long you must hold, go to Touch and activation > Reduce delay > Hold time after a swipe.

Swipe and hold isn't available on watches.

### More actions for gestures

You can assign a gesture to move straight to the next or previous one of these, without a change of reading control:

*   Character, word, line, or paragraph.
*   Heading, link, or control.
*   On web pages: landmark, button, checkbox, radio button, edit field, combo box, graphic, list, list item, table, visited link, unvisited link, or a heading of a given level.

When you select an action for a gesture, these are under Navigate by text, Navigate by element, and Navigate by heading level.

### Speak status

Triple-tap with two fingers to hear what the status bar shows: the time, the battery, the Wi-Fi network, and the mobile network. Backtalk also says the ringer, Do Not Disturb, and airplane mode when they aren't in their usual state.

To set what's said and in what order, go to Status readout.

To hear the name of the Wi-Fi network, allow location access when Backtalk asks.

### Sound mode and Do Not Disturb

Two gesture actions change these without opening Quick Settings. They aren't assigned to a gesture by default:

*   Change sound mode goes from ring to vibrate to silent, and back to ring. When an app makes the phone silent, Android usually turns on Do Not Disturb too. Backtalk tells you when that happens, and the next ring mode turns it off again. Like Android's own sound mode button, the phone vibrates when it goes to vibrate, and beeps at the ringer's volume when it goes to ring, even when Backtalk's sounds and vibration are off.
*   Turn Do Not Disturb on or off.

The first time that silent or Do Not Disturb is needed, Backtalk opens the Android screen where you give it Do Not Disturb access.

### Gestures for one app

A gesture can do something different in one app. For example, swipe right can move to the next item everywhere, and read from the top in your e-book reader.

1.  Turn on "Set gestures for this app" in the Backtalk menu settings, or assign it to a gesture.
2.  Go to the app.
3.  Open the Backtalk menu, and select the last item, which is "Set gestures for" and the app's name.
4.  Select a gesture, and select its action for this app.

To go back to the usual action, select "Same as in other apps". Gestures > Gestures for apps lists the apps that have their own gestures.

Backtalk's own screens always use the usual gestures, so you can always get to its settings. This feature isn't available on watches.

### Classic swipe layout

Older versions of TalkBack selected the reading control with swipes up and down, and moved by it with swipes left and right. To get that layout, assign these in Gestures:

*   Swipe up and swipe down: Previous reading control and Next reading control.
*   Swipe left and swipe right: "Move reading control up or backward" and "Move reading control down or forward".

With Default navigation selected, a swipe left or right moves between items.

While no gesture is assigned to Previous item or Next item, Backtalk keeps the reading control that you selected. It doesn't switch to Actions by itself.

### Lift to activate

Backtalk can activate the item under your finger when you lift your finger. In Touch and activation > Lift to activate, select one of these:

*   Disabled is the default.
*   Only on navigation bar uses it for the Back, Home, and Overview buttons. A single tap presses the button, and Backtalk says which one.
*   Entire screen uses it everywhere.

Lift to activate is also a reading control.

### Direct click

Some buttons ignore a screen reader's double-tap and only react to a real finger. With Touch and activation > Direct click on, a double-tap touches the middle of the item on the screen, as a finger does.

To do this once without the setting, assign the Direct click action to a gesture, or turn on Direct click in the Backtalk menu settings.

Direct click is off by default.

### Handle gestures in Backtalk

Backtalk recognizes gestures itself. Android doesn't do it for Backtalk, as it does for TalkBack. This is what makes these possible:

*   The rotor.
*   Swipe and hold.
*   The quadruple-tap with three fingers.
*   Time between one-finger taps and Direct click.

All of these need Android 13 or later.

To let Android recognize gestures, turn off Advanced settings > Developer settings > Handle gestures in Backtalk. Then turn Backtalk off and on again.

While another screen reader or a similar accessibility service is on, Backtalk leaves gestures to Android, so the two don't conflict.

## Navigation

The settings in this section are in Navigation, unless the text says otherwise.

### Wrap around

When you swipe past the last item on the screen, TalkBack goes back to the first item. To stop at the end instead, turn off Wrap around. Each swipe past the end then plays the end sound, and says the item you're on again.

Wrap around is also a reading control. It's on by default.

### Move focus to new windows

When a screen opens, Backtalk moves focus into it. To leave focus alone, turn off Move focus to new windows. Backtalk then says only the name of the screen, and your next swipe moves to the first item.

### Restore focus when going back

Backtalk remembers the last item that you read on a screen. When you go back to that screen, focus returns to the item. For example, when you open a post from a list and go back, you're on the same post.

This is on by default, and works on phones. To turn it off, turn off Restore focus when going back.

If the item is no longer on the screen, Backtalk doesn't scroll to find it. To let it scroll, turn on Scroll to restore previous focus.

### Keep selected reading control on web pages

On a web page, Backtalk switches to the Actions reading control when an item has actions. With "Keep selected reading control on web pages" on, the reading control that you selected, such as Headings or Links, stays selected. It's off by default.

### Vertical navigation

The Vertical navigation reading control moves to the item below when you swipe down, and to the item above when you swipe up. It skips the other items in the same row. For example, in a call log, it moves from call to call and skips the buttons next to each call.

To add it, go to Reading controls.

### Sentences

The Sentences reading control moves through text one sentence at a time. It works in any text that Backtalk reads, except web pages. In a text field, it moves the cursor.

To add it, go to Reading controls.

### Volume keys

Two settings in Touch and activation give the volume keys another job. Both are off by default.

*   Volume keys adjust sliders: when a slider has focus, the volume keys change its value.
*   Volume keys move the cursor: when you type in a text field, volume up moves the cursor back one character, and volume down moves it forward.

Anywhere else, the volume keys change the volume as usual.

### Navigation that works in more places

These need no setting:

*   When an app removes the item that you're on, such as an ad that closes, you continue from where you were. Focus doesn't jump to the top.
*   You can move by character and word in items that an app draws itself, such as messages in Telegram.
*   The Actions reading control and the Actions menu show all of an app's actions. TalkBack leaves some out.
*   Sliders that some phones report incorrectly, such as volume sliders on realme phones, can get focus.

## Backtalk menu

To change what's in the Backtalk menu, go to Backtalk menu in Backtalk settings.

### A shorter menu

The Backtalk menu is shorter than TalkBack's. These items are off by default: Actions, Screen search, Add or edit labels, Describe text formatting, Copy last spoken phrase, Spoken language, Voice commands, Keyboard shortcuts, and Braille display settings. You can turn any of them on again.

### Items that Backtalk adds

*   Pause Backtalk turns Backtalk off until you resume it. See [Pause Backtalk](#pause-backtalk).
*   Add last spoken phrase to clipboard adds what Backtalk last said to the text that it copied, on a new line. Use it after Copy last spoken phrase to copy several phrases together. It's also a gesture action and a keyboard shortcut.
*   Clear text deletes all the text in the text field that has focus. It's in the edit options.
*   Direct click touches the focused item as a finger does. See [Direct click](#direct-click).
*   Voice profile lists your voice profiles. See [Voice profiles](#voice-profiles).

### Order of menu items

To put the items in the order that you want, go to Backtalk menu > Order of menu items. Use the Move up and Move down actions, or double-tap and hold an item and then drag it. In the circle menu, the first item is at the top, and the others follow clockwise.

The list has the items that are turned on. An item that you turn off keeps its place for when you turn it on again. The commands that scripts add move together, as Script commands. To go back to the default order, select Restore default order at the end of the list.

### Circle menu

The Backtalk menu can show as a circle in the middle of the screen. Each item is a slice of the circle. Slide your finger to an item, and lift to select it. To close the menu, lift in the middle.

If you open the menu with a gesture that ends with your fingers on the screen, such as a double-tap and hold, you can slide straight to an item and lift.

To turn it on, go to Backtalk menu, and turn on Circle menu.

## Voice commands

Backtalk adds these to the Voice commands feature. The commands are in English.

### Calls

*   Say "call" and a contact's name or a phone number. Backtalk says who it will call and asks you to say yes.
*   Add "on speaker" to start the call on the speaker.
*   Say "answer the call" or "pick up the call" to answer.
*   Say "decline" to turn a call away.
*   Say "hang up" to end a call.

The first time, Backtalk asks for the phone and contacts permissions.

### Apps and settings

*   Say "open" and the name of an app to start it.
*   Say "open settings" for Android's settings, or "open Backtalk settings" for Backtalk's.
*   Say "turn on Do Not Disturb" or "turn off DND".
*   Say "volume up", "volume down", "mute", or "unmute".
*   Say "battery" to hear the battery level, or "status" to hear the time, network, and battery.

### Find an item on the screen

Say "find", "focus", "search for", or "locate", and then a name. For example, say "find play button". Backtalk moves focus to the item.

### Your own commands

A script can add voice commands. See [Writing Backtalk scripts](scripting.md).

## Screen and lock screen

### Screen on and off

Verbosity > Screen on and off sets what Backtalk says at each of these times:

*   When the screen turns off. By default, Backtalk says "Screen off" and the ringer mode.
*   When the screen turns on. By default, Backtalk says the time. It can also say the battery, the Wi-Fi network, the mobile network, the ringer and Do Not Disturb, and airplane mode.
*   On the lock screen.
*   When you unlock the phone. By default, Backtalk says "Device unlocked".

Each item has its own switch.

Two settings make the lock screen quieter:

*   Say only the items above is at the end of When the screen turns on. With it on, Backtalk says only the items that you selected when the phone wakes. It skips the other things that the lock screen says.
*   On the lock screen > Fingerprint sensor location stops the message that says where the fingerprint sensor is. Some Samsung phones repeat this message often.

If you want something else when the screen turns on, a script can decide what's said. For example, the Screen on summary script in [backtalk-scripts](https://github.com/trypsynth/backtalk-scripts) adds the number of new notifications.

### Brightness

The Brightness reading control changes the screen brightness when you swipe up or down. It works while the screen is hidden. To add it, go to Reading controls.

The first time, Backtalk asks for permission to change system settings.

### Hide screen

When you hide the screen, it turns fully black, and your brightness stays as it was.

If you turn off "Always show this warning" in the Hide screen dialog, Backtalk only says "Screen hidden".

### Proximity sensor

Backtalk doesn't stop speech when something covers the proximity sensor. To turn that on, go to Sound and vibration > Cover proximity sensor to stop speech.

## Pause Backtalk

When you pause Backtalk, its speech, sounds, vibrations, and gestures all stop. The phone works as if no screen reader is on. Backtalk stays ready, so it resumes at once.

To pause, do one of these:

*   Select Pause Backtalk in the Backtalk menu.
*   Assign the Pause Backtalk action to a gesture.
*   Assign a key to the Pause or resume Backtalk keyboard shortcut.

To resume, do one of these:

*   Press volume down three times quickly.
*   Select the "Backtalk is paused" notification.
*   Press the keyboard shortcut again.

Backtalk stays paused when the screen turns off and on, and when the phone is locked. To make it resume when the screen turns on, turn on Advanced settings > Resume when the screen turns on.

## Calls

### Speaker when away from your ear

Backtalk can move a call to the speaker when you take the phone away from your ear, and back to the earpiece when you hold it up again. It doesn't change calls on Bluetooth or wired headsets.

Android only lets some apps change where call audio goes, so you must give Backtalk a permission first. Do this once, with adb or [Shizuku](https://shizuku.rikka.app):

```
adb shell appops set fyi.quin.backtalk MANAGE_ONGOING_CALLS allow
```

Then turn on Sound and vibration > Speaker when away from your ear. Until Backtalk has the permission, the setting shows the command, and its Copy command action copies it.

This needs Android 12 or later.

## Direct touch

Audio games need your touches directly, but a screen reader takes taps and swipes before the game gets them. With direct touch, Backtalk passes your touches straight to the games that you select. You don't need to pause Backtalk, and you don't need another app such as NVGT Bridge.

### Select your games

1.  Go to Direct touch in Backtalk settings.
2.  Turn on each game in the Apps list.

When one of those games comes to the front, Backtalk says "Direct touch on". When Backtalk takes touch back, it says "Direct touch off". Some games turn themselves on in the list the first time you open them.

These settings are on the same screen:

*   Direct touch turns the whole feature on or off.
*   Speak when direct touch changes turns the two announcements on or off.
*   Vibrate when direct touch changes adds a short vibration.

### When Backtalk takes touch back

Backtalk takes touch back when you need a screen reader:

*   A dialog opens.
*   Another app opens on top of the game.
*   You open the notification shade or quick settings.
*   A text field gets focus.

When these are gone, touch goes back to the game. The on-screen keyboard always stays with Backtalk.

### Games and keyboards with special needs

*   If a game draws its own keyboard, open the Actions menu on the game in the Apps list, and select Turn on direct typing.
*   If a keyboard speaks by itself, such as Advanced Braille Keyboard, turn it on in the Apps list. Touches on it then go straight to it in every app.

### Quick settings tiles

To turn direct touch off and on without leaving your game, add the Direct touch tile to quick settings.

To turn direct touch on or off for the app you're in, add the Direct touch for this app tile. It works like the app's switch in the Apps list, and shows the app's name. Opening quick settings always takes touch back from the app, so you can reach the tile even while direct touch is on.

### For game developers

Your game can turn on direct touch by itself, for the whole screen or for part of it. See [Direct touch for developers](direct-touch-api.md).

## Typing and braille

### Lift to type, except to send

On-screen keyboard > Typing method has an extra choice: "Hold finger to select any key, then lift. Double-tap for Enter, Done, or Send." Every key types when you lift your finger, except the key that sends. That key needs a double-tap, so you don't send a message by mistake.

This works in Gboard. In other keyboards, every key types when you lift.

### Braille keyboard

These settings are in Braille keyboard:

*   Keyboard echo sets what's spoken as you type in braille: None, Characters, Words, or Characters and words. It's separate from the echo setting of the on-screen keyboard.
*   Typing sounds plays a click for each character, and sounds for space, delete, and return.
*   Swap top and bottom dots makes dot 1 trade places with dot 3, and dot 4 with dot 6. Swap left and right dots is the setting that TalkBack calls Reverse dots. You can turn on both.
*   Tablet held up faces away is for tablets. Turn it off if you type with the tablet's screen toward you.

Backtalk also changes these:

*   The dots stay under your fingers whichever way you hold the phone, with auto-rotate on or off. The keyboard says where the charging port is when that changes, such as "Tabletop mode, charging port on the left".
*   To lock the dots the way they are, hold dots 4, 5, and 6, and swipe up. Do the same again to unlock them.
*   The rotor works here too. Turn two fingers to select a reading control, and then swipe up or down with one finger to move by it. You can move both fingers, or turn one around the other. Put both fingers down at about the same time, because holding a dot and then swiping with another finger is a different gesture. Rotor turn per step in Gestures applies here too.
*   The first page of the tutorial has a Skip tutorial button.
*   Commands that move by character, word, or line always act on the text field.
*   When you delete in an empty field, a soft vibration tells you that there was nothing to delete.

### Braille displays

*   On Android 15 and later, Backtalk can connect to any Bluetooth braille display that uses the HID braille standard. TalkBack only lists the displays that it knows by name.
*   Other apps can give Backtalk a braille display, such as the built-in keys and cells of a braille notetaker. Backtalk asks you before it uses one. Braille display > Displays from other apps lists these apps. Developers, see [Providing a braille display from another app](braille-display-api.md).

## Image and screen descriptions

Describe image and Describe screen are in the Backtalk menu. To use them, turn on Automatic descriptions > Detailed image descriptions. Then select where the descriptions come from: Google's Gemini, or a model that runs on your phone.

### Descriptions from Gemini

Without a Gemini API key, Describe image only reads text in images, and Describe screen doesn't work. To add a key:

1.  Go to Automatic descriptions > Gemini API key.
2.  Select Get a key. Google AI Studio opens, where you can create a key.
3.  Paste the key into the field, and select Save.

The key works at once. To remove it, clear the field and save.

If Google retires a model or a model is too busy, select another one in Automatic descriptions > Gemini model.

After a description of the screen, you can ask more questions about it.

Images and screenshots that you describe are sent to Google. On the free tier, Google can use them to improve its products.

### Descriptions from a model on your phone

Backtalk can describe images and screens with a model that runs on your phone. Nothing is sent to Google or anyone else.

1.  Go to Automatic descriptions > On-device AI.
2.  Select a model. The list only shows models that your phone has enough memory for.
3.  Select Download model. The model downloads once. If the connection drops, the download continues from where it stopped.
4.  Turn on Use on-device AI.

To go back to Gemini, turn off Use on-device AI.

Here's what to expect:

*   Gemma 4 E2B is 2.6 GB and needs a phone with about 6 GB of memory. Gemma 4 E4B is 3.7 GB, gives better answers, and needs about 8 GB.
*   The other models in the list are marked experimental. Nobody on the Backtalk project has tried them, and some may not work well.
*   An answer takes several seconds and uses battery.
*   If there isn't enough free memory for the model, Backtalk says so.
*   If answers fail or the phone slows down, try another model, or turn Use the GPU on or off.
*   On-device AI needs a 64-bit ARM phone.

If you already have a model file, select "Use a model file from storage" and pick the `.litertlm` file.

### Text in images without Google Play services

On a phone without Google Play services, `backtalk.apk` can't read text in images. Install `backtalk-nogms.apk` instead. It carries its own model to read text, so it's about 30 MB larger. The two files are the same app, so you can install one over the other.

### Errors you can understand

When a description fails, Backtalk says why: the key wasn't accepted, the usage limit was reached, Gemini is busy, Gemini took too long, or there's no internet connection.

## Scripts

A script is a small program that changes how Backtalk works, in one app or in every app. When an app is hard to use with a screen reader, a script can fix it. You don't need to write code to use a script that someone else wrote.

A script can do things like these:

*   Give names to buttons that have none, hide clutter, and change what Backtalk says for an item.
*   Add gestures, keyboard shortcuts, Backtalk menu items, and reading controls.
*   Speak, play sounds, and react to notifications and screen changes.

### Install a script

Go to Scripts in Backtalk settings. Then do one of these:

*   Select Script sources to browse the scripts in [backtalk-scripts](https://github.com/trypsynth/backtalk-scripts) and install from there.
*   Select Import script to install a script file.

You can also share a script file, or a link to one, with Backtalk from another app.

Before a script installs, Backtalk lists what the script asks to do. Each of those permissions has its own switch on the script's page, so you can turn one off later.

### Stay in control

*   Each script has a page with a switch to turn it on or off, its settings, and Remove.
*   "Turn off all scripts" stops every script at once. You can also assign the "Turn all scripts on or off" action to a gesture. Scripts can't take that gesture over.
*   Scripts never change Backtalk's own screens, so the Scripts screen always works.

Scripts run on phones and tablets only.

### Write a script

Scripts are written in JavaScript. [Writing Backtalk scripts](scripting.md) describes how.

Two actions help you find the names of things on the screen. Inspect focused item says and copies details of the focused item. Copy screen tree copies every item on the screen. You can assign each to a gesture, or turn it on in the Backtalk menu settings.

## Other apps

### Let other apps speak

Other apps can ask Backtalk to say text in your Backtalk voice. For example, a game or an automation app can speak this way.

To allow this, turn on "Let other apps speak" in Backtalk settings. It's off by default. The first time that an app asks, a notification asks you to allow it. Nothing from the app is said until you select Allow.

Developers, see [Speaking through Backtalk from another app](speech-api.md).

## Backtalk settings

Backtalk settings are arranged differently from TalkBack's:

*   The main screen has five groups: Feedback, Controls, Typing and braille, Apps, and More.
*   Backtalk menu and Reading controls are on the main screen.
*   Touch and activation, and Navigation, hold settings that TalkBack keeps in Advanced settings.
*   Many settings have clearer names.
*   Links to Google's store pages, help pages, and policies are gone, because they don't apply to Backtalk.
*   The settings follow the system dark mode.
*   When you select an action for a gesture, the actions are in groups that you can expand, such as Basic navigation and System actions.
*   A slider's title isn't a separate item when you swipe through settings.

## Android TV

Backtalk adds Backtalk settings to the apps on the TV home screen, because Android TV has no other way to open them.

Settings for features that need a touchscreen or a phone are hidden on a TV. Pause Backtalk isn't available on a TV.

## Wear OS watches

Watches show the same Backtalk settings as phones. That includes Text-to-speech, Verbosity, Individual sounds and vibrations, the rotor, the reading controls, and the circle menu. Settings for features that watches don't support are hidden, such as the braille keyboard, voice commands, scripts, and direct touch.

### Gestures on watches

A watch screen tracks only two fingers, so gestures with three or four fingers don't work. Two-finger swipes scroll the app. Watches use the same default gestures as phones, except for these:

| Gesture | Action on watches |
|---|---|
| Double-tap and hold with two fingers | Open the Backtalk menu |
| Triple-tap and hold with two fingers | Turn speech on or off |
| Swipe left then up | Repeat last spoken phrase |

### Samsung's Vibration Watch

On a Samsung watch, turn on Touch and activation > Reserve gestures for Vibration Watch to let Vibration Watch use the two-finger tap and the two-finger double-tap. While it's on, those two gestures don't do their Backtalk actions.

### Other differences on watches

*   The Backtalk menu scrolls, so you can get to every item.
*   A watch downloads an update over Wi-Fi when it can, because a download through the phone is slow.
*   If the watch leaves Backtalk out of its list of apps, Advanced settings > Developer settings > App info opens Android's page for Backtalk.
