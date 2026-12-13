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

package com.google.android.accessibility.talkback.focusmanagement

import android.graphics.Rect
import com.google.android.accessibility.talkback.focusmanagement.FocusProcessorForLogicalNavigation.isWholeOnScreen
import com.google.android.accessibility.talkback.focusmanagement.FocusProcessorForLogicalNavigation.movesWithScroll
import com.google.android.accessibility.utils.traversal.TraversalStrategy.SEARCH_FOCUS_BACKWARD
import com.google.android.accessibility.utils.traversal.TraversalStrategy.SEARCH_FOCUS_FORWARD
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** When the next item of a list can be focused while the list is still scrolling to it. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PageScrollCheckTest {
  private val list = Rect(0, 100, 1080, 2300)

  private fun row(top: Int, bottom: Int) = Rect(0, top, 1080, bottom)

  @Test
  fun rowsMoveUpWhenScrollingForwardAndDownWhenScrollingBack() {
    assertTrue(movesWithScroll(SEARCH_FOCUS_FORWARD, row(2000, 2200), row(1900, 2100)))
    assertFalse(movesWithScroll(SEARCH_FOCUS_BACKWARD, row(2000, 2200), row(1900, 2100)))
    assertTrue(movesWithScroll(SEARCH_FOCUS_BACKWARD, row(200, 400), row(300, 500)))
  }

  @Test
  fun aViewReusedForAnotherRowJumpsTheOtherWay() {
    assertFalse(movesWithScroll(SEARCH_FOCUS_FORWARD, row(100, 250), row(2150, 2300)))
    assertFalse(movesWithScroll(SEARCH_FOCUS_BACKWARD, row(2150, 2300), row(100, 250)))
  }

  @Test
  fun aPagerThatMovesSidewaysWaitsForTheScrollToEnd() {
    assertFalse(
      movesWithScroll(SEARCH_FOCUS_FORWARD, Rect(500, 200, 900, 400), Rect(100, 200, 500, 400))
    )
  }

  @Test
  fun aRowCutOffAtTheEdgeIsNotWholeYet() {
    assertFalse(isWholeOnScreen(SEARCH_FOCUS_FORWARD, list, row(2200, 2300)))
    assertTrue(isWholeOnScreen(SEARCH_FOCUS_FORWARD, list, row(2090, 2290)))
    assertFalse(isWholeOnScreen(SEARCH_FOCUS_BACKWARD, list, row(100, 180)))
    assertTrue(isWholeOnScreen(SEARCH_FOCUS_BACKWARD, list, row(110, 310)))
  }

  @Test
  fun aRowOffTheScreenIsNotOnIt() {
    assertFalse(isWholeOnScreen(SEARCH_FOCUS_FORWARD, list, Rect()))
  }
}
