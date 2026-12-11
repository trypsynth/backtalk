package com.google.android.accessibility.talkback.focusmanagement

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** With Wrap around off, a swipe past the end says the focused item again. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepeatItemAtEdgeTest {
  private fun repeats(wrapAround: Boolean, byItem: Boolean, itemHasFocus: Boolean) =
    FocusProcessorForLogicalNavigation.repeatsItemAtEdge(wrapAround, byItem, itemHasFocus)

  @Test
  fun wrapAroundOff_repeatsTheItem() {
    assertTrue(repeats(wrapAround = false, byItem = true, itemHasFocus = true))
  }

  @Test
  fun wrapAroundOn_staysAsItWas() {
    assertFalse(repeats(wrapAround = true, byItem = true, itemHasFocus = true))
  }

  @Test
  fun movingByHeadingOrReadingAloud_doesNotRepeat() {
    assertFalse(repeats(wrapAround = false, byItem = false, itemHasFocus = true))
  }

  @Test
  fun nothingFocused_doesNotRepeat() {
    assertFalse(repeats(wrapAround = false, byItem = true, itemHasFocus = false))
  }
}
