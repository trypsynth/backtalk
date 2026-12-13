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

import android.content.Context
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils

class ItemDetailsOrderFragment : ReorderFragment() {
  override val footerLayout = R.layout.item_details_order_footer

  public override fun getTitle(): CharSequence = getText(R.string.pref_node_desc_order_title)

  override fun loadRows(): List<Row> {
    val context = requireContext()
    return tokensOf(orderValues(context)[savedOrderIndex(context)]).map { token ->
      Row(token, getString(ItemDetail.entries.first { it.token == token }.title))
    }
  }

  override fun save(order: List<String>) {
    val context = requireContext()
    val value = orderValues(context).first { tokensOf(it) == order }
    SharedPreferencesUtils.getSharedPreferences(context).edit {
      putString(context.getString(R.string.pref_node_desc_order_key), value)
    }
  }

  private enum class ItemDetail(val token: String, @StringRes val title: Int) {
    NAME("name", R.string.item_detail_name),
    TYPE("role", R.string.item_detail_type),
    STATE("state", R.string.item_detail_state),
  }

  companion object {
    private fun orderValues(context: Context): Array<String> =
      context.resources.getStringArray(R.array.pref_node_desc_order_values)

    private fun savedOrderIndex(context: Context): Int {
      val values = orderValues(context)
      val default = context.getString(R.string.pref_node_desc_order_default)
      val saved =
        SharedPreferencesUtils.getSharedPreferences(context)
          .getString(context.getString(R.string.pref_node_desc_order_key), default)
      return values.indexOf(saved).takeIf { it >= 0 } ?: values.indexOf(default)
    }

    /** The [ItemDetail.token] of each detail in an order. */
    private fun tokensOf(value: String): List<String> =
      value.substringAfter("_value_").removeSuffix("_pos").split('_')

    @JvmStatic
    fun getSummary(context: Context): CharSequence {
      val entries = context.resources.getStringArray(R.array.pref_node_desc_order_entries)
      return entries[savedOrderIndex(context)]
    }
  }
}
