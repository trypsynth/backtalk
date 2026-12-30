# Writing Backtalk scripts

A script is a JavaScript file that changes how Backtalk works in one app, or in every app. This document describes the whole script API.

Scripts run on phones and tablets. Watches and TVs can't run them.

## What a script is

A script is one of these:

*   A `.js` file, up to 1 MB.
*   A `.zip` file with a `main.js` in it, plus anything `main.js` uses: other JavaScript modules, sounds, and translations. The zip can be up to 5 MB, up to 5 MB unpacked, and hold up to 200 files.

To install a script, go to Scripts in Backtalk settings and select Import script. Backtalk lists what the script asks to do before it installs it. Importing a file with the id of a script that's already installed updates that script and keeps its data and settings; Backtalk always asks first, and says so if the author changed.

To find scripts, select Script sources on the Scripts screen. The list starts with the [backtalk-scripts](https://github.com/trypsynth/backtalk-scripts) repository. To add another, select Add source. A source is the address of a repository, or of a branch or folder in one, on GitHub, GitLab, Codeberg, Gitea (gitea.com), or Bitbucket:

*   `github.com/owner/repository` or `github.com/owner/repository/tree/main/scripts`
*   `gitlab.com/group/repository` or `gitlab.com/group/subgroup/repository/-/tree/main/scripts`
*   `codeberg.org/owner/repository` or `codeberg.org/owner/repository/src/branch/main/scripts`
*   `gitea.com/owner/repository`, written as for Codeberg
*   `bitbucket.org/workspace/repository` or `bitbucket.org/workspace/repository/src/main/scripts`

To update a script, open its page from the Scripts screen and select Check for update. Backtalk looks for the script in the source it came from. Then it looks in your other sources for a file named after the script's id. It asks before it installs a version that differs from yours.

Only public repositories on these services work. The source's `.js` and `.zip` files are listed. Choosing one downloads it and shows the same install dialog as Import script. Remove source on a source's screen removes it from the list; scripts already installed from it stay installed.

Scripts run in [QuickJS](https://github.com/quickjs-ng/quickjs), so you can use modern JavaScript, including modules, classes, `async`, and `await`. A script can't reach Android directly. It has no file system, no `require`, and no Java classes; everything goes through the `backtalk` object described below.

## A first script

```js
export const manifest = {
  id: 'hello',
  name: 'Hello',
  version: '1.0',
  author: 'You',
  apps: ['com.android.settings'],
  permissions: ['speech'],
};

backtalk.onAppEnter(() => backtalk.speak('Hello from a script'));
```

[examples/example-plugin.js](scripting/examples/example-plugin.js) is a longer one. To try it, save it to your phone and select Import script on the Scripts screen.

## The manifest

`main.js` must contain `export const manifest = { ... }`. Backtalk reads it without running the rest of the script, so it can only hold plain values: no variables, function calls, or template strings with expressions.

| Field | Meaning |
|---|---|
| `id` | Required. Lowercase letters, digits, dots, dashes, and underscores, starting with a letter or digit, up to 64 characters. A script with the same id replaces the installed one. |
| `name` | Required. Shown in the Scripts list, and at the start of the title of every dialog the script shows. |
| `author` | Required. |
| `minBuild` | The oldest Backtalk build the script works with, such as `345`. See [Older Backtalk builds](#older-backtalk-builds). |
| `version` | The script's own version, as text. The default is `'1'`. |
| `description` | Shown on the script's page and before it's installed. |
| `homepage` | An `http` or `https` address. The script's page has a button that opens it. |
| `apps` | Where the script runs. Leave it out for a script that runs in every app. See [Where a script runs](#where-a-script-runs). |
| `permissions` | A list of the [permissions](#permissions) the script needs. |
| `settings` | [Settings](#settings) the user can change on the script's page. |
| `rules` | [Rules](#rules) that change items without running any code. |
| `commands` | [Commands](#commands) the user can run with a gesture, keys, the Backtalk menu, or reading controls. |
| `navigation` | [Reading controls](#navigation) that move between items of a kind. |

### Older Backtalk builds

Backtalk builds are numbered. When a feature needs a newer build than the first one with scripts, this document says which, such as "Needs build 345".

Set `minBuild` to the newest build your script needs. On an older build, Backtalk warns before installing the script, and its page says it may not work. Scripts can check `backtalk.build` before using a newer function.

An older build that finds a field it doesn't know leaves out what holds it, and says so before installing:

*   An unknown field of a rule or navigation item is ignored. If the rule then changes nothing, the whole rule is left out.
*   A [query](#queries) with an unknown field leaves out the whole rule, action, or navigation item it's in, since ignoring the field would match more items.

Builds before 394 used script API versions instead, and need `minApiVersion` and `testedApiVersion` in the manifest: `minApiVersion: 1, testedApiVersion: 4` works with all of them. Newer builds ignore both.

### Where a script runs

`apps` is a package name, or a list. Each entry is a package name or an object:

```js
apps: [
  'com.example.mail',
  { package: 'com.example.chat', activity: '.ConversationActivity' },
  { package: 'com.example.chat', window: 'Settings' },
],
```

*   `activity` limits the script to one screen. It's the activity's full class name, or the end of it. Backtalk learns the activity from the app's window changes. Until it has seen one, such as just after Backtalk is updated or the phone restarts with the app open, the script runs in all of the app's screens.
*   `window` limits it to windows whose title contains the text.

A script with `apps` is loaded when one of its apps comes to the front and unloaded when it leaves, so anything it keeps in variables is lost then. Use [`backtalk.storage`](#storage) for what should last.

A script without `apps` runs in every app and is loaded as long as it's turned on.

Scripts never change Backtalk's own screens. Rules, speech changes, gestures, keys, menu items, and reading controls from scripts don't apply there, and a script can't name Backtalk in `apps`. While a Backtalk screen is in front, calls that need the `screen`, `actions`, `system`, or `dialogs` permission throw an error, `backtalk.speak` doesn't interrupt, and scripts get no events from Backtalk itself. This is so that Apps > Scripts always works, whatever a script does.

Scripts are also unloaded while the screen is off, while Backtalk is paused, and while "Turn off all scripts" is on. Timers and requests end when a script is unloaded.

### Permissions

A script can only use what its manifest asks for. The user sees the list before installing, and can turn each permission off on the script's page. A call that needs a permission the script doesn't have throws an error; a hook or rule that needs one is skipped, with a warning in the script's log.

| Permission | What it allows |
|---|---|
| `screen` | Reading the screen: `backtalk.screen`, the items given to hooks, commands, and actions, and the `onFocus`, `onAnnouncement`, `onTextChange`, and `onContentChange` hooks. A script for all apps also needs it to learn which app is in front: `backtalk.app`, `onAppEnter`, `onAppLeave`, and `onWindowChange`. |
| `actions` | Clicking, scrolling, typing, and moving focus: `node.click()`, `node.perform()`, `node.focus()`, `node.setText()`, and rule actions other than `speak`. |
| `speech` | Speaking with `backtalk.speak`, rules that change an item, `backtalk.rules`, changing what a hook was given to say, and the `onSpeech` hook. |
| `passwords` | The text of password fields. Without it, that text is left out. |
| `input` | Commands, `backtalk.bind`, `navigation`, the `onActions` hook, and actions in rules. |
| `network` | `fetch`. |
| `clipboard` | `backtalk.clipboard`. |
| `system` | `backtalk.system` and `backtalk.resume`. |
| `notifications` | The `onNotification` and `onNotificationPosted` hooks. |
| `events` | The `onEvent` hook, which sees every accessibility event in every app. |
| `dialogs` | `backtalk.ui`. |
| `screenOff` | Staying loaded while the screen is off. Without it, a script is unloaded when the screen turns off and loaded again when it turns on, so it misses what happens in between, such as a call that starts to ring. It mostly suits scripts for all apps, since the lock screen is in front while the screen is off. Timers don't wake the phone: they wait while it sleeps. An older build refuses a script that asks for this, so set `minBuild`. Needs build 554. |

Backtalk marks `passwords`, `network`, `clipboard`, `system`, `notifications`, `events`, and `dialogs` as ones to allow only for trusted scripts.

## Rules

A rule changes an item without running code. Rules are the cheapest way to fix an app, and they keep working while the script is busy. Rules that change an item need the `speech` permission.

```js
rules: [
  { id: 'send_button', label: 'Send' },
  { match: { className: 'ImageView', parentId: 'toolbar' }, hide: true },
  { id: 'row', group: true, hint: 'Double-tap to open' },
],
```

A rule names its item with `id`, with `match`, or with both:

*   `id` is the item's view id, either the short form (`send_button`) or the full one (`com.example:id/send_button`).
*   `match` is a [query](#queries).

`window` and `activity` limit a rule to windows whose title contains the text, or to an activity whose class name ends with it. A rule with `activity` applies while the activity isn't known yet, as described for `apps`.

A rule can set any of these:

| Field | Effect |
|---|---|
| `label` | The item's name, used where the app gave none or a poor one. |
| `speak` | Everything Backtalk says for the item, in place of its name, role, and state. |
| `hide` | `true` hides the item: swiping skips it. `'all'` hides what's inside it too. A hidden item is still there, so a script can click it. |
| `silence` | `true` stops Backtalk speaking the item's changes, selections, and announcements, such as a progress bar's updates. `'all'` silences what's inside it too, such as the seek bar in a grouped row. Focusing the item still speaks it. Needs build 345. |
| `role` | The item's role, such as `'button'`. An unknown role is an error that lists the roles. |
| `state` | The item's state, such as `'Selected'`. |
| `hint` | The usage hint. |
| `heading` | `true` or `false`. |
| `group` | `true` reads the item and everything in it as one item. |
| `readBefore`, `readAfter` | Moves the item in the reading order to just before or after another item, named by id or query. Use one, not both. |
| `actions` | Items to add to the item's Actions menu. See below. |
| `buttonActions` | `true` adds each button inside the item to its Actions menu, by the button's name. `'siblings'` adds the buttons inside the item's parent, for an app that puts a row's buttons next to it: use it only where that parent holds one item and its buttons, since every button in the parent is added. Up to 8 buttons that can be pressed and have a name; choosing one presses it. Pair it with a `hide` rule for the buttons to move them from the swipe order into the menu without code. Needs the `actions` and `input` permissions, and build 552. |
| `activate` | A [query](#queries) for the item inside it that a double-tap presses, such as the part of a grouped post that opens it. Needs build 301. |
| `liftToActivate` | `true` activates the item when the finger lifts from it after touching it, as Lift to activate does, whatever that setting is. Needs build 395. |
| `longPressAfter` | For an item with `liftToActivate`, a number of milliseconds from 100 to 10,000. Holding the finger on the item for that time long-presses it, and lifting the finger then does nothing more. Items that can't be long-pressed are left alone. Needs build 395. |

When several rules match an item, the first one that sets a field wins for that field. Rules from scripts for the app come before rules from scripts for all apps, and `backtalk.rules.add` comes before the manifest.

To find an item's id, class, and role, assign Inspect focused item to a gesture, or turn it on in the Backtalk menu settings. Copy screen tree copies every item on screen as JSON. To get the same JSON on a computer, with the phone connected over adb, run:

```
adb shell dumpsys activity service fyi.quin.backtalk/com.google.android.marvin.talkback.TalkBackService screen-tree > tree.json
```

Unlike `uiautomator dump`, this doesn't turn Backtalk off while it runs, and it shows the items as Backtalk sees them. Each item lists the `rules` that apply to it, has `hidden: true` if a rule hides it, and lists what scripts add to its Actions menu as `scriptActions`.

To try a script from the computer, push it to Backtalk's folder on the phone and load it. This installs the script and turns it on with every permission it asks for, without asking on the phone, so it's for scripts you're writing. Needs build 554.

```
adb push my-script.js /sdcard/Android/data/fyi.quin.backtalk/files/
adb shell dumpsys activity service fyi.quin.backtalk/com.google.android.marvin.talkback.TalkBackService script-load my-script.js
adb shell dumpsys activity service fyi.quin.backtalk/com.google.android.marvin.talkback.TalkBackService script-log my-script-id
```

`script-load` prints what it installed, or why it couldn't. `script-log` prints the script's log, newest first.

### Actions in rules

```js
{
  id: 'message_row',
  actions: [
    { title: 'Archive', click: 'archive_button' },
    { title: 'Read time', speak: { textOf: 'timestamp' } },
  ],
}
```

Each action has a `title` and one of `click`, `longClick`, `focus`, `scrollForward`, `scrollBackward`, or `speak`. All but `speak` take the item to act on, as an id or a query, and need the `actions` permission. `speak` takes text, or `{ textOf: item }`, which needs `screen`. Actions in rules need the `input` permission.

An action can go on with up to 5 more steps in `then`, each a verb and its item without a title:

```js
{ title: 'Add to queue', click: 'menu_button', then: [{ click: { text: 'Add to queue' } }] }
```

Backtalk does a step once its item is on the screen, looking in the window in front every 150 milliseconds for up to 3 seconds, so a step can act on a menu or dialog that the step before it opened. If the item doesn't appear, the action stops there with a sound and a line in the script's log. An older build ignores `then` and does only the first step, so set `minBuild`. Needs build 577.

Backtalk looks for the item inside the focused item first, and then on the whole screen. In a list where every row has the same button, the second search finds the first row's button, so use the [`onActions` hook](#hooks) there and search from the row yourself.

## Queries

A query finds items. It's an id as text, or an object with any of these; an item must match them all.

| Field | Matches |
|---|---|
| `id` | The view id, short or full. |
| `text` | The item's text, exactly. |
| `textContains` | Part of the item's text or content description, ignoring case. |
| `textStartsWith` | The start of the item's text or content description, ignoring case. Use it when a longer label elsewhere holds the same words: `{ className: 'Button', textStartsWith: 'Go to channel' }` matches a "Go to channel Asteria" button, and not a video whose label says "Go to channel Asteria" partway through. Needs build 546. |
| `textMatches` | A regular expression to find in the item's text or content description, ignoring case: `{ textMatches: '^\\d+ likes?$' }`. Without `^` and `$` it can match a part of the text. It can be 200 characters long and looks at the first 1,000 characters of the text. An expression that takes too long on some text counts as no match. Needs build 576. |
| `contentDescription` | The content description, exactly. |
| `className` | The end of the class name, so `'Button'` matches `android.widget.Button`. |
| `role` | The role the app gave the item. |
| `clickable` | `true` or `false`. |
| `parentId` | The view id of the item's parent. |
| `inside` | A query that one of the items around it must match: its parent, the parent's parent, and so on. `{ className: 'Button', inside: { textContains: 'play video' } }` matches every button in a video's row, and not the row itself. `inside` can't hold another `inside`. |
| `has` | A query that one of the items inside it must match, up to 6 levels down and 60 items. `{ parentId: 'results', has: { textContains: 'Subscribe to' } }` matches a row in a list that holds a Subscribe button. `has` can't hold `has` or `inside`. Needs build 301. |
| `longClickable`, `checkable`, `checked`, `selected`, `enabled`, `focusable`, `editable`, `scrollable`, `heading` | `true` or `false`, as `clickable`. `{ className: 'CheckBox', checked: false }` matches check boxes that aren't checked. Needs build 552. |
| `visible` | `true` or `false`. Whether the item is on the screen now, and not scrolled off it. Needs build 608. |
| `index` | The item's place among the items in its parent, from 0. A negative number counts from the end, so `-1` is the last. For items with no id and no text of their own to match. It breaks when the app adds or moves an item, so use it only when nothing else tells the item apart, and with other fields: `{ className: 'ImageView', parentId: 'toolbar', index: 0 }`. Needs build 552. |
| `not` | A query that the item itself must not match. `{ className: 'View', textStartsWith: '@', not: { textContains: ' - ' } }` matches a channel's handle, and not a video whose title starts with "@". `not` can't hold `not`, `inside`, or `has`, and can't be in one. Needs build 547. |

## Items

Hooks, commands, and `backtalk.screen` give you items. An item is a snapshot: its fields don't change when the screen does. Call `refresh()` for a new one.

Fields: `text`, `contentDescription`, `hint`, `stateDescription`, `id`, `className`, `role`, `packageName`, `windowId`, `bounds` (`left`, `top`, `right`, `bottom`), `childCount`, `selectionStart`, `selectionEnd`, `checkable`, `checked`, `clickable`, `longClickable`, `focusable`, `focused`, `accessibilityFocused`, `selected`, `enabled`, `editable`, `password`, `scrollable`, `visible`, `heading`, and `actions`, a list of `{ id, label }`.

| Method | Does |
|---|---|
| `parent`, `children`, `child(index)` | The items around it. |
| `find(query)`, `findAll(query, limit = 50)` | Items inside it. `find` gives the first, or `null`. |
| `waitFor(query, { timeout = 3000 })` | A promise of the first matching item inside it, as `backtalk.screen.waitFor`. Needs build 573. |
| `refresh()` | A new snapshot, or `null` if the item is gone. |
| `equals(other)` | Whether two snapshots are the same item. |
| `click()`, `longClick()`, `scrollForward()`, `scrollBackward()` | Performs the action. Returns a promise of whether it worked. |
| `perform(action, args)` | Performs `click`, `longClick`, `scrollForward`, `scrollBackward`, `expand`, `collapse`, `dismiss`, `copy`, `cut`, `paste`, `select`, a custom action by its label, or any action by its number. From build 608, it also performs `showOnScreen`, which scrolls the item into view; `focusInput`, which moves input focus to it, as to a text field; and `imeEnter`, which presses the action key of the keyboard, such as Enter or Send, for a text field on Android 11 and later. |
| `tap()` | Touches the middle of the item, as a finger would, for an item that ignores `click()`. Returns a promise of whether the app got the touch. It gives `false` for an item that isn't on the screen, for a text field or a slider, while the screen is magnified, and before Android 13. Try `click()` first: `if (!(await button.click())) await button.tap();`. Needs build 608. |
| `setText(text)` | Replaces the text of an edit field. |
| `focus()` | Moves Backtalk's focus to the item. |

Backtalk keeps the last 500 items a script was given. Using an older one throws "That item is no longer available".

## The backtalk object

### Hooks

Each of these takes a function and returns a function that removes it again.

| Hook | Called | Arguments |
|---|---|---|
| `onFocus` | Before Backtalk speaks a focused item. | The item, and the text Backtalk will say. |
| `onSpeech` | Before Backtalk says anything. | The text. |
| `onNotification` | Before Backtalk speaks a notification or toast. | `{ package, app, toast, title, text, category }`, and the text. `app` is the app's name, from build 588. |
| `onNotificationPosted` | When an app posts a notification or shows a toast, whether or not Backtalk speaks it. It can't change speech. Needs build 588. | `{ package, app, toast, title, text, category }`. |
| `onAnnouncement` | Before Backtalk speaks an app's announcement. | `{ package, text }`, and the text. |
| `onScreenOn` | Before Backtalk speaks as the screen turns on. Needs build 587 and the `screenOff` permission. | `{ locked }`, and the text, which is empty when Backtalk would say nothing. |
| `onAppEnter`, `onAppLeave` | When the app in front changes, or the script loads or unloads. | `{ package, activity, window }`. |
| `onWindowChange` | When a window opens or changes. | `{ package, activity, window }`. |
| `onTextChange` | When text in an edit field changes. | `{ package, node, text, before, from, added, removed, password }`. |
| `onContentChange` | Shortly after part of the screen changes. | `{ package, node, changeTypes }`. |
| `onEvent` | For every accessibility event. | `{ type, package, className, text, contentDescription, beforeText, password, windowId, time }`. |
| `onSettingChange` | When the user changes one of the script's settings. | The key and the new value. |
| `onButton` | When the user presses a button setting. | The key. |
| `onActions` | When Backtalk builds the Actions menu for an item. | The item. Return a list of `{ title, run }`; `run` is called with the item. Add `first: true` to put an action before the app's own actions instead of after them, from build 608. |

`onFocus`, `onSpeech`, `onNotification`, `onAnnouncement`, and `onScreenOn` can change what's said. Return:

*   Text, or `{ speak: text }`, to say that instead.
*   `{ before: text, after: text }` to add to what's said.
*   `false` or `{ silent: true }` to say nothing.
*   Nothing, to leave it alone.

Changing speech needs the `speech` permission. Backtalk waits 30 milliseconds for these hooks, then speaks without them, so keep them fast and don't `await` in them. Speech hooks take priority over queued background work, and all listeners share that deadline, including queue time. A hook cannot interrupt JavaScript already running. If the script is in the middle of something that takes longer, such as a command, Backtalk doesn't wait at all.

`onScreenOn` lets a script decide what you hear when the screen turns on. Backtalk's own choices are in Verbosity > Screen on and off; the hook gets the text those produce and can add to it, replace it, or silence it. This says the battery level only when it's low, and how many notifications came in while the screen was off:

```js
let missed = 0;
backtalk.onNotificationPosted((info) => {
  if (!info.toast && !backtalk.device.screenOn()) missed++;
});
backtalk.onScreenOn((info, text) => {
  const parts = [];
  const battery = backtalk.device.battery();
  if (battery.level <= 20 && !battery.charging) parts.push(`Battery ${battery.level} percent`);
  if (missed) parts.push(`${missed} new notifications`);
  missed = 0;
  return parts.length ? { after: parts.join('. ') } : undefined;
});
```

That script needs the `speech`, `notifications`, and `screenOff` permissions. A script without `screenOff` is unloaded while the screen is off, so it isn't there when the screen turns on.

### Commands

A command is something the user runs. Declare it in the manifest, and give it at least one way to run:

```js
commands: [
  { id: 'unread', title: 'Next unread', gesture: 'swipeUpThenRight', keys: 'backtalk+u', voice: 'next unread' },
  { id: 'summary', title: 'Read summary', menu: true, voice: ['read summary', 'summarize'] },
  { id: 'messages', title: 'Messages', control: true },
],
```

*   `gesture` is a gesture name or a list of them. The names are in [Gestures](#gestures).
*   `keys` is keys or a list. Keys start with `backtalk`, Backtalk's modifier key, then any of `shift`, `ctrl`, `alt`, and `meta`, then a key: `'backtalk+shift+n'`. A second key can follow a comma: `'backtalk+t, s'`.
*   `menu: true` adds the command to the Backtalk menu. The user can move the commands of all scripts, as one group, in Backtalk menu > Order of menu items.
*   `control: true` adds it to the reading controls. Swiping up or down with the control selected runs the command with `direction` set to `'previous'` or `'next'`. It comes after Backtalk's own reading controls, until the user moves it in Reading controls > Order of reading controls.
*   `voice` is a voice phrase or a list of phrases that trigger the command when spoken.

Commands need the `input` permission. The user can turn each gesture, key, and voice trigger off on the script's page, or assign others. While a script runs, its gestures, keys, and exact or wildcard voice commands come before Backtalk's built-in actions (except call commands and the gesture assigned to "Turn all scripts on or off"); fuzzy voice matches run if Backtalk's built-in commands find nothing.

```js
backtalk.onCommand('unread', (event) => {
  // event.id, event.via ('gesture', 'keys', 'menu', 'control', or 'voice'), event.direction, event.command, event.remainder, event.node
});
```

`event.node` is the focused item. When `via === 'voice'`, `event.command` is the spoken command and `event.remainder` is the `*` capture when a wildcard pattern matched. Return `false` to have Backtalk do what the action normally does.

`backtalk.bind(command, { gesture })`, `backtalk.bind(command, { keys })` or `backtalk.bind(command, { voice: 'phrase' })` adds a trigger to a declared command, and `backtalk.unbind` removes one.

`backtalk.runCommand(id, { node })` runs one of the script's own commands from code and returns what its function returns, so a command can build on another. The function gets `via: 'script'` and the item you passed as `node`, or `null`. Needs build 573.

#### Custom voice commands

A script can also register dynamic voice commands directly:

```js
// Exact or fuzzy phrase match:
backtalk.onVoiceCommand('cheer', (event) => {
  backtalk.speak('You are doing great!');
});

// Wildcard capture pattern:
backtalk.onVoiceCommand('search for *', (event) => {
  backtalk.speak('Searching for ' + event.remainder);
});
```

`onVoiceCommand` returns a function that unregisters the command. Return text or `{ speak: text }` to speak feedback (requires the `speech` permission), or return `false` to fall back to Backtalk's normal handling.

### Navigation

```js
navigation: [{ title: 'Unread messages', match: { className: 'UnreadRow' } }],
```

Each entry becomes a reading control that moves to the next or previous item matching `id` or `match`. It needs the `input` permission.

### Speech, sound, and vibration

*   `backtalk.speak(text, { interrupt, rate, pitch, language })`. `rate` and `pitch` are from 0.25 to 4, where 1 is the user's own setting. `language` is a tag such as `'de'`.
*   `backtalk.stopSpeech()` stops what Backtalk is saying and what it has waiting. Needs the `speech` permission and build 574.
*   `backtalk.isSpeaking()` is whether Backtalk is speaking or has speech waiting. Needs build 574.
*   `backtalk.lastSpoken()` is the last text Backtalk said, or `null`. It leaves out what scripts said with `speak` and anything on Backtalk's own screens. Needs the `screen` permission, since what Backtalk says is what's on the screen, and build 574.
*   `backtalk.playSound(name)` plays one of Backtalk's sounds (`focus`, `actionable`, `click`, `longClick`, `scroll`, `listEnter`, `listExit`, `end`, `enter`, `typo`, `beep`) or a sound file in the script's zip, such as `'sounds/chime.wav'`.
*   `backtalk.playTone(frequency, ms = 100, { volume })` plays a tone.
*   `backtalk.playAudio(samples, { sampleRate, volume })` plays samples from -1 to 1, up to 10 seconds.
*   `backtalk.vibrate(pattern)` vibrates for a number of milliseconds, or a list of up to 20 that alternates vibration and pause, up to 5 seconds.

Sounds and vibration follow the user's Sound feedback and Vibration feedback settings. A script can play 4 sounds at once; more are skipped.

### Screen

*   `backtalk.screen.focused()` is the item with Backtalk's focus.
*   `backtalk.screen.inputFocused()` is the item with input focus, such as the text field with the cursor, or `null`. It's often a different item from the one Backtalk's focus is on. Needs build 575.
*   `backtalk.screen.root()` is the top item of the active window.
*   `backtalk.screen.windows()` is a list of the windows on the screen, the one in front first. Each is `{ type, title, active, root }`. `type` is `'app'`, `'keyboard'`, `'system'`, or `'other'`, and `title` can be `null`. `root` is the window's top item, so `window.root.find(query)` searches a window that isn't active, such as the keyboard or a popup. The windows of Backtalk and other accessibility services are left out. Needs build 608.
*   `backtalk.screen.find(query)` and `backtalk.screen.findAll(query, limit = 50)` search the active window. A search looks at up to 3,000 items, returns up to 200, and stops when the script runs out of [time](#limits).
*   `backtalk.screen.waitFor(query, { timeout = 3000 })` returns a promise of the first matching item in the active window, looking again every 150 milliseconds until it appears. It gives `null` when the time is up, which is at most 10 seconds. Use it after a press that opens something: `await button.click(); const field = await backtalk.screen.waitFor({ editable: true });`. Needs build 573.
*   `backtalk.app` is `{ package, activity, window, meta }` for the app in front. `activity` is `null` until Backtalk has seen the app change window. `meta` holds the meta-data in the app's manifest that has a true or false, number, or text value, such as `backtalk.app.meta['com.example.flag']`. Needs build 315.

### Rules from code

`backtalk.rules.add(rule)` adds a rule and returns a number for `backtalk.rules.remove(number)`. `backtalk.rules.clear()` removes all added rules. A script can add up to 200. Fields this build doesn't know are left out as they are in the manifest, with a warning in the script's log, and a rule with nothing left throws an error.

### Storage

`backtalk.storage` keeps data between loads: `get(key, fallback)`, `set(key, value)`, `remove(key)`, `keys()` and `clear()`. Values are anything JSON can hold. A script can store about 512,000 characters. The user can clear it with Clear stored data.

### Settings

```js
settings: [
  { key: 'sayApp', type: 'switch', title: 'Say the app', default: true },
  { key: 'voice', type: 'list', title: 'Voice', options: ['low', { value: 'hi', label: 'High' }] },
  { key: 'name', type: 'text', title: 'Your name', summary: 'Used in greetings' },
  { key: 'count', type: 'number', title: 'How many' },
  { key: 'reset', type: 'button', title: 'Reset counts' },
],
```

Settings appear on their own screen on the script's page. `backtalk.settings.get(key)` reads one, `backtalk.settings.all()` reads them all, and `backtalk.settings.set(key, value)` changes one. `backtalk.settings.setOptions(key, options)` replaces the options of a list. A setting's value can be up to 16,384 characters.

### Dialogs

All of these need the `dialogs` permission. Every dialog's title starts with the script's name, so that it can't be taken for the app's own or the system's.

*   `await backtalk.ui.alert(message, { title })`
*   `await backtalk.ui.confirm(message, { title, ok, cancel })` gives `true` or `false`.
*   `await backtalk.ui.prompt(title, { text, hint })` gives the text, or `null` if cancelled.
*   `await backtalk.ui.choose(title, options, { selected })` gives the chosen value, or `null`.
*   `backtalk.ui.dialog({ title, items, onClose })` shows a form with up to 50 items.

Each form item has a `type`, an `id`, and usually a `label`:

| Type | Other fields |
|---|---|
| `label` | |
| `edit` | `value`, `hint`, `number`, `password`, `multiline`, `onChange` |
| `switch` | `value`, `onChange` |
| `list` | `items`, `value`, `onChange` |
| `button` | `close: true` closes the form; `onClick` |

`onChange` is called with the new value and the form, and `onClick` with the form. The form has `get(id)`, `values`, `set(id, { value, label, items, enabled, visible })`, `close()`, and `closed`, a promise of the final values.

### Clipboard, system, and network

*   `backtalk.clipboard.get()` and `backtalk.clipboard.set(text)`.
*   `backtalk.system.back()`, `home()`, `recents()`, `notifications()`, `quickSettings()`, `powerDialog()`, `lockScreen()`, `takeScreenshot()` and `allApps()`.
*   `backtalk.system.openApp(packageName)`.
*   `backtalk.system.openUrl(url)` opens an `https` address in the app set for it, usually the browser, and returns a promise of whether it opened. Needs build 575.
*   `backtalk.device.battery()` is `{ level, charging }`: the charge from 0 to 100, or `null` when Android doesn't say, and whether the battery is charging. It needs no permission. Needs build 575.
*   `backtalk.device.screenOn()` is whether the screen is on. It needs no permission. Needs build 588.
*   `backtalk.device.isRinging()` is whether an incoming call rings now. It's `false` once the call is answered or declined. You can use it in hooks such as `onScreenOn` and `onSpeech`. It needs no script permission. If Backtalk doesn't have Android's phone permission, it can be `false` for a call that rings silently. Needs build 600.
*   `backtalk.device.locked()` is whether the phone is locked. It needs no permission. Needs build 607.
*   `backtalk.device.headphones()` is whether Backtalk's speech plays on headphones or hearing aids, so that a script can keep private text off a speaker. It's `false` when Backtalk is set to the phone's speaker, even with headphones connected. A Bluetooth speaker or car counts as headphones if Android doesn't let Backtalk see what kind of device it is. That needs Android's Nearby devices permission, which Backtalk asks for when you connect a braille display. Before Android 13, it can be `true` when headphones are connected but not in use. It needs no script permission. Needs build 607.
*   `backtalk.device.soundMode()` is `{ mode, doNotDisturb }`. `mode` is `'ring'`, `'vibrate'`, or `'silent'`, and `doNotDisturb` is whether Do Not Disturb is on. It needs no permission. Needs build 607.
*   `backtalk.resume()` resumes a paused Backtalk. It needs the `system` permission.
*   `fetch(url, { method, headers, body, timeout })` works like the web's, for `https` addresses only. `method` is `GET`, `POST`, `PUT`, `DELETE`, `HEAD`, or `OPTIONS`. A `body` that isn't text is sent as JSON. The response has `status`, `statusText`, `ok`, `url`, `headers`, `text()` and `json()`. A request body can be 1 MB and a response 5 MB, the timeout is at most 60 seconds, and a script can have 8 requests going at once.

### Translations

Put a file for each language in the zip's `locales` folder, named by language tag: `locales/de.json`, `locales/pt-BR.json`. Each maps the English text to the translation:

```json
{
  "Next unread": "Nächste ungelesene",
  "{count} message": { "one": "{count} Nachricht", "other": "{count} Nachrichten" }
}
```

Backtalk translates the manifest's names, titles, labels, and hints with it. In code:

*   `backtalk._(text, params)` translates text and fills in `{name}` placeholders.
*   `backtalk.ngettext(singular, plural, count, params)` picks the plural form for the language.
*   `backtalk.locale` is the device's language tag, and `backtalk.language` the one in use.

### Everything else

*   `backtalk.build` is the build number of this Backtalk. See [Older Backtalk builds](#older-backtalk-builds).
*   `backtalk.apiVersion` is always 4, the last script API version before build numbers replaced them.
*   `backtalk.manifest` is the script's manifest.
*   `console.log`, `info`, `debug`, `warn`, and `error` write to the script's Log. They reach Android's log only at the level set in Backtalk's developer settings.
*   `setTimeout`, `setInterval`, `clearTimeout`, and `clearInterval` work as on the web. A script can have 100 timers at once.

## Gestures

`swipeUp`, `swipeDown`, `swipeLeft`, `swipeRight`, `swipeUpThenDown`, `swipeDownThenUp`, `swipeLeftThenRight`, `swipeRightThenLeft`, `swipeUpThenLeft`, `swipeUpThenRight`, `swipeDownThenLeft`, `swipeDownThenRight`, `swipeLeftThenUp`, `swipeLeftThenDown`, `swipeRightThenUp`, `swipeRightThenDown`, `swipeUpAndHold`, `swipeDownAndHold`, `swipeLeftAndHold`, `swipeRightAndHold`, `swipeUpThenDownAndHold`, `swipeDownThenUpAndHold`, `swipeLeftThenRightAndHold`, `swipeRightThenLeftAndHold`, `swipeUpThenLeftAndHold`, `swipeUpThenRightAndHold`, `swipeDownThenLeftAndHold`, `swipeDownThenRightAndHold`, `swipeLeftThenUpAndHold`, `swipeLeftThenDownAndHold`, `swipeRightThenUpAndHold`, `swipeRightThenDownAndHold`, `doubleTap`, `doubleTapAndHold`, `twoFingerTap`, `twoFingerDoubleTap`, `twoFingerTripleTap`, `twoFingerTapAndHold`, `twoFingerDoubleTapAndHold`, `twoFingerTripleTapAndHold`, `twoFingerSwipeUp`, `twoFingerSwipeDown`, `twoFingerSwipeLeft`, `twoFingerSwipeRight`, `twoFingerRotateClockwise`, `twoFingerRotateCounterclockwise`, `threeFingerTap`, `threeFingerDoubleTap`, `threeFingerTripleTap`, `threeFingerQuadrupleTap`, `threeFingerTapAndHold`, `threeFingerDoubleTapAndHold`, `threeFingerTripleTapAndHold`, `threeFingerSwipeUp`, `threeFingerSwipeDown`, `threeFingerSwipeLeft`, `threeFingerSwipeRight`, `fourFingerTap`, `fourFingerDoubleTap`, `fourFingerTripleTap`, `fourFingerDoubleTapAndHold`, `fourFingerSwipeUp`, `fourFingerSwipeDown`, `fourFingerSwipeLeft`, `fourFingerSwipeRight`, `fingerprintSwipeUp`, `fingerprintSwipeDown`, `fingerprintSwipeLeft`, and `fingerprintSwipeRight`.

The gestures that end in `AndHold` are a swipe followed by keeping the finger still for a moment before lifting it. They need build 628, and they aren't available on watches.

## Limits

*   A script has 2 seconds to load, and 2 seconds for each call into it. Hooks that change speech have 250 milliseconds. Searching the screen counts toward that time.
*   A script can use 32 MB of memory.
*   Backtalk turns a script off after 5 errors in a minute, or after it runs out of time 3 times in 5 minutes, and says so.

## If a script goes wrong

*   The script's page has its Log, with what it wrote and every error.
*   "Turn off all scripts" on the Scripts screen stops every script without changing which ones are on.
*   "Turn all scripts on or off" does the same from a gesture. Assign it in gesture settings before trying a script you don't trust yet. Scripts can't take over the gesture it's assigned to.
*   Scripts change nothing in Backtalk's own settings, so you can always get to the Scripts screen.
