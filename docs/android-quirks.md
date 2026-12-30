# Android accessibility quirks

This page is for people who work on Backtalk's code. It lists things that Android, phone makers, and apps do that a screen reader must work around, and what Backtalk does about each one. Read it before you change the code in one of these areas, so that you don't remove a workaround that's there for a reason.

For what Backtalk does for the people who use it, see [What Backtalk adds](features.md).

When you add a workaround, add it here. Say what the platform does, and what Backtalk does about it. If you know the phone and Android version where you saw it, say so.

## Focus and events

### An app confirms focus late

When a screen reader sets accessibility focus, the app confirms it later with an event. The event can come tens of milliseconds after the request. Backtalk speaks the item as soon as it sets focus, and doesn't wait for the event.

Backtalk still waits for the event in these cases: focus moves to another window, the screen changes, continuous reading is on, or the item is a keyboard key, slider, progress bar, pager page, or web content.

### A click is reported before the new state

When you activate a switch, the app sends the click event first. The event for the new state comes later. Most apps have already changed the switch when the click event arrives. Backtalk reads the switch again at the click event and says the new state then. When the later event arrives with the same state, Backtalk doesn't say it again.

### Apps repeat the same hover event

Some apps report a touch on the same item again and again while a finger stays on it. Backtalk ignores the repeats. Without this, the item starts over each time.

### Apps repeat the same window title

Some apps report the same window title several times in a row. Backtalk doesn't read a title again when it's the same as the last one, for the same window, less than 3 seconds earlier.

### A backlog of events blocks gestures

A busy app can send hundreds of accessibility events at once. If a screen reader handles them all in one go, gestures wait behind them, sometimes for seconds. Backtalk handles events in slices of about 16 ms, so gestures get through between slices.

### Scroll events are rate limited

Android sends scroll events at most about every 100 ms. If a screen reader waits for the last scroll event before it looks for the next item, each swipe that scrolls a list is slow. On Android 14 and later, Backtalk checks once per frame where the item that it left is.

### A list reuses its rows while it scrolls

A list reuses the rows that leave the screen for the rows that come in, so a search of the whole list during a scroll can miss an item. The search is also slow, because a list that's scrolling answers about once a frame.

While a list scrolls up or down, Backtalk only looks at the row next to the item that it left. It moves focus there as soon as the whole row is on the screen. It does this only while the item that it left moves steadily the way the list scrolls, which shows that its row still holds the same item. Otherwise, Backtalk searches when that item stops moving.

### A list scrolls past the next item

A list inside another view that scrolls can count all its rows as one page. One example is Android's main settings page. A scroll then goes past the next item. When a scroll would carry the focused item off the screen, Backtalk stops the scroll.

### A list keeps scrolling after focus moves

A list can scroll for a moment after a swipe moved focus to the next item. Those scroll events look like a scroll that the person made. Backtalk counts them as part of its own scroll, so focus doesn't move again by itself.

### The focused item disappears

When an app removes the item that has focus, such as an ad that closes, Android reports no focus. Backtalk continues from where focus was, and doesn't go back to the top of the screen.

### The screen turns on while the app redraws

When the screen turns on, the app in front is busy. A request for the last focused item can block for hundreds of milliseconds, which is worst on watches. Backtalk asks in the background, and puts focus back when the app answers, or after half a second at most.

## What apps report

### Compose leaves out what another view covers

Compose doesn't report the part of a list that a view drawn over the list covers. In Google Messages, the compose bar is drawn over the bottom of the message list. A message under the bar has no children, or isn't reported at all, so a swipe passes it. Showing that message with ACTION_SHOW_ON_SCREEN doesn't scroll the list, because the message is inside the list's bounds.

A swipe's target can be cut off at the far edge of a list, with a gap of at least 32 dp before it. Backtalk then shows the target first. That scrolls the list, and the covered message comes partly out from under the bar. Backtalk focuses the covered message when it comes on screen, or else the target. Seen on an Android 17 emulator with Google Messages.

### A part that's outside its row isn't hidden

