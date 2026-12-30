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

package com.google.android.accessibility.talkback.contextmenu

import android.content.Context
import android.content.SharedPreferences
import android.view.MenuInflater
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.contextmenu.MenuOrder.Entry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MenuOrderTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs: SharedPreferences = context.getSharedPreferences("order", Context.MODE_PRIVATE)

  @Before
  fun clear() {
    prefs.edit().clear().commit()
  }

  private fun menuOf(vararg items: Pair<Int, String>) =
    ContextMenu(context).apply { items.forEach { (id, title) -> add(0, id, 0, title) } }

  private fun titlesAfterApply(menu: ContextMenu): List<String> {
    MenuOrder.apply(context, prefs, menu)
    return (0 until menu.size()).map { menu.getItem(it).title.toString() }
  }

  private fun save(vararg shown: Entry) =
    MenuOrder.save(context, prefs, shown.map { it.name })

  @Test
  fun withNothingSavedTheMenuDoesNotChange() {
    assertEquals(Entry.entries.toList(), MenuOrder.all(context, prefs))
    assertEquals(
      listOf("settings", "top"),
      titlesAfterApply(menuOf(R.id.talkback_settings to "settings", R.id.read_from_top to "top")),
    )
    assertFalse(prefs.contains("pref_context_menu_order"))
  }

  @Test
  fun theMenuFollowsTheSavedOrder() {
    save(Entry.BACKTALK_SETTINGS, Entry.READ_FROM_TOP)
    assertEquals(
      listOf("settings", "top"),
      titlesAfterApply(menuOf(R.id.read_from_top to "top", R.id.talkback_settings to "settings")),
    )
  }

  @Test
  fun scriptCommandsMoveTogetherAndKeepTheirOrder() {
    save(Entry.READ_FROM_TOP, Entry.SCRIPT_COMMANDS)
    assertEquals(
      listOf("top", "b", "a"),
      titlesAfterApply(
        menuOf(R.id.script_command to "b", R.id.script_command to "a", R.id.read_from_top to "top")
      ),
    )
  }

  @Test
  fun bothFormsOfAnItemHaveTheSamePlace() {
    save(Entry.HIDE_SCREEN, Entry.READ_FROM_TOP)
    for (id in listOf(R.id.enable_dimming, R.id.disable_dimming)) {
      assertEquals(
        listOf("screen", "top"),
        titlesAfterApply(menuOf(R.id.read_from_top to "top", id to "screen")),
      )
    }
  }

  @Test
  fun anItemThatIsNotShownKeepsItsPlace() {
    val before = MenuOrder.all(context, prefs)
    save(Entry.BACKTALK_SETTINGS, Entry.READ_FROM_TOP)
    val after = MenuOrder.all(context, prefs)
    assertEquals(before.indexOf(Entry.VERBOSITY), after.indexOf(Entry.VERBOSITY))
    assertEquals(before.toSet(), after.toSet())
  }

  @Test
  fun restoringTheDefaultForgetsTheOrder() {
    save(Entry.BACKTALK_SETTINGS, Entry.READ_FROM_TOP)
    MenuOrder.restoreDefault(context, prefs)
    assertFalse(prefs.contains("pref_context_menu_order"))
    assertEquals(Entry.entries.toList(), MenuOrder.all(context, prefs))
  }

  @Test
  fun everyItemOfTheMenuResourceHasAnEntryInItsDefaultPlace() {
    val menu = ContextMenu(context)
    MenuInflater(context).inflate(R.menu.context_menu, menu)
    menu.sortItemsByOrder()
    val ids = (0 until menu.size()).map { menu.getItem(it).itemId }
    assertEquals(ids, Entry.entries.flatMap { it.itemIds.toList() }.filter { it in ids })
  }
}
