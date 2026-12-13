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

package com.google.android.accessibility.talkback.selector

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.scripting.ScriptReadingControl
import com.google.android.accessibility.talkback.selector.SelectorController.SELECTOR_SETTINGS
import com.google.android.accessibility.talkback.selector.SelectorController.Setting

/**
 * The order of the reading controls, which the user can change. A control is known by its id: the
 * name of its [Setting], or the key of a script's control. Nothing is saved until the user moves a
 * control, so everyone else gets [SELECTOR_SETTINGS] and then the controls of scripts.
 */
object ReadingControlOrder {
  private const val SEPARATOR = "\n"

  /** The ids of the controls that are available now, in the user's order. */
  @JvmStatic
  fun sort(
    context: Context,
    prefs: SharedPreferences,
    settings: List<Setting>,
    scripts: List<ScriptReadingControl>,
  ): List<String> {
    val scriptIds = scripts.map { it.key }
    return sort(context, prefs, settings.mapTo(HashSet()) { it.name } + scriptIds, scriptIds)
  }

  /** Sorts [ids], which can include those of [scripts]. */
  fun sort(
    context: Context,
    prefs: SharedPreferences,
    ids: Set<String>,
    scripts: List<String>,
  ): List<String> = all(context, prefs, scripts).filter { it in ids }

  /**
   * The id after [current] in [order], or the one before it, that is in [only]. Goes around at the
   * ends. If [current] isn't in [order], this starts from the end that [isNext] leads away from.
   * Null if [order] has none of [only].
   */
  @JvmStatic
  fun step(order: List<String>, current: String, isNext: Boolean, only: Set<String>): String? {
    val ids = if (isNext) order else order.asReversed()
    val start = ids.indexOf(current) + 1
    return (ids.drop(start) + ids.take(start)).firstOrNull { it in only }
  }

  /** Saves the order after the user changed that of [shown]. [scripts] are all the script ids. */
  fun save(
    context: Context,
    prefs: SharedPreferences,
    shown: List<String>,
    scripts: List<String>,
  ) {
    val order = withNewOrder(all(context, prefs, scripts), shown)
    prefs.edit { putString(key(context), order.joinToString(SEPARATOR)) }
  }

  /** Goes back to the default order. */
  fun restoreDefault(context: Context, prefs: SharedPreferences) =
    prefs.edit { remove(key(context)) }

  private fun all(
    context: Context,
    prefs: SharedPreferences,
    scripts: List<String>,
  ): List<String> {
    val saved = prefs.getString(key(context), null).orEmpty()
    return merge(
      saved.split(SEPARATOR).filter { it.isNotEmpty() },
      SELECTOR_SETTINGS.map { it.name },
      scripts,
    )
  }

  /**
   * Adds the controls that [saved] doesn't have. A built-in one, from a newer version of Backtalk,
   * goes after the one it follows by default. One from a script goes to the end. Controls that are
   * only in [saved] stay, such as those of a script that is turned off.
   */
  internal fun merge(
    saved: List<String>,
    builtIn: List<String>,
    scripts: List<String>,
  ): List<String> {
    if (saved.isEmpty()) {
      return builtIn + scripts
    }
    val order = saved.distinct().toMutableList()
    builtIn.forEachIndexed { index, id ->
      if (id !in order) {
        order.add(if (index == 0) 0 else order.indexOf(builtIn[index - 1]) + 1, id)
      }
    }
    return order + scripts.filter { it !in order }
  }

  /** Puts the controls of [shown] in that order, and leaves the others in [order] in place. */
  internal fun withNewOrder(order: List<String>, shown: List<String>): List<String> {
    val moved = shown.toSet()
    val next = shown.iterator()
    return order.map { if (it in moved) next.next() else it }
  }

  private fun key(context: Context) = context.getString(R.string.pref_selector_order_key)
}
