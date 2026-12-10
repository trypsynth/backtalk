/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package com.google.android.accessibility.talkback.scripting

import android.content.Context
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.BuildConfig
import com.google.android.accessibility.talkback.R

enum class ScriptPermission(val key: String, val sensitive: Boolean, @StringRes val text: Int) {
  SCREEN("screen", false, R.string.script_permission_screen),
  ACTIONS("actions", false, R.string.script_permission_actions),
  SPEECH("speech", false, R.string.script_permission_speech),
  PASSWORDS("passwords", true, R.string.script_permission_passwords),
  INPUT("input", false, R.string.script_permission_input),
  NETWORK("network", true, R.string.script_permission_network),
  CLIPBOARD("clipboard", true, R.string.script_permission_clipboard),
  SYSTEM("system", true, R.string.script_permission_system),
  NOTIFICATIONS("notifications", true, R.string.script_permission_notifications),
  EVENTS("events", true, R.string.script_permission_events),
  DIALOGS("dialogs", true, R.string.script_permission_dialogs),
  /** Keeps the script loaded while the screen is off, when scripts otherwise stop. */
  SCREEN_OFF("screenOff", false, R.string.script_permission_screen_off);

  companion object {
    fun fromKey(key: String): ScriptPermission? = entries.firstOrNull { it.key == key }
  }
}

data class AppMatcher(val packageName: String, val activity: String?, val window: String?) {
  fun matchesFront(packageName: String?, activity: String?, windowTitle: String?): Boolean =
    packageName == this.packageName &&
      (this.activity == null || activityMatches(activity)) &&
      (window == null || windowTitle?.contains(window, ignoreCase = true) == true)

  fun matchesOther(packageName: String?): Boolean =
    packageName == this.packageName && activity == null && window == null

  /**
   * Whether the front activity is the one this names. An activity is only known from the app's
   * window changes, so after Backtalk starts with the app already open it is unknown until the app
   * changes window, and is taken to match.
   */
  private fun activityMatches(className: String?): Boolean {
    val wanted = activity ?: return true
    return className == null ||
      className == wanted ||
      className.endsWith(if (wanted.startsWith(".")) wanted else ".$wanted")
  }
}

data class ScriptSetting(
  val key: String,
  val type: Type,
  val title: String,
  val summary: String?,
  val defaultJson: String,
  val options: List<Pair<String, String>>,
) {
  enum class Type(val key: String, val hasValue: Boolean = true) {
    SWITCH("switch"),
    LIST("list"),
    TEXT("text"),
    NUMBER("number"),
    BUTTON("button", hasValue = false),
  }
}

/** How far hide or silence reaches: not at all, the item, or the item and everything in it. */
enum class Hide {
  NONE,
  SELF,
  ALL,
}

/** Which buttons a rule adds to its item's Actions menu. */
enum class ButtonActions {
  NONE,
  /** The buttons inside the item. */
  INSIDE,
  /** The buttons inside the item's parent, for an app that puts them next to the item. */
  SIBLINGS,
}

data class ScriptRule(
  val id: String? = null,
  val match: NodeQuery? = null,
  val window: String? = null,
  val activity: String? = null,
  val label: String? = null,
  val speak: String? = null,
  val hide: Hide = Hide.NONE,
  /** The items whose changes, selections and announcements are not spoken. */
  val silence: Hide = Hide.NONE,
  val role: String? = null,
  val state: String? = null,
  val hint: String? = null,
  val heading: Boolean? = null,
  val group: Boolean = false,
  val readBefore: NodeQuery? = null,
  val readAfter: NodeQuery? = null,
  val actions: List<RuleItemAction> = emptyList(),
  /** What a double-tap presses, searched inside the item. */
  val activate: NodeQuery? = null,
  /** Whether lifting the finger from the item activates it. */
  val liftToActivate: Boolean = false,
  /**
   * How many milliseconds a finger held on an item that lifts to activate takes to long-press it.
   */
  val longPressAfter: Int? = null,
  val buttonActions: ButtonActions = ButtonActions.NONE,
) {
  /** Whether the rule adds to the item's Actions menu. */
  val addsActions: Boolean
    get() = actions.isNotEmpty() || buttonActions != ButtonActions.NONE

  val target: String
    get() = id ?: match.toString()

  val changesItem: Boolean
    get() =
      listOf(
          label,
          speak,
          role,
          state,
          hint,
          heading,
          readBefore,
          readAfter,
          activate,
          longPressAfter,
        )
        .any { it != null } ||
        hide != Hide.NONE ||
        silence != Hide.NONE ||
        group ||
        liftToActivate
}

data class ScriptNavigation(val title: String, val query: NodeQuery)

data class RuleItemAction(
  val title: String,
  val verb: Verb,
  val target: NodeQuery? = null,
  val text: String? = null,
  /** What to do next, each once its item has appeared. */
  val then: List<RuleItemAction> = emptyList(),
) {
  enum class Verb(val key: String) {
    CLICK("click"),
    LONG_CLICK("longClick"),
    FOCUS("focus"),
    SCROLL_FORWARD("scrollForward"),
    SCROLL_BACKWARD("scrollBackward"),
    SPEAK("speak"),
  }

  val permission: ScriptPermission?
    get() =
      when {
        verb != Verb.SPEAK -> ScriptPermission.ACTIONS
        target != null -> ScriptPermission.SCREEN
        else -> null
      }

  /** What the action and the steps after it need. */
  val permissions: Set<ScriptPermission>
    get() = (listOf(this) + then).mapNotNull { it.permission }.toSet()
}

