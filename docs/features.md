# Differences from TalkBack

Backtalk is built from Google's TalkBack source releases. This document describes how Backtalk differs from TalkBack: features that TalkBack doesn't have, defaults that Backtalk changes, and problems in TalkBack that Backtalk fixes. To learn how to install Backtalk, see the [README](../README.md).

Each section names the settings involved as they appear in Backtalk. Unless a section says otherwise, each setting is in Backtalk settings.

## Speed

### Faster speech after a swipe

When you swiped to an item, TalkBack waited for the app to confirm the new focus before it put together what to say. Backtalk speaks the item as soon as it has set focus, and does less other work around each swipe. On a Galaxy Z Fold7, the median time from lifting your finger to hearing speech went from about 68 ms to about 39 ms.

This doesn't apply when focus moves to another window, when the screen changes, or during continuous reading. Keys on the keyboard, sliders, progress bars, pages in a pager, and web content still wait for the app.

### Click sound and vibration at once

When you double-tap, the app reports the click, and TalkBack then waited 150 ms before it played the click sound and vibration, so that it could read the item's new state, such as "on" or "off". Backtalk plays the sound and vibration as soon as the click is reported, and waits only to say the new state. On an emulator, the median time from lifting your finger to the click vibration went from about 215 ms to about 67 ms.

### New state said as soon as you double-tap

When you double-tap a switch, most apps change it before they finish the click. Backtalk reads the switch again right then and says its new state, such as "on", instead of waiting for the app's later report of the change. The later report then isn't said again. On an emulator, with the switches in Android's **Date & time** settings, the median time from lifting your finger to the start of speech went from about 152 ms to about 82 ms. The switches in Android's **Wi-Fi** settings and in the Clock app's alarms are said early in the same way. Apps that change the state later still have it said when they report it, as before.

### Typed letters said sooner

When you lift your finger to type a key, TalkBack checked whether the reading controls should switch for the key before it handled the typed letter. That check asks the keyboard and the app, which are busy right after a key is typed. Backtalk makes the check a moment later, or straight away if you use the reading controls first.

As a key is typed, the keyboard also reports that your finger left the key. TalkBack asked the keyboard about each of these reports and then ignored the answer. Backtalk doesn't ask. On an emulator, typing in Android's Settings search with Gboard, these two changes together took the median time from lifting your finger to the start of speech from about 109 ms to about 89 ms, and the median time to the key's vibration from about 46 ms to about 13 ms.

### Next swipe prepared in advance

While you listen to an item, Backtalk works out what a swipe forward or back would say. When your swipe lands on the item that Backtalk prepared, speech starts immediately: on average 33 ms after the swipe, compared with 60 ms without preparation. In testing, about four in five swipes used prepared speech.

Backtalk doesn't prepare anything for the first swipe on a screen or after the screen changes, and it discards prepared speech after 5 seconds.

### Moving before you lift your finger

TalkBack moves to the next item only when your finger lifts at the end of a swipe, so the slower you swipe, the longer you wait. When you turn on **Controls** > **Touch and activation** > **Reduce delay** > **Move before you lift your finger**, Backtalk moves as soon as your finger has clearly started a swipe: after 5 mm if the finger is moving quickly, and otherwise after 1 cm. On an emulator in Google News, with simulated swipes that took 300 ms and moved at a steady speed, the first sound came about 59 ms after the finger touched the screen, compared with about 305 ms without this setting. With swipes that took 120 ms, it came after about 26 ms rather than about 121 ms.

If the swipe turns into something else, such as right then down, or a second finger lands, Backtalk moves back and does what the gesture asks. You may briefly hear the next item when this happens. If moving there scrolled the list, the list doesn't scroll back on its own.