Some apps keep a part of a list row out of sight by moving it outside the row, and don't mark it as hidden. Android still reports it as visible to the user. This is why "Speak items before they scroll into view" is off by default: with it on, Backtalk can read text that isn't shown.

### Text that an app draws itself

Some apps, such as Telegram, draw their messages themselves. Those items report text, but they report no way to move through it by character or word. Backtalk moves through the reported text itself when the item has text, has no content description, and reports no movement granularities.

### App actions with ids from Android's range

An app can add its own actions to an item, such as Archive on an email. Android keeps a range of action ids for its standard actions. Some apps give their own actions ids from that range. Backtalk shows such an action when it has a label and this version of Android has no standard action with that id.

### Controls that ignore the accessibility click

Some controls only react to a real touch. They work out what to do from where the finger lands, so the accessibility click action does nothing. One example is Add to favorites in TikTok. Direct click sends a touch to the middle of the item instead. It needs Android 13 or later.

### Invisible characters inside words

Apps and web pages put characters that show nothing inside words, such as a soft hyphen. Some speech engines, such as eSpeak and RHVoice, treat them as the end of a word. Backtalk removes soft hyphens, word joiners, and zero-width no-break spaces before it sends text to the engine.

### A link that starts or ends inside a word

Backtalk splits text into pieces where the formatting changes, so that it can say "link". When a link starts or ends in the middle of a word, the split breaks the word, and the speech engine reads two words. Backtalk moves the split to the end of the word.

### Sliders that say they can't take focus

realme UI reports some volume sliders as not focusable and without a label. Backtalk lets them take focus.

### Samsung watch notification cards

On Samsung watches, the label of a notification card can leave out the message, even though the message is in the accessibility tree. Backtalk adds that text when it reads the card.

### The fingerprint sensor message

Some phones, such as Samsung Galaxy phones with a fingerprint sensor under the screen, keep sending an announcement that says where the sensor is. Backtalk reads the text of that message from System UI's own resources in the phone's language, so it can skip the message in any language.

## Gestures and touch

### One gesture mode is shared by all services

Android has one touch exploration and gesture mode that all accessibility services share. If two services that explore by touch are on, and both handle touches, the double-tap can stop working. While another such service is on, Backtalk leaves gesture detection to Android.

### Gestures that Android can't detect

Android's own gesture detector doesn't know the rotor, swipe and hold, or a quadruple-tap with three fingers. Android 13 and later let an accessibility service detect gestures itself. Backtalk does this by default, which is why those gestures need Android 13.

### The wait after a tap

A tap detector must wait to see if another tap follows. Android waits even when no gesture with more taps is assigned. Backtalk only waits while a gesture with more taps of the same fingers has an action.

### Touches on the navigation bar

On Android 11 and later, Backtalk can let touches on the navigation bar go straight to Android. This is how Lift to activate > Only on navigation bar works. Backtalk then doesn't see which button a finger is on, so it says the button after the tap.

### Watch screens track two fingers

Most Wear OS screens track only two fingers. Gestures with three or four fingers can't work on a watch.

## Audio and speech

### The usual audio path is slow

Android's usual audio path adds about 60 to 70 ms before a sound gets to the speaker. Low-latency audio plays through one fast audio track at the phone's own sample rate.

### Speech stays on the earpiece after a call

On some phones, such as Samsung's, audio stays on the call route for a moment after a call ends, and speech comes out of the earpiece. Backtalk waits up to 3 seconds after a call. If Android still holds the earpiece, Backtalk sends low-latency speech to the media output.

### Some speech engines don't stop in the middle of text

Some engines, such as Gryphon, only stop between the blocks of text that they're given. One long paragraph is one block, so a request to stop can take most of a second. "Send long text a sentence at a time" gives the engine smaller blocks. It's off by default, because other engines then pause longer between sentences.

### Some speech engines don't report word positions

Engines such as RHVoice and Gryphon don't say which word they're on. After a pause, a screen reader can't tell where to resume. Backtalk learns how fast the engine speaks from the items that it finishes. From that, it works out the sentence or phrase to resume from.

### A speech engine can stop answering

