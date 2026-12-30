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

class BoundCommand(val runtime: ScriptRuntime, val command: ScriptCommand)

class BoundNavigation(val runtime: ScriptRuntime, val index: Int, val navigation: ScriptNavigation)

class ScriptBindings
private constructor(
  val gestures: Map<String, BoundCommand>,
  val keys: Map<ScriptInput.Keys, BoundCommand>,
  val menu: List<BoundCommand>,
  val controls: List<BoundCommand>,
  val navigation: List<BoundNavigation>,
  val voice: Map<String, BoundCommand>,
) {
  val layers: Set<ScriptInput.Keys> =
    keys.keys.filter { it.next != null }.mapTo(HashSet()) { it.first }

  companion object {
    val EMPTY = ScriptBindings(emptyMap(), emptyMap(), emptyList(), emptyList(), emptyList(), emptyMap())

    fun controlKey(id: String, command: ScriptCommand) = "$id/${command.id}"

    fun navigationKey(id: String, index: Int) = "$id/navigation/$index"

    /** The key and title of the reading controls that [scripts] add, whether they run or not. */
    fun readingControls(
      scripts: List<InstalledScript>,
      store: ScriptStore,
    ): List<Pair<String, String>> {
      val allowed = scripts.filter { it.has(ScriptPermission.INPUT) }
      return allowed.flatMap { script ->
        script.manifest.commands
          .filter { command ->
            CommandBinding.ReadingControl in store.bindingsOf(script.id, command) &&
              store.isBindingOn(script.id, command.id, CommandBinding.ReadingControl)
          }
          .map { controlKey(script.id, it) to it.title }
      } +
        allowed.flatMap { script ->
          script.manifest.navigation.mapIndexed { index, item ->
            navigationKey(script.id, index) to item.title
          }
        }
    }

    /** Whether any of [scripts] adds a command to the Backtalk menu, whether it runs or not. */
    fun addMenuItems(scripts: List<InstalledScript>, store: ScriptStore): Boolean =
      scripts.any { script ->
        script.has(ScriptPermission.INPUT) &&
          script.manifest.commands.any { command ->
            CommandBinding.MenuItem in store.bindingsOf(script.id, command) &&
              store.isBindingOn(script.id, command.id, CommandBinding.MenuItem)
          }
      }

    fun of(runtimes: List<ScriptRuntime>, store: ScriptStore): ScriptBindings {
      val gestures = HashMap<String, BoundCommand>()
      val keys = HashMap<ScriptInput.Keys, BoundCommand>()
      val menu = mutableListOf<BoundCommand>()
      val controls = mutableListOf<BoundCommand>()
      val voice = HashMap<String, BoundCommand>()
      for (runtime in runtimes) {
        val commands = runtime.script.manifest.commands.filter { it.id in runtime.commands }
        if (commands.isEmpty() || !runtime.allowed(ScriptPermission.INPUT, "Commands")) continue
        for (command in commands) {
          val bound = BoundCommand(runtime, command)
          for (binding in store.bindingsOf(runtime.id, command)) {
            if (!store.isBindingOn(runtime.id, command.id, binding)) continue
            when (binding) {
              is CommandBinding.Gesture -> gestures.putIfAbsent(binding.name, bound)
              is CommandBinding.KeyCombo -> keys.putIfAbsent(binding.keys, bound)
              is CommandBinding.Voice -> {
                if (ScriptVoiceMatcher.isValidPattern(binding.phrase)) {
                  val key =
                    if ('*' in binding.phrase) binding.phrase.trim().lowercase()
                    else com.google.android.accessibility.talkback.actor.voicecommands.VoiceCommandFuzzyMatcher.normalize(binding.phrase)
                  if (key.isNotEmpty()) voice.putIfAbsent(key, bound)
                }
              }
              CommandBinding.MenuItem -> menu += bound
              CommandBinding.ReadingControl -> controls += bound
            }
          }
        }
      }
      val navigation =
        runtimes
          .filter {
            it.script.manifest.navigation.isNotEmpty() &&
              it.allowed(ScriptPermission.INPUT, "Navigation")
          }
          .flatMap { runtime ->
            runtime.script.manifest.navigation.mapIndexed { index, item ->
              BoundNavigation(runtime, index, item)
            }
          }
      return ScriptBindings(gestures, keys, menu, controls, navigation, voice)
    }
  }
}
