package com.google.android.accessibility.talkback.selector

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * When no gesture goes to the next or previous item and gestures move by the reading control, the
 * control the user chose is kept instead of being switched to Actions.
 */
class ClassicSwipeLayoutTest {
  @Test
  fun onlyMovingByReadingControl_keepsTheChosenControl() {
    assertTrue(SelectorController.keepsChosenControl(false, false, true, true))
  }

  @Test
  fun usualGestures_switchAsBefore() {
    assertFalse(SelectorController.keepsChosenControl(true, true, true, true))
  }

  @Test
  fun aGestureStillGoesToTheNextItem_switchesAsBefore() {
    assertFalse(SelectorController.keepsChosenControl(true, false, true, true))
    assertFalse(SelectorController.keepsChosenControl(false, true, true, true))
  }

  @Test
  fun noGestureMovesByReadingControl_switchesAsBefore() {
    assertFalse(SelectorController.keepsChosenControl(false, false, false, false))
    assertFalse(SelectorController.keepsChosenControl(false, false, true, false))
  }
}
