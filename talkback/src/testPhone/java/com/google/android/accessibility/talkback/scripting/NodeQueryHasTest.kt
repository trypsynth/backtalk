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

import android.view.accessibility.AccessibilityNodeInfo
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeQueryHasTest {
  @Test
  fun has_matchesAnItemInsideIt() {
    val post = node("ViewGroup")
    val header = node("ViewGroup")
    val subscribe = node("Button", description = "Subscribe to asteria.")
    add(post, header)
    add(header, subscribe)

    val query = NodeQuery.of(JSONObject("""{"className":"ViewGroup","has":{"textContains":"Subscribe to"}}"""))

    assertTrue(query.matches(AccessibilityNodeInfoCompat.wrap(post)))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(subscribe)))
  }

  @Test
  fun has_doesNotMatchItself() {
    val button = node("Button", description = "Subscribe to asteria.")
    val query = NodeQuery.of(JSONObject("""{"has":{"textContains":"Subscribe to"}}"""))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(button)))
  }

  @Test
  fun has_stopsAfterSixLevels() {
    val root = node("ViewGroup")
    var parent = root
    repeat(7) {
      val child = node("ViewGroup")
      add(parent, child)
      parent = child
    }
    add(parent, node("Button", description = "Like"))
    val query = NodeQuery.of(JSONObject("""{"has":{"contentDescription":"Like"}}"""))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(root)))
  }

  @Test
  fun textStartsWith_matchesTheStartOnly() {
    val channel = node("Button", description = "Go to channel Asteria")
    val video = node("Button", description = "A video - Go to channel Asteria - play video")
    val query = NodeQuery.of(JSONObject("""{"className":"Button","textStartsWith":"go to channel"}"""))
    assertTrue(query.matches(AccessibilityNodeInfoCompat.wrap(channel)))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(video)))
  }

  @Test
  fun not_leavesOutItemsThatMatchIt() {
    val handle = node("View", description = "@asteria")
    val video = node("View", description = "@asteria reacts - 4 minutes - play video")
    val query = NodeQuery.of(JSONObject("""{"textStartsWith":"@","not":{"textContains":" - "}}"""))
    assertTrue(query.matches(AccessibilityNodeInfoCompat.wrap(handle)))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(video)))
  }

  @Test
  fun not_cannotNest() {
    val query = NodeQuery.of(JSONObject("""{"not":{"not":{"text":"x"},"has":{"text":"y"},"text":"z"}}"""))
    assertNull(query.not?.not)
    assertNull(query.not?.has)
    assertNull(NodeQuery.of(JSONObject("""{"inside":{"not":{"text":"x"}}}""")).inside?.not)
  }

  @Test
  fun flags_matchWhatTheItemIs() {
    val checked = node("CheckBox").apply { isCheckable = true; isChecked = true }
    val unchecked = node("CheckBox").apply { isCheckable = true }
    val query = NodeQuery.of(JSONObject("""{"className":"CheckBox","checked":false}"""))
    assertTrue(query.matches(AccessibilityNodeInfoCompat.wrap(unchecked)))
    assertFalse(query.matches(AccessibilityNodeInfoCompat.wrap(checked)))

    val heading = node("TextView").apply { isHeading = true }
    val wanted = NodeQuery.of(JSONObject("""{"heading":true,"enabled":false}"""))
    assertFalse(wanted.matches(AccessibilityNodeInfoCompat.wrap(heading.apply { isEnabled = true })))
    assertTrue(wanted.matches(AccessibilityNodeInfoCompat.wrap(heading.apply { isEnabled = false })))
  }

  @Test
  fun index_isThePlaceInTheParent() {
    val row = node("ViewGroup")
    val first = node("TextView", description = "a")
    val second = node("TextView", description = "b")
    val last = node("TextView", description = "c")
    listOf(first, second, last).forEach { add(row, it) }
    fun at(index: Int) = NodeQuery.of(JSONObject("""{"className":"TextView","index":$index}"""))

    assertTrue(at(0).matches(AccessibilityNodeInfoCompat.wrap(first)))
    assertFalse(at(0).matches(AccessibilityNodeInfoCompat.wrap(second)))
    assertTrue(at(1).matches(AccessibilityNodeInfoCompat.wrap(second)))
    assertTrue(at(-1).matches(AccessibilityNodeInfoCompat.wrap(last)))
    assertFalse(at(3).matches(AccessibilityNodeInfoCompat.wrap(last)))
    // The top item has no parent to have a place in.
    assertFalse(NodeQuery(index = 0).matches(AccessibilityNodeInfoCompat.wrap(row)))
  }

  @Test
  fun buttonActions_findNamedButtonsInsideTheItem() {
    val video = node("ViewGroup").apply { isClickable = true }
    val channel = node("Button", description = "Go to channel").apply { isClickable = true }
    val unnamed = node("Button").apply { isClickable = true }
    val notPressable = node("Button", description = "Decoration")
    val menu = node("ImageButton", description = "Action menu").apply { isClickable = true }
    listOf(channel, unnamed, notPressable, menu).forEach { add(video, it) }

    val found = ScriptItemActions.buttonsOf(AccessibilityNodeInfoCompat.wrap(video), ButtonActions.INSIDE)
    assertEquals(listOf("Go to channel", "Action menu"), found.map { it.first })
  }

  @Test
  fun buttonActions_findButtonsNextToTheItem() {
    val row = node("ViewGroup")
    val video = node("Button", description = "A video").apply { isClickable = true }
    val more = node("Button", description = "More actions").apply { isClickable = true }
    add(row, video)
    add(row, more)

    val wrapped = AccessibilityNodeInfoCompat.wrap(video)
    assertEquals(
      listOf("More actions"),
      ScriptItemActions.buttonsOf(wrapped, ButtonActions.SIBLINGS).map { it.first },
    )
    assertTrue(ScriptItemActions.buttonsOf(wrapped, ButtonActions.INSIDE).isEmpty())
  }

  @Test
  fun has_cannotNest() {
    val query =
      NodeQuery.of(JSONObject("""{"has":{"has":{"text":"x"},"inside":{"text":"y"},"text":"z"}}"""))
    assertNull(query.has?.has)
    assertNull(query.has?.inside)
  }

  private fun node(className: String, description: String? = null): AccessibilityNodeInfo =
    AccessibilityNodeInfo.obtain().apply {
      this.className = className
      contentDescription = description
      isVisibleToUser = true
    }

  private fun add(parent: AccessibilityNodeInfo, child: AccessibilityNodeInfo) {
    shadowOf(parent).addChild(child)
  }
}
