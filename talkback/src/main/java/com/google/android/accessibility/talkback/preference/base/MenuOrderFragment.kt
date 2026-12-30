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

package com.google.android.accessibility.talkback.preference.base

import android.os.Bundle
import androidx.preference.Preference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.contextmenu.MenuOrder
import com.google.android.accessibility.talkback.contextmenu.MenuOrder.Entry
import com.google.android.accessibility.talkback.preference.TalkBackPreferenceFilter
import com.google.android.accessibility.talkback.scripting.Scripts
import com.google.android.accessibility.utils.PreferenceSettingsUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils

/** Puts the items of the Backtalk menu that are turned on in order. */
class MenuOrderFragment : RestorableOrderFragment() {
  override val footerText = R.string.context_menu_order_footer
  override val restoreMessage = R.string.restore_context_menu_order_dialog_message

  private var titles = emptyMap<Entry, String>()

  private val prefs
    get() = SharedPreferencesUtils.getSharedPreferences(requireContext())

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_context_menu_order)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    // The names are those of the switches in the Backtalk menu settings. An item whose switch isn't
    // there isn't in the list, and keeps its place. The empty screen of the list then replaces the
    // switches.
    PreferenceSettingsUtils.addPreferencesFromResource(this, R.xml.context_menu_preferences)
    TalkBackPreferenceFilter(requireContext()).filterPreferences(preferenceScreen)
    ContextMenuFragment.hideUnsupportedItems(this)
    titles = Entry.entries.mapNotNull { entry -> titleOf(entry)?.let { entry to it } }.toMap()
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  private fun titleOf(entry: Entry): String? {
    if (entry == Entry.SCRIPT_COMMANDS) {
      return getString(R.string.context_menu_order_script_commands)
        .takeIf { Scripts.addsMenuItems() }
    }
    val key = entry.showKey ?: return null
    return findPreference<Preference>(getString(key))?.takeIf { it.isVisible }?.title?.toString()
  }

  override fun loadRows(): List<Row> =
    MenuOrder.all(requireContext(), prefs)
      .filter { it.isTurnedOn(requireContext(), prefs) }
      .mapNotNull { entry -> titles[entry]?.let { Row(entry.name, it) } }

  override fun save(order: List<String>) = MenuOrder.save(requireContext(), prefs, order)

  override fun forgetOrder() = MenuOrder.restoreDefault(requireContext(), prefs)
}
