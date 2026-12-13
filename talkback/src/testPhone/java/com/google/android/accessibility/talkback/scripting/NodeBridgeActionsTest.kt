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
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeBridgeActionsTest {
  private val info = AccessibilityNodeInfo()
  private val node = AccessibilityNodeInfoCompat.wrap(info)

  @Test
  fun anActionIsFoundByName() {
    assertEquals(AccessibilityNodeInfo.ACTION_CLICK, NodeBridge.actionId(node, "click"))
    assertEquals(
      AccessibilityAction.ACTION_SHOW_ON_SCREEN.id,
      NodeBridge.actionId(node, "showOnScreen"),
    )
    assertEquals(AccessibilityNodeInfo.ACTION_FOCUS, NodeBridge.actionId(node, "focusInput"))
    assertEquals(
      AccessibilityAction.ACTION_IME_ENTER.id,
      NodeBridge.actionId(node, "imeEnter"),
    )
  }

  @Test
  fun theActionsOfAnItemLeaveOutTheOnesNearlyEveryItemHas() {
    info.addAction(AccessibilityAction.ACTION_CLICK)
    info.addAction(AccessibilityAction.ACTION_SHOW_ON_SCREEN)
    info.addAction(AccessibilityAction.ACTION_FOCUS)

    val actions = (NodeBridge(showPasswords = false).snapshot(node) as JSONObject)
      .getJSONArray("actions")

    assertEquals(1, actions.length())
    assertEquals("click", actions.getJSONObject(0).getString("label"))
  }

  @Test
  fun aQueryCanAskWhetherAnItemIsVisible() {
    val visible = NodeQuery.of(JSONObject("""{"visible": true}"""))
    info.isVisibleToUser = true
    assertTrue(visible.matches(node))
    info.isVisibleToUser = false
    assertFalse(visible.matches(node))
  }
}