sealed class CommandBinding(val key: String) {
  class Gesture(val name: String) : CommandBinding(ScriptInput.gestureBinding(name))

  class KeyCombo(val keys: ScriptInput.Keys) : CommandBinding(ScriptInput.keysBinding(keys))

  data object MenuItem : CommandBinding("menu")

  data object ReadingControl : CommandBinding("control")

  class Voice(val phrase: String) : CommandBinding(ScriptInput.voiceBinding(phrase))

  companion object {
    fun fromKey(key: String): CommandBinding? =
      when {
        key == MenuItem.key -> MenuItem
        key == ReadingControl.key -> ReadingControl
        key.startsWith(ScriptInput.GESTURE_BINDING) ->
          key
            .removePrefix(ScriptInput.GESTURE_BINDING)
            .takeIf(ScriptInput::isGesture)
            ?.let(::Gesture)
        key.startsWith(ScriptInput.KEYS_BINDING) ->
          ScriptInput.keysFromId(key.removePrefix(ScriptInput.KEYS_BINDING))?.let(::KeyCombo)
        key.startsWith(ScriptInput.VOICE_BINDING) ->
          CommandBinding.Voice(key.removePrefix(ScriptInput.VOICE_BINDING))
        else -> null
      }
  }
}

data class ScriptCommand(
  val id: String,
  val title: String,
  val gestures: List<String>,
  val keys: List<ScriptInput.Keys>,
  val menu: Boolean,
  val control: Boolean,
  val voice: List<String> = emptyList(),
) {
  fun isDefault(binding: CommandBinding): Boolean = bindings.any { it.key == binding.key }

  val bindings: List<CommandBinding>
    get() =
      gestures.map { CommandBinding.Gesture(it) } +
        keys.map { CommandBinding.KeyCombo(it) } +
        voice.map { CommandBinding.Voice(it) } +
        listOfNotNull(
          CommandBinding.MenuItem.takeIf { menu },
          CommandBinding.ReadingControl.takeIf { control },
        )
}

data class ScriptManifest(
  val id: String,
  val name: String,
  val version: String,
  val description: String?,
  val author: String,
  val homepage: String?,
  /** The oldest Backtalk build the script works with, or null if it works with any. */
  val minBuild: Int?,
  val apps: List<AppMatcher>,
  val permissions: Set<ScriptPermission>,
  val settings: List<ScriptSetting>,
  val rules: List<ScriptRule>,
  val commands: List<ScriptCommand>,
  val navigation: List<ScriptNavigation>,
  /** What this Backtalk left out, since it doesn't know these fields. See [ManifestParser]. */
  val unsupported: List<String> = emptyList(),
  val json: String,
) {
  val isGlobal: Boolean
    get() = apps.isEmpty()

  /** Whether all of the script works with this Backtalk. */
  val isCompatible: Boolean
    get() = (minBuild ?: 0) <= BUILD && unsupported.isEmpty()

  fun translated(text: (String) -> String): ScriptManifest =
    copy(
      name = text(name),
      description = description?.let(text),
      settings =
        settings.map { setting ->
          setting.copy(
            title = text(setting.title),
            summary = setting.summary?.let(text),
            options = setting.options.map { (value, label) -> value to text(label) },
          )
        },
      rules =
        rules.map {
          it.copy(
            label = it.label?.let(text),
            speak = it.speak?.let(text),
            state = it.state?.let(text),
            hint = it.hint?.let(text),
            actions =
              it.actions.map { action ->
                action.copy(title = text(action.title), text = action.text?.let(text))
              },
          )
        },
      commands = commands.map { it.copy(title = text(it.title)) },
      navigation = navigation.map { it.copy(title = text(it.title)) },
    )

  fun runsIn(packageName: String?): Boolean = isGlobal || apps.any { it.packageName == packageName }

  fun compatibilityWarning(context: Context): String? =
    listOfNotNull(
        minBuild
          ?.takeIf { it > BUILD }
          ?.let { context.getString(R.string.script_needs_build, it, BUILD) },
        unsupported
          .takeIf { it.isNotEmpty() }
          ?.let { context.getString(R.string.script_unsupported, it.joinToString()) },
      )
      .joinToString("\n")
      .ifEmpty { null }

  companion object {
    /** This Backtalk's build number, which [minBuild] is compared with. */
    @JvmField val BUILD = BuildConfig.COMMIT_COUNT

    /**
     * What backtalk.apiVersion has said since script API versions were replaced by [minBuild], so
     * that scripts that check it keep working.
     */
    const val LEGACY_API_VERSION = 4

    fun parse(json: String, strict: Boolean = true): ScriptManifest =
      ManifestParser(strict).parse(json)
  }
}
