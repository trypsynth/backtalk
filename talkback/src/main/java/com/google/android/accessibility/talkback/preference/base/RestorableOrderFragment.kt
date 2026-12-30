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

import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.preference.PreferencesActivityUtils
import com.google.android.accessibility.utils.material.A11yAlertDialogWrapper

/** A list that the user puts in order, with a button below it that restores the default order. */
abstract class RestorableOrderFragment : ReorderFragment() {
  override val footerLayout = R.layout.restorable_order_footer

  /** Explains the list and how to change its order. */
  @get:StringRes protected abstract val footerText: Int

  /** Says what the user loses, in the dialog that confirms going back to the default order. */
  @get:StringRes protected abstract val restoreMessage: Int

  /** Forgets the order that the user made. */
  protected abstract fun forgetOrder()

  override fun bindFooter(footer: View) {
    footer.findViewById<TextView>(R.id.order_footer_text).setText(footerText)
    footer.findViewById<Button>(R.id.restore_default_order).setOnClickListener {
      A11yAlertDialogWrapper.materialDialogBuilder(requireContext(), parentFragmentManager)
        .setTitle(R.string.restore_default_order_dialog_title)
        .setMessage(restoreMessage)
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
    forgetOrder()
    reload()
    PreferencesActivityUtils.announceText(getString(R.string.default_order_restored), context)
  }
}
