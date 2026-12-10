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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NodeQueryTextMatchesTest {
  @Test
  fun findsTheExpressionInTextOrDescriptionIgnoringCase() {
    val query = query("""{"textMatches":"^\\d+ (likes|comments)$"}""")
    assertTrue(query.matches(node(text = "12 Likes")))
    assertTrue(query.matches(node(description = "3 comments")))
    assertFalse(query.matches(node(text = "12 likes today")))
    assertFalse(query.matches(node()))
  }

  @Test
  fun findsAPartOfTheTextWithoutAnchors() {
    assertTrue(query("""{"textMatches":"\\bad\\b"}""").matches(node(text = "This is an ad for shoes")))
    assertFalse(query("""{"textMatches":"\\bad\\b"}""").matches(node(text = "Read more")))
  }

  @Test
  fun worksInsideNot() {
    val query = query("""{"className":"TextView","not":{"textMatches":"^\\d+$"}}""")
    assertTrue(query.matches(node(text = "Inbox")))
    assertFalse(query.matches(node(text = "42")))
  }

  @Test
  fun anExpressionThatIsNotValidOrIsTooLongMatchesNothing() {
    assertNull(NodeQuery.patternOf("(unclosed"))
    assertNull(NodeQuery.patternOf("a".repeat(NodeQuery.MAX_PATTERN_LENGTH + 1)))
    assertNotNull(NodeQuery.patternOf("a".repeat(NodeQuery.MAX_PATTERN_LENGTH)))
    assertFalse(query("""{"textMatches":"(unclosed"}""").matches(node(text = "(unclosed")))
  }

  @Test
  fun anExpressionThatWouldRunForeverGivesUpAsNoMatch() {
    val slow = NodeQuery.patternOf("^(a+)+$")!!
    val started = System.nanoTime()
    assertFalse(NodeQuery.found(slow, "a".repeat(40) + "!"))
    assertTrue("took too long", System.nanoTime() - started < 2_000_000_000L)
    assertTrue(NodeQuery.found(slow, "aaaa"))
  }

  @Test
  fun theManifestRefusesAnExpressionThatIsNotValid() {
    val rule = JSONObject("""{"match":{"textMatches":"(unclosed"},"label":"x"}""")
    val error = runCatching { ManifestParser(strict = true).rule(rule) }.exceptionOrNull()
    assertTrue(error is ManifestException)
    assertNotNull(
      ManifestParser(strict = true).rule(JSONObject("""{"match":{"textMatches":"^ok$"},"label":"x"}"""))
    )
  }

  private fun query(json: String) = NodeQuery.of(JSONObject(json))

  private fun node(text: String? = null, description: String? = null): AccessibilityNodeInfoCompat =
    AccessibilityNodeInfoCompat.wrap(
      AccessibilityNodeInfo.obtain().apply {
        className = "android.widget.TextView"
        this.text = text
        contentDescription = description
        isVisibleToUser = true
      }
    )
}
