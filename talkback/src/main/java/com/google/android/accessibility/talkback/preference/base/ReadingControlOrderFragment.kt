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
import android.view.View
import android.widget.Button
import androidx.preference.Preference
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.preference.PreferencesActivityUtils
import com.google.android.accessibility.talkback.scripting.Scripts
import com.google.android.accessibility.talkback.selector.ReadingControlOrder
import com.google.android.accessibility.talkback.selector.SelectorController
import com.google.android.accessibility.utils.PreferenceSettingsUtils
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.material.A11yAlertDialogWrapper

/** Puts the reading controls that are turned on in order, with those that scripts add. */
class ReadingControlOrderFragment : ReorderFragment() {
  override val footerLayout = R.layout.reading_control_order_footer

  private var settingTitles = emptyMap<String, String>()

  private val prefs
    get() = SharedPreferencesUtils.getSharedPreferences(requireContext())

  public override fun getTitle(): CharSequence = getText(R.string.title_pref_selector_order)

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    // The names are those of the switches in Reading controls. A control without a switch isn't in
    // the list, and keeps its place. The empty screen of the list then replaces the switches.
    PreferenceSettingsUtils.addPreferencesFromResource(this, R.xml.selector_menu_preferences)
    settingTitles =
      SelectorController.settingsTurnedOn(requireContext())
        .mapNotNull { setting ->
          findPreference<Preference>(getString(setting.prefKeyResId))?.title?.let {
            setting.name to it.toString()
          }
        }
        .toMap()
    super.onCreatePreferences(savedInstanceState, rootKey)
  }

  override fun loadRows(): List<Row> {
    val context = requireContext()
    val titles = settingTitles + Scripts.allReadingControls()
    return ReadingControlOrder.sort(context, prefs, titles.keys, scriptIds()).map {
      Row(it, titles.getValue(it))
    }
  }

  override fun save(order: List<String>) =
    ReadingControlOrder.save(requireContext(), prefs, order, scriptIds())

  override fun bindFooter(footer: View) {
    footer.findViewById<Button>(R.id.restore_default_order).setOnClickListener {
      A11yAlertDialogWrapper.materialDialogBuilder(requireContext(), parentFragmentManager)
        .setTitle(R.string.restore_default_order_dialog_title)
        .setMessage(R.string.restore_reading_control_order_dialog_message)
        .setPositiveButton(R.string.restore_default_order_dialog_button) { dialog, _ ->
          dialog.dismiss()
          restoreDefault()
        }
        .setNegativeButton(android.R.string.cancel) { dialog, _ -> dialog.cancel() }
        .create()
        .show()
    }
  }

  private fun restoreDefault() {
    val context = context ?: return
    ReadingControlOrder.restoreDefault(context, prefs)
    reload()
    PreferencesActivityUtils.announceText(getString(R.string.default_order_restored), context)
  }

  private fun scriptIds(): List<String> = Scripts.allReadingControls().map { it.first }
}