This applies only when the swipe moves to the next or previous item, and not when you move by character, word, line or table row, or in a tutorial. The setting is off by default. It requires Android 13 or later and **Handle gestures in Backtalk** turned on. For more information, see [Gestures recognized by Backtalk](#gestures-recognized-by-backtalk).

### Items that a swipe scrolls into view

When a swipe moves to a list item that is only partly on screen, the list scrolls it into view. By default, Backtalk then waits for the app to confirm the new focus, as TalkBack does, so these swipes don't get the faster speech above. Speaking straight away would come before the list had scrolled, when the item's text can still be off screen, and only its place in the list, such as "20 of 80", would be said.

When you turn on **Controls** > **Touch and activation** > **Reduce delay** > **Speak items before they scroll into view**, Backtalk speaks these items straight away too, including the parts that are still past the edge of the list, since they will be on screen once it has scrolled. Parts the app has hidden are still left out. Apps that follow Android's conventions work correctly with this setting on. It is off by default to protect you from apps that don't: in those, a part that the app keeps out of sight by moving it outside the item, instead of hiding it, is read even though it isn't shown, and so is a part that stays off screen when the list can't scroll the whole item into view.

### Reading order kept between swipes

TalkBack asked the app for every item on the screen on each swipe, and waited for each answer. Backtalk keeps the reading order between swipes, and builds it again only when the screen changes, or when Backtalk scrolls or clicks. Changes to text or state, such as a clock that ticks or a progress bar that moves, don't discard the order.

To find the next item in a list, TalkBack also built the reading order of the whole screen three times for one swipe: once to check whether focus was at the end of the list, once to find the item, and once to check whether the item needed to be scrolled into view. Backtalk builds it once and reuses it.

In a test on a Realme phone, three in four swipes reused the reading order, and the longest pause during swiping went from about 450 ms to about 150 ms.

### Time between one-finger taps

TalkBack always waits 0.25 seconds for another tap before it decides that a tap gesture is finished. In Backtalk, you can set this wait for one-finger taps in **Controls** > **Touch and activation** > **Reduce delay** > **Time between one-finger taps**, down to 0.1 seconds. A shorter time makes one-finger multi-tap gestures respond faster, but a slow double tap can then count as two single taps.

Taps with two or more fingers always allow at least 0.25 seconds between taps, as lifting and placing several fingers takes longer.

This setting appears only when Backtalk recognizes gestures itself, which requires Android 13 or later and **Handle gestures in Backtalk** turned on. For more information, see [Gestures recognized by Backtalk](#gestures-recognized-by-backtalk).

### Low-latency audio

Android's usual audio path adds about 60 to 70 ms before a sound or speech reaches the speaker. When you turn on **Controls** > **Touch and activation** > **Reduce delay** > **Low-latency audio**, Backtalk plays its sounds and speech through a single fast audio track at your phone's own sample rate. On a Galaxy Z Fold7, this path takes about 21 ms.

Low-latency audio also changes how pausing speech works. When you tap with two fingers, speech stops mid-word, and when you resume, it carries on from exactly where it stopped. Backtalk holds up to 10 seconds of paused speech.

With low-latency audio on, Backtalk also watches for a speech engine that stops responding. If the engine says nothing about new speech for 3 seconds, Backtalk switches to the next installed engine.

Low-latency audio is on by default, except on Wear OS watches. If you used an earlier version of Backtalk with the setting off, Backtalk turns it on once when you update. If speech or sounds break up, turn the setting off. Low-latency speech requires Android 11 or later; on older versions, only Backtalk's sounds use the fast path. Speech falls back to the usual path for engines that play their own audio or that report errors. Each sound plays the usual way the first time that Backtalk uses it, and 3D sounds still play through the 3D player.

On some phones, such as Samsung's, speech came out of the earpiece after a phone call. Backtalk now waits up to 3 seconds after a call for Android to leave the call's audio, and sends low-latency speech to the media output if Android still holds it on the earpiece.

### Less lag while scrolling

After each scroll event, TalkBack searched the list for a new item to focus. The search blocked touch exploration and could make gestures fail. Backtalk searches once, after scrolling stops.

### Less stalling in busy apps

In busy apps, a backlog of accessibility events could block gestures for almost 3 seconds. Backtalk handles events in slices of about 16 ms, so gestures get through between them. It also skips lookups of view classes that can never succeed, which stalled screens that have many custom views.

### Shorter focus delay

When you touch the screen, Backtalk waits to see whether you're starting a gesture before it focuses the item under your finger. **Controls** > **Touch and activation** > **Reduce delay** > **Focus delay** sets this wait. TalkBack waits 300 ms by default, which is most of the time between touching an item and hearing it. Backtalk waits 200 ms.

If you used an earlier version of Backtalk with the delay at 300 ms, Backtalk changes it to 200 ms once when you update. If you chose another delay, Backtalk keeps it. If Backtalk focuses items when you meant to swipe, choose a longer delay.

### Faster response on empty space

When you touched an empty part of the screen, TalkBack waited 100 ms after the focus delay before it played the sound. Backtalk waits 40 ms.

### Faster screen changes

After a window changes, TalkBack waits for the window to settle before it says the title. TalkBack counted that wait in a way that made 550 ms last about 900 ms. Backtalk counts the real time.

When the screen turns on, the app in front is busy drawing again. TalkBack asked it for the last focused item to put focus back, and stopped everything else until the app answered, for up to 300 ms on a watch. Backtalk asks in the background and puts focus back once the app answers, or after half a second at most.

The **Turn off animations** setting in **Controls** > **Touch and activation** > **Reduce delay** turns off animations for the whole phone, so screens change immediately and the wait is only 200 ms. TalkBack called this setting **Reduce window announcement delay**, and had disabled the code that turns animations off, so the setting did nothing. Backtalk makes the setting work, and turns animations back on when you turn Backtalk off. On Android 12 and earlier, which don't let Backtalk turn animations off, the setting only shortens the wait. The setting is on by default.

When you activated an item, or pressed a key, while the item was being spoken or just after, TalkBack still spoke its usage hint, such as "Double-tap to activate", and the name of the new window waited for the hint. Backtalk drops the hint.

TalkBack speaks the window name only after the speech before it, and the first item in the new window only after the window name. To hear the first item sooner, turn on **Speak first item without waiting for window name** in **Controls** > **Touch and activation** > **Reduce delay**. The window name then interrupts the speech before it, and the first item interrupts the window name as soon as it is focused, so usually only the window sound is heard before the first item.

### Swiping into the next part of a list

When the next item was only partly on screen, TalkBack scrolled it into view, waited for the scroll before it spoke, and then waited another 110 ms in case more scroll events arrived. Backtalk speaks the item immediately and lets the scroll finish while it speaks.

When the next item is off screen, the list scrolls a page. TalkBack waited for the last scroll event, which Android sends at most every 100 ms, and then another 110 ms in case more came. Backtalk instead checks once per frame where the item it left is, and searches as soon as that item has stopped moving for about 50 ms. It doesn't search while the list is still moving, because a list reuses the rows that leave the screen for the rows that come in, so a search partway through the scroll can miss an item. If the item it left goes off screen, Backtalk waits until the scroll events stop. TalkBack instead searched as soon as the list had scrolled far enough, while it was still moving, which could skip an item too. On a Samsung phone, swipes that scroll went from about 310 ms to about 60 ms when the item was partly on screen. Checking each frame needs Android 14 or later, so on earlier versions, Backtalk always waits for the scroll event.

Backtalk also finds the end of a list that's laid out in reverse, such as a chat, correctly.

### Scroll views that show the next screen immediately

Some screens are one long page rather than a list, and keep all of their content in the accessibility tree. On these screens, when you swipe past the last item on screen, Backtalk scrolls straight to the next screen without the animation, so that the next item is at the top, and searches again immediately. An item that was cut off at the edge of the screen is read rather than scrolled past, as TalkBack's page scroll did.

This requires Android 14 or later. Lists, grids, pagers, and Compose screens still scroll a page at a time, because they create only the items on screen or they animate their scrolling.

### Focus that stays where a swipe's scroll put it

A list can keep scrolling for a moment after a swipe has moved focus to the next item. TalkBack treated the rest of that scroll as a scroll that you made, and moved focus on to the next item by itself. Backtalk counts it as part of its own scroll. As a result, if you scroll the same list yourself within a second of a swipe's scroll, focus doesn't move.

### Swiping away from long paragraphs

Some speech engines, such as Gryphon, stop only between the blocks of text that they synthesize, and treat a whole item as one block. When you swiped away from a long paragraph on a web page, the next item could wait up to 850 ms for the engine to stop.

To fix this, turn on **Text-to-speech** > **Send long text a sentence at a time**. Backtalk then sends text that's longer than 150 characters about a sentence at a time, so the engine stops immediately. In Chrome on a Samsung phone with Gryphon, web swipes went from as much as 900 ms to at most about 110 ms.

The setting is off by default, because many engines, such as RHVoice, already stop immediately, and they pause longer between sentences that are sent separately.

## Speech

### Text-to-speech settings

In TalkBack, **Text-to-speech** opens Android's system speech settings. Backtalk has its own **Text-to-speech** screen, under **Feedback** in Backtalk settings. On this screen, you can choose a speech engine for Backtalk that's separate from Android's default engine, and set the speech volume, rate, and pitch with sliders. It also links to Android's system settings, and holds the speech settings that are described in the following sections.

### Speech engine reading control

The **Speech engine** reading control switches between your installed speech engines when you swipe up or down. It changes the engine of **Backtalk default**, so it's unavailable while a voice profile is in use. It isn't in the reading controls by default. To add it, go to **Reading controls**.

### Voice profiles

A voice profile is a set of speech settings that you can switch to at once: a speech engine, language, voice, volume, rate, pitch, and **Send long text a sentence at a time**. For example, one profile can use a slower rate for long text while **Backtalk default** stays fast. To add one, go to **Text-to-speech** > **Voice profiles** and choose **Add voice profile**. When you choose a language, the voice list shows only the engine's voices in that language.

To switch profiles, swipe up or down with the **Voice profile** reading control, or choose **Voice profile in use** on the **Voice profiles** screen. The **Voice profile** reading control is separate from the **Speech engine** reading control. It isn't in the reading controls by default. To add it, go to **Reading controls**. You can also add a **Voice profile** item to the Backtalk menu in **Backtalk menu** settings, which lists the profiles and says which is in use. The **Choose voice profile**, **Previous voice profile** and **Next voice profile** actions can be assigned to gestures and keyboard shortcuts.

The reading control goes through the profiles in the order of the **Voice profiles** screen, after **Backtalk default**. To change the order, hold a profile and drag it, or use the **Move up** and **Move down** actions. Backtalk says which profile it moved above or below. Profiles also have **Rename** and **Delete** actions, which a long press shows too.

**Backtalk default** is always there, and uses the rest of the text-to-speech settings. While a profile is in use, changing the speech rate or pitch with gestures or the reading controls changes that profile only. All speech uses the profile's engine and voice, so Backtalk doesn't switch language or dialect, and the **Spoken language** reading control and menu item are hidden.

### Accessibility volume or media volume

TalkBack always plays speech at the accessibility volume. In Backtalk, you can turn off **Text-to-speech** > **Use accessibility volume**, so that speech and Backtalk's sounds use the media volume instead. The setting is on by default. It only moves Backtalk's own speech and sounds. Sounds that other apps play while a screen reader is on, such as the beeps when Gboard's voice typing or Google's speech recognition starts and stops listening, still use the accessibility volume.

### Automatic language and dialect changes

When text is marked as another language, TalkBack switches the voice to that language. Backtalk lets you turn this off. In **Text-to-speech**, **Switch language automatically** controls changes to another language, and **Switch dialect automatically** controls changes to another country's form of the voice's language, such as US English text with a British English voice. Both are on by default.

When you turn a change off, Backtalk no longer splits the text or pauses around it. Text marked as the voice's own language and country, such as US English for a US English voice, isn't split either, whatever the settings, since the voice doesn't change. Backtalk compares languages by their codes only, so Serbian in Latin and in Cyrillic script counts as two dialects, and Norwegian marked as `no` and as `nb` counts as two languages.

### How emoji are spoken

Some speech engines read emoji badly, use names of their own, or don't read them at all. **Verbosity** > **Emoji** chooses how they're spoken:

*   **Read by speech engine**, the default, gives the engine the emoji as TalkBack did.
*   **Read by Backtalk** replaces each emoji with its name from the [Unicode CLDR](https://cldr.unicode.org/), in the language the text is spoken in, for 138 languages and regional variants. A skin tone, a family, a flag or a keycap is one emoji with one name.
*   **None** leaves emoji out, except in text that is only emoji, such as a reaction button or a character, which is still named.

With **Read by Backtalk**, **Count repeated emoji** says an emoji repeated in a row once with a count, such as "3 grinning face", from 2 to 6 repeats. Moving by character names a whole emoji once, and moving by word stops on emoji. Copying or spelling the last spoken phrase gives the emoji, not their names. You can also add **Emoji** to the reading controls and the Backtalk menu.

With **None**, moving by word skips emoji, as moving by character still names them. Emoji newer than Backtalk's names, Emoji 18.0, are left to the speech engine. Some languages lack CLDR names for some emoji, which are then spoken in English.

### Speech that stops when you move on

When you moved to another item while an announcement such as "Copied" was waiting to be spoken, TalkBack finished reading the item you had left, then the announcement, then the new item. Backtalk stops the old item at once and goes straight to the announcement.

### Invisible characters inside words

Apps and web pages put characters that show nothing inside words, such as a soft hyphen where a word may be split at the end of a line. Some speech engines, such as eSpeak and RHVoice, take them for the end of a word, and read "important" as "im por tant". Backtalk removes soft hyphens, word joiners and zero-width no-break spaces before text is spoken. Moving by character still names them.

### Music that stays lowered between items

With **Audio ducking** on, TalkBack lets music return to full volume the moment an item has been read, and lowers it again for the next one, so the music pumps up and down as you move through a list or type. Backtalk keeps the music lowered for half a second after speech ends, and only then lets it back up.

### An item read once while your finger rests on it

Some apps report a touch on the same item several times while your finger stays on it. TalkBack treated each report as a move onto a new item, so it stopped reading the item and started it again. Backtalk ignores the repeats and reads the item once.

### Resume speech where you paused it

With speech engines that don't report word positions, such as RHVoice and Gryphon, TalkBack started the text over when you resumed speech. Backtalk learns how fast your engine speaks from the items that it finishes, works out how far the engine got when you paused, and resumes from the start of that sentence or phrase. It can repeat a few words, but it never skips any. Engines that report word positions still resume from the word, and with [low-latency audio](#low-latency-audio) on, speech resumes mid-word.

When speech resumes, Backtalk doesn't play the item's sound and vibration again.

### Taps with several fingers that don't wait

After a tap with two, three or four fingers, TalkBack waits about a third of a second to see whether another tap follows, even when no gesture with more taps does anything. Backtalk waits only while a gesture with more taps of those fingers has an action. So a two-finger triple tap always runs as your fingers lift, and if you set two-finger double tap and triple tap to **Unassigned**, a two-finger tap stops speech at once.

### Two-finger tap right after a swipe

TalkBack didn't recognize a two-finger tap made right after a swipe, or it paused older speech instead of the current item. Backtalk recognizes the tap and pauses the speech for the item that you swiped to.

### Typing echo for words with apostrophes and hyphens

TalkBack echoed a word such as "don't" or "well-known" as two words: the first part when you typed the apostrophe or hyphen, and the rest at the space. Backtalk says nothing at an apostrophe or hyphen typed straight after a letter, and echoes the whole word when it ends. A hyphen typed after a space, as a dash, still ends the word before it. When a keyboard adds a word, its punctuation, and a space all at once, as the braille keyboard does in contracted braille, Backtalk echoes the word rather than just the space.

### Order of item details

**Verbosity** > **Order of item details** sets the order in which Backtalk says an item's name, type, and state. TalkBack has this setting in **Advanced settings** and offers three orders to choose from. Backtalk lists the name, type, and state, and you put them in any of the six orders: touch and hold a detail and drag it up or down, or use its **Move up** and **Move down** actions. With Backtalk on, double-tap and hold a detail, then drag it. Backtalk says the detail's position as you pick it up, move it, and drop it.

The order also applies to a button or other control that has no name of its own and is named by the text inside it. TalkBack always said such a control's type first, as in "Button, Upload". Backtalk puts the text where the name goes, so with the default order you hear "Upload, button".

TalkBack ignored the order for a row whose checkbox or switch has no text of its own, such as the rows in **Reading controls**, and always read the checkbox's type and state before the row's text. Backtalk reads such a row as one control, with the row's text as its name, in the order that you chose.

### "Backtalk off" at the right volume

When you turn Backtalk off, it says "Backtalk off" at the accessibility volume, using your device's real volume levels. This includes Samsung phones, and stays right when you connect or disconnect headphones while Backtalk is on. On Bluetooth headphones that control their own volume, it can be one volume step louder or quieter, about 3 dB, because those headphones can set the media volume between steps and Android doesn't tell apps where. TalkBack only approximated that volume.

### Volume said as it changes

When you press a volume key, Backtalk says the new volume right away and stops what it was saying. During continuous reading it waits for the current item to finish instead, so reading goes on. A newer level replaces one that hasn't finished. The first change names the volume, such as "Music volume set to 50 percent", and changes to the same volume less than 2 seconds apart say only the percentage. If you hold the key down, Backtalk says the first level, stays quiet while the volume keeps changing, and says the level you end at when you let go. When media is muted or unmuted, Backtalk says so the same way. TalkBack waited until the keys had been still for 2 seconds, and after the first press it waited 4 seconds. Backtalk also says the media volume while media plays, where TalkBack said it only when nothing was playing.

Each output, such as the phone speaker or a pair of headphones, keeps its own media, call, notification and accessibility volumes, and Android switches to them when audio moves there. Backtalk doesn't say a change of one of these volumes that comes with a new output unless a volume key made it, so connecting or disconnecting headphones stays quiet. Headphones can report the same level again a moment later, and Backtalk doesn't say one of these levels that hasn't changed unless a volume key reported it. TalkBack said the level headphones set. If the new output's level is the one you already had, nothing changes, so the first press on the headphones' own controls after that isn't said.

When you change the volume with a slider, Backtalk says only the slider's value. To stop hearing the volume, including mute, turn off **Verbosity** > **Speak volume changes**.

### Table column headers

In **Verbosity**, you can choose whether Backtalk reads table column headers before or after the cell's data, or leaves them out:

*   **After cell data**, the default, keeps TalkBack's order: the cell's contents, then the row and column headers or numbers.
*   **Before cell data** speaks the row and column headers or numbers before the cell's contents, along with "Column heading" or "Row heading" for a header cell. This applies to grids as well as tables, so an item in a photo grid says its row and column first. On a TV, Backtalk already speaks them first, so this option changes nothing there.
*   **Do not read** leaves column headers out, and reads column numbers only when row and column numbers are on.

Under preset settings in **Verbosity**, you can also turn off **Speak row and column numbers** to hear only named headers without row and column coordinates. The setting is on by default.

Both settings only apply while **Speak container info** is on, because rows and columns aren't spoken at all when it's off.

### Speak letters phonetically

TalkBack's **Speak letters with examples** switch is called **Speak letters phonetically** in Backtalk, in **Verbosity** under preset settings, and in on-screen keyboard settings. It has four choices:

*   **Off** says only the letter.
*   **After the letter, delayed**, the default, is what the switch did when it was on. Keyboard keys say the letter, then its phonetic word, as in "h, hotel". Moving by character, the word comes a quarter of a second after the letter, and moving on before then skips it.
*   **After the letter, no delay** says the letter and its word together, as in "h hotel".
*   **Instead of the letter** says only the word, as in "hotel".

With **After the letter, no delay** and **Instead of the letter**, Backtalk says it in all of these places. **After the letter, delayed** still ignores **Spell last spoken phrase**, deleting a letter, and inserting a letter with a touch keyboard like Gboard, just as TalkBack did when **Speak letters with examples** was turned on.

The **High** preset uses **After the letter, delayed** and the **Low** preset uses **Off**. Your choice from the switch carries over.

### Speech when you touch the screen

With **Controls** > **Touch and activation** > **Stop speech when touching the screen** on, which is the default, touching the screen stops speech, even notifications and messages that new speech doesn't cut off. Activating an item, with a double tap, the activation key or a braille display, stops it too, so that what the item says when activated, such as a switch's new state, is said at once rather than after the rest of the item. Turn the switch off to keep speech going until touch moves focus to another item. A gesture that does a command, such as a swipe to the next item, stops speech as well, so its result isn't held back by a notification still being read. Gestures that change the volume don't.

### Sounds while speech is off

When you turn speech off with its gesture or keyboard shortcut, TalkBack also dropped the sounds and vibrations that go with each item, so moving focus or activating an item gave no feedback at all. Backtalk still plays them, so you can tell that focus moved while speech is off.

### Speak numbers as digits

In **Verbosity**, **Speak numbers as digits** reads consecutive digits separately,
including leading zeros. For example, `000123` is spoken as `0 0 0 1 2 3`.
It is off by default. Android's native digits pronunciation hints were investigated
first: Google's engine honoured them in a standalone test, but Vocalizer Tessa did
not reliably produce the requested reading. Explicit spacing was chosen after
Oppo tests with Google TTS and Tessa produced the intended individual-digit output.
Neither approach guarantees identical behaviour across engines or voices.

It changes only the text sent for speech; the app's text and
accessibility navigation stay unchanged. Existing spaces and punctuation characters are kept.
Commas, periods, plus and minus signs, and currency symbols immediately next to
a digit are separated too. For example, `$1,500.00` is sent for speech as
`$ 1 , 5 0 0 . 0 0`. Punctuation after a number's last digit stays attached to it, so
`Page 3 of 10.` is sent as `Page 3 of 1 0.`. Times, dates and percentages are read
digit by digit too: `12:30` is sent as `1 2:3 0`, and `50%` as `5 0%`. A digit run immediately followed by a letter stays intact,
including connected numerical separators and signs, as in `21st`, `10am`,
`2026年`, `1.5kg` and `-10am`. A preceding letter allows expansion, so
`AB12345` becomes `AB1 2 3 4 5`. This rule applies within each speech fragment.
Punctuation is still spoken according to the existing
punctuation setting and speech engine.

On an Oppo CPH2197 running Android 13 with Vocalizer Tessa, turning this option
off kept the usual number pronunciation, and turning it on read consecutive
digits individually.
Delimiters were not reliably announced with Vocalizer's own **Process punctuation**
setting off. Turning on **Process punctuation** and selecting **Most** allowed
commas, periods and other punctuation to be announced. Tessa called the minus
character "dash". These are findings from that synthesizer and device; other
speech engines may pronounce the digits and punctuation differently, including how they say zero.

When new speech is generated for digit-spaced text, app-provided spoken wording
that crosses a speech chunk or resume boundary falls back to the visible text for
that portion. This avoids repeating the complete replacement. Complete spoken
replacements and other text formatting are preserved.

## Notifications

### Samsung watch notification content

On Samsung watches, Backtalk reads the app and title, then the message content, then the time when you focus a notification card. Samsung's card label can omit the message even though it is available in the accessibility tree. Backtalk includes that text automatically, without an extra gesture or setting, and does not announce the card's display font formatting.

### Speak notifications setting

To stop Backtalk from reading new notifications when they arrive, turn off **Verbosity** > **Speak notifications**. Backtalk still reads incoming calls, and you can still read notifications in the notification shade. The setting is on by default.

### Repeated window names

Some apps report the same window title several times in a row as you move through their screens, and TalkBack reads each one. Backtalk doesn't read a window name again when it's the same as the last one it read, for the same window, less than 3 seconds earlier. A different name in between, or another window with that name such as a dialog you open again, is still read.

### No "Notification shade" when a notification pops up

When a notification pops up at the top of the screen, TalkBack said "Notification shade", even when it didn't read the notification because **Speak notifications** was off or Do Not Disturb was on. Backtalk doesn't say "Notification shade" for a notification that pops up. It still says "Notification shade" when you open the shade yourself.

### Toasts in Do Not Disturb

While Do Not Disturb was on, TalkBack didn't speak toasts, the short messages that apps show at the bottom of the screen. Backtalk speaks toasts, and stays silent only for notifications.

### No "collapsed" on each notification

Backtalk doesn't say "collapsed" for each notification on the lock screen and in the notification shade. It still says "expanded" when you open a notification, and it still says "collapsed" in other apps.

### Notices that you can dismiss

TalkBack marked its notices that it was updated, or that gestures changed, as ongoing, so you couldn't swipe them away or dismiss them. In Backtalk, you can dismiss these notices, including on the lock screen. The notifications for pausing Backtalk and for downloading an on-device model stay ongoing while those continue.

## Sound and vibration

### Audio output device

**Sound and vibration** > **Audio output device** chooses where Backtalk's speech and sounds play. **System default** follows Android. **Phone speaker** plays on the phone's speaker even when Bluetooth is connected, and you can also choose a connected Bluetooth, wired, USB, or hearing aid device by name.

Backtalk keeps your choice when devices connect or disconnect, or when other apps start playing. If the device that you chose isn't connected, Backtalk uses another external device, and the setting shows "(disconnected)" next to the device name. During phone calls, Android decides where audio plays.

When you choose Bluetooth headphones that already play your media, Backtalk plays there the way media does. It only takes the call route, which puts headphones into call mode with lower-quality sound for every app, when Android wouldn't play Backtalk's audio on the device otherwise, such as when media plays on another Bluetooth device.

To switch quickly, add **Audio output device** in **Reading controls**. Swiping up or down with it goes through **System default**, **Phone speaker** and each connected device, and changes the same setting.

### Media controls

To control music, podcasts and other audio playing in the background without leaving the app you're in, add **Media controls** in **Reading controls**. Swipe up or down to choose **Previous track**, **Rewind**, **Play/pause**, **Fast forward**, **Next track** or **Stop**, and double-tap to do it. **Media volume**, also in **Reading controls**, changes the media volume with a swipe up or down, as **Accessibility volume** does for Backtalk's own. Both are off by default. **Previous track**, **Next track**, **Rewind**, **Fast forward** and **Stop media** are also gesture actions, next to **Play or pause media**. **Increase media volume** and **Decrease media volume** are gesture actions too.

### Accessibility volume on Bluetooth headphones

On some phones, such as Samsung's, TalkBack's accessibility volume gestures, its **Accessibility volume** reading control, and volume keys pressed while touching the screen change the media volume instead of the accessibility volume while Bluetooth headphones are connected. Backtalk changes the accessibility volume the way the system volume panel's slider does, so these work the same with or without headphones.

### A vibration for every sound

Like VoiceOver, Backtalk can tell you what happened by touch alone. Every sound has its own vibration, which plays even when **Sound feedback** is off, so you can turn all sounds off and still feel each action. No two actions share a vibration.

Frequent actions are a single hit: a soft tap when focus lands on an item, a firm click on an item that you can activate, and a softer tap over an empty area. Others have a rhythm of their own. The end of a list, or a completed action, is two firm knocks. Entering a list is two light taps with the second one stronger, and leaving a list is two light taps with the second one weaker. A window change is three soft taps with the middle one strongest. When Backtalk scrolls a list, you feel three quick ticks. When the circle menu opens, you feel one tick for each item. The loading tone, which repeats while you wait for an image or screen description, has a short heartbeat that's firm enough to feel through a case.

Progress bar tones, the sound for capital letters, and braille display and braille keyboard sounds don't vibrate. The braille keyboard has vibrations of its own, which **Vibration feedback** turns on and off with the rest. Phones that support rich haptics play the vibrations as composed effects. Phones without them play softer and shorter forms of the same patterns.

### Ticks while you scroll with two fingers

TalkBack played its scroll sound and vibration at most every 250 ms while you scrolled. Backtalk plays the scroll sound and one light tick for each item that scrolls past, so a slow drag ticks slowly and a fast drag ticks quickly. Lists that don't number their items tick once for every 48 dp of scrolling. You feel the first tick as soon as the drag reaches the app, and Backtalk hands the drag to the app sooner than TalkBack did. Scrolls that Backtalk makes itself keep the usual sound.

### Individual sounds and vibrations

To turn off one sound or one vibration and keep the rest, go to **Sound and vibration** > **Individual sounds and vibrations**. There's a switch for each sound and each vibration, including the braille display and braille keyboard sounds, the braille keyboard's vibrations, and the screen-off sound. Turning off a sound keeps its vibration, and turning off a vibration keeps its sound. To hear or feel one, open the actions menu on its switch and choose **Preview**. **Sound feedback** and **Vibration feedback** still turn all of them off at once.

### Sound themes

A sound theme is a set of sounds and vibrations that replace Backtalk's own, with its own control sounds and 3D audio settings. You can install as many themes as you like, from a file or a link, and switch between them in **Sound and vibration** > **Sound themes**. A link to a GitHub repository that contains a theme also works, and you can open or share a theme file, or a link to one, with Backtalk from another app. On Wear OS watches, you can install themes only from a link.

On phones, **From a source** under **Install a theme** lists repositories of themes to browse and install from. It starts with the [backtalk-themes](https://github.com/trypsynth/backtalk-themes) repository, and nothing is installed until you choose a theme. If you remove it, it stays removed.

To replace single sounds with your own, open **Sounds** under the theme that you're using. To share your sounds, save the theme as a file. For more information about installing, using, and making themes, see [Sound themes](themes.md).

### Control sounds and vibrations

Like the [Unspoken](https://github.com/ahicks92/Unspoken) add-on for NVDA, Backtalk can play a sound for each kind of element in place of the focus sound, and leave out words such as "button" and "checkbox". There are sounds and vibrations for buttons, checkboxes (which also cover switches and toggle buttons), radio buttons, edit fields, drop-down lists, sliders, images, clocks, tabs, menu items, and list items, and on web pages, for links and tree items. To turn them on, go to **Sound and vibration** > **Sound themes** and turn on **Control sounds and vibrations**.

Backtalk has no control sounds or vibrations of its own: they come from the sound theme that you're using. Until a kind of element has a sound or a vibration, it plays the focus sound and Backtalk says what kind of element it is. An element that has a vibration but no sound plays the focus sound with its own vibration. A control's vibration plays even with sound feedback off, so you can learn the kinds of controls by touch alone.

A row that isn't a control itself, such as a row in Settings, plays the sound of the control in it, such as its switch, and otherwise the sound for its kind of item, such as a list item. Plain text and keys on the keyboard keep the usual focus sound. Moving into or out of a list plays the list sound and the control's sound together, with the control's vibration.

Each control sound and vibration also has its own switch in **Individual sounds and vibrations**.

### 3D audio

Each control sound comes from where the element is on the screen: from the left for elements on the left, and from higher up for elements near the top. With headphones, the sounds play in 3D, using measurements of how a real head hears sound from each direction (the MIT Media Lab KEMAR measurements, by Bill Gardner and Keith Martin). On the phone speaker, the sounds only move between left and right.

On Android 13 and later, Backtalk uses 3D when its audio plays on wired or USB headphones, a hearing aid, a Bluetooth media device, or a Bluetooth LE headset. Bluetooth LE speakers, broadcasts, and call audio don't count. On earlier versions, any connected audio device counts. To play the sounds in 3D on the speaker as well, or never, change **3D audio** for the theme. Each theme has its own **Control sounds and vibrations** and **3D audio** settings.

## Gestures

### Default gestures

Backtalk changes these default gestures:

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

Backtalk recognizes the quadruple-tap with three fingers and the rotation gestures itself, so they require Android 13 or later and **Handle gestures in Backtalk** turned on. You can assign any of these gestures to another action in gesture settings. Wear OS watches have defaults of their own; see [Wear OS watches](#wear-os-watches).

### Navigation gestures

You can assign a gesture to move to the next or previous character, word, line, paragraph, heading, link, control, landmark, button, checkbox, radio button, edit field, combo box, focusable item, graphic, list, list item, table, visited link, unvisited link, or heading of a given level. Moving with one of these gestures doesn't change the reading control. When you choose an action for a gesture, these actions are under **Navigate by text**, **Navigate by element**, and **Navigate by heading level**.

Headings, links, and controls work in apps and on web pages. The other elements work only on web pages.

### Status gesture

Triple-tap with two fingers to hear what the status bar shows: the time, the battery, the Wi-Fi network and its signal, and the mobile carrier, network type, and signal. Backtalk also says the ringer, Do Not Disturb, and airplane mode when they aren't in their usual state. To hear the name of the Wi-Fi network, allow location access when Backtalk asks the first time.

To choose what the gesture says and in what order, go to **Status readout**. Each item has **Move up** and **Move down** actions. In gesture settings, this action is called **Speak status**. To read from the current item, which was the gesture's action in TalkBack, choose **Read from focused item** in the Backtalk menu.

### Rotor

Turn two fingers on the screen like a dial to choose a reading control: clockwise for the next one, and counterclockwise for the previous one. Then swipe up or down to change it.

Each step of 30 degrees, a twelfth of a turn, moves one reading control, so you can keep turning to move further. A quick flick moves exactly one step. If you often move past the reading control that you want, choose a larger step, from 15 to 60 degrees, in **Rotor turn per step** in gesture settings. Scrolling with two fingers doesn't turn the rotor.

The rotor requires Android 13 or later and **Handle gestures in Backtalk** turned on. You can assign other actions to **Rotate clockwise with 2 fingers** and **Rotate counterclockwise with 2 fingers** in gesture settings.

### Swipe and hold

Each one-finger swipe has a second version that ends with your finger resting on the screen: swipe, keep your finger still for at least 0.25 seconds, and then lift it. This doubles the number of one-finger gestures. For example, swipe right and lift at once to move to the next item, or swipe right, hold, and lift to do another action. With angle and back-and-forth swipes, make the whole swipe first, such as left then up, and then hold. The action happens when you lift your finger, so a pause where a swipe turns, such as between right and left, doesn't count as a hold.

In gesture settings, these gestures are at the end of the one-finger gestures, the back-and-forth gestures, and the angle gestures, such as **Swipe right and hold** or **Swipe left then up and hold**. None of them has an action by default. Until you assign one, that swipe works as before, even if you pause before lifting your finger.

To make these gestures respond faster, shorten the rest to as little as 0.075 seconds in **Controls** > **Touch and activation** > **Reduce delay** > **Hold time after a swipe**. With a shorter time, a swipe where you pause briefly before lifting your finger is more likely to count as swipe and hold.

Swipe and hold gestures and their hold time setting require Android 13 or later and **Handle gestures in Backtalk** turned on. They aren't available on watches.

### Gestures for one app

Any gesture can do something else in one app than in the others. For example, swipe right can move to the next item everywhere and read from the top in your e-book reader. To set this, assign **Set gestures for this app** to a gesture, or turn on **Set gestures for this app** in **Customize menus** > **Backtalk menu**. Then, in the app, use the gesture, or open the Backtalk menu and choose the last item, **Set gestures for** followed by the app's name. Both are off by default.

This opens a list of all gestures for that app. Each one says **Same as in other apps** and the action it has everywhere, until you choose another action for it. To go back to the usual action, choose **Same as in other apps** at the top of its list. **Use the same gestures as in other apps** does this for every gesture in the app at once. **Gesture settings** > **Gestures for apps** lists the apps that have gestures of their own.

The app is the one with the item you're on, so while you're on the keyboard, the app's gestures don't apply. Backtalk's own screens always use the usual gestures, so that you can always reach its settings. Fingerprint gestures and gesture sets aren't set per app. Gestures for one app aren't available on watches.

### Lift to activate

Backtalk can activate the item under your finger when you lift your finger after exploring by touch, as TalkBack already does for keys on the keyboard. In **Controls** > **Touch and activation** > **Lift to activate**, choose **Only on navigation bar** to use it for the Back, Home, and Overview buttons only, or **Entire screen** to use it everywhere. It's **Disabled** by default. With **Only on navigation bar**, a single tap presses the button, and Backtalk says which one, such as "Back" or "Home". To stop this, turn off **Controls** > **Touch and activation** > **Speak navigation bar buttons**.

With **Only on navigation bar** on Android 11 and later, touches on the navigation bar go straight to Android, so a single tap presses a button and holding Home holds it, as without a screen reader. Backtalk doesn't say the buttons as you touch them. It says the button a tap pressed, such as Back or Home.

**Lift to activate** is also a reading control, so you can change it with a swipe up or down.

### Direct click

Some controls ignore the screen reader's click and only react to a finger, such as **Add to favorites** in TikTok, which works out the button from where the finger lands. With **Controls** > **Touch and activation** > **Direct click** on, activating the focused item, with a double tap, the activation key or a braille display, touches the middle of it on the screen like a finger instead. Text fields, sliders, items off screen, magnified screens and other displays are still activated the usual way, and so is any item whose touch doesn't reach the app. A direct click takes about 100 ms longer than the usual one. It needs Android 13 or later and is off by default.

To touch an item this way just once, without turning the setting on, assign the **Direct click** gesture action, or add **Direct click** to the Backtalk menu in **Customize menus**.

### Wrap around

When you swipe past the last item on the screen, TalkBack stops once and then goes back to the first item. To stop at the end instead, turn off **Controls** > **Navigation** > **Wrap around**. Each swipe past the end then plays the end sound. It also says the item you're on again. This also applies to moving by heading, link, or control in apps, and to moving with a keyboard. Web pages can still wrap by themselves.

**Wrap around** is also a reading control, so you can turn it on or off with a swipe up or down. It's on by default.

### Focus in new windows

When a window opens, or you go back, TalkBack moves focus into it: back to the item you were on, to the text field with the cursor, or to the first item. To leave focus alone, turn off **Controls** > **Navigation** > **Move focus to new windows**. Backtalk then speaks only the window name, and the next swipe moves to the first item. This applies to Backtalk's own menus and dialogs too, when they open and when they close. Focus follows input focus only when you move it with a key, such as an arrow key or Tab, not when an app moves it by itself. When the item you focused disappears and the windows haven't changed, focus is placed again. The switch isn't on TVs, which need focus to follow input focus.

### Gestures recognized by Backtalk

By default, Backtalk recognizes gestures itself instead of leaving this to Android, which makes the rotor, swipe and hold gestures, and the quadruple-tap with three fingers possible. TalkBack leaves this off.

To let Android recognize gestures again, turn off **Advanced settings** > **Developer settings** > **Handle gestures in Backtalk**, and then turn Backtalk off and on again. When this setting is off, the rotor, swipe and hold gestures, and the quadruple-tap with three fingers don't work, and **Time between one-finger taps** and **Hold time after a swipe** are hidden.

While another accessibility service that explores by touch is on, such as another screen reader or a screen reader's helper service, Backtalk leaves gestures to Android, as if this setting were off. Android has one gesture mode that all services share, so when both services handle touches, double tap and double-tap and hold can stop working. When the other service turns off, Backtalk recognizes gestures itself again. If the other service takes the shared gesture mode back to Android as it turns off, Backtalk notices on your next swipe or double tap and recognizes gestures itself again, so the rotor works again without restarting Backtalk.

## Navigation

### Classic swipe layout

Older TalkBack versions chose the reading control with swipes up and down and moved by it with swipes left and right. To get that layout, in **Customize gestures** assign swipe up and down to **Previous reading control** and **Next reading control**, and swipe left and right to **Move reading control up or backward** and **Move reading control down or forward**. With **Default navigation** selected, swiping left or right moves between items.

While no gesture is assigned to **Previous item** or **Next item**, Backtalk keeps the reading control you chose. It doesn't select **Actions** or a slider's control by itself, which would leave no swipe that moves to another item. You can still choose them yourself.

### Preserve the selected web reading control

When **Controls** > **Navigation** > **Keep selected reading control on web pages** is on, Backtalk keeps the web reading control you selected, such as **Headings** or **Links**, while you move through page content. It does not automatically switch to **Actions**; you can still choose **Actions** manually. The switch is off by default.

### Returning to a screen

On phones, Backtalk remembers the last item you read on up to 20 recent app screens and browser pages while the service is running, and returns to it when you go back. To turn this off, use **Controls** > **Navigation** > **Restore focus when going back**, which is on by default. Restoration starts only when you use Back, including the Back gesture/key or a recognized app Back button. It tries to focus the same item, including when an app recreates its list or automatically focuses the toolbar. This also works when an app opens a post or link in another app: using Back from the browser or other app restores the originating item. Forward navigation, switching apps, and opening or reading the status bar do not trigger restoration. User input on the returned screen cancels pending restoration. This memory clears when Backtalk stops or you change the restoration switch. With the switch off, Backtalk keeps its usual focus behavior and does not capture or restore these bookmarks.

When restoration is enabled, visible items are restored without scrolling. **Controls** > **Navigation** > **Scroll to restore previous focus** is a separate switch, off by default, available only while restoration is enabled. Turn it on to let Backtalk bring an offscreen item back into view. Backtalk uses the app's supported scroll actions and checks that it found the remembered item; it stops after at most ten scroll actions or three seconds. It waits for rebuilding content instead of searching by scrolling when the saved row position is already visible. Touching, navigating, typing, or scrolling cancels pending restoration. A browser restoring its own page scroll position or updating its address during Back does not cancel the attempt.

Apps and pages must expose enough accessibility information to distinguish the screen and item. In native app rows and cards, a single exposed title or heading can identify the item even when its read-state description, counts, or subtitle change. This applies across apps; uncertain or duplicate titles still need an unambiguous match. If the item was removed, labels are ambiguous, or the app does not expose the necessary information, Backtalk keeps its usual focus behavior. It remembers elements such as headings, links, and posts, rather than character positions within text. Wear OS watches and TV keep their usual focus behavior and do not run this feature.

### Reading place kept when an item disappears

When an app removed the item that had focus, such as an ad that collapses, TalkBack jumped back to the top of the page. Backtalk carries on from where you were.

### Double tap with the actions reading control on Android 11

On Android 11, when you picked an action with the **Actions** reading control, a double tap only played a sound. In Backtalk, a double tap performs the action, and a double-tap and hold performs a long press.

### Sliders that report themselves as unfocusable

realme UI reports some volume sliders as not focusable and unlabeled, so TalkBack skipped them. Backtalk can focus them.

### Vertical navigation

The **Vertical navigation** reading control, which you can turn on in **Reading controls**, moves to the item below when you swipe down and to the item above when you swipe up. It skips the other items of the same row, such as the call and contact buttons beside each call in the call log, or the buttons beside a video in YouTube. Going up lands on the first item of the row above. In a list, it stays in the list: when there is no row below or above on screen, it scrolls the list a page and moves to the next row. At the end of the list, or outside one, it moves to the item below or above on screen, and plays the end sound when there is none.

### Sentences

The **Sentences** reading control moves through text one sentence at a time when you swipe up or down. It works in any text Backtalk reads, including text that apps can only move through by word or paragraph, and in a text field you're typing in, where it moves the cursor. Sentences end where the text's language ends them, so Chinese and Japanese full stops count, and in languages that Android has a list for, abbreviations such as "Mr." don't end a sentence. It doesn't work in web pages. It isn't in the reading controls by default. To add it, go to **Reading controls**.

### Volume keys that adjust sliders

When you turn on **Controls** > **Touch and activation** > **Volume keys adjust sliders**, the volume keys change the value of the slider that has focus, and Backtalk speaks the new value, as it does when you adjust the slider with the **Adjustable** reading control. Hold a key to keep changing the value. When focus is on anything else, or the screen is off, the volume keys change the volume as usual. They also still change speech volume while a finger is on the screen, during continuous reading, and with the keyboard shortcut modifier. The setting is off by default.

### Volume keys that move the cursor

When you turn on **Controls** > **Touch and activation** > **Volume keys move the cursor**, the volume keys move the cursor of the text field you're typing in: volume up moves it back one character, and volume down moves it forward, and Backtalk says the character, as it does when you move by character with the **Characters** reading control. Hold a key to keep moving. This works while focus is on the text field or on the keyboard. Anywhere else, the volume keys change the volume as usual, and they still change speech volume while a finger is on the screen, during continuous reading, and with the keyboard shortcut modifier. A slider with focus takes the keys first when **Volume keys adjust sliders** is on too. The setting is off by default.

### App actions with ids from Android's own range

An app can give an item actions of its own, such as "Archive" on an email. TalkBack tells them from Android's standard actions by their id alone, and leaves out any with an id in the range Android uses for its own. Some apps give their actions ids from that range, so those actions never appeared in the **Actions** reading control or the Actions menu. Backtalk shows such an action when it has a label and this version of Android has no standard action with that id.

## Backtalk menu

### Shorter menu by default

These items are off by default in the Backtalk menu: **Actions**, **Screen search**, **Add or edit labels**, **Describe text formatting**, **Copy last spoken phrase**, **Spoken language**, **Voice commands**, **Keyboard shortcuts**, and **Braille display settings**. You can still use actions with the **Actions** reading control. **Text-to-speech** stays on, so that you can reach speech settings if your speech engine crashes, and Backtalk adds a **Pause Backtalk** item.

To change the items, go to **Backtalk menu**, under **Controls** in Backtalk settings. In TalkBack, this screen is under **Customize menus**.

### Add last spoken phrase to clipboard

**Add last spoken phrase to clipboard** adds what Backtalk last said to the text it copied, on a new line, so that you can copy several phrases into one block. Copy the first phrase with **Copy last spoken phrase**, then add each of the others. It's an item you can turn on in the Backtalk menu, a gesture action, and a keyboard shortcut. From Android 10, Android doesn't let Backtalk read the clipboard, so the phrase is added to what Backtalk last copied, not to anything you copied in another app.

### Clear text

When a text field with text in it has focus, the edit options in the Backtalk menu have **Clear text**, which deletes all of its text at once.

### Circle menu

The Backtalk menu can show as a circle in the middle of the screen, as it did in TalkBack 8.1 and earlier. Each item is a slice of the screen around the middle. Slide to an item and lift your finger to select it, or lift in the middle of the circle to close the menu. Items that open more items show them in a new circle. When the menu opens, you hear a rising note and feel a tick for each item.

If you open the menu with a gesture that ends with your fingers still on the screen, such as a double-tap and hold, you can slide those fingers out to an item and lift them to select it. The place where your fingers were counts as the middle of the circle.

To turn the circle menu on, go to **Backtalk menu** and turn on **Circle menu**. It's off by default.

## Voice commands

### Calls

Say "call Mom", or "call" followed by a phone number, to place a call. Backtalk reads back who it will call and asks you to say yes, then calls at once. Add "on speaker" to start the call on the speaker. If two contacts match, Backtalk reads their names and you say a number. Say "answer the call" or "pick up the call" to answer, "decline" to turn a call away, and "hang up" to end one. The first time, Backtalk asks for the phone, contacts and answer-calls permissions. Ending a call needs Android 9 or later. Turning the speaker on or off during a call isn't included, because Android doesn't let apps like Backtalk do it.

### System controls

Backtalk adds voice commands for settings that Android lets apps change:
*   **Do Not Disturb**: Say "turn on Do Not Disturb" or "turn on DND" to silence notifications, and "turn off DND" to restore them. If notification policy access has not been granted yet, Backtalk asks for permission and opens the setting.
*   **System settings**: Say "open settings" or "settings" to open the Android system Settings app.
*   **Backtalk settings**: Say "open Backtalk settings" or "Backtalk settings" to open screen reader preferences directly.
*   **Device status and battery**: Say "battery" to hear the battery level and charging state, or "status" to hear the time, network, and device status.
*   **Volume**: Say "volume up", "volume down", "mute", or "unmute".

### Finding controls on screen

Say "find [name]", "focus [name]", "search for [name]", or "locate [name]" (for example, "find play button", "focus search", "locate cancel") to search the screen and move accessibility focus directly to the matching control.

### Open an app by name

In **Voice commands**, say **Open** followed by an installed app's name to launch it. This works on phones, and has no setting. The **Open** prefix is currently English; app names use their displayed labels. Backtalk chooses the closest full app name with at least 85% similarity. If no app qualifies, or different apps tie for the closest match, it speaks the existing message for unrecognized commands. Multiple launcher entries belonging to the same app do not count as different apps.

Phrases starting with **Open** wait for the final speech result. Backtalk checks built-in commands such as **Open Backtalk settings** first. If none matches, it looks for an app by name. App names are looked up for each request, so newly installed or removed apps are reflected without restarting Backtalk.

### Voice command scripts API

Backtalk scripts can create custom voice commands:
*   **Manifest commands**: Add `voice: 'phrase'` or `voice: ['phrase 1', 'phrase 2']` to any entry in `manifest.commands`. When spoken, Backtalk runs the command with `via: 'voice'`, `event.command`, and `event.remainder`.
*   **Dynamic voice API**: Use `backtalk.onVoiceCommand(pattern, callback)` to register exact phrases, fuzzy phrases, or wildcard capture patterns (such as `'search for *'`).

## Screen and brightness

### Brightness reading control

Use the **Brightness** reading control to change the screen brightness in steps of about 10% when you swipe up or down. It works while the screen is hidden, so you can set the brightness before you give the phone to someone. The first time that you use it, Backtalk asks for the **Modify system settings** permission.

### Hide screen

For 3 minutes after you hid the screen, TalkBack set the screen to full brightness. Backtalk keeps your brightness. The screen also turns fully black, including around the camera cutout. On some Pixel phones with Android 17, TalkBack's curtain only dimmed the screen.

If you turn off **Always show this** in the hide screen dialog, Backtalk says only "Screen hidden" and skips the instructions for showing the screen again. When Backtalk starts with the screen hidden, it says "Screen hidden" after "Backtalk on".

### Proximity sensor

Backtalk doesn't stop speech when something covers the proximity sensor. To turn this back on, go to **Sound and vibration** > **Cover proximity sensor to stop speech**.

### Screen kept on while Backtalk speaks

TalkBack keeps the screen on only while it speaks the item that focus moved to. Other long speech, such as an answer that an app announces or the new text of the focused item, stopped when the screen timed out. Backtalk keeps the screen on while it speaks anything. When that speech ends, the screen can turn off straight away if its timeout has passed, so speech you didn't ask for doesn't keep the phone awake any longer than it lasts.

### Screen on and off announcements

In **Verbosity** > **Screen on and off**, you can choose what Backtalk says when the screen turns off, when it turns on, on the lock screen, and when you unlock the phone. When the screen turns off, Backtalk says "Screen off" and the ringer mode. When the screen turns on, it says the time, and it can also say the battery, the Wi-Fi network, the mobile network, the ringer and Do Not Disturb, and airplane mode, after the time in the same announcement. When you unlock the phone, it says "Device unlocked". Each of these has its own switch. By default, everything except the extra screen-on items is on.

On phones, at the end of **When the screen turns on**, **Say only the items above** limits automatic System UI lock-screen wake speech to the time and status items you selected. It skips extra lock-screen information, such as the carrier and Extend Unlock, and the automatically restored lock-screen focused item. Focus still returns, and swiping or touching items speaks normally. With no screen-on items selected, the initial lock-screen wake announcement is silent. This option is off by default and is hidden and inactive on Wear OS. The separate **Say "Device unlocked"** switch still controls the unlock announcement.

Some phones send several lock-screen announcements and focus events as they wake. Suppression ends when the device unlocks, you start interacting, the screen turns off, or three seconds pass. System UI and keyguard are identified using Android's configuration, rather than device-specific package names. Unlocked wakes, other apps, incoming calls, alarms, timers, emergency alerts, notifications, and unknown window owners keep their normal speech. The selected time and status announcements still speak normally. Device testing has covered a Samsung Galaxy S23 Plus and a Galaxy S5 running Lineage OS 20; behavior on non-Samsung phones, including Pixels, has not been verified.

Some phones, such as Samsung Galaxy phones with a fingerprint sensor under the screen, keep repeating where the sensor is, for example "The fingerprint sensor is centered in the lower part of the screen. You'll hear feedback when you touch and hold it." To stop Backtalk from saying it, turn off **On the lock screen** > **Fingerprint sensor location**. It's on by default. The phone sometimes sends the message again just after you unlock it, and Backtalk skips that one too. Only this message is skipped: other fingerprint messages, such as "Fingerprint not recognized", and the sensor's label when you touch it are still spoken. Backtalk reads the message from System UI in the phone's language, so it works in any language the phone uses. This option is hidden and inactive on Wear OS and TVs.

These switches are separate from **Status readout**, so the status gesture can say different things. Backtalk doesn't make the screen-on announcement during calls, and the lock screen no longer cuts off "Screen off".

## Pausing Backtalk

### Pause Backtalk

Pausing turns off Backtalk's speech, sounds, vibration, gestures, and explore by touch, so the phone works as if no screen reader were on. Backtalk stays on, so it resumes immediately. TalkBack 8.1 and earlier had this feature as suspend.

To pause, choose **Pause Backtalk** in the Backtalk menu, assign the **Pause Backtalk** action to a gesture, or assign a key to the **Pause or resume Backtalk** keyboard shortcut. The first time, Backtalk asks you to confirm and says how to resume.

To resume, tap the **Backtalk is paused** notification, press volume down three times quickly, or press the keyboard shortcut again. Backtalk stays paused until you do one of these, including when the screen turns off and on or the phone is locked.

The volume keys still change the volume while Backtalk is paused. If Backtalk restarts while it's paused, it starts unpaused.

## Calls

### Speaker when away from your ear

Like VoiceOver on iPhone, Backtalk can move a call to the speaker when you take the phone away from your ear, and back to the earpiece when you hold it up again. A call that starts with the phone away from your ear goes straight to the speaker. Backtalk leaves Bluetooth and wired headsets alone, and if you turn the speaker on or off in the Phone app, your choice stays until you move the phone again.

Android lets only certain apps, such as smartwatch companions, change where call audio goes, so you need to grant Backtalk permission once, with adb or [Shizuku](https://shizuku.rikka.app):

```
adb shell appops set fyi.quin.backtalk MANAGE_ONGOING_CALLS allow
```

Then turn on **Sound and vibration** > **Speaker when away from your ear**. Until you grant the permission, the setting is unavailable and shows the command, and its **Copy command** action copies the command to the clipboard. This feature requires Android 12 or later.

## Direct touch

Audio games need raw touch, but explore by touch captures taps and swipes before the game sees them. With direct touch, Backtalk passes your touches straight to the games that you choose, so you don't have to pause Backtalk.

### Built in from NVGT Bridge

Direct touch is all of [NVGT Bridge](https://github.com/trypsynth/nvgt-bridge), the accessibility service that gives audio games direct touch, built into Backtalk. Because Backtalk is the screen reader and already knows what's on the screen, direct touch works better than running NVGT Bridge alongside Backtalk.

There's nothing extra to install or turn on in Accessibility settings, and no second service that can undo Backtalk's touch setting. Direct touch shares that setting with the pass-through gesture and the braille keyboard, so none of them cancels another. NVGT Bridge searches each window's views for dialogs and text fields, and looks only five levels deep. Backtalk already follows the windows, the keyboard, and the screen state, so it hands touch back to you as soon as they change, with no depth limit. Backtalk's own speech says "Direct touch on" and "Direct touch off", even while the game plays audio. A game that shows native items, such as buttons, over its play field keeps touch with Backtalk while they show, so its menus read normally. An app without a play field, such as a launcher you use for its gestures, gets direct touch even though it shows labels.

### Choose your games

Go to **Direct touch**, under **Controls** in Backtalk settings, and turn on each game in the **Apps** list. When a game that you chose comes to the front, Backtalk says "Direct touch on", and when the game gives touch back, it says "Direct touch off". To turn the announcements off, turn off **Speak when direct touch changes**. To feel a short vibration instead or as well, turn on **Vibrate when direct touch changes**. The **Direct touch** switch at the top of the screen turns the whole feature on or off, and is on by default.

### When Backtalk takes touch back

Touch returns to Backtalk when a dialog appears, another app opens on top of the game, you open the notification shade or quick settings, a text field takes focus, or the screen turns off. Touch goes back to the game when they're gone. The keyboard always stays with Backtalk, so you can explore it while the rest of the screen stays in direct touch.

### Direct typing

By default, the keyboard area keeps working with Backtalk. For a game that draws its own keyboard, open the actions menu on the game in the **Apps** list and choose **Turn on direct typing**.

### Self-voicing keyboards

A keyboard that speaks for itself, such as Advanced Braille Keyboard, needs your touches in every app, not only in games. Turn it on in the **Apps** list, and while it shows, touches on it go straight to it in any app, and the rest of the screen stays with Backtalk.

### Quick settings tile

To pause and resume direct touch without leaving your game, add the **Direct touch** tile to quick settings.

### Back up and restore direct touch settings

**Back up settings** saves your direct touch choices to a file, and **Restore settings** loads them on another device.

### Turn on direct touch from your game

If you develop a game, add this `<meta-data>` element inside your `<application>` element or your main `<activity>` element, and Backtalk turns your game on the first time that it sees it. Players can still turn it off.

```xml
<meta-data
    android:name="dev.nvgt.capability.DIRECT_TOUCH"
    android:value="true" />
```

### Direct touch on part of the screen

Some apps want raw touch in one area only, such as a player with a gesture pad. In these apps, only the marked area takes your touches directly, and the rest of the screen works with Backtalk as usual. Backtalk says "Direct touch on" when the app comes to the front and "Direct touch off" when it leaves, as for a game, and says nothing as the marked area appears and goes away.

If you develop such an app, add this `<meta-data>` element instead of the one above, inside your `<application>` element or your main `<activity>` element. Backtalk turns your app on the first time that it sees it, and players can still turn it off in the **Apps** list. If you add both, this one wins.

```xml
<meta-data
    android:name="dev.nvgt.capability.DIRECT_TOUCH_REGIONS"
    android:value="true" />
```

Then mark each view that should take touches directly by giving it the ID `dev_nvgt_direct_touch_region`. Declare the ID in your app's resources, for example in `res/values/ids.xml`:

```xml
<resources>
    <item name="dev_nvgt_direct_touch_region" type="id" />
</resources>
```

and give it to the view, in a layout with `android:id="@id/dev_nvgt_direct_touch_region"`, or in code:

```kotlin
gesturePad.id = R.id.dev_nvgt_direct_touch_region
```

Several views can have the ID. Backtalk asks your app for the views with it, and your app finds them itself, so this costs the same however many views your app has. Backtalk passes touches through on the screen bounds of the marked views that are shown and visible, and follows them when your app's content changes or scrolls, looking again at most every 150 milliseconds. Anything on top of them stays with Backtalk, including your own dialogs and popups, the keyboard, and system bars. While nothing is marked, nothing passes through. Direct touch still turns off when a text field takes focus, another app opens on top, the notification shade opens, or the screen turns off.

Showing or hiding a marked view needs nothing extra. If you give a view that stays on screen the ID, or take it away, call `view.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)` afterward, so that Backtalk looks again.

## On-screen keyboard

### Lift to type, except to send

In **On-screen keyboard** > **Typing method**, **Hold finger to select any key, then lift. Double-tap for Enter, Done, or Send.** types every key when you lift your finger, like **Hold finger to select any key, then lift**, but the key that sends or submits, such as Enter, Done, Send, Search, or Go, still needs a double-tap. This keeps you from sending a message by lifting your finger on the wrong key. Backtalk recognizes this key in Gboard. In other keyboards, every key types when you lift your finger.

## Braille keyboard

### Keyboard echo for the braille keyboard

In TalkBack, the braille keyboard follows the on-screen keyboard's echo setting. Backtalk gives the braille keyboard its own **Keyboard echo** setting in braille keyboard settings, with **None**, **Characters**, **Words**, and **Characters and words**. The capital and number signs follow it too. The first time that Backtalk starts, it copies your on-screen keyboard echo setting, and after that the two are separate. The setting doesn't apply to braille displays.

### Typing sounds

In braille keyboard settings, **Typing sounds** plays Android's keyboard clicks as you type: a click for each character, and the space, delete, and return sounds for those actions. It's off by default, and it works even when touch sounds are off in Android's settings. A [sound theme](themes.md) can replace these sounds with its own.

### Swap top and bottom dots

In braille keyboard settings, **Swap top and bottom dots** makes dot 1 trade places with dot 3, and dot 4 with dot 6. TalkBack's **Reverse dots** is called **Swap left and right dots** in Backtalk. You can turn on both.

### Skip the tutorial

The first page of the braille keyboard tutorial has a **Skip tutorial** button, which opens the keyboard immediately.

### Haptics

The braille keyboard uses the same crisp vibration effects as the rest of Backtalk. Submitting text feels the same as closing or switching the keyboard. Deleting in an empty field gives a soft vibration that fades out, so that you know that there was nothing to delete.

### Navigation that stays in the text field

If you swiped to another control while the braille keyboard opened, TalkBack moved by character, word, or line in that control instead of in the text field. Backtalk moves focus back to the text field before each command.

### Dots that follow how you hold the device

The braille keyboard keeps the dots under your fingers whichever way round you hold the device, with auto-rotate on or off. TalkBack expected the charging port on one side when auto-rotate was off, so holding the phone the other way round typed dot 4 for dot 1.

Backtalk remembers how you last held the device up, the whole time that the screen is on, as auto-rotate does. In screen-away mode, the dots follow how you hold the device. In tabletop mode, laying the device flat keeps the side that you held it up with, even from before the keyboard opened, and turning it on the table turns the dots with it. The keyboard says where the charging port is when the mode changes and after each turn, such as "Tabletop mode, charging port on the left". On a phone, the dots turn when the port moves to your other side, because you type with the port on your left or right; a quarter turn in between says "Charging port toward you" or "Charging port away from you". On a tablet or an unfolded foldable, they turn by quarter turns, including upside down, which auto-rotate doesn't do.

#### Lock the orientation

To keep the dots facing the way they are, hold dots 4, 5, and 6 and swipe up. To let them follow the device again, do the same again. There's a lock for each screen size and mode, so you can lock a foldable one way when it's folded and another way when it's unfolded.

#### Tablets held up facing you

Gravity can't tell whether a device that's held up faces you or faces away. When you lay a phone flat after holding it up, Backtalk assumes that it faced you, as auto-rotate does, unless you typed on it screen away. The side you typed with screen away is kept, and turns with the phone on the table, until you type on the table. Typing only counts as screen away if you held the phone upright, so tilting a phone that you hold nearly flat in your hands doesn't count. A phone last held in portrait says "Tabletop mode, charging port toward you", and turning it to your left or right on the table puts the port on that side. A tablet or an unfolded foldable that's held in portrait is assumed to have faced you, and one that's held sideways is assumed to have faced away, as when typing screen away.

If you hold or stand your tablet facing you instead, turn off **Tablet held up faces away** in braille keyboard settings. A tablet held up any way round then uses the tabletop layout facing you, with your thumbs holding the bottom edge, and the keyboard says, for example, "Screen toward you, charging port on the left". The dots stay the same way round when you lay the tablet flat. You can also add **Tablet held up faces away** to the reading controls. With the braille keyboard open, swipe right or left with three fingers to reach it, as you would for words or lines, and then swipe down or up with one finger.

#### Limitations

A phone that's opened flat, and that hasn't been held up since the screen came on, follows the screen rotation, and with auto-rotate off expects the port on the left; turning it around on the table, or locking the orientation, corrects this. A phone held up screen away and laid flat without typing, or typed on screen away without ever being held within 40 degrees of upright, is taken to have faced you, so it expects the port on the wrong side; locking the orientation corrects this. Turns on the table require the game rotation vector sensor; devices without it still follow how they're held up. A tablet says where the port is only if it's a portrait tablet with the port at the bottom. Remembering how the device is held keeps the accelerometer running while the screen is on, as auto-rotate does.

## Braille displays

For Focus displays connected over classic Bluetooth, Backtalk refreshes the current braille after three seconds without a display update during reading, stopping after one minute without a display command.

### Any braille display that uses HID

On Android 15 and later, TalkBack connects to braille displays that use the HID braille standard over Bluetooth, but only lists displays whose names it knows, so newer displays and braille terminals were left out. Backtalk lists any Bluetooth device that offers HID, whatever its name, and connecting checks that it's a braille display, so other HID devices, such as keyboards, can appear in the list too. TalkBack also refused displays that send their keys and receive their cells in separate HID reports, as the standard allows; Backtalk connects to those.

### Displays from other apps

Apps can give Backtalk a braille display that it can't connect to on its own, such as the built-in keys and cells of a braille notetaker. Backtalk uses it like a display connected through Bluetooth or USB: its keys navigate and type with the same commands, and its cells show what Backtalk shows. A display with keys and no cells works too.

Backtalk only uses a display from an app once you allow it, after a warning that the app will be able to read the screen and control the device. Backtalk asks when it finds such an app, and **Displays from other apps** in braille display settings lists them, to allow or stop allowing each one. A notification says which app is in use. A display connected through Bluetooth or USB comes first, and one from an app waits while it's connected. [Providing a braille display from another app](docs/braille-display-api.md) describes the API for app developers.

## Image and screen descriptions

Describe image and Describe screen are in the Backtalk menu. To use them, turn on Detailed image descriptions in Backtalk settings > Automatic descriptions. Then choose where the descriptions come from: Google's Gemini, or a model that runs on your phone.

### Descriptions from Gemini

Without a Gemini API key, Describe image only reads text in images, and Describe screen doesn't work. To add a key:

1.  Go to Backtalk settings > Automatic descriptions > Gemini API key.
2.  Select Get a key. Google AI Studio opens, where you can create a key.
3.  Paste the key into the field, and select Save.

The key works at once. To remove it, clear the field and save.

If Google retires a model or a model is too busy, select another one in Automatic descriptions > Gemini model.

After a description of the screen, you can ask more questions about it.

Images and screenshots that you describe are sent to Google. On the free tier, Google can use them to improve its products.

### Descriptions from a model on your phone

Backtalk can describe images and screens with a model that runs on your phone. Nothing is sent to Google or anyone else.

1.  Go to Backtalk settings > Automatic descriptions > On-device AI.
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

### JavaScript scripts and plugins

Like NVDA's app modules and global plugins, scripts change how Backtalk works in one app or in every app. A script can:

*   Give unlabeled buttons names, hide clutter, group items, and change or silence what Backtalk says for an item.
*   Read the screen, press buttons, speak, play sounds and vibrate.
*   Add gestures, keyboard shortcuts, Backtalk menu items, reading controls, and items in an item's Actions menu.
*   Change everything Backtalk says, and react to notifications, typing and screen changes.
*   Use the internet and the clipboard, show dialogs, and keep its own data and settings.

To install a script, go to **Apps** > **Scripts** and choose **Import script**. You can also share a script file, or a link to one such as a script's page on GitHub, to Backtalk, or open a script file with it, and choose **Install Backtalk script**. Backtalk lists what the script asks to do before it installs or updates it. **Add the example script** adds a small script to start from.

**Script sources** on the Scripts screen lists repositories of scripts to browse and install from. It starts with the [backtalk-scripts](https://github.com/trypsynth/backtalk-scripts) repository, and nothing is installed until you choose a script. If you remove it, it stays removed. **Check for update** on a script's page looks in your sources for another version of that script, and asks before installing it.

Each script has a page with an on and off switch, a switch for each permission and for each gesture, key, menu item and reading control it adds, its settings on their own screen, its log, and **Remove**. While a script runs, its gestures and keys come before Backtalk's.

Scripts never change Backtalk's own screens, so the Scripts screen always works. **Turn off all scripts** on that screen stops every script at once, and so does the **Turn all scripts on or off** action, which you can assign to a gesture that scripts can't take over. Scripts don't run while the screen is off or Backtalk is paused, and Backtalk only starts the script engine once a script is turned on.

Speech requested with `backtalk.speak` can be heard while media is playing, including queued and interrupting requests. The script still needs the Speech permission, and muting speech, recording, voice recognition and phone calls retain their existing speech policy.

Hooks that change or suppress speech take priority over queued script work and share a 30-millisecond deadline. If the deadline expires or a long task is already running, Backtalk uses its normal speech, so scripts should keep these hooks fast.

Scripts run on phones and tablets only. [Writing Backtalk scripts](docs/scripting.md) describes the whole API, and [docs/scripting/examples](docs/scripting/examples) has a script to start from.

### Speech from other apps

Apps can ask Backtalk to say text in your own Backtalk voice, for example a game, an automation app such as Tasker, or a remote-access tool. To allow this, turn on **Apps** > **Let other apps speak**. It's off by default.

The first time an app asks, Backtalk posts a notification that asks whether to allow it, and nothing the app sends is said until you choose **Allow**. You can allow or block each app later in **Let other apps speak**. Nothing is said while the device is locked, an app can speak only a few times in a row, and apps can never stop or cut off Backtalk's own speech. [Speaking through Backtalk from another app](docs/speech-api.md) describes the API for app developers.

### Inspect focused item and Copy screen tree

**Inspect focused item** says the focused item's id, class, role, app, activity and window, and copies them, so that scripts can name the item. **Copy screen tree** copies every item on screen as JSON. Assign either to a gesture in gesture settings, or add it to the Backtalk menu in **Customize menus** > **Backtalk menu**.

## Settings

### Layout and wording

Backtalk groups its main settings under **Feedback**, **Controls**, **Typing and braille**, **Apps**, and **More**, and puts **Backtalk menu** and **Reading controls** in the main settings. Many settings have clearer names, such as **Speak item type** and **Order of item details**. Backtalk removes the links to the Play Store, the privacy policy, the terms of service, Disability Support, and Google's TalkBack help, and the pages about new features in TalkBack. **Touch and activation** and **Navigation**, in **Controls**, and **Apps** hold settings that TalkBack keeps in **Advanced settings**. **Display speech output** is only in **Developer settings**. **Time format** is in **Verbosity**, **Turn off animations** is in **Reduce delay**, and **Cover proximity sensor to stop speech** is in **Sound and vibration**, instead of in **Advanced settings**.

### Dark mode

On Android 12 and later, Backtalk's settings follow the system dark mode.

### Slider titles

Backtalk doesn't stop on a slider's title as a separate item when you swipe through settings.

### Collapsed groups of actions

When you choose the action for a gesture, the actions are in collapsed groups, such as **Basic navigation** and **System actions**, as the gestures themselves are. Double-tap a group to expand or collapse it. The group with the gesture's current action starts expanded, and focus starts on that action.

### Nothing hidden under the title bar

On Android 15 and later, the first item on a settings screen could sit under the title bar, so swiping skipped it and it couldn't be scrolled into view. On the **Braille display** screen, that item is the **Use braille display** switch. Backtalk's settings screens and help pages now start below the title bar and stop above the navigation bar and the keyboard.

## Updates and installing

### Separate app

Backtalk installs as `fyi.quin.backtalk`, so it installs next to Google's TalkBack, with settings of its own. For more information, see [Install](README.md#install).

### Built-in updates

Backtalk checks GitHub for new stable releases and installs them when you tap its notification. If an update can't be downloaded or installed, Backtalk says why: the download failed, the device blocked the install, there isn't enough storage, or the installed copy wasn't built by GitHub. To get each change as soon as it's made instead, turn on **Development builds** in Backtalk settings. For more information, see [Updates](README.md#updates).

When Backtalk offers a stable release, it lists what changed in every stable release since the build you have, as written for users in [CHANGELOG.md](CHANGELOG.md). **What's new** in Backtalk settings shows the notes for the version you have. A development build lists the code changes since yours.

## Android TV

### Settings on the TV home screen

Android TV has no other way to open an accessibility service's settings, so Backtalk adds **Backtalk settings** to the apps on the TV home screen.

### Phone-only features hidden

Settings for features that need a touchscreen or a phone are hidden on TVs, such as **Direct touch**, **Status readout**, and **Speaker when away from your ear**. Pause Backtalk also isn't available on TVs, because the volume keys often go to the TV or a soundbar, and there's no notification shade to resume from.

## Wear OS watches

### Same settings as phones

Watches show the same Backtalk settings as phones, including **Text-to-speech**, all of **Verbosity**, **Individual sounds and vibrations**, **Lift to activate**, **Turn off animations**, **Status readout**, the rotor, the reading controls, the delay settings, update checks, and the circle menu, which is scaled to fit the screen. Settings for features that watches don't support are hidden, such as the braille keyboard, keyboard shortcuts, voice commands, direct touch, on-device AI, and **Speaker when away from your ear**.

In **Advanced > Developer settings**, **App info** opens Android’s app-management screen for this Backtalk installation. This provides access when a watch manufacturer leaves Backtalk out of its app lists. The available controls depend on the device. It adds no app-drawer entry.

### Gestures on watches

Watch screens track only two fingers, so gestures with three or four fingers don't work, and two-finger swipes scroll the app. Watches use the phone's default gestures except for the following:

| Gesture | Action on watches |
|---|---|
| Double-tap and hold with two fingers | Open the Backtalk menu |
| Triple-tap and hold with two fingers | Turn speech on or off |
| Swipe left then up | Repeat last spoken phrase |

On Samsung watches, turn on **Controls** > **Touch and activation** > **Reserve gestures for Vibration Watch** to let Samsung's Vibration Watch use two-finger single and double taps. The switch is off by default, and Vibration Watch must also be enabled in the watch's accessibility settings. While the switch is on, these gestures no longer perform their Backtalk actions: by default, a two-finger tap pauses or resumes speech, and a two-finger double tap controls media or starts voice input. Saved gesture assignments are kept and become available again when you turn the switch off.

### Backtalk menu on watches

The Backtalk menu scrolls on watches, so you can reach every item. **Describe screen** is off in the watch menu by default, and **Pause Backtalk** isn't available on watches.

### Updates over Wi-Fi on watches

A watch near its phone usually goes online through the phone over Bluetooth, which is slow for an update. When you install an update on a watch, Backtalk turns on the watch's Wi-Fi and downloads the update over a saved network in range, then lets the watch go back to its phone. If Wi-Fi doesn't connect within 20 seconds, the update downloads through the phone as before. If the download over Wi-Fi fails, for example because the connection drops, Backtalk says so, and you can install the update again.
