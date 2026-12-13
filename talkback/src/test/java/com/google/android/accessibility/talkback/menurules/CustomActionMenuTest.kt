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

package com.google.android.accessibility.talkback.menurules

import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import com.google.android.accessibility.talkback.Pipeline
import com.google.android.accessibility.talkback.scripting.ScriptHost
import com.google.android.accessibility.talkback.scripting.ScriptItemAction
import com.google.android.accessibility.talkback.scripting.Scripts
import java.lang.reflect.Proxy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CustomActionMenuTest {
  private val node =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo().apply {
        addAction(AccessibilityAction(0x7f0a0001, "App 1"))
        addAction(AccessibilityAction(0x7f0a0002, "App 2"))
      }
    )

  @After
  fun tearDown() {
    Scripts.setHost(null)
  }

  @Test
  fun aScriptsActionsComeAfterTheAppsOwnUnlessTheyAskToBeFirst() {
    offer(
      ScriptItemAction("After 1") {},
      ScriptItemAction("First 1", first = true) {},
      ScriptItemAction("After 2") {},
      ScriptItemAction("First 2", first = true) {},
    )

    assertEquals(
      listOf("First 1", "First 2", "App 1", "App 2", "After 1", "After 2"),
      titles(),
    )
  }

  private fun titles(): List<String> =
    CustomActionMenu(Pipeline.FeedbackReturner { _ -> true }, null)
      .getMenuItemsForNode(RuntimeEnvironment.getApplication(), node, false)
      .map { it.title.toString() }

  private fun offer(vararg actions: ScriptItemAction) {
    val host =
      Proxy.newProxyInstance(ScriptHost::class.java.classLoader, arrayOf(ScriptHost::class.java)) {
        _,
        method,
        _ ->
        if (method.name == "itemActions") actions.toList() else null
      }
    Scripts.setHost(host as ScriptHost)
  }
}
