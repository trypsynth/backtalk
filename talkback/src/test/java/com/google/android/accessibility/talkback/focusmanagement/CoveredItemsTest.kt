package com.google.android.accessibility.talkback.focusmanagement

import android.graphics.Rect
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Checks which list items count as lying between the focused item and a swipe's target. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CoveredItemsTest {
  // Google Messages on a 1080 x 2400 screen: the compose bar covers y 2169 to 2316, and the
  // message between these two is cut to the strip above the bar.
  private val above = Rect(21, 1857, 966, 2151)
  private val covered = Rect(21, 2151, 448, 2169)
  private val below = Rect(21, 2268, 966, 2400)

  @Test
  fun anItemBetweenCountsGoingEitherWay() {
    assertTrue(CoveredItems.liesBetween(covered, above, below, true))
    assertTrue(CoveredItems.liesBetween(covered, below, above, false))
  }

  @Test
  fun aTargetOnTheWrongSideHasNothingBetween() {
    assertFalse(CoveredItems.liesBetween(covered, below, above, true))
    assertFalse(CoveredItems.liesBetween(covered, above, below, false))
  }

  @Test
  fun itemsOutsideTheGapDoNotCount() {
    val beforePivot = Rect(21, 1740, 402, 1862)
    val pastTarget = Rect(21, 2400, 966, 2500)
    assertFalse(CoveredItems.liesBetween(beforePivot, above, below, true))
    assertFalse(CoveredItems.liesBetween(pastTarget, above, below, true))
    assertFalse(CoveredItems.liesBetween(Rect(), above, below, true))
  }

  private val list = Rect(0, 63, 1080, 2400)

  // 32 dp at 2.625 pixels per dp.
  private val minGap = 84

  @Test
  fun aGapBeforeACutOffTargetHidesAnItem() {
    assertTrue(CoveredItems.hidesItemBetween(above, below, list, true, minGap))
    // Message 98 wasn't in the tree at all: 97 ended at 2187 and 99 started at 2304.
    assertTrue(
      CoveredItems.hidesItemBetween(
        Rect(21, 2019, 966, 2187),
        Rect(21, 2304, 966, 2400),
        list,
        true,
        minGap,
      )
    )
  }

  @Test
  fun adjoiningItemsHideNothing() {
    val next = Rect(21, 2146, 966, 2400)
    assertFalse(CoveredItems.hidesItemBetween(above, next, list, true, minGap))
  }

  @Test
  fun aTargetClearOfTheEdgeHidesNothing() {
    val shown = Rect(21, 2268, 966, 2390)
    assertFalse(CoveredItems.hidesItemBetween(above, shown, list, true, minGap))
  }

  @Test
  fun goingBackTheTargetMustBeCutOffAtTheTop() {
    val top = Rect(21, 63, 966, 200)
    val pivot = Rect(21, 400, 966, 600)
    assertTrue(CoveredItems.hidesItemBetween(pivot, top, list, false, minGap))
    assertFalse(
      CoveredItems.hidesItemBetween(pivot, Rect(21, 100, 966, 200), list, false, minGap)
    )
  }

  @Test
  fun itemsSideBySideHaveNothingBetween() {
    val left = Rect(0, 100, 500, 400)
    val right = Rect(500, 100, 1000, 400)
    assertFalse(
      CoveredItems.liesBetween(Rect(400, 150, 600, 350), left, right, true)
    )
  }
}
