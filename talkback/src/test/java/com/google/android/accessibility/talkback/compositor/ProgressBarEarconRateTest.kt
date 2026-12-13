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

package com.google.android.accessibility.talkback.compositor

import android.view.accessibility.AccessibilityEvent
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.RangeInfoCompat
import com.google.android.accessibility.utils.AccessibilityEventUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The pitch of the progress sound, above all for progress bars that show no amount. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ProgressBarEarconRateTest {
  private val progressBar =
    AccessibilityNodeInfoCompat.obtain().apply { className = "android.widget.ProgressBar" }

  private fun selected(current: Int, max: Int) =
    AccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED).apply {
      itemCount = max
      currentItemIndex = current
    }

  private fun rate(event: AccessibilityEvent) =
    EarconFeedbackUtils.getProgressBarChangeEarconRate(event, progressBar)

  @Test
  fun aSpinnerWithoutAMaximumHasNoProgress() {
    assertEquals(0f, AccessibilityEventUtils.getProgressPercent(selected(0, 0)), 0f)
    assertEquals(0f, AccessibilityEventUtils.getProgressPercent(selected(-1, -1)), 0f)
    assertEquals(0.5, rate(selected(0, 0)), 0.0)
  }

  @Test
  fun thePitchRisesWithTheProgress() {
    assertEquals(0.5, rate(selected(0, 10)), 0.0)
    assertEquals(1.0, rate(selected(5, 10)), 0.0)
    assertEquals(2.0, rate(selected(10, 10)), 0.0)
  }

  @Test
  fun aPercentageThatIsNotANumberPlaysAtTheUsualPitch() {
    progressBar.setRangeInfo(
      RangeInfoCompat.obtain(RangeInfoCompat.RANGE_TYPE_PERCENT, 0f, 100f, Float.NaN)
    )
    assertEquals(1.0, rate(selected(0, 0)), 0.0)
  }
}
