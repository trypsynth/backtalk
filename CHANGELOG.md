# What's new in Backtalk

The notes for each stable release, newest first. Backtalk shows them when it offers an update, and in What's new in its settings.

When you make a change that users will notice, add a line for it to the top section, which is the next release. Write it for someone who uses Backtalk and doesn't read code: say what they can now do, or what no longer goes wrong. Each note is one line that starts with `- `, and Backtalk shows it as plain text, so leave out Markdown. A section's heading is `## ` and the version.

## 0.3.1

- You can change the order of the items in the Backtalk menu, both as a list and as a circle. Go to Backtalk menu > Order of menu items. Restore default order is at the end of the list.
- Uninstalling an app no longer makes Backtalk crash on some Lenovo tablets.
- With Handle gestures in Backtalk on, a double-tap no longer fails when your finger stays down a little longer on the second tap.

## 0.3.0

- You can type with a connected braille display even if your device lacks a touchscreen or supports too few touch points.
- You can hear about lists but not tables and grids, or the other way round. In Verbosity, turn off Speak list info or Speak table info.
- More of Backtalk is in Spanish, including voice profiles, sound themes, scripts and pause, and some old Spanish names that still said TalkBack now say Backtalk.
- Switch to braille keyboard now says "Switched to braille keyboard", or "Already on braille keyboard" if the braille keyboard is already in use.
- The rotor now works in the braille keyboard. Turn two fingers to select a reading control, and then swipe up or down to use it.
- Changing the reading control in the braille keyboard is quicker, and you no longer hear the start of other reading controls, such as Headings, on the way.
- You can change the order of the reading controls, including those that scripts add. Go to Reading controls > Order of reading controls. Restore default order is at the end of the list.
- Turning off Speak volume changes in Verbosity now also works for gestures, reading controls, and keyboard shortcuts that change the volume, not just the volume keys. You still hear when the volume is at its minimum or maximum.
- Backtalk no longer gets much louder while the phone rings. Its speech stays at the volume that you set. This needs Android 12 or later.
- A paused Backtalk can resume by itself when the screen turns on again. Turn on Resume when the screen turns on in Advanced settings.
- Swiping through a long conversation in Google Messages no longer skips messages that are under the box where you type.
- Changing the media volume with the rotor or a gesture no longer says "Minimum" or "Maximum" at every step on some phones, such as Samsung's.
- Change sound mode now vibrates when the phone goes to vibrate, and beeps at the ringer's volume when it goes to ring, even when Backtalk's sounds and vibration are off.
- A new quick settings tile, Direct touch for this app, turns direct touch on or off for the app you're in.
- Scripts can use swipe and hold gestures, such as Swipe right and hold.
- With Speak letters phonetically on, Chinese characters are described in Simplified Chinese when your phone is set to Simplified Chinese, as in "大，大小的大". Before, they were described in Traditional Chinese.
- On a phone set to Simplified Chinese, a Traditional character is described with "繁体字" after the word, as in "髮，头发的发，繁体字", so you can tell it from the Simplified one.

## 0.2.1

- Changing the volume no longer cuts off what Backtalk is reading. It says the new volume when it finishes.
- Two new gesture actions: Change sound mode, which goes from ring to vibrate to silent, and Turn Do Not Disturb on or off. Assign them in the Gestures settings.
- The voice command that turns off Do Not Disturb now also works when you turned it on yourself, on Android 15 and later. Before, Backtalk said that it was off, but it stayed on.
- When a swipe scrolls a list up or down, Backtalk says the next item as soon as it's on the screen, instead of waiting for the list to stop. In many lists, that took over half a second. This needs Android 14 or later.
- Swiping through Android's main settings page no longer skips items when the page scrolls, such as Storage and Battery when you swipe left. This also needs Android 14 or later.
- A loading spinner, such as the one when you add a Google account, no longer makes Backtalk go silent until it restarts. It happened with Low-latency audio on.
- Scripts can ask whether an incoming call rings with backtalk.device.isRinging(), for example to keep quiet while a locked phone rings.
- Scripts can also ask whether speech goes to headphones with backtalk.device.headphones(), whether the phone is locked with locked(), and whether it rings, vibrates, or is silent with soundMode().
- Scripts can touch an item as a finger would with item.tap(), for buttons that ignore a normal click. This needs Android 13 or later.
- Scripts can put their actions before the app's own in the Actions menu, search every window on the screen with backtalk.screen.windows(), look only for items that are visible, and scroll an item into view or press the keyboard's Enter or Send key.
- Rotor turn per step has two smaller steps, 5 and 10 degrees, for example to change the volume quickly with a two-finger turn.
- Still say the kind of control is back in Sound and vibration. Turn it on to hear a control's sound and the word for it, such as button. If you had it on before, it's on again.
- The list of items that Describe screen sends to Gemini no longer has the text of password fields, which some apps don't hide with dots. The picture of the screen still shows what's on it.

## 0.2.0

