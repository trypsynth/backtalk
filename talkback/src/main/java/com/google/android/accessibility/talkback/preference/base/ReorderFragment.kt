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
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import androidx.core.view.children
import androidx.preference.PreferenceScreen
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.accessibility.talkback.R

/**
 * A screen with a list that the user puts in order, by dragging or with the Move up and Move down
 * actions of each row.
 */
abstract class ReorderFragment : TalkbackBaseFragment() {
  /** A row of the list. */
  protected class Row(val id: String, val title: String)

  private val rows = mutableListOf<Row>()
  private val adapter = RowsAdapter()

  /** What is below the list, such as how to use it. */
  @get:LayoutRes protected abstract val footerLayout: Int

  protected abstract fun loadRows(): List<Row>

  /** Saves the new order, as the ids of the rows. */
  protected abstract fun save(order: List<String>)

  protected open fun bindFooter(footer: View) {}

  override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
    reload()
    preferenceScreen = preferenceManager.createPreferenceScreen(requireContext())
  }

  override fun onCreateAdapter(preferenceScreen: PreferenceScreen): RecyclerView.Adapter<*> =
    adapter

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    ItemTouchHelper(DragCallback()).attachToRecyclerView(listView)
  }

  protected fun reload() {
    rows.clear()
    rows += loadRows()
    adapter.notifyDataSetChanged()
  }

  private fun save() = save(rows.map { it.id })

  private fun move(from: Int, to: Int): Boolean {
    if (from !in rows.indices || to !in rows.indices) {
      return false
    }
    rows.add(to, rows.removeAt(from))
    adapter.notifyItemMoved(from, to)
    val list = listView
    list?.children?.forEach { (list.getChildViewHolder(it) as? RowViewHolder)?.bindMoveActions() }
    return true
  }

  private fun announcePosition(holder: RecyclerView.ViewHolder, @StringRes event: Int? = null) {
    val index = holder.bindingAdapterPosition
    if (index !in rows.indices) {
      return
    }
    val position = positionText(holder.itemView, index, rows.size)
    announce(
      holder.itemView,
      if (event == null) position else getString(event, rows[index].title, position),
    )
  }

  private inner class RowViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    fun bind(row: Row) {
      itemView.findViewById<TextView>(android.R.id.title).text = row.title
      bindMoveActions()
    }

    fun bindMoveActions() =
      setMoveActions(itemView, bindingAdapterPosition, rows.size) { offset ->
        val from = bindingAdapterPosition
        move(from, from + offset).also {
          if (it) {
            // Keeps the row, which has the focus, on the screen.
            listView?.scrollToPosition(from + offset)
            save()
            announcePosition(this)
          }
        }
      }
  }

  private inner class RowsAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    override fun getItemCount(): Int = rows.size + 1

    override fun getItemViewType(position: Int): Int =
      if (position < rows.size) R.layout.reorder_row else footerLayout

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
      val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
      return if (viewType == R.layout.reorder_row) RowViewHolder(view)
      else object : RecyclerView.ViewHolder(view) {}.also { bindFooter(view) }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
      (holder as? RowViewHolder)?.bind(rows[position])
    }
  }

  private inner class DragCallback : ItemTouchHelper.Callback() {
    override fun getMovementFlags(
      recyclerView: RecyclerView,
      viewHolder: RecyclerView.ViewHolder,
    ): Int =
      makeMovementFlags(
        if (viewHolder is RowViewHolder) ItemTouchHelper.UP or ItemTouchHelper.DOWN else 0,
        0,
      )

    override fun onMove(
      recyclerView: RecyclerView,
      viewHolder: RecyclerView.ViewHolder,
      target: RecyclerView.ViewHolder,
    ): Boolean =
      move(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition).also {
        if (it) {
          announcePosition(viewHolder)
        }
      }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

    override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
      super.onSelectedChanged(viewHolder, actionState)
      if (viewHolder != null && actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
        viewHolder.itemView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        announcePosition(viewHolder, R.string.template_item_details_order_picked_up)
      }
    }

    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
      super.clearView(recyclerView, viewHolder)
      save()
      announcePosition(viewHolder, R.string.template_item_details_order_dropped)
    }
  }
}
