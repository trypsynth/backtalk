package com.google.android.accessibility.utils.gestures

import android.accessibilityservice.AccessibilityGestureEvent
import android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP
import android.accessibilityservice.AccessibilityService.GESTURE_DOUBLE_TAP_AND_HOLD
import android.content.Context
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ViewConfiguration
import com.google.android.accessibility.utils.gestures.GestureManifold.GestureConfigProvider
import com.google.common.collect.ImmutableList
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

/** The second press of a double-tap counts until it is long enough to be a double-tap and hold. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DoubleTapPressTimeTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val completed = mutableListOf<Int>()
  private val holdMs = ViewConfiguration.getLongPressTimeout().toLong()

  // Robolectric has its own tap timeout, 115 ms rather than a phone's 100 ms.
  private val tapMs = ViewConfiguration.getTapTimeout().toLong()

  private val manifold =
    GestureManifold(
      context,
      object : GestureManifold.Listener {
        override fun onGestureStarted(gestureId: Int) {}

        override fun onGestureCompleted(gestureEvent: AccessibilityGestureEvent) {
          completed += gestureEvent.gestureId
        }

        override fun onGestureCancelled(gestureId: Int) {}
      },
      object : GestureConfigProvider {},
      {},
      0,
      ImmutableList.of("MAPPER_GESTURE_DOUBLE_TAP", "MAPPER_GESTURE_DOUBLE_TAP_AND_HOLD"),
    )

  private fun waitMs(ms: Long) = ShadowLooper.idleMainLooper(ms, TimeUnit.MILLISECONDS)

  private fun send(downTime: Long, action: Int, x: Float) {
    val event = MotionEvent.obtain(downTime, SystemClock.uptimeMillis(), action, x, 900f, 0)
    manifold.onMotionEvent(null, event)
    event.recycle()
  }

  private fun press(ms: Long, slideBy: Float = 0f) {
    val down = SystemClock.uptimeMillis()
    send(down, MotionEvent.ACTION_DOWN, 300f)
    waitMs(ms)
    if (slideBy != 0f) {
      send(down, MotionEvent.ACTION_MOVE, 300f + slideBy)
    }
    send(down, MotionEvent.ACTION_UP, 300f + slideBy)
  }

  private fun doubleTap(firstMs: Long, secondMs: Long) {
    press(firstMs)
    waitMs(75)
    press(secondMs)
    waitMs(holdMs)
  }

  @Test fun aSecondPressJustOverTheTapTimeoutIsADoubleTap() {
    doubleTap(65, tapMs + 10)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), completed)
  }

  @Test fun aSecondPressJustShorterThanAHoldIsADoubleTap() {
    doubleTap(65, holdMs - 20)

    assertEquals(listOf(GESTURE_DOUBLE_TAP), completed)
  }

  @Test fun aSecondPressAsLongAsAHoldIsOnlyADoubleTapAndHold() {
    doubleTap(65, holdMs + 50)

    assertEquals(listOf(GESTURE_DOUBLE_TAP_AND_HOLD), completed)
  }

  @Test fun aFirstPressOverTheTapTimeoutIsNotATap() {
    doubleTap(tapMs + 10, 65)

    assertEquals(emptyList<Int>(), completed)
  }

  @Test fun aSecondPressThatSlidesAwayIsNotADoubleTap() {
    press(65)
    waitMs(75)
    press(tapMs + 50, slideBy = 200f)
    waitMs(holdMs)

    assertEquals(emptyList<Int>(), completed)
  }
}