- Polish now covers the new settings, script updates, and voice-command messages, with clearer focus labels and shorter speech on/off confirmations.
- Speak numbers as digits, in Verbosity, reads numbers one digit at a time, which helps with codes and account numbers.
- A gesture can do something else in one app. Choose Set gestures for the app in the Backtalk menu while you're in it, or see Gestures for apps in settings.
- Actions that some apps offer for an item were missing from the Actions menu and the Actions reading control. They're there now.
- Opening an app by saying its name in voice commands is always available, and its switch is gone.
- When an update can't be downloaded or installed, Backtalk says why.
- Going back to a screen returns you to the item you were on. This was a switch that was off; it's now on, and Restore focus when going back in Navigation settings turns it off.
- A paused Backtalk resumes only when you tell it to: from its notification, three quick presses of volume down, or the keyboard shortcut. It no longer resumes when the screen turns on or the lock screen shows, and the Resume Backtalk setting is gone.
- Moving on while an announcement was waiting no longer lets the item you left finish reading first.
- Words with invisible characters inside them, such as soft hyphens on web pages, are no longer read in pieces.
- With audio ducking on, music no longer jumps back up between one item and the next.
- In some apps, an item you touched was cut off and read again from the start while your finger rested on it. It's now read once.
- Taps with two or more fingers run as your fingers lift when no gesture with more taps is assigned, without the short wait.
- Typing echo by word reads a hyphenated word such as "well-known" whole, and no longer reads the first part of "don't" when you type the apostrophe.
- The "Move before you lift your finger" setting is gone. A swipe moves to the next item when your finger lifts, as before.
- Removed the experimental Verbosity switch Match volume announcements to speech on Bluetooth.
- Removed Still say the kind of control from Sound and vibration. A control sound replaces the word, and each sound has its own switch.
- With lift to activate on the navigation bar, Backtalk always says the button a tap pressed. The switch for it is gone.
- Removed Use Backtalk's notification list and Notification details from Advanced settings. The Notifications gesture opens Android's notification shade, as in TalkBack. A gesture set to System notification shade becomes Notifications.
- A window name an app reports again within 3 seconds for the same window is said once, not each time.
- Automatic icon descriptions is gone from Automatic descriptions. Google's source has no icon recognition, so the setting turned itself off again and never described an icon.
- With Stop speech when touching the screen off, moving your finger over another part of the item you're on, such as the empty part of a row, no longer cuts off its speech.
- Two new gesture actions, Increase media volume and Decrease media volume, change the media volume without selecting its reading control first.
- Direct click is now also a gesture action and an item you can add to the Backtalk menu, to touch the focused item like a finger once without turning the setting on.
- A link that starts or ends in the middle of a word no longer makes Backtalk say the word in two pieces.
- With Stop speech when touching the screen off, a gesture now stops a notification, window name, or other announcement before doing its command, so a swipe's item isn't held back until the announcement ends. Volume gestures leave speech alone.
- With Wrap around off, swiping past the first or last item says the item you're on again, along with the end sound.
- The classic swipe layout works: with swipes left and right assigned to move by the reading control and no gesture assigned to Previous item or Next item, Backtalk keeps the reading control you chose and no longer switches to Actions by itself.
- Moving by character, word, or paragraph works on items an app draws itself that have text but no description, such as messages in Telegram.
- Scripts can decide what Backtalk says when the screen turns on, with `onScreenOn`: for example the battery level only when it's low, or how many notifications arrived while the screen was off.
- Scripts can hear of every notification with `onNotificationPosted`, including ones Backtalk doesn't speak, get the app's name with a notification, and ask whether the screen is on with `backtalk.device.screenOn()`.
- The screen stays on while Backtalk is speaking, so long speech such as an answer an app announces isn't cut off when the screen times out.
- Updates show these notes in place of a list of code changes, and What's new in settings shows them for the version you have.
- Scripts: a query can match the start of an item's text, leave items out, ask whether an item is checked, selected, enabled, and so on, and match an item by its place in its parent.
- Check for update on a script's page looks in your script sources for a newer version of that script.
- Scripts: a rule can put an item's buttons in its Actions menu with buttonActions, without code.
- Scripts: a script can ask to keep running while the screen is off, for example to act on a call as it starts to ring.
- Scripts: screen.waitFor waits for an item to appear, and runCommand runs another of the script's commands.
- Scripts: stopSpeech, isSpeaking, and lastSpoken stop speech, tell whether Backtalk is speaking, and give the last text it said.
- Scripts: screen.inputFocused gives the field with the cursor, system.openUrl opens a link, and device.battery gives the battery level.
- Scripts: a query can match an item's text with a regular expression, textMatches.
- Scripts: an action in a rule can go on with more steps in then, such as pressing a menu button and then an item in the menu, without code.
- Scripts: a computer can read the screen as Backtalk sees it, load a script, and read its log over adb, for writing scripts. See the scripting guide.

## 0.1.0

- The first stable release. Backtalk updates to stable releases unless you turn on Development builds in its settings.