A speech engine can hang and never report an error. With low-latency audio on, if the engine says nothing about new speech for 3 seconds, Backtalk switches to the next installed engine.

### Digit hints aren't reliable

Android has a way to ask a speech engine to read a number digit by digit. Not every engine follows it. Speak numbers as digits puts spaces between the digits instead, which every engine that was tried reads one digit at a time.

### The accessibility volume on Bluetooth headphones

On some phones, such as Samsung's, a request to change the accessibility volume changes the media volume while Bluetooth headphones are connected. Backtalk changes the accessibility volume in the same way that the slider in the system volume panel does.

### Each audio output has its own volumes

Each output, such as the speaker or a pair of headphones, has its own media, call, notification, and accessibility volumes. When audio moves to another output, Android reports a volume change that nobody made. Some headphones also report the same level twice. Backtalk only says a volume change of this kind when a volume key made it.

### Other apps' sounds use the accessibility volume

While a screen reader is on, some sounds from other apps play at the accessibility volume. One example is the beep when Gboard's voice typing starts. Backtalk can move its own speech and sounds to the media volume, but it can't move those.

### Music comes back between items

With audio ducking, Android lets music return to full volume as soon as speech ends. When you move through a list, the music then jumps up and down. Backtalk keeps the music lowered for half a second after speech ends.

## Screen and power

### A wake lock doesn't keep the screen on in every app

A wake lock from an accessibility service doesn't keep the screen on in every app, so long speech can be cut off when the screen times out. While it speaks, Backtalk also keeps a 1 by 1 pixel accessibility overlay window that has the keep-screen-on flag. It clears the flag half a second after speech ends.

### Turn off animations doesn't work on old versions

Android 12 and earlier don't let an accessibility service turn off animations for the whole phone. On those versions, Turn off animations only shortens the wait for a new window.

### Hide screen and brightness

Some phones dim the screen but don't make it black when a screen reader's curtain is up. Some Pixel phones with Android 17 do this. Backtalk makes the screen fully black, including the area around the camera.

## Things Android doesn't allow

*   From Android 10, an accessibility service can't read the clipboard in the background. "Add last spoken phrase to clipboard" adds to the text that Backtalk copied last, and not to text that another app copied.
*   Only some apps, such as companion apps for watches, can change where call audio goes. This is why Speaker when away from your ear needs a permission that you give with adb or Shizuku. An app also can't turn the speaker on or off during a call by voice command.
*   Android TV has no screen that opens an accessibility service's settings. Backtalk adds its settings to the apps on the TV home screen.
*   Android only installs an update that's signed with the same key as the installed app. The updater can't replace a build that you made yourself with a build from GitHub.
*   To read the name of the Wi-Fi network, an app needs location access.
*   Some watch makers leave Backtalk out of their lists of apps. Developer settings > App info opens Android's page for Backtalk on those watches.

## Braille

### Braille displays that use HID

On Android 15 and later, Android gives a screen reader Bluetooth braille displays that use the HID braille standard. A list of known display names leaves out new displays. Backtalk lists every Bluetooth device that offers HID, and checks that it's a braille display when it connects. Other HID devices, such as keyboards, can be in the list.

The standard lets a display send its keys and receive its cells in separate HID reports. Backtalk supports that.

### Focus displays over classic Bluetooth

A Focus display that's connected over classic Bluetooth can miss an update. During reading, Backtalk sends the current braille again after 3 seconds without an update. It stops after one minute without a command from the display.

### A permission check on an uninstalled app fails

When an app is uninstalled, Backtalk checks whether it was one that can be a braille display. Android says that an app that isn't installed doesn't hold a permission. Lenovo's Android 16, seen on a Tab Plus, throws an exception from `PackageManager.checkPermission` instead. Backtalk takes that as a no.

### Which way the braille keyboard faces

Gravity can't tell whether a device that's held up faces you or faces away. The braille keyboard remembers how you last held the device, and uses that when you lay it flat. For a tablet, the Tablet held up faces away setting gives the answer. To follow a turn on a table, the keyboard needs the game rotation vector sensor.
